package com.cotuongol.cotuongonline.view;

import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.Piece;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class BoardView extends StackPane {
    private Board board;
    private Canvas canvas;
    private Pane piecesPane;
    private Pane overlayPane;
    private CellClickListener listener;

    private java.util.Map<Piece, PieceView> pieceMap = new java.util.HashMap<>();

    private boolean isFlipped = false; // Track board orientation

    public interface CellClickListener {
        void onCellClick(int x, int y);
    }

    public BoardView(Board board) {
        this.board = board;

        // Initialize layers
        canvas = new Canvas();
        overlayPane = new Pane();
        piecesPane = new Pane();

        // Make sure layers resize with StackPane
        // Canvas needs binding
        canvas.widthProperty().bind(this.widthProperty());
        canvas.heightProperty().bind(this.heightProperty());

        // Panes in StackPane fill area by default, but let's be sure mouse events work
        overlayPane.setMouseTransparent(true); // Ensure overlay never blocks clicks
        piecesPane.setPickOnBounds(false);

        // Put overlayPane LAST (on top) so hints are drawn over pieces
        this.getChildren().addAll(canvas, piecesPane, overlayPane);

        // Initial draw and redraw on resize
        this.widthProperty().addListener(e -> draw());
        this.heightProperty().addListener(e -> draw());

        // Handle clicks
        this.setOnMouseClicked(e -> {
            double w = getWidth();
            double h = getHeight();
            double cellW = w / 9.0;
            double cellH = h / 10.0;

            // Intersection coordinates are at center of cells
            // Column i x = i * cellW + cellW/2
            // Row j y = j * cellH + cellH/2

            // Adjust click to find nearest intersection
            // We can map coordinates back to indices

            // x = i * cellW + cellW/2  =>  i = (x - cellW/2) / cellW = x/cellW - 0.5
            // Rounding gives nearest index

            int col = (int) Math.round(e.getX() / cellW - 0.5);
            int row = (int) Math.round(e.getY() / cellH - 0.5);

            // Check bounds
            if (col >= 0 && col < Board.COLS && row >= 0 && row < Board.ROWS) {
                // Verify distance to ensure we clicked near the point, not in the middle of nowhere?
                // For simplicity, just bounding box basic check is fine for "Square Cells" request.
                // Or distance check:
                double cx = (col + 0.5) * cellW;
                double cy = (row + 0.5) * cellH;
                double dist = Math.sqrt(Math.pow(e.getX() - cx, 2) + Math.pow(e.getY() - cy, 2));

                if (dist < Math.min(cellW, cellH) * 0.45) { // Within radius
                     if (listener != null) {
                         listener.onCellClick(col, row);
                     }
                }
            }
        });
    }

    public void setCellClickListener(CellClickListener listener) {
        this.listener = listener;
    }

    public void setFlipped(boolean flipped) {
        this.isFlipped = flipped;
        draw();
    }

    private int getRenderCol(int col) {
        return isFlipped ? (Board.COLS - 1 - col) : col;
    }

    private int getRenderRow(int row) {
        return isFlipped ? (Board.ROWS - 1 - row) : row;
    }

    private void draw() {
        drawGrid();
        refreshPieces();
    }

    private void drawGrid() {
        double w = getWidth();
        double h = getHeight();
        if (w == 0 || h == 0) return;

        double cellW = w / 9.0;
        double cellH = h / 10.0;

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        gc.setStroke(Color.web("#5d4037"));
        gc.setLineWidth(2);

        // Margins are implicitly cellW/2 and cellH/2 because lines are centered in 1/9th strips

        // Vertical Lines
        for (int i = 0; i < Board.COLS; i++) {
            double x = (i + 0.5) * cellW;
            // Top half: row 0 to 4
            double yTop = 0.5 * cellH;
            double yRiverTop = (4 + 0.5) * cellH;

            gc.strokeLine(x, yTop, x, yRiverTop);

            // Bottom half: row 5 to 9
            double yRiverBottom = (5 + 0.5) * cellH;
            double yBottom = (9 + 0.5) * cellH;

            gc.strokeLine(x, yRiverBottom, x, yBottom);

            // Edges cross river
             if (i == 0 || i == Board.COLS - 1) {
                  gc.strokeLine(x, yRiverTop, x, yRiverBottom);
             }
        }

        // Horizontal Lines
        for (int j = 0; j < Board.ROWS; j++) {
            double y = (j + 0.5) * cellH;
            double xLeft = 0.5 * cellW;
            double xRight = (8 + 0.5) * cellW;
            gc.strokeLine(xLeft, y, xRight, y);
        }

        // Palace X
        // Top: (3,0) to (5,2) and (5,0) to (3,2)
        double p3x = (3 + 0.5) * cellW;
        double p5x = (5 + 0.5) * cellW;
        double p0y = (0 + 0.5) * cellH;
        double p2y = (2 + 0.5) * cellH;

        gc.strokeLine(p3x, p0y, p5x, p2y);
        gc.strokeLine(p5x, p0y, p3x, p2y);

        // Bottom: (3,9) to (5,7) and (5,9) to (3,7)
        double p9y = (9 + 0.5) * cellH;
        double p7y = (7 + 0.5) * cellH;

        gc.strokeLine(p3x, p9y, p5x, p7y);
        gc.strokeLine(p5x, p9y, p3x, p7y);

        // River Text
        gc.save();
        gc.translate(w/2, h/2);
        gc.setTextAlign(javafx.scene.text.TextAlignment.CENTER);
        gc.setFill(Color.web("#5d4037"));
        gc.setFont(new Font("KaiTi", cellH * 0.6)); // Responsive font
        // Adjust vertically to center in river
        gc.fillText("楚 河              漢 界", 0, cellH * 0.2);
        gc.restore();
    }

    public void refreshPieces() {
        double w = getWidth();
        double h = getHeight();
        if (w == 0 || h == 0) return;

        double cellW = w / 9.0;
        double cellH = h / 10.0;
        double radius = Math.min(cellW, cellH) * 0.45;

        // 1. Identify pieces
        java.util.Set<Piece> presentPieces = new java.util.HashSet<>();

        for (int i = 0; i < Board.COLS; i++) {
            for (int j = 0; j < Board.ROWS; j++) {
                Piece p = board.getPiece(i, j);
                if (p != null) {
                    presentPieces.add(p);

                    PieceView pv;
                    if (pieceMap.containsKey(p)) {
                        pv = pieceMap.get(p);
                        // Update size?
                        // If we scale the node
                        double scale = radius / 25.0; // Assuming 25 was original base radius
                        pv.setScaleX(scale);
                        pv.setScaleY(scale);

                        animateMoveTo(pv, i, j);
                    } else {
                        // Create new with BASE radius 25 (fixed in PieceView usually)
                        // Or pass radius. Let's pass 25 and scale it.
                        pv = new PieceView(p, 25);

                        double scale = radius / 25.0;
                        pv.setScaleX(scale);
                        pv.setScaleY(scale);

                        pieceMap.put(p, pv);
                        piecesPane.getChildren().add(pv);

                        // Set layout
                        double cx = (i + 0.5) * cellW;
                        double cy = (j + 0.5) * cellH;

                        // Center piece view
                        // PieceView is layout-based. boundsInParent might be affected by scale.
                        // Translate is usually from (0,0).
                        // If PieceView center is at 0,0 locally... NO, PieceView is StackPane. TopLeft is 0,0.
                        // Size is 50x50 (radius 25).
                        // So to center at cx, cy:
                        // x = cx - 25; y = cy - 25;

                        pv.setLayoutX(cx - 25);
                        pv.setLayoutY(cy - 25);
                    }
                    // Ensure visibility
                    pv.setOpacity(1.0);
                }
            }
        }

        // 2. Remove captured
        java.util.List<Piece> toRemove = new java.util.ArrayList<>();
        for (Piece p : pieceMap.keySet()) {
             if (!presentPieces.contains(p)) {
                 toRemove.add(p);
             }
        }
        for (Piece p : toRemove) {
            PieceView pv = pieceMap.remove(p);
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), pv);
            ft.setToValue(0);
            ft.setOnFinished(e -> piecesPane.getChildren().remove(pv));
            ft.play();
        }
    }

    public void clearOverlay() {
        overlayPane.getChildren().clear();
    }

    public void drawHint(int col, int row, Color color) {
        highlightCell(col, row, color);
        // Add pulsating animation to the last added node (the hint rectangle)
        if (!overlayPane.getChildren().isEmpty()) {
            javafx.scene.Node lastNode = overlayPane.getChildren().get(overlayPane.getChildren().size() - 1);
            if (lastNode instanceof javafx.scene.shape.Rectangle) {
                // Add Glow effect
                javafx.scene.effect.Glow glow = new javafx.scene.effect.Glow(0.6);
                lastNode.setEffect(glow);

                javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(800), lastNode);
                ft.setFromValue(0.4);
                ft.setToValue(1.0);
                ft.setCycleCount(javafx.animation.Animation.INDEFINITE);
                ft.setAutoReverse(true);
                ft.play();
            }
        }
    }

    public void drawSubtleHint(int col, int row) {
        double w = getWidth();
        double h = getHeight();
        if(w == 0) return;
        double cellW = w / 9.0;
        double cellH = h / 10.0;
        double cx = (col + 0.5) * cellW;
        double cy = (row + 0.5) * cellH;

        double size = Math.min(cellW, cellH) * 0.15; // Very small dot

        // Make the hint more visible for debugging/usage but still small
        javafx.scene.shape.Circle dot = new javafx.scene.shape.Circle(cx + cellW*0.35, cy + cellH*0.35, size);
        dot.setFill(Color.LIGHTGREEN); // Changed from grey to green for visibility
        dot.setOpacity(0.8); // Increased opacity
        dot.setStroke(Color.BLACK);
        dot.setStrokeWidth(0.5);

        overlayPane.getChildren().add(dot);
    }

    private void animateMoveTo(PieceView pv, int col, int row) {
        double w = getWidth();
        double h = getHeight();
        double cellW = w / 9.0;
        double cellH = h / 10.0;

        double cx = (col + 0.5) * cellW;
        double cy = (row + 0.5) * cellH;

        // Target top-left for LayoutX/Y (assuming 50x50 unscaled size centered at 25,25)
        double targetX = cx - 25;
        double targetY = cy - 25;

        // Current visual position could be mid-animation
        double currentVisualX = pv.getLayoutX() + pv.getTranslateX();
        double currentVisualY = pv.getLayoutY() + pv.getTranslateY();

        if (Math.abs(currentVisualX - targetX) > 1 || Math.abs(currentVisualY - targetY) > 1) {
            // Update logical layout position to new target
            pv.setLayoutX(targetX);
            pv.setLayoutY(targetY);

            // Set translation to offset back to current visual position
            pv.setTranslateX(currentVisualX - targetX);
            pv.setTranslateY(currentVisualY - targetY);

            // Animate translation to 0 (which lands at targetX, targetY)
            javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(500), pv);
            tt.setToX(0);
            tt.setToY(0);
            tt.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
            tt.play();
        } else {
             // Just sync if close enough (e.g. slight resize drift)
             pv.setLayoutX(targetX);
             pv.setLayoutY(targetY);
             pv.setTranslateX(0);
             pv.setTranslateY(0);
        }
    }

    public void highlightCell(int col, int row, Color color) {
        double w = getWidth();
        double h = getHeight();
        if(w==0) return;
        double cellW = w / 9.0;
        double cellH = h / 10.0;

        int rCol = getRenderCol(col);
        int rRow = getRenderRow(row);

        double cx = (rCol + 0.5) * cellW;
        double cy = (rRow + 0.5) * cellH;

        double size = Math.min(cellW, cellH);

        javafx.scene.shape.Rectangle rect = new javafx.scene.shape.Rectangle(cx - size/2 + size*0.1, cy - size/2 + size*0.1, size*0.8, size*0.8);
        rect.setFill(Color.TRANSPARENT);
        rect.setStroke(color);
        rect.setStrokeWidth(3);
        rect.setArcWidth(10);
        rect.setArcHeight(10);

        overlayPane.getChildren().add(rect);
    }

    public void showCheckEffect(int col, int row) {
        double w = getWidth();
        double h = getHeight();
        if(w==0) return;
        double cellW = w / 9.0;
        double cellH = h / 10.0;

        int rCol = getRenderCol(col);
        int rRow = getRenderRow(row);

        double cx = (rCol + 0.5) * cellW;
        double cy = (rRow + 0.5) * cellH;

        double size = Math.min(cellW, cellH) * 0.9;

        javafx.scene.shape.Circle flash = new javafx.scene.shape.Circle(cx, cy, size/2 + size*0.1);
        flash.setFill(Color.TRANSPARENT);
        flash.setStroke(Color.RED);
        flash.setStrokeWidth(4);

        // Glow effect
        javafx.scene.effect.Glow glow = new javafx.scene.effect.Glow(0.8);
        flash.setEffect(glow);

        overlayPane.getChildren().add(flash);

        // Animation
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(500), flash);
        ft.setFromValue(1.0);
        ft.setToValue(0.2);
        ft.setCycleCount(javafx.animation.Animation.INDEFINITE);
        ft.setAutoReverse(true);
        ft.play();

        // Shake the board for dramatic effect
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(javafx.util.Duration.millis(50), this);
        tt.setByX(5);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.play();
    }

    public void clearEffects() {
        overlayPane.getChildren().clear();
    }

    public void showTemporaryNotification(String message) {
        javafx.scene.control.Label label = new javafx.scene.control.Label(message);
        label.setStyle("-fx-background-color: rgba(255, 0, 0, 0.8); -fx-text-fill: white; -fx-padding: 15px; -fx-font-size: 30px; -fx-font-weight: bold; -fx-background-radius: 10px; -fx-effect: dropshadow(three-pass-box, black, 10, 0, 0, 0);");

        getChildren().add(label);

        // Appear animation
        javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(javafx.util.Duration.millis(200), label);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1.5));
        pause.setOnFinished(e -> {
            javafx.animation.FadeTransition fadeOut = new javafx.animation.FadeTransition(javafx.util.Duration.millis(300), label);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(ev -> getChildren().remove(label));
            fadeOut.play();
        });
        pause.play();
    }
}
