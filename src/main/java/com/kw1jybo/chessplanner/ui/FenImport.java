package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.chess.ChessColor;
import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.chess.PieceType;
import com.kw1jybo.chessplanner.chess.Position;

sealed interface FenImport {
    // A valid FEN is under 100 characters, so anything longer is not worth parsing.
    int MAX_LENGTH = 100;

    record Accepted(Position position) implements FenImport {
    }

    // The message is safe to show: it never repeats the pasted text.
    record Rejected(String message) implements FenImport {
    }

    static FenImport read(String text) {
        if (text.length() > MAX_LENGTH) {
            return new Rejected("That text is too long to be a FEN.");
        }

        Position position;
        try {
            position = Fen.parseFEN(text.strip());
        }
        catch (IllegalArgumentException e) {
            return new Rejected("That is not a valid FEN.");
        }

        // Fen does not check kings, and Board.findKing throws later if one is missing.
        for (ChessColor color : ChessColor.values()) {
            if (countKings(position, color) != 1) {
                return new Rejected("A position needs exactly one king of each color.");
            }
        }
        return new Accepted(position);
    }

    private static long countKings(Position position, ChessColor color) {
        return position.board().getPieces().values().stream()
                .filter(piece -> piece.type() == PieceType.KING && piece.color() == color)
                .count();
    }
}
