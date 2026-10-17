package com.kw1jybo.chessplanner.chess;

public enum PieceType {
    PAWN('P'),
    KNIGHT('N'),
    BISHOP('B'),
    ROOK('R'),
    QUEEN('Q'),
    KING('K');

    private final char letter;

    PieceType(char letter) {
        this.letter = letter;
    }

    public char letter() {
        return letter;
    }

    public static PieceType fromLetter(char c) {
        char upper = Character.toUpperCase(c);
        for (PieceType type : values()) {
            if (type.letter == upper) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown piece letter: " + c);
    }
}
