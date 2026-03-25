package com.cotuongol.cotuongonline.model;

public class Board {
    public static final int COLS = 9;
    public static final int ROWS = 10;

    private Piece[][] grid; // grid[x][y]

    public Board() {
        grid = new Piece[COLS][ROWS];
    }

    public Piece getPiece(int x, int y) {
        if (x < 0 || x >= COLS || y < 0 || y >= ROWS) {
            return null;
        }
        return grid[x][y];
    }

    public void setPiece(int x, int y, Piece piece) {
        if (x >= 0 && x < COLS && y >= 0 && y < ROWS) {
            grid[x][y] = piece;
            if (piece != null) {
                piece.setPosition(x, y);
            }
        }
    }

    public Piece removePiece(int x, int y) {
        if (x >= 0 && x < COLS && y >= 0 && y < ROWS) {
            Piece p = grid[x][y];
            grid[x][y] = null;
            return p;
        }
        return null;
    }

    public void movePiece(int oldX, int oldY, int newX, int newY) {
        Piece p = getPiece(oldX, oldY);
        if (p != null) {
            grid[oldX][oldY] = null;
            // Handle capturing if target spot has a piece (logic handled in Game controller mostly, but board reflects state)
            grid[newX][newY] = p;
            p.setPosition(newX, newY);
        }
    }

    public boolean isWithinBounds(int x, int y) {
        return x >= 0 && x < COLS && y >= 0 && y < ROWS;
    }

    public void resetBoard() {
        // Clear board
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                grid[i][j] = null;
            }
        }

        // Init BLACK pieces (Top, rows 0-3)
        // Row 0
        setPiece(0, 0, new Chariot(PieceColor.BLACK, 0, 0));
        setPiece(1, 0, new Horse(PieceColor.BLACK, 1, 0));
        setPiece(2, 0, new Elephant(PieceColor.BLACK, 2, 0));
        setPiece(3, 0, new Advisor(PieceColor.BLACK, 3, 0));
        setPiece(4, 0, new General(PieceColor.BLACK, 4, 0));
        setPiece(5, 0, new Advisor(PieceColor.BLACK, 5, 0));
        setPiece(6, 0, new Elephant(PieceColor.BLACK, 6, 0));
        setPiece(7, 0, new Horse(PieceColor.BLACK, 7, 0));
        setPiece(8, 0, new Chariot(PieceColor.BLACK, 8, 0));

        // Row 2 (Cannons)
        setPiece(1, 2, new Cannon(PieceColor.BLACK, 1, 2));
        setPiece(7, 2, new Cannon(PieceColor.BLACK, 7, 2));

        // Row 3 (Soldiers)
        for (int i = 0; i < COLS; i += 2) {
            setPiece(i, 3, new Soldier(PieceColor.BLACK, i, 3));
        }

        // Init RED pieces (Bottom, rows 6-9)
        // Row 9
        setPiece(0, 9, new Chariot(PieceColor.RED, 0, 9));
        setPiece(1, 9, new Horse(PieceColor.RED, 1, 9));
        setPiece(2, 9, new Elephant(PieceColor.RED, 2, 9));
        setPiece(3, 9, new Advisor(PieceColor.RED, 3, 9));
        setPiece(4, 9, new General(PieceColor.RED, 4, 9));
        setPiece(5, 9, new Advisor(PieceColor.RED, 5, 9));
        setPiece(6, 9, new Elephant(PieceColor.RED, 6, 9));
        setPiece(7, 9, new Horse(PieceColor.RED, 7, 9));
        setPiece(8, 9, new Chariot(PieceColor.RED, 8, 9));

        // Row 7 (Cannons)
        setPiece(1, 7, new Cannon(PieceColor.RED, 1, 7));
        setPiece(7, 7, new Cannon(PieceColor.RED, 7, 7));

        // Row 6 (Soldiers)
        for (int i = 0; i < COLS; i += 2) {
            setPiece(i, 6, new Soldier(PieceColor.RED, i, 6));
        }
    }

    // Check if Generals are facing each other with no pieces in between
    public boolean areGeneralsFacing() {
        Piece redGeneral = null;
        Piece blackGeneral = null;

        // Find generals
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = grid[i][j];
                if (p != null && p.getType() == PieceType.GENERAL) {
                    if (p.getColor() == PieceColor.RED) redGeneral = p;
                    else blackGeneral = p;
                }
            }
        }

        if (redGeneral == null || blackGeneral == null) return false; // Should not happen in game

        // Check if on same column
        if (redGeneral.getX() != blackGeneral.getX()) return false;

        // Check pieces between
        int col = redGeneral.getX();
        int minRow = Math.min(redGeneral.getY(), blackGeneral.getY());
        int maxRow = Math.max(redGeneral.getY(), blackGeneral.getY());

        for (int row = minRow + 1; row < maxRow; row++) {
            if (grid[col][row] != null) return false; // Found a blocker
        }

        return true; // Facing each other
    }

    public java.util.List<Move> getAllValidMoves(PieceColor color) {
        java.util.List<Move> moves = new java.util.ArrayList<>();
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = grid[i][j];
                if (p != null && p.getColor() == color) {
                    for (int x = 0; x < COLS; x++) {
                        for (int y = 0; y < ROWS; y++) {
                            // 1. Basic geometric validation
                            if (p.isValidMove(this, x, y)) {
                                // 2. Flying General & Self-Check simulation
                                Piece target = grid[x][y];
                                int oldX = p.getX();
                                int oldY = p.getY();

                                // Apply temp
                                grid[oldX][oldY] = null;
                                grid[x][y] = p;
                                p.setPosition(x, y);

                                boolean illegal = areGeneralsFacing();

                                // Check Suicide (Self-Check)
                                if (!illegal) {
                                    Piece myGeneral = findGeneral(color);
                                    if (myGeneral != null) {
                                        PieceColor enemyColor = (color == PieceColor.RED) ? PieceColor.BLACK : PieceColor.RED;
                                        if (isUnderAttack(myGeneral.getX(), myGeneral.getY(), enemyColor)) {
                                            illegal = true;
                                        }
                                    }
                                }

                                // Revert
                                grid[x][y] = target;
                                grid[oldX][oldY] = p;
                                p.setPosition(oldX, oldY);

                                if (!illegal) {
                                    moves.add(new Move(i, j, x, y, p, target));
                                }
                            }
                        }
                    }
                }
            }
        }
        return moves;
    }

    // Optimized check for existence of valid moves (returns true as soon as one is found)
    public boolean hasAnyValidMove(PieceColor color) {
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = grid[i][j];
                if (p != null && p.getColor() == color) {
                    for (int x = 0; x < COLS; x++) {
                        for (int y = 0; y < ROWS; y++) {
                            // Copy valid logic from getAllValidMoves but stop early
                            if (p.isValidMove(this, x, y)) {
                                Piece target = grid[x][y];
                                int oldX = p.getX();
                                int oldY = p.getY();

                                // Apply temp
                                grid[oldX][oldY] = null;
                                grid[x][y] = p;
                                p.setPosition(x, y);

                                boolean illegal = areGeneralsFacing();

                                // Check Suicide (Self-Check)
                                if (!illegal) {
                                    Piece myGeneral = findGeneral(color);
                                    if (myGeneral != null) {
                                        PieceColor enemyColor = (color == PieceColor.RED) ? PieceColor.BLACK : PieceColor.RED;
                                        if (isUnderAttack(myGeneral.getX(), myGeneral.getY(), enemyColor)) {
                                            illegal = true;
                                        }
                                    }
                                }

                                // Revert
                                grid[x][y] = target;
                                grid[oldX][oldY] = p;
                                p.setPosition(oldX, oldY);

                                if (!illegal) return true; // Found one valid move
                            }
                        }
                    }
                }
            }
        }
        return false;
    }

    public Piece findGeneral(PieceColor color) {
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = grid[i][j];
                if (p != null && p.getType() == PieceType.GENERAL && p.getColor() == color) {
                    return p;
                }
            }
        }
        return null;
    }

    // Check if a position (x, y) is being attacked by any piece of attackerColor
    public boolean isUnderAttack(int x, int y, PieceColor attackerColor) {
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = grid[i][j];
                if (p != null && p.getColor() == attackerColor) {
                    // Check if this piece can move to (x, y)
                    // Note: isValidMove handles the logic of "Can I capture target at x,y?"
                    if (p.isValidMove(this, x, y)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public Board copy() {
        Board newBoard = new Board();
        for (int i = 0; i < COLS; i++) {
            for (int j = 0; j < ROWS; j++) {
                Piece p = this.grid[i][j];
                if (p != null) {
                    Piece newPiece = null;
                    switch (p.getType()) {
                        case GENERAL: newPiece = new General(p.getColor(), i, j); break;
                        case ADVISOR: newPiece = new Advisor(p.getColor(), i, j); break;
                        case ELEPHANT: newPiece = new Elephant(p.getColor(), i, j); break;
                        case HORSE: newPiece = new Horse(p.getColor(), i, j); break;
                        case CHARIOT: newPiece = new Chariot(p.getColor(), i, j); break;
                        case CANNON: newPiece = new Cannon(p.getColor(), i, j); break;
                        case SOLDIER: newPiece = new Soldier(p.getColor(), i, j); break;
                    }
                    if (newPiece != null) {
                        newBoard.setPiece(i, j, newPiece);
                    }
                }
            }
        }
        return newBoard;
    }

    public String getFen(PieceColor turnColor) {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < ROWS; y++) {
            int emptyCount = 0;
            for (int x = 0; x < COLS; x++) {
                Piece p = grid[x][y];
                if (p == null) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount);
                        emptyCount = 0;
                    }
                    sb.append(getFenChar(p));
                }
            }
            if (emptyCount > 0) sb.append(emptyCount);
            if (y < ROWS - 1) sb.append("/");
        }
        sb.append(" ");
        sb.append(turnColor == PieceColor.RED ? "w" : "b");
        return sb.toString();
    }

    private char getFenChar(Piece p) {
        char c;
        switch (p.getType()) {
            case GENERAL: c = 'k'; break;
            case ADVISOR: c = 'a'; break;
            case ELEPHANT: c = 'b'; break;
            case HORSE: c = 'n'; break;
            case CHARIOT: c = 'r'; break;
            case CANNON: c = 'c'; break;
            case SOLDIER: c = 'p'; break;
            default: c = '?';
        }
        return p.getColor() == PieceColor.RED ? Character.toUpperCase(c) : c;
    }
}
