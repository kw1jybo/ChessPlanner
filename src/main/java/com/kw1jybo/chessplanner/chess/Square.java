package com.kw1jybo.chessplanner.chess;

public record Square(int file, int rank) {

    public Square {
        if (!isValid(file, rank)) {
            throw new IllegalArgumentException("Square out of range: " + file + "," + rank);
        }
    }

    public static boolean isValid(int file, int rank) {
        return file >= 0 && file < 8 && rank >= 0 && rank < 8;
    }

    public static Square of(int file, int rank) {
        return new Square(file, rank);
    }

    public static Square parse(String algebraic) {
        if (algebraic.length() != 2) {
            throw new IllegalArgumentException("Bad square: " + algebraic);
        }
        return new Square(algebraic.charAt(0) - 'a', algebraic.charAt(1) - '1');
    }

    public String algebraic() {
        return "" + (char) ('a' + file) + (char) ('1' + rank);
    }

    @Override
    public String toString() {
        return algebraic();
    }
}
