package com.kw1jybo.chessplanner.chess;

public enum ChessColor {
    WHITE,
    BLACK;

    public ChessColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}   