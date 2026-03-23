package com.cotuongol.cotuongonline.ai;

import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.Move;
import com.cotuongol.cotuongonline.model.Piece;
import com.cotuongol.cotuongonline.model.PieceColor;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

public class OpeningEngine {
    private Map<String, List<String>> book = new HashMap<>();
    private Random random = new Random();

    public OpeningEngine() {
        loadBook();
    }

    private void loadBook() {
        try (InputStream is = getClass().getResourceAsStream("/com/cotuongol/cotuongonline/opening_book.txt")) {
            if (is == null) {
                System.out.println("Opening book not found!");
                return;
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\|");
                if (parts.length == 2) {
                    String fen = parts[0].trim();
                    String[] moves = parts[1].trim().split(",");
                    List<String> moveList = new ArrayList<>();
                    for (String m : moves) {
                        moveList.add(m.trim());
                    }
                    book.put(fen, moveList);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Move getRecommendedMove(Board board, PieceColor myColor) {
        String fen = generateFen(board, myColor);
        if (book.containsKey(fen)) {
            List<String> moves = book.get(fen);
            if (!moves.isEmpty()) {
                String moveStr = moves.get(random.nextInt(moves.size())); // Random pick
                return parseMove(board, moveStr);
            }
        }
        return null; // Not found in book
    }

    private String generateFen(Board board, PieceColor turnColor) {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < Board.ROWS; y++) {
            int emptyCount = 0;
            for (int x = 0; x < Board.COLS; x++) {
                Piece p = board.getPiece(x, y);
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
            if (y < Board.ROWS - 1) sb.append("/");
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
            case ELEPHANT: c = 'b'; break; // Elephant is B in FEN
            case HORSE: c = 'n'; break;
            case CHARIOT: c = 'r'; break;
            case CANNON: c = 'c'; break;
            case SOLDIER: c = 'p'; break;
            default: c = '?';
        }
        return p.getColor() == PieceColor.RED ? Character.toUpperCase(c) : c;
    }

    private Move parseMove(Board board, String moveStr) {
        try {
            String[] parts = moveStr.split("-");
            String[] startParts = parts[0].split(",");
            String[] endParts = parts[1].split(",");

            int x1 = Integer.parseInt(startParts[0]);
            int y1 = Integer.parseInt(startParts[1]);
            int x2 = Integer.parseInt(endParts[0]);
            int y2 = Integer.parseInt(endParts[1]);

            Piece p = board.getPiece(x1, y1);
            Piece target = board.getPiece(x2, y2);

            if (p != null) {
                return new Move(x1, y1, x2, y2, p, target);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
