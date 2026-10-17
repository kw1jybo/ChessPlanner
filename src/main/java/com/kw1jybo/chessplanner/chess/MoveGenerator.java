package com.kw1jybo.chessplanner.chess;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

final class MoveGenerator {

    private static final PieceType[] PROMOTIONS = {
        PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT
    };

    private MoveGenerator() {}

    static List<Move> legalMoves(Position position) {
        Side side = position.sideToMove();
        List<Move> legal = new ArrayList<>();
        for (Move move : pseudoLegalMoves(position)) {
            if (!position.apply(move).isInCheck(side)) {
                legal.add(move);
            }
        }
        legal.sort(ordering(position));
        return List.copyOf(legal);
    }

    private static Comparator<Move> ordering(Position position) {
        return Comparator.<Move>comparingInt(m -> position.pieceAt(m.from()).orElseThrow().type().ordinal())
                .thenComparingInt(m -> m.from().file())
                .thenComparingInt(m -> m.from().rank())
                .thenComparingInt(m -> m.to().file())
                .thenComparingInt(m -> m.to().rank())
                .thenComparingInt(m -> m.promotion() == null ? 0 : m.promotion().ordinal());
    }

    private static List<Move> pseudoLegalMoves(Position position) {
        List<Move> moves = new ArrayList<>();
        Side side = position.sideToMove();
        for (Map.Entry<Square, Piece> entry : position.pieces().entrySet()) {
            Piece piece = entry.getValue();
            if (piece.side() != side) {
                continue;
            }
            Square from = entry.getKey();
            switch (piece.type()) {
                case PAWN -> addPawnMoves(position, from, side, moves);
                case KNIGHT -> addStepMoves(position, from, side, Directions.KNIGHT_JUMPS, moves);
                case BISHOP -> addSlidingMoves(position, from, side, Directions.DIAGONALS, moves);
                case ROOK -> addSlidingMoves(position, from, side, Directions.ORTHOGONALS, moves);
                case QUEEN -> {
                    addSlidingMoves(position, from, side, Directions.DIAGONALS, moves);
                    addSlidingMoves(position, from, side, Directions.ORTHOGONALS, moves);
                }
                case KING -> {
                    addStepMoves(position, from, side, Directions.KING_STEPS, moves);
                    addCastlingMoves(position, from, side, moves);
                }
            }
        }
        return moves;
    }

    private static void addPawnMoves(Position position, Square from, Side side, List<Move> moves) {
        int direction = side.pawnDirection();
        int startRank = side == Side.WHITE ? 1 : 6;
        int promotionRank = side == Side.WHITE ? 7 : 0;
        int nextRank = from.rank() + direction;
        if (!Square.isValid(from.file(), nextRank)) {
            return;
        }
        Square one = Square.of(from.file(), nextRank);
        if (position.isEmpty(one)) {
            addPawnMove(from, one, promotionRank, moves);
            if (from.rank() == startRank) {
                Square two = Square.of(from.file(), from.rank() + 2 * direction);
                if (position.isEmpty(two)) {
                    moves.add(new Move(from, two));
                }
            }
        }
        for (int df = -1; df <= 1; df += 2) {
            int file = from.file() + df;
            if (!Square.isValid(file, nextRank)) {
                continue;
            }
            Square target = Square.of(file, nextRank);
            boolean capturesPiece =
                    position.pieceAt(target).filter(p -> p.side() != side).isPresent();
            boolean capturesEnPassant = position.enPassantTarget().filter(target::equals).isPresent();
            if (capturesPiece || capturesEnPassant) {
                addPawnMove(from, target, promotionRank, moves);
            }
        }
    }

    private static void addPawnMove(Square from, Square to, int promotionRank, List<Move> moves) {
        if (to.rank() != promotionRank) {
            moves.add(new Move(from, to));
            return;
        }
        for (PieceType type : PROMOTIONS) {
            moves.add(new Move(from, to, type));
        }
    }

    private static void addStepMoves(Position position, Square from, Side side, int[][] offsets, List<Move> moves) {
        for (int[] offset : offsets) {
            int file = from.file() + offset[0];
            int rank = from.rank() + offset[1];
            if (!Square.isValid(file, rank)) {
                continue;
            }
            Square to = Square.of(file, rank);
            if (position.pieceAt(to).filter(p -> p.side() == side).isEmpty()) {
                moves.add(new Move(from, to));
            }
        }
    }

    private static void addSlidingMoves(
            Position position, Square from, Side side, int[][] directions, List<Move> moves) {
        for (int[] direction : directions) {
            int file = from.file() + direction[0];
            int rank = from.rank() + direction[1];
            while (Square.isValid(file, rank)) {
                Square to = Square.of(file, rank);
                var occupant = position.pieceAt(to);
                if (occupant.isEmpty()) {
                    moves.add(new Move(from, to));
                } else {
                    if (occupant.get().side() != side) {
                        moves.add(new Move(from, to));
                    }
                    break;
                }
                file += direction[0];
                rank += direction[1];
            }
        }
    }

    private static void addCastlingMoves(Position position, Square from, Side side, List<Move> moves) {
        int rank = side.homeRank();
        if (from.file() != 4 || from.rank() != rank || position.isCheck()) {
            return;
        }
        Side enemy = side.opposite();
        CastlingRights rights = position.castlingRights();
        if (rights.kingSide(side)
                && emptyFiles(position, rank, 5, 6)
                && !position.isAttacked(Square.of(5, rank), enemy)
                && !position.isAttacked(Square.of(6, rank), enemy)) {
            moves.add(new Move(from, Square.of(6, rank)));
        }
        if (rights.queenSide(side)
                && emptyFiles(position, rank, 1, 3)
                && !position.isAttacked(Square.of(3, rank), enemy)
                && !position.isAttacked(Square.of(2, rank), enemy)) {
            moves.add(new Move(from, Square.of(2, rank)));
        }
    }

    private static boolean emptyFiles(Position position, int rank, int firstFile, int lastFile) {
        for (int file = firstFile; file <= lastFile; file++) {
            if (!position.isEmpty(Square.of(file, rank))) {
                return false;
            }
        }
        return true;
    }
}
