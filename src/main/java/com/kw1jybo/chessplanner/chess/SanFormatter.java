package com.kw1jybo.chessplanner.chess;

import java.util.List;

public final class SanFormatter {

    private SanFormatter() {}

    public static String format(Position position, Move move) {
        Piece piece = position.pieceAt(move.from()).orElseThrow();
        Position after = position.apply(move);
        return body(position, move, piece) + suffix(after);
    }

    private static String body(Position position, Move move, Piece piece) {
        if (piece.type() == PieceType.KING && Math.abs(move.to().file() - move.from().file()) == 2) {
            return move.to().file() > move.from().file() ? "O-O" : "O-O-O";
        }
        boolean capture = position.pieceAt(move.to()).isPresent()
                || (piece.type() == PieceType.PAWN && move.from().file() != move.to().file());
        StringBuilder san = new StringBuilder();
        if (piece.type() == PieceType.PAWN) {
            if (capture) {
                san.append((char) ('a' + move.from().file()));
            }
        } else {
            san.append(piece.type().letter()).append(disambiguation(position, move, piece));
        }
        if (capture) {
            san.append('x');
        }
        san.append(move.to().algebraic());
        if (move.promotion() != null) {
            san.append('=').append(move.promotion().letter());
        }
        return san.toString();
    }

    private static String disambiguation(Position position, Move move, Piece piece) {
        List<Move> rivals = position.legalMoves().stream()
                .filter(m -> !m.from().equals(move.from()) && m.to().equals(move.to()))
                .filter(m -> position.pieceAt(m.from()).filter(piece::equals).isPresent())
                .toList();
        if (rivals.isEmpty()) {
            return "";
        }
        boolean fileUnique = rivals.stream().noneMatch(m -> m.from().file() == move.from().file());
        if (fileUnique) {
            return String.valueOf((char) ('a' + move.from().file()));
        }
        boolean rankUnique = rivals.stream().noneMatch(m -> m.from().rank() == move.from().rank());
        if (rankUnique) {
            return String.valueOf((char) ('1' + move.from().rank()));
        }
        return move.from().algebraic();
    }

    private static String suffix(Position after) {
        if (after.isCheckmate()) {
            return "#";
        }
        return after.isCheck() ? "+" : "";
    }
}
