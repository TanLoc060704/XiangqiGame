package com.cotuongol.cotuongonline.model;

public class General extends Piece {

    public General(PieceColor color, int x, int y) {
        super(PieceType.GENERAL, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        // Check bounds
        if (!board.isWithinBounds(newX, newY)) return false;

        // Cannot land on own piece
        Piece target = board.getPiece(newX, newY);
        if (target != null && target.getColor() == this.color) return false;

        // Move distance: just 1 step orthogonal
        int dx = Math.abs(newX - this.x);
        int dy = Math.abs(newY - this.y);

        if (!((dx == 1 && dy == 0) || (dx == 0 && dy == 1))) {
            return false;
        }

        // Palace constraints
        // Col: 3-5
        if (newX < 3 || newX > 5) return false;

        // Row: RED (7-9), BLACK (0-2)
        if (this.color == PieceColor.RED) {
            if (newY < 7 || newY > 9) return false;
        } else {
            if (newY < 0 || newY > 2) return false;
        }

        // Flying General rule (Face-to-face check) - Usually this is checked at game level,
        // or as a special move validation. But technically, a move is invalid if it exposes the general to the other general.
        // For simplicity in this `isValidMove` method, we stick to geometric rules.
        // The "Flying General" and "Check" constraints are usually applied after a tentative move is made.

        return true;
    }
}
