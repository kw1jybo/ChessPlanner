package com.kw1jybo.chessplanner.chess;

public record CastlingRights(boolean whiteKingside, boolean whiteQueenside, boolean blackKingside,
        boolean blackQueenside) {
    public static final CastlingRights ALL = new CastlingRights(true, true, true, true);

    private static final Square WHITE_KING = new Square('e', 1);
    private static final Square WHITE_KINGSIDE_ROOK = new Square('h', 1);
    private static final Square WHITE_QUEENSIDE_ROOK = new Square('a', 1);
    private static final Square BLACK_KING = new Square('e', 8);
    private static final Square BLACK_KINGSIDE_ROOK = new Square('h', 8);
    private static final Square BLACK_QUEENSIDE_ROOK = new Square('a', 8);

    public boolean canCastleKingside(ChessColor color) {
        return color == ChessColor.WHITE ? whiteKingside : blackKingside;
    }

    public boolean canCastleQueenside(ChessColor color) {
        return color == ChessColor.WHITE ? whiteQueenside : blackQueenside;
    }

    public CastlingRights afterMove(Square from, Square to) {
        return new CastlingRights(
                whiteKingside && untouched(from, to, WHITE_KING, WHITE_KINGSIDE_ROOK),
                whiteQueenside && untouched(from, to, WHITE_KING, WHITE_QUEENSIDE_ROOK),
                blackKingside && untouched(from, to, BLACK_KING, BLACK_KINGSIDE_ROOK),
                blackQueenside && untouched(from, to, BLACK_KING, BLACK_QUEENSIDE_ROOK));
    }

    private static boolean untouched(Square from, Square to, Square king, Square rook) {
        return !from.equals(king) && !from.equals(rook) && !to.equals(king) && !to.equals(rook);
    }
}