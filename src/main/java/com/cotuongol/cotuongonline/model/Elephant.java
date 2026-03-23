package com.cotuongol.cotuongonline.model;

public class Elephant extends Piece {

    public Elephant(PieceColor color, int x, int y) {
        super(PieceType.ELEPHANT, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        if (!board.isWithinBounds(newX, newY)) return false;

        Piece target = board.getPiece(newX, newY);
        if (target != null && target.getColor() == this.color) return false;

        int dx = Math.abs(newX - this.x);
        int dy = Math.abs(newY - this.y);

        // Move: exactly 2 steps diagonal
        if (dx != 2 || dy != 2) return false;

        // Check blocking eye (middle point)
        int midX = (this.x + newX) / 2;
        int midY = (this.y + newY) / 2;
        if (board.getPiece(midX, midY) != null) return false;

        // Cannot cross river
        // River is between row 4 and 5
        // RED starts at bottom (row > 4). If newY <= 4, it crossed.
        // BLACK starts at top (row <= 4). If newY >= 5, it crossed.
        if (this.color == PieceColor.RED) {
            if (newY <= 4) return false;
        } else {
            if (newY >= 5) return false;
        }

        return true;
    }
}
