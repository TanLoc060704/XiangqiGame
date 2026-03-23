package com.cotuongol.cotuongonline.view;

import com.cotuongol.cotuongonline.model.Piece;
import com.cotuongol.cotuongonline.model.PieceColor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class PieceView extends StackPane {
    private Piece piece;
    private double radius;

    public PieceView(Piece piece, double radius) {
        this.piece = piece;
        this.radius = radius;
        initUI();
    }

    private void initUI() {
        // High quality rendering
        // Use a layered approach:
        // 1. Shadow (DropShadow)
        // 2. Base (Circle with Gradient/Texture)
        // 3. Inner border (Circle)
        // 4. Character (Text with Effects)

        // 1. Shadow
        javafx.scene.effect.DropShadow ds = new javafx.scene.effect.DropShadow();
        ds.setRadius(5.0);
        ds.setOffsetX(3.0);
        ds.setOffsetY(3.0);
        ds.setColor(Color.color(0, 0, 0, 0.6));

        // 2. Base
        Circle bg = new Circle(radius);
        bg.setEffect(ds);

        // --- NEW STYLE ---
        if (piece.getColor() == PieceColor.RED) {
             // Red pieces: Wood-like gradient (light)
             bg.setFill(new javafx.scene.paint.RadialGradient(
                0, 0, 0.5, 0.5, 1.3, true,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#fff0d0")),
                new javafx.scene.paint.Stop(1, Color.web("#dcb482"))
            ));
            bg.setStroke(Color.web("#8b4513"));
        } else {
             // Black pieces: Wood-like gradient (slightly different/darker or same wood)
             // Let's use same wood for equality, but maybe different ring color?
             // Standard: Same wood.
             bg.setFill(new javafx.scene.paint.RadialGradient(
                0, 0, 0.5, 0.5, 1.3, true,
                javafx.scene.paint.CycleMethod.NO_CYCLE,
                new javafx.scene.paint.Stop(0, Color.web("#fff0d0")),
                new javafx.scene.paint.Stop(1, Color.web("#dcb482"))
            ));
            bg.setStroke(Color.web("#8b4513"));
        }
        bg.setStrokeWidth(2.5);

        // Decoration Ring
        Circle ring = new Circle(radius * 0.82);
        ring.setFill(Color.TRANSPARENT);
        ring.setStrokeWidth(1.5);
        ring.setStroke(piece.getColor() == PieceColor.RED ? Color.web("#c62828") : Color.web("#212121"));
        ring.setOpacity(0.8);

        // 3. Text
        Text text = new Text(getPieceSymbol());

        // Load Calligraphy Font if available, else usage standard system fonts
        // Try to load custom font first (if user adds one later)
        // Adjust size: radius * 1.1 for better fill
        double fontSize = radius * 1.1;
        Font drawingFont = null;

        try {
            // Placeholder: If you have a font file like "STLiti.ttf" or "KaiTi.ttf" in resources/fonts/
            // drawingFont = Font.loadFont(getClass().getResourceAsStream("/com/cotuongol/cotuongonline/fonts/KaiTi.ttf"), fontSize);
        } catch (Exception e) {
            // Ignore if missing
        }

        if (drawingFont == null) {
            // Fallback to system fonts: "KaiTi" (Standard Windows Calligraphy), "DFKai-SB", "SimSun", "MingLiU"
            drawingFont = Font.font("KaiTi", javafx.scene.text.FontWeight.BOLD, fontSize);
            if (drawingFont.getName().equals("System") || drawingFont.getName().equals("Regular")) {
                 // Try another if KaiTi not found
                 drawingFont = Font.font("DFKai-SB", javafx.scene.text.FontWeight.BOLD, fontSize);
            }
             if (drawingFont.getName().equals("System") || drawingFont.getName().equals("Regular")) {
                 drawingFont = Font.font("SimSun", javafx.scene.text.FontWeight.BOLD, fontSize);
            }
        }

        text.setFont(drawingFont);
        text.setFill(piece.getColor() == PieceColor.RED ? Color.web("#c62828") : Color.web("#212121"));

        // Inner shadow to look engraved
        javafx.scene.effect.InnerShadow is = new javafx.scene.effect.InnerShadow();
        is.setOffsetY(1.0);
        is.setColor(Color.color(0, 0, 0, 0.3));
        is.setRadius(2);

        // Combine effects?
        text.setEffect(is);

        this.getChildren().addAll(bg, ring, text);
    }

    // Using Traditional Chinese Characters (Hán tự)
    private String getPieceSymbol() {
        if (piece.getColor() == PieceColor.RED) {
            switch (piece.getType()) {
                case GENERAL: return "帥"; // Shuài
                case ADVISOR: return "仕"; // Shì
                case ELEPHANT: return "相"; // Xiàng
                case HORSE: return "傌";    // Mà
                case CHARIOT: return "俥";  // Jū
                case CANNON: return "炮";   // Pào
                case SOLDIER: return "兵";  // Bīng
                default: return "?";
            }
        } else {
            switch (piece.getType()) {
                case GENERAL: return "將"; // Jiàng
                case ADVISOR: return "士"; // Shì
                case ELEPHANT: return "象"; // Xiàng
                case HORSE: return "馬";    // Mǎ
                case CHARIOT: return "車";  // Jū
                case CANNON: return "砲";   // Pào
                case SOLDIER: return "卒";  // Zú
                default: return "?";
            }
        }
    }

    public Piece getPiece() {
        return piece;
    }
}
