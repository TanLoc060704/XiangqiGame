package com.cotuongol.cotuongonline;

import com.cotuongol.cotuongonline.controller.GameController;
import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.GameMode;
import com.cotuongol.cotuongonline.view.BoardView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;

public class XiangqiApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        BorderPane root = new BorderPane();

        // Initialize Model
        Board board = new Board();

        // Initialize View
        BoardView boardView = new BoardView(board);
        boardView.getStyleClass().add("board-pane"); // Add CSS class

        // Wrap board in a StackPane to center it nicely if window resizes
        javafx.scene.layout.StackPane boardContainer = new javafx.scene.layout.StackPane(boardView);
        boardContainer.setStyle("-fx-background-color: #2b2b2b;"); // Matches root
        boardContainer.setPadding(new javafx.geometry.Insets(20)); // Add padding around board

        // Robust Aspect Ratio Binding (9:10)
        // 1. Get available space (subtract padding of 40px)
        javafx.beans.binding.NumberBinding availableW = javafx.beans.binding.Bindings.max(0, boardContainer.widthProperty().subtract(40));
        javafx.beans.binding.NumberBinding availableH = javafx.beans.binding.Bindings.max(0, boardContainer.heightProperty().subtract(40));

        // 2. Determine scaling factor based on what side is the limiting factor
        // We want: width = min(availableW, availableH * 0.9)
        javafx.beans.binding.NumberBinding constrainedW = javafx.beans.binding.Bindings.min(
                availableW,
                availableH.multiply(0.9)
        );

        // 3. Bind MAX size. This forces StackPane to constrain the child.
        boardView.maxWidthProperty().bind(constrainedW);
        boardView.maxHeightProperty().bind(constrainedW.divide(0.9));

        // Optional: Bind Pref size too so container knows what we want,
        // but removing Min binding prevents lockup at 0.
        boardView.prefWidthProperty().bind(constrainedW);
        boardView.prefHeightProperty().bind(constrainedW.divide(0.9));

        // Initialize Controller
        GameController controller = new GameController(board, boardView);

        // Player Info & Timers
        Label lblBlackTimer = new Label("00:60");
        lblBlackTimer.setFont(Font.font("Monospaced", 20));
        lblBlackTimer.setTextFill(Color.BLACK);

        Label lblBlackName = new Label("BLACK");
        lblBlackName.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 16));
        lblBlackName.setTextFill(Color.BLACK);

        HBox blackInfo = new HBox(20, lblBlackName, lblBlackTimer);
        blackInfo.setAlignment(Pos.CENTER);
        blackInfo.setPadding(new javafx.geometry.Insets(10));
        blackInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 0 0 10 10;");

        Label lblRedTimer = new Label("00:60");
        lblRedTimer.setFont(Font.font("Monospaced", 20));
        lblRedTimer.setTextFill(Color.BLACK);

        Label lblRedName = new Label("RED");
        lblRedName.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 16));
        lblRedName.setTextFill(Color.RED);

        HBox redInfo = new HBox(20, lblRedName, lblRedTimer);
        redInfo.setAlignment(Pos.CENTER);
        redInfo.setPadding(new javafx.geometry.Insets(10));
        redInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 10 10 0 0;");

        // Pass labels to controller
        controller.setTimerLabels(lblRedTimer, lblBlackTimer);

        // Layout Structure
        VBox mainLayout = new VBox(10);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setStyle("-fx-background-color: #2b2b2b;");

        // Add elements to main layout
        // Black Info at Top
        mainLayout.getChildren().add(blackInfo);

        // Board Container
        mainLayout.getChildren().add(boardContainer);
        VBox.setVgrow(boardContainer, javafx.scene.layout.Priority.ALWAYS); // Ensure board takes available space

        // Red Info below board
        mainLayout.getChildren().add(redInfo);

        // Handle Board Flip (Swap labels)
        controller.setOnFlipChange(flipped -> {
             mainLayout.getChildren().clear();
             if (flipped) {
                 // Flipped: Red at Top, Black at Bottom
                 // Add Red Info
                 mainLayout.getChildren().add(redInfo);
                 redInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 0 0 10 10;");

                 // Add Board
                 mainLayout.getChildren().add(boardContainer);

                 // Add Black Info
                 mainLayout.getChildren().add(blackInfo);
                 blackInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 10 10 0 0;");
             } else {
                 // Normal: Black at Top, Red at Bottom
                 mainLayout.getChildren().add(blackInfo);
                 blackInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 0 0 10 10;");

                 mainLayout.getChildren().add(boardContainer);

                 mainLayout.getChildren().add(redInfo);
                 redInfo.setStyle("-fx-background-color: #ddd; -fx-background-radius: 10 10 0 0;");
             }
        });

        // Set center of root to this new layout
        root.setCenter(mainLayout);

        // Controls
        javafx.scene.layout.HBox controls = new javafx.scene.layout.HBox(15);
        controls.setPadding(new javafx.geometry.Insets(15));
        controls.setAlignment(javafx.geometry.Pos.CENTER);
        controls.setStyle("-fx-background-color: #333333; -fx-border-color: #444; -fx-border-width: 1 0 0 0;");

        // Game Mode Selection
        javafx.scene.control.ComboBox<GameMode> cbGameMode = new javafx.scene.control.ComboBox<>();
        cbGameMode.getItems().addAll(GameMode.values());
        cbGameMode.setValue(GameMode.PVP); // Default
        cbGameMode.setStyle("-fx-base: #4a4a4a; -fx-text-fill: white;"); // Simple dark style

        // Online Controls (Hidden by default)
        javafx.scene.control.TextField txtRoomCode = new javafx.scene.control.TextField();
        txtRoomCode.setPromptText("Room Code");
        txtRoomCode.setPrefWidth(100);
        // Force numeric only and max 6 chars
        txtRoomCode.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtRoomCode.setText(newValue.replaceAll("[^\\d]", ""));
            }
            if (txtRoomCode.getText().length() > 6) {
                txtRoomCode.setText(txtRoomCode.getText().substring(0, 6));
            }
        });

        javafx.scene.control.Button btnHost = new javafx.scene.control.Button("Create Room");
        btnHost.setOnAction(e -> controller.startOnlineHost());

        javafx.scene.control.Button btnJoin = new javafx.scene.control.Button("Join Room");
        btnJoin.setOnAction(e -> {
            String code = txtRoomCode.getText();
            if (code.length() == 6) {
                controller.joinOnlineGame(code);
            } else {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
                alert.setTitle("Invalid Code");
                alert.setHeaderText("Please enter a valid 6-digit Room Code");
                alert.show();
            }
        });

        javafx.scene.layout.HBox onlineBox = new javafx.scene.layout.HBox(5, txtRoomCode, btnHost, btnJoin);
        onlineBox.setVisible(false);
        onlineBox.setManaged(false);

        // Clear Board Button (for Study Mode)
        javafx.scene.control.Button btnClear = new javafx.scene.control.Button("Clear Board");
        btnClear.getStyleClass().add("button");
        btnClear.setVisible(false); // Hidden by default
        btnClear.setManaged(false); // Don't take space
        btnClear.setOnAction(e -> controller.clearBoard());

        cbGameMode.setOnAction(e -> {
            GameMode mode = cbGameMode.getValue();
            controller.setGameMode(mode);

            // Show Clear button only in Study mode
            boolean isStudy = (mode == GameMode.STUDY);
            btnClear.setVisible(isStudy);
            btnClear.setManaged(isStudy);

            // Show Online controls
            boolean isOnline = (mode == GameMode.ONLINE_PVP);
            onlineBox.setVisible(isOnline);
            onlineBox.setManaged(isOnline);
        });

        javafx.scene.control.Button btnNewGame = new javafx.scene.control.Button("New Game");
        btnNewGame.getStyleClass().add("button");
        btnNewGame.setOnAction(e -> controller.reset());

        javafx.scene.control.Button btnUndo = new javafx.scene.control.Button("Undo");
        btnUndo.getStyleClass().add("button");
        btnUndo.setOnAction(e -> controller.undo());

        javafx.scene.control.Button btnDraw = new javafx.scene.control.Button("Draw");
        btnDraw.getStyleClass().add("button");
        btnDraw.setOnAction(e -> controller.requestDraw());

        javafx.scene.control.Label lblTurn = new javafx.scene.control.Label("Turn: RED");
        lblTurn.getStyleClass().add("label-info");

        controller.setOnTurnChange(color -> {
            lblTurn.setText("Turn: " + color);
            // Optional: Change label color based on turn?
            if(color == com.cotuongol.cotuongonline.model.PieceColor.RED) {
                lblTurn.setStyle("-fx-text-fill: #ff6666;");
            } else {
                lblTurn.setStyle("-fx-text-fill: #ccccff;");
            }
        });

        // Settings Button (Hidden Feature: AI Hint)
        javafx.scene.control.Button btnSettings = new javafx.scene.control.Button("Settings");
        btnSettings.getStyleClass().add("button");
        btnSettings.setOnAction(e -> {
            javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
            dialog.setTitle("Xác thực hệ thống");
            dialog.setHeaderText("Kích hoạt tính năng nâng cao (AI Hint)");
            dialog.setContentText("Nhập mã kích hoạt (yyMMddHH):");

            dialog.showAndWait().ifPresent(input -> {
                // Delegate to controller to handle specific side activation
                // This prevents enabling hints for both sides in PVP mode
                controller.activateSecretMode(input);
            });
        });

        controls.getChildren().addAll(cbGameMode, onlineBox, btnNewGame, btnUndo, btnDraw, btnClear, btnSettings, lblTurn);
        root.setBottom(controls);

        Scene scene = new Scene(root, 1024, 768); // Set default size to ensure layout triggers
        // Load CSS
        java.net.URL cssResource = getClass().getResource("css/styles.css");
        if (cssResource != null) {
            scene.getStylesheets().add(cssResource.toExternalForm());
        } else {
            System.err.println("Warning: CSS file not found: css/styles.css");
        }

        primaryStage.setTitle("Cờ Tướng Online - Professional Edition");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Prioritize IPv4 to avoid "Network is unreachable" errors on some Windows machines
        System.setProperty("java.net.preferIPv4Stack", "true");
        launch(args);
    }
}
