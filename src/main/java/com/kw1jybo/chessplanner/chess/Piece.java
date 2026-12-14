package com.kw1jybo.chessplanner.chess;

public record Piece(PieceType type, ChessColor color) {
    public int value() {
        return type.value();
    }
}