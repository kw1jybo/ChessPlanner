package com.kw1jybo.chessplanner.chess;

import java.util.List;

public final class SanFormatter {

    private SanFormatter() {
    }

    public static String format(Position position, Move move) {
        return moveText(position, move) + checkSuffix(position.afterMove(move));
    }

    private static String moveText(Position position, Move move) {
        PieceType type = move.piece().type();
        int fileStep = move.to().file() - move.from().file();
        if (type == PieceType.KING && Math.abs(fileStep) == 2) {
            return fileStep > 0 ? "O-O" : "O-O-O";
        }

        StringBuilder san = new StringBuilder();
        if (type != PieceType.PAWN) {
            san.append(letter(type)).append(disambiguation(position, move));
        }
        else if (move.isCapture()) {
            san.append(move.from().file());
        }
        if (move.isCapture()) {
            san.append('x');
        }
        san.append(move.to());
        if (move.promotionType() != null) {
            san.append('=').append(letter(move.promotionType()));
        }
        return san.toString();
    }

    /** Adds the file, rank or both when another piece of the same type can reach the same square. */
    private static String disambiguation(Position position, Move move) {
        List<Square> others = position.legalMoves().stream()
                .filter(other -> other.piece().type() == move.piece().type()
                        && other.to().equals(move.to())
                        && !other.from().equals(move.from()))
                .map(Move::from)
                .toList();
        if (others.isEmpty()) {
            return "";
        }
        if (others.stream().noneMatch(square -> square.file() == move.from().file())) {
            return String.valueOf(move.from().file());
        }
        if (others.stream().noneMatch(square -> square.rank() == move.from().rank())) {
            return String.valueOf(move.from().rank());
        }
        return move.from().toString();
    }

    private static String checkSuffix(Position after) {
        if (!after.board().isInCheck(after.sideToMove())) {
            return "";
        }
        return after.status() == GameStatus.CHECKMATE ? "#" : "+";
    }

    private static char letter(PieceType type) {
        return switch (type) {
            case KNIGHT -> 'N';
            case BISHOP -> 'B';
            case ROOK -> 'R';
            case QUEEN -> 'Q';
            case KING -> 'K';
            case PAWN -> throw new IllegalArgumentException("Pawns have no letter");
        };
    }
}