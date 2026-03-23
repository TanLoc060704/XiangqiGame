package com.cotuongol.cotuongonline.ai;

import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.GameMode;
import com.cotuongol.cotuongonline.model.Move;
import com.cotuongol.cotuongonline.model.Piece;
import com.cotuongol.cotuongonline.model.PieceColor;
import com.cotuongol.cotuongonline.model.PieceType;

import java.util.List;
import java.util.Random;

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

        if (difficulty == GameMode.PVE_EASY) {
            List<Move> validMoves = board.getAllValidMoves(myColor);
            if (!validMoves.isEmpty()) {
                bestMove = validMoves.get(random.nextInt(validMoves.size()));
            }
        } else if (difficulty == GameMode.PVE_MEDIUM) {
            // Minimax Depth 2-3
            bestMove = minimaxRoot(board, myColor, 3);
        } else {
            // Alpha-Beta Depth 4+
            bestMove = alphaBetaRoot(board, myColor, 4);
        }

        System.out.println("AI Thought Time: " + (System.currentTimeMillis() - startTime) + "ms");
        return bestMove;
    }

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
}
