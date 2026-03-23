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

    // Piece values
    private static final int VAL_SOLDIER = 100;
    private static final int VAL_ADVISOR = 200;
    private static final int VAL_ELEPHANT = 200;
    private static final int VAL_HORSE = 450;
    private static final int VAL_CANNON = 500;
    private static final int VAL_CHARIOT = 1000;
    private static final int VAL_GENERAL = 99999;

    // Piece-Square Tables (Relative to side: Rank 0 is Back Rank, Rank 9 is Enemy Back Rank)
    // 10 Ranks x 9 Files flattened
    private static final int[] PST_SOLDIER = {
        0,  0,  0,  0,  0,  0,  0,  0,  0, // Rank 0
        0,  0,  0,  0,  0,  0,  0,  0,  0,
        0,  0,  0,  0,  0,  0,  0,  0,  0,
        0,  0,  0,  0,  0,  0,  0,  0,  0,
       10,  0, 20,  0, 20,  0, 20,  0, 10, // Rank 4 (River Bank)
       60, 80,100,120,140,120,100, 80, 60, // Rank 5 (Crossed)
       70, 90,110,130,150,130,110, 90, 70,
       80,100,120,140,160,140,120,100, 80,
       90,110,130,150,170,150,130,110, 90,
        0,  0,  0,  0,  0,  0,  0,  0,  0  // Rank 9
    };

    private static final int[] PST_HORSE = {
        0, -20,  0,  0,  0,  0,  0, -20,  0,
        0,  20,  0,  5,  5,  0, 20,   0,  0,
        0,  20, 20, 20, 20, 20, 20,  20,  0,
       10,  30, 40, 40, 40, 40, 30,  10, 10,
       10,  40, 50, 60, 60, 60, 50,  40, 10,
       20,  50, 70, 80, 80, 80, 70,  50, 20,
       20,  50, 70, 80, 80, 80, 70,  50, 20,
       20,  50, 70, 80, 80, 80, 70,  50, 20,
       10,  30, 40, 40, 40, 40, 30,  10, 10,
        0, -20,  0,  0,  0,  0,  0, -20,  0
    };

    private static final int[] PST_CANNON = {
        0,  0,  10, 0,  20, 0,  10, 0,  0,
        0,  20, 30, 0,  40, 0,  30, 20, 0,
        0,  20, 30, 0,  40, 0,  30, 20, 0,
        0,  20, 30, 0,  40, 0,  30, 20, 0,
        0,  20, 30, 0,  40, 0,  30, 20, 0, // River
        0,  20, 30, 0,  40, 0,  30, 20, 0,
        0,  20, 30, 0,  40, 0,  30, 20, 0,
        10, 30, 50, 60, 70, 60, 50, 30, 10,
        20, 40, 60, 70, 80, 70, 60, 40, 20,
        20, 40, 60, 70, 80, 70, 60, 40, 20
    };

    private static final int[] PST_CHARIOT = {
        0,  0,  0,  0,  0,  0,  0,  0,  0,
       20, 30, 30, 40, 40, 40, 30, 30, 20,
       30, 40, 50, 60, 60, 60, 50, 40, 30,
       40, 50, 60, 70, 70, 70, 60, 50, 40,
       50, 60, 70, 80, 80, 80, 70, 60, 50,
       60, 70, 80, 90, 90, 90, 80, 70, 60,
       70, 80, 90, 100,100,100,90, 80, 70,
       80, 90, 100,110,110,110,100, 90, 80,
       90, 100,110,120,120,120,110, 100,90,
       50, 70, 80, 80, 80, 80, 80, 70,  50
    };

    // ... other tables would cover full board

    public XiangqiAI(GameMode difficulty) {
        this.difficulty = difficulty;
    }

    @Override
    public Move findBestMove(Board board, PieceColor myColor) {
        long startTime = System.currentTimeMillis();
        Move bestMove = null;

        // 1. Check Opening Book
        if (difficulty != GameMode.PVE_EASY) {
             Move bookMove = openingEngine.getRecommendedMove(board, myColor);
             if (bookMove != null) {
                 System.out.println("Opening Book Move: " + (bookMove.startX)+","+(bookMove.startY) + " -> " + (bookMove.endX)+","+(bookMove.endY));
                 return bookMove;
             }
        }

        if (difficulty == GameMode.PVE_EASY) {
            bestMove = findBestMoveWithRandomness(board, myColor, 2, 0.3);
        } else if (difficulty == GameMode.PVE_MEDIUM) {
            bestMove = findBestMoveWithRandomness(board, myColor, 3, 0.1);
        } else {
            // Hard / Hint: Depth 5
            bestMove = findBestMoveWithRandomness(board, myColor, 5, 0.02);
        }

        System.out.println("AI Thought Time: " + (System.currentTimeMillis() - startTime) + "ms");

        if (bestMove != null) {
             System.out.println("AI Suggests: " + bestMove.startX + "," + bestMove.startY +
                                " -> " + bestMove.endX + "," + bestMove.endY +
                                " (Score: " + evaluate(board, myColor) + ")"); // Approx score
        }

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
                    int val = getPieceSquareValue(p, i, j);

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

    private int getPieceSquareValue(Piece p, int x, int y) {
        int baseVal = getPieceValue(p);

        // Calculate Rank/File from piece perspective
        // Red is at bottom (Rows 7-9 initially). Forward is decreasing Y.
        // Black is at top (Rows 0-2 initially). Forward is increasing Y.
        // PST arrays are defined from "Back Rank" (Index 0) to "Enemy Back Rank" (Index 9).

        int row = (p.getColor() == PieceColor.RED) ? (9 - y) : y;
        int col = x; // Symmetric usually, or mirror if side dependent. Assuming symmetric for now.

        int pstIdx = row * 9 + col;
        int positionBonus = 0;

        switch (p.getType()) {
            case SOLDIER:
                if (pstIdx >= 0 && pstIdx < PST_SOLDIER.length) positionBonus = PST_SOLDIER[pstIdx];
                break;
            case HORSE:
                if (pstIdx >= 0 && pstIdx < PST_HORSE.length) positionBonus = PST_HORSE[pstIdx];
                break;
            case CANNON:
                if (pstIdx >= 0 && pstIdx < PST_CANNON.length) positionBonus = PST_CANNON[pstIdx];
                break;
            case CHARIOT:
                if (pstIdx >= 0 && pstIdx < PST_CHARIOT.length) positionBonus = PST_CHARIOT[pstIdx];
                break;
            default:
                positionBonus = 0;
        }

        return baseVal + positionBonus;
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
