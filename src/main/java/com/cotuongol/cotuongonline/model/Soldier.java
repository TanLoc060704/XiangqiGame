package com.cotuongol.cotuongonline.model;

public class Soldier extends Piece {

    public Soldier(PieceColor color, int x, int y) {
        super(PieceType.SOLDIER, color, x, y);
    }

    @Override
    public boolean isValidMove(Board board, int newX, int newY) {
        if (!board.isWithinBounds(newX, newY)) return false;

        Piece target = board.getPiece(newX, newY);
        // Cannot capture own piece
        if (target != null && target.getColor() == this.color) return false;

        int dx = Math.abs(newX - this.x);
        int dy = newY - this.y; // Signed difference

        // Check direction
        if (this.color == PieceColor.RED) {
             // Red starts at bottom (high Y), moves "forward" (decreasing Y)
             // Can never move "back" (increasing Y) usually, but dy could be 0?
             if (dy > 0) return false; // Cannot move backwards
        } else {
             // Black starts at top (low Y), moves "forward" (increasing Y)
             if (dy < 0) return false; // Cannot move backwards
        }

        // Distance must be exactly 1
        if (Math.abs(dy) + dx != 1) return false;

        // Check lateral movement (only allowed after crossing river)
        // Red crosses if y <= 4. Black crosses if y >= 5.
        // BUT logic applies to the current position.

        boolean isCrossed = false;
        if (this.color == PieceColor.RED) {
            // If current y is <= 4, it is already across
            if (this.y <= 4) isCrossed = true;
        } else {
            // If current y is >= 5, it is already across
            if (this.y >= 5) isCrossed = true;
        }

        if (!isCrossed) {
             // Can only move forward (no horizontal)
             if (dx != 0) return false;
        }

        return true;
    }
}
