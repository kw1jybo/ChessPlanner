package com.kw1jybo.chessplanner.chess;

public record Move(Piece piece, Square from, Square to, boolean isCapture, PieceType promotionType) {
    public Move {
    }
}
