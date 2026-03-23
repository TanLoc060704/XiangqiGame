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
                    // Split by space or comma, but be careful with coords like 1,7
                    // Best is to rely on space if available, or smarter regex
                    // Here we assume moves are separated by spaces as updated in file
                    String[] moves = parts[1].trim().split("[\\s]+");
                    List<String> moveList = new ArrayList<>();
                    for (String m : moves) {
                        String cleanMove = m.trim();
                        if (cleanMove.contains(",") && cleanMove.endsWith(",")) {
                             cleanMove = cleanMove.substring(0, cleanMove.length()-1);
                        }
                        if (!cleanMove.isEmpty()) {
                            moveList.add(cleanMove);
                        }
                    }
                    book.put(fen, moveList);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Move getRecommendedMove(Board board, PieceColor myColor) {
        try {
            String fen = generateFen(board, myColor);
            if (book.containsKey(fen)) {
                List<String> moves = book.get(fen);
                if (!moves.isEmpty()) {
                    String moveStr = moves.get(random.nextInt(moves.size())); // Random pick
                    return parseMove(board, moveStr);
                }
            }
        } catch (Exception e) {
            System.err.println("Error getting opening move: " + e.getMessage());
        }
        return null; // Not found in book or error
    }

    // ... (generateFen and getFenChar remain same) ...

    private Move parseMove(Board board, String moveStr) {
        if (moveStr == null || moveStr.isEmpty()) return null;
        try {
            String[] parts = moveStr.split("-");
            if (parts.length < 2) return null;

            String startStr = parts[0].trim();
            String endStr = parts[1].trim();

            int x1, y1, x2, y2;

            // Parse Start
            if (startStr.contains(",")) {
                String[] coords = startStr.split(",");
                if (coords.length < 2) return null;
                x1 = Integer.parseInt(coords[0].trim());
                y1 = Integer.parseInt(coords[1].trim());
            } else if (startStr.length() == 2) {
                x1 = Character.getNumericValue(startStr.charAt(0));
                y1 = Character.getNumericValue(startStr.charAt(1));
            } else {
                return null;
            }

            // Parse End
            if (endStr.contains(",")) {
                String[] coords = endStr.split(",");
                if (coords.length < 2) return null;
                x2 = Integer.parseInt(coords[0].trim());
                y2 = Integer.parseInt(coords[1].trim());
            } else if (endStr.length() == 2) {
                x2 = Character.getNumericValue(endStr.charAt(0));
                y2 = Character.getNumericValue(endStr.charAt(1));
            } else {
                return null;
            }

            Piece p = board.getPiece(x1, y1);
            Piece target = board.getPiece(x2, y2);

            if (p != null) {
                return new Move(x1, y1, x2, y2, p, target);
            }
        } catch (Exception e) {
            System.err.println("Invalid move format in book: " + moveStr);
        }
        return null;
    }
}
