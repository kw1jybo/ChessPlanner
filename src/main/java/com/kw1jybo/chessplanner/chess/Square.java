package com.kw1jybo.chessplanner.chess;

import java.util.Comparator;
import java.util.Optional;

public record Square(char file, int rank) implements Comparable<Square> {

    private static final Comparator<Square> ORDER = Comparator.comparingInt(Square::rank)
            .thenComparingInt(Square::file);

    public Square {
        if (file < 'a' || file > 'h' || rank < 1 || rank > 8) {
            throw new IllegalArgumentException("Square out of range: " + file + rank);
        }
    }

    @Override
    public int compareTo(Square other) {
        return ORDER.compare(this, other);
    }

    @Override
    public String toString() {
        return "" + file + rank;
    }

    public Optional<Square> offset(MoveOffset moveOffset) {
        char newFile = (char) (file + moveOffset.fileOffset());
        int newRank = rank + moveOffset.rankOffset();
        if (newFile < 'a' || newFile > 'h' || newRank < 1 || newRank > 8) {
            return Optional.empty();
        }
        return Optional.of(new Square(newFile, newRank));
    }

    public ChessColor getSquareColor() {
        return (file() + rank()) % 2 == 0 ? ChessColor.BLACK : ChessColor.WHITE;
    }
}
