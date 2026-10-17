package com.kw1jybo.chessplanner.chess;

public record CastlingRights(
        boolean whiteKingSide, boolean whiteQueenSide, boolean blackKingSide, boolean blackQueenSide) {

    public static final CastlingRights NONE = new CastlingRights(false, false, false, false);
    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);

    public boolean kingSide(Side side) {
        return side == Side.WHITE ? whiteKingSide : blackKingSide;
    }

    public boolean queenSide(Side side) {
        return side == Side.WHITE ? whiteQueenSide : blackQueenSide;
    }

    // A king or rook leaving (or a rook being captured on) its home square ends the matching right.
    public CastlingRights revoke(Square square) {
        return switch (square.algebraic()) {
            case "e1" -> new CastlingRights(false, false, blackKingSide, blackQueenSide);
            case "h1" -> new CastlingRights(false, whiteQueenSide, blackKingSide, blackQueenSide);
            case "a1" -> new CastlingRights(whiteKingSide, false, blackKingSide, blackQueenSide);
            case "e8" -> new CastlingRights(whiteKingSide, whiteQueenSide, false, false);
            case "h8" -> new CastlingRights(whiteKingSide, whiteQueenSide, false, blackQueenSide);
            case "a8" -> new CastlingRights(whiteKingSide, whiteQueenSide, blackKingSide, false);
            default -> this;
        };
    }

    public String fen() {
        String text =
                (whiteKingSide ? "K" : "") + (whiteQueenSide ? "Q" : "") + (blackKingSide ? "k" : "") + (blackQueenSide ? "q" : "");
        return text.isEmpty() ? "-" : text;
    }

    public static CastlingRights fromFen(String text) {
        return new CastlingRights(
                text.contains("K"), text.contains("Q"), text.contains("k"), text.contains("q"));
    }
}
