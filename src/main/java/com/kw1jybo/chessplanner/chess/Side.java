package com.kw1jybo.chessplanner.chess;

public enum Side {
    WHITE,
    BLACK;

    public Side opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    public int pawnDirection() {
        return this == WHITE ? 1 : -1;
    }

    public int homeRank() {
        return this == WHITE ? 0 : 7;
    }

    public String title() {
        return this == WHITE ? "White" : "Black";
    }
}
