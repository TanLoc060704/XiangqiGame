package com.cotuongol.cotuongonline.model;

public class Chariot extends Piece {

    public Chariot(PieceColor color, int x, int y) {
        super(PieceType.CHARIOT, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        if (!board.isWithinBounds(newX, newY)) return false;

        Piece target = board.getPiece(newX, newY);
        if (target != null && target.getColor() == this.color) return false;

        int dx = Math.abs(newX - this.x);
        int dy = Math.abs(newY - this.y);

        // Orthogonal
        if (!((dx == 0 && dy > 0) || (dx > 0 && dy == 0))) return false;

        // Check path is clear
        if (dx == 0) {
            // Vertical move
            int step = Integer.signum(newY - this.y);
            for (int k = this.y + step; k != newY; k += step) {
                if (board.getPiece(this.x, k) != null) return false;
            }
        } else {
            // Horizontal move
            int step = Integer.signum(newX - this.x);
            for (int k = this.x + step; k != newX; k += step) {
                if (board.getPiece(k, this.y) != null) return false;
            }
        }

        return true;
    }
}
