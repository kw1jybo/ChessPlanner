package com.kw1jybo.chessplanner.chess;

import java.util.List;
import java.util.stream.Stream;

public record MoveOffset(int fileOffset, int rankOffset) {
    public MoveOffset {
        if (fileOffset < -7 || fileOffset > 7 || rankOffset < -7 || rankOffset > 7) {
            throw new IllegalArgumentException("Move offset out of range: " + fileOffset + ", " + rankOffset);
        }
    }

    public static final List<MoveOffset> STRAIGHT = List.of(
            new MoveOffset(0, 1),
            new MoveOffset(0, -1),
            new MoveOffset(-1, 0),
            new MoveOffset(1, 0));

    public static final List<MoveOffset> DIAGONAL = List.of(
            new MoveOffset(1, 1),
            new MoveOffset(1, -1),
            new MoveOffset(-1, 1),
            new MoveOffset(-1, -1));

    public static final List<MoveOffset> KNIGHT = List.of(
            new MoveOffset(1, 2),
            new MoveOffset(1, -2),
            new MoveOffset(-1, 2),
            new MoveOffset(-1, -2),
            new MoveOffset(2, 1),
            new MoveOffset(2, -1),
            new MoveOffset(-2, 1),
            new MoveOffset(-2, -1));

    public static final List<MoveOffset> ALL = Stream.concat(STRAIGHT.stream(), DIAGONAL.stream()).toList();
}
