package com.kw1jybo.chessplanner.chess;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Board {
    private final Map<Square, Piece> pieces = new HashMap<>();

    public Board() {
    }

    public Board(Board other) {
        this.pieces.putAll(other.pieces);
    }

    public void placePiece(Square square, Piece piece) {
        pieces.put(square, piece);
    }

    public Optional<Piece> getPiece(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public void removePiece(Square square) {
        pieces.remove(square);
    }

    public Map<Square, Piece> getPieces() {
        return Collections.unmodifiableMap(pieces);
    }

    public Square findKing(ChessColor color) {
        for (Map.Entry<Square, Piece> entry : pieces.entrySet()) {
            if (entry.getValue().type() == PieceType.KING && entry.getValue().color() == color) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("No " + color + " king on the board");
    }

    public List<Square> getPotentialMoves(Square square) {
        Piece piece = pieces.get(square);
        if (piece == null) {
            return List.of();
        }

        List<Square> potentialMoves = new ArrayList<>();

        if (piece.type() == PieceType.PAWN) {
            addPawnMoves(square, piece, potentialMoves);
        }
        else {
            List<MoveOffset> offsets = piece.type().moveOffsets();
            for (MoveOffset offset : offsets) {
                addMovesInDirection(square, offset, piece, potentialMoves);
            }
        }

        return potentialMoves;
    }

    public boolean isSquareAttacked(Square square, ChessColor byColor) {
        for (Map.Entry<Square, Piece> entry : pieces.entrySet()) {
            if (entry.getValue().color() == byColor) {
                // need to account for pawn attacks, which are different from pawn moves
                if (entry.getValue().type() == PieceType.PAWN) {
                    int direction = byColor == ChessColor.WHITE ? 1 : -1;
                    for (int fileStep : new int[] { -1, 1 }) {
                        if (entry.getKey().offset(new MoveOffset(fileStep, direction)).filter(square::equals)
                                .isPresent()) {
                            return true;
                        }
                    }
                }
                else {
                    List<Square> potentialMoves = getPotentialMoves(entry.getKey());
                    if (potentialMoves.contains(square)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean isInCheck(ChessColor color) {
        return isSquareAttacked(findKing(color), color.opposite());
    }

    private void addPawnMoves(Square from, Piece pawn, List<Square> moves) {
        int direction = pawn.color() == ChessColor.WHITE ? 1 : -1;
        int startRank = pawn.color() == ChessColor.WHITE ? 2 : 7;

        Square oneAhead = from.offset(new MoveOffset(0, direction)).orElse(null);
        if (oneAhead != null && !pieces.containsKey(oneAhead)) {
            moves.add(oneAhead);
            if (from.rank() == startRank) {
                from.offset(new MoveOffset(0, 2 * direction))
                        .filter(target -> !pieces.containsKey(target))
                        .ifPresent(moves::add);
            }
        }

        for (int fileStep : new int[] { -1, 1 }) {
            from.offset(new MoveOffset(fileStep, direction))
                    .filter(target -> isEnemy(target, pawn.color()))
                    .ifPresent(moves::add);
        }
    }

    private boolean isEnemy(Square square, ChessColor color) {
        Piece occupant = pieces.get(square);
        return occupant != null && occupant.color() != color;
    }

    private void addMovesInDirection(Square from, MoveOffset offset, Piece piece, List<Square> moves) {
        Square target = from.offset(offset).orElse(null);
        while (target != null) {
            Piece occupant = pieces.get(target);
            if (occupant == null || occupant.color() != piece.color()) {
                moves.add(target);
            }
            if (occupant != null || !piece.type().slides()) {
                return; // blocked, or only steps once
            }
            target = target.offset(offset).orElse(null);
        }
    }
}
