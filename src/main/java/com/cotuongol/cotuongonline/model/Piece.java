package com.cotuongol.cotuongonline.model;

public abstract class Piece {
    protected PieceType type;
    protected PieceColor color;
    protected int x; // 0-8
    protected int y; // 0-9

    public Piece(PieceType type, PieceColor color, int x, int y) {
        this.type = type;
        this.color = color;
        this.x = x;
        this.y = y;
    }

    public PieceType getType() {
        return type;
    }

    public PieceColor getColor() {
        return color;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    // Abstract method to validate moves
    // Board context is needed to check for blocking pieces (like eye of elephant, horse leg)
    public abstract boolean isValidMove(Board board, int newX, int newY);

    @Override
    public String toString() {
        return color + " " + type;
    }
}
