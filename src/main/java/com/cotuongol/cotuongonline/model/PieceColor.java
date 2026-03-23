package com.cotuongol.cotuongonline.model;

import javafx.scene.paint.Color;

public enum PieceColor {
    RED(Color.RED),
    BLACK(Color.BLACK);

    private final Color color;

    PieceColor(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
