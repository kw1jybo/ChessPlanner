package com.kw1jybo.chessplanner.chess;

import org.jspecify.annotations.Nullable;

public record Move(Square from, Square to, @Nullable PieceType promotion) {

    public Move(Square from, Square to) {
        this(from, to, null);
    }

    @Override
    public String toString() {
        return from + "" + to + (promotion == null ? "" : String.valueOf(Character.toLowerCase(promotion.letter())));
    }
}
