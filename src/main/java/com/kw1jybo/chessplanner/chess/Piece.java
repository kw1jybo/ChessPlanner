package com.kw1jybo.chessplanner.chess;

public record Piece(Side side, PieceType type) {

    public char fenChar() {
        char letter = type.letter();
        return side == Side.WHITE ? letter : Character.toLowerCase(letter);
    }

    public static Piece fromFenChar(char c) {
        Side side = Character.isUpperCase(c) ? Side.WHITE : Side.BLACK;
        return new Piece(side, PieceType.fromLetter(c));
    }
}
