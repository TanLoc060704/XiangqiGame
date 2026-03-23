package com.cotuongol.cotuongonline.ai;

import com.cotuongol.cotuongonline.model.Board;
import com.cotuongol.cotuongonline.model.Move;
import com.cotuongol.cotuongonline.model.PieceColor;

public interface AIStrategy {
    Move findBestMove(Board board, PieceColor myColor);
    boolean shouldAcceptDraw(Board board, PieceColor myColor);
}
