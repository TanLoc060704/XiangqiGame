package com.cotuongol.cotuongonline.model;

public class Advisor extends Piece {

    public Advisor(PieceColor color, int x, int y) {
        super(PieceType.ADVISOR, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        if (!board.isWithinBounds(newX, newY)) return false;

        Piece target = board.getPiece(newX, newY);
        if (target != null && target.getColor() == this.color) return false;

        int dx = Math.abs(newX - this.x);
        int dy = Math.abs(newY - this.y);

        // Move: 1 step diagonal
        if (dx != 1 || dy != 1) return false;

        // Palace constraints
        if (newX < 3 || newX > 5) return false;

        if (this.color == PieceColor.RED) {
            if (newY < 7 || newY > 9) return false;
        } else {
            if (newY < 0 || newY > 2) return false;
        }

        return true;
    }
}
