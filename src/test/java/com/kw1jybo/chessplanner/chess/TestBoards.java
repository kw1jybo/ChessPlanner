package com.kw1jybo.chessplanner.chess;

final class TestBoards {

    private TestBoards() {
    }

    /** A board from just the piece placement field of a FEN string. */
    static Board boardFrom(String placement) {
        return Fen.parseFEN(placement + " w - - 0 1").board();
    }
}
