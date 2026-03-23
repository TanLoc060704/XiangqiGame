package com.cotuongol.cotuongonline.model;

public class Cannon extends Piece {

    public Cannon(PieceColor color, int x, int y) {
        super(PieceType.CANNON, color, x, y);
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

        // Count pieces between
        int count = 0;
        if (dx == 0) {
           int step = Integer.signum(newY - this.y);
           for (int k = this.y + step; k != newY; k += step) {
               if (board.getPiece(this.x, k) != null) count++;
           }
        } else {
           int step = Integer.signum(newX - this.x);
           for (int k = this.x + step; k != newX; k += step) {
               if (board.getPiece(k, this.y) != null) count++;
           }
        }

        if (target == null) {
            // Moving without capture: path must be empty
            return count == 0;
        } else {
            // Capturing: need exactly one screen (platform)
            return count == 1;
        }
    }
}
