package com.cotuongol.cotuongonline.model;

public class Move {
    public int startX, startY;
    public int endX, endY;
    public Piece movedPiece;
    public Piece capturedPiece;

    public Move(int startX, int startY, int endX, int endY, Piece movedPiece, Piece capturedPiece) {
        this.startX = startX;
        this.startY = startY;
        this.endX = endX;
        this.endY = endY;
        this.movedPiece = movedPiece;
        this.capturedPiece = capturedPiece;
    }
}
