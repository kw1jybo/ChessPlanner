package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.chess.Square;

// Maps screen cells, counted from the top left, to squares.
enum Orientation {
    WHITE_AT_BOTTOM,
    BLACK_AT_BOTTOM;

    Orientation flipped() {
        return this == WHITE_AT_BOTTOM ? BLACK_AT_BOTTOM : WHITE_AT_BOTTOM;
    }

    Square squareAt(int column, int row) {
        return this == WHITE_AT_BOTTOM
                ? new Square((char) ('a' + column), 8 - row)
                : new Square((char) ('h' - column), row + 1);
    }

    int columnOf(Square square) {
        return this == WHITE_AT_BOTTOM ? square.file() - 'a' : 'h' - square.file();
    }

    int rowOf(Square square) {
        return this == WHITE_AT_BOTTOM ? 8 - square.rank() : square.rank() - 1;
    }
}
