package com.cotuongol.cotuongonline.model;

public class Horse extends Piece {

    public Horse(PieceColor color, int x, int y) {
        super(PieceType.HORSE, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        if (!board.isWithinBounds(newX, newY)) return false;

        Piece target = board.getPiece(newX, newY);
        if (target != null && target.getColor() == this.color) return false;

        int dx = Math.abs(newX - this.x);
        int dy = Math.abs(newY - this.y);

        // L shape: (1,2) or (2,1)
        if (!((dx == 1 && dy == 2) || (dx == 2 && dy == 1))) return false;

        // Check blocking leg
        // If dx=2, leg is at (midX, y)
        // If dy=2, leg is at (x, midY)
        int legX = this.x;
        int legY = this.y;

        if (dx == 2) {
            legX = (this.x + newX) / 2;
        } else {
            legY = (this.y + newY) / 2;
        }

        if (board.getPiece(legX, legY) != null) return false;

        return true;
    }
}
