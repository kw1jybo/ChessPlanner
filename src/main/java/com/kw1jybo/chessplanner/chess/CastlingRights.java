package com.kw1jybo.chessplanner.chess;

public class CastlingRights {
    private boolean whiteKingside;
    private boolean whiteQueenside;
    private boolean blackKingside;
    private boolean blackQueenside;

    public CastlingRights() {
        this.whiteKingside = true;
        this.whiteQueenside = true;
        this.blackKingside = true;
        this.blackQueenside = true;
    }

    public CastlingRights(boolean whiteKingside, boolean whiteQueenside, boolean blackKingside, boolean blackQueenside) {
        this.whiteKingside = whiteKingside;
        this.whiteQueenside = whiteQueenside;
        this.blackKingside = blackKingside;
        this.blackQueenside = blackQueenside;
    }

    public boolean canCastleKingside(ChessColor color) {
        return color == ChessColor.WHITE ? whiteKingside : blackKingside;
    }

    public boolean canCastleQueenside(ChessColor color) {
        return color == ChessColor.WHITE ? whiteQueenside : blackQueenside;
    }

    public void disableKingsideCastling(ChessColor color) {
        if (color == ChessColor.WHITE) {
            whiteKingside = false;
        } else {
            blackKingside = false;
        }
    }

    public void disableQueensideCastling(ChessColor color) {
        if (color == ChessColor.WHITE) {
            whiteQueenside = false;
        } else {
            blackQueenside = false;
        }
    }
}