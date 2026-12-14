package com.kw1jybo.chessplanner.chess;

import java.util.List;

public enum PieceType {
    PAWN(1, false, List.of()),
    KNIGHT(3, false, MoveOffset.KNIGHT),
    BISHOP(3, true, MoveOffset.DIAGONAL),
    ROOK(5, true, MoveOffset.STRAIGHT),
    QUEEN(9, true, MoveOffset.ALL),
    KING(0, false, MoveOffset.ALL); // not counted in material value.

    private final int value;
    private final boolean slides;
    private final List<MoveOffset> moveOffsets;

    private PieceType(int value, boolean slides, List<MoveOffset> moveOffsets) {
        this.value = value;
        this.slides = slides;
        this.moveOffsets = moveOffsets;
    }

    public int value() {
        return value;
    }

    public boolean slides() {
        return slides;
    }

    public List<MoveOffset> moveOffsets() {
        return moveOffsets;
    }
}