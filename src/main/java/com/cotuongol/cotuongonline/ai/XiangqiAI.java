package com.cotuongol.cotuongonline.ai;

import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.GameMode;
import com.cotuongol.cotuongonline.model.Move;
import com.cotuongol.cotuongonline.model.Piece;
import com.cotuongol.cotuongonline.model.PieceColor;
import com.cotuongol.cotuongonline.model.PieceType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class XiangqiAI implements AIStrategy {
    private GameMode difficulty;
    private Random random = new Random();

    // Piece values (Simple)
    private static final int VAL_SOLDIER = 10;
    private static final int VAL_ADVISOR = 20;
    private static final int VAL_ELEPHANT = 20;
    private static final int VAL_HORSE = 40;
    private static final int VAL_CANNON = 45;
    private static final int VAL_CHARIOT = 90;
    private static final int VAL_GENERAL = 10000;

    // Position Tables (Simplified for brevity, usually 10x9 arrays)
    // Positive values for good positions
    private static final int[][] POSITION_SOLDIER = {
        {0, 0, 0, 0, 0, 0, 0, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 0}, // River
        {0, 0, 0, 0, 0, 0, 0, 0, 0},
        {10, 10, 20, 30, 20, 10, 10, 0, 0}, // Crossed river
        {20, 20, 40, 50, 40, 20, 20, 0, 0}, // Approaching General
    };
    // ... other tables would cover full board

    public XiangqiAI(GameMode difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public Move findBestMove(Board board, PieceColor myColor) {
        long startTime = System.currentTimeMillis();
        Move bestMove = null;

        // 1. Check Opening Book first (randomness integrated in book)
        if (difficulty != GameMode.PVE_EASY) { // Apply book mainly for Medium/Hard, or even Easy if desired
             // Simple heuristic: if fewer than X pieces moved or just check book availability
             // For now, just check if book has a move
             Move bookMove = openingEngine.getRecommendedMove(board, myColor);
             if (bookMove != null) {
                 System.out.println("Opening Book Move Selected");
                 return bookMove;
             }
        }

        if (difficulty == GameMode.PVE_EASY) {
            // Easy: Random valid move or shallow search with high randomness
            List<Move> validMoves = board.getAllValidMoves(myColor);
            if (!validMoves.isEmpty()) {
                // Easy: 80% random, 20% smart?
                // Constraint says: "Easy: Ngẫu nhiên nhiều hơn (chọn cả nước đi trung bình)"
                // Let's use score-based random selection
                bestMove = findBestMoveWithRandomness(board, myColor, 1, 0.3); // Depth 1, 30% margin
            }
        } else if (difficulty == GameMode.PVE_MEDIUM) {
            // Medium: Randomness with smaller margin
            bestMove = findBestMoveWithRandomness(board, myColor, 3, 0.1); // Depth 3, 10% margin
        } else {
            // Hard: Very small margin or best
            bestMove = findBestMoveWithRandomness(board, myColor, 4, 0.02); // Depth 4, 2% margin
        }

        System.out.println("AI Thought Time: " + (System.currentTimeMillis() - startTime) + "ms");
        return bestMove;
    }

    private Move findBestMoveWithRandomness(Board board, PieceColor myColor, int depth, double marginPercent) {
        List<Move> moves = board.getAllValidMoves(myColor);
        if (moves.isEmpty()) return null;

        List<MoveScore> scoredMoves = new ArrayList<>();
        int maxScore = Integer.MIN_VALUE;

        // 1. Score all top-level moves
        for (Move move : moves) {
            makeMove(board, move);
            // Evaluate using Minimax/Alphabeta for the resulting state (which is opponent's turn)
            // So we call minimize
            int score;
            if (depth <= 1) {
                // Simple eval if depth 1
                score = evaluate(board, myColor);
                // But wait, if depth=1, we made a move, now we evaluate "board".
                // evaluate() returns score from viewpoint of "myColor".
                // If I made a move, the board state is good for me?
                // Yes.
            } else {
                // For deeper search, we want the Min value of the opponent
                score = (difficulty == GameMode.PVE_HARD)
                        ? alphaBeta(board, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false, myColor)
                        : minimax(board, depth - 1, false, myColor);
            }

            undoMove(board, move);

            scoredMoves.add(new MoveScore(move, score));
            if (score > maxScore) {
                maxScore = score;
            }
        }

        // 2. Filter moves within margin
        // Margin logic: if maxScore is 100, margin 0.1 means allow >= 90.
        // What if maxScore is negative? -100. 10% of abs(100)?
        // 100 - (100 * 0.1) = 90.
        // -100 - (100 * 0.1) = -110? No, we want "close to best".
        // Threshold = maxScore - (abs(maxScore) * margin) - constant_buffer?
        // Let's use a dynamic threshold.

        final int fMaxScore = maxScore;
        double thresholdDiff = Math.abs(maxScore) * marginPercent + 50; // +50 base points buffer

        List<Move> candidates = scoredMoves.stream()
                .filter(ms -> ms.score >= fMaxScore - thresholdDiff)
                .map(ms -> ms.move)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) return moves.get(0); // Should not happen

        // 3. Pick random
        return candidates.get(random.nextInt(candidates.size()));
    }

    private static class MoveScore {
        Move move;
        int score;
        public MoveScore(Move move, int score) { this.move = move; this.score = score; }
    }

    private OpeningEngine openingEngine = new OpeningEngine();

    // --- Medium: Minimax ---
    private Move minimaxRoot(Board board, PieceColor myColor, int depth) {
        List<Move> moves = board.getAllValidMoves(myColor);
        int maxEval = Integer.MIN_VALUE;
        Move bestMove = null;

        for (Move move : moves) {
            // Make move
            makeMove(board, move);

            // Evaluate
            int eval = minimax(board, depth - 1, false, myColor);

            // Undo move
            undoMove(board, move);

            if (eval > maxEval) {
                maxEval = eval;
                bestMove = move;
            }
        }
        return bestMove;
    }

    private int minimax(Board board, int depth, boolean isMax, PieceColor myColor) {
        if (depth == 0) {
            return evaluate(board, myColor);
        }

        PieceColor turnColor = isMax ? myColor : (myColor == PieceColor.RED ? PieceColor.BLACK : PieceColor.RED);
        List<Move> moves = board.getAllValidMoves(turnColor);

        if (moves.isEmpty()) return isMax ? -10000 : 10000; // Checkmate/Stalemate approx

        if (isMax) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : moves) {
                makeMove(board, move);
                int eval = minimax(board, depth - 1, false, myColor);
                undoMove(board, move);
                maxEval = Math.max(maxEval, eval);
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : moves) {
                makeMove(board, move);
                int eval = minimax(board, depth - 1, true, myColor);
                undoMove(board, move);
                minEval = Math.min(minEval, eval);
            }
            return minEval;
        }
    }

    // --- Hard: Alpha-Beta (Skeleton) ---
    private Move alphaBetaRoot(Board board, PieceColor myColor, int depth) {
        List<Move> moves = board.getAllValidMoves(myColor);
        // Sort moves here for better pruning (e.g. captures first)

        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;
        int maxEval = Integer.MIN_VALUE;
        Move bestMove = null;

        for (Move move : moves) {
            makeMove(board, move);
            int eval = alphaBeta(board, depth - 1, alpha, beta, false, myColor);
            undoMove(board, move);

            if (eval > maxEval) {
                maxEval = eval;
                bestMove = move;
            }
            alpha = Math.max(alpha, eval);
        }
        return bestMove;
    }

    private int alphaBeta(Board board, int depth, int alpha, int beta, boolean isMax, PieceColor myColor) {
        if (depth == 0) {
            return evaluate(board, myColor);
        }

        PieceColor turnColor = isMax ? myColor : (myColor == PieceColor.RED ? PieceColor.BLACK : PieceColor.RED);
        List<Move> moves = board.getAllValidMoves(turnColor);

        if (moves.isEmpty()) return isMax ? -10000 : 10000;

        if (isMax) {
            int maxEval = Integer.MIN_VALUE;
            for (Move move : moves) {
                makeMove(board, move);
                int eval = alphaBeta(board, depth - 1, alpha, beta, false, myColor);
                undoMove(board, move);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            for (Move move : moves) {
                makeMove(board, move);
                int eval = alphaBeta(board, depth - 1, alpha, beta, true, myColor);
                undoMove(board, move);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    private void makeMove(Board board, Move move) {
        // move.movedPiece is the object.
        // We use board setPiece to move it efficiently.
        board.removePiece(move.startX, move.startY);
        board.setPiece(move.endX, move.endY, move.movedPiece);
    }

    private void undoMove(Board board, Move move) {
        // Move back
        board.setPiece(move.startX, move.startY, move.movedPiece);
        // Restore captured
        board.setPiece(move.endX, move.endY, move.capturedPiece);
    }

    private int evaluate(Board board, PieceColor myColor) {
        int score = 0;
        for (int i = 0; i < Board.COLS; i++) {
            for (int j = 0; j < Board.ROWS; j++) {
                Piece p = board.getPiece(i, j);
                if (p != null) {
                    int val = getPieceValue(p);
                    // Add position bonus here if Hard mode

                    if (p.getColor() == myColor) {
                        score += val;
                    } else {
                        score -= val;
                    }
                }
            }
        }
        return score;
    }

    private int getPieceValue(Piece p) {
        switch (p.getType()) {
            case GENERAL: return VAL_GENERAL;
            case CHARIOT: return VAL_CHARIOT;
            case CANNON: return VAL_CANNON;
            case HORSE: return VAL_HORSE;
            case ADVISOR: return VAL_ADVISOR;
            case ELEPHANT: return VAL_ELEPHANT;
            case SOLDIER: return VAL_SOLDIER;
            default: return 0;
        }
    }

    @Override
    public boolean shouldAcceptDraw(Board board, PieceColor myColor) {
        int myScore = evaluate(board, myColor);
        // AI accepts if score is balanced (-50 to +50) or losing (-infinity to +50)
        // Or strictly if score < 100 (not winning by much)
        // Adjust logic:
        // Accept if score <= 50 (Balanced or AI losing/AI thinks it's drawish)
        // Start simple.

        // Also check insufficient material (e.g. only General + Advisors/Elephants)
        // But simple score check might suffice if piece values are handled well.

        // Let's say advantage of "One Chariot" is 90.
        // If advantage is less than a half a horse (20), accept draw.
        return myScore < 30;
    }
}
