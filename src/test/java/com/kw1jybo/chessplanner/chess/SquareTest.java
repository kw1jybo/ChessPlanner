package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class SquareTest {

    @Test
    void equalsByValue() {
        assertThat(new Square('e', 4))
                .isEqualTo(new Square('e', 4))
                .hasSameHashCodeAs(new Square('e', 4))
                .isNotEqualTo(new Square('e', 5));
    }

    @Test
    void printsAsAlgebraicNotation() {
        assertThat(new Square('e', 4)).hasToString("e4");
    }

    @ParameterizedTest
    @CsvSource({"i, 1", "a, 0", "a, 9", "A, 1"})
    void rejectsSquaresOffTheBoard(char file, int rank) {
        assertThatThrownBy(() -> new Square(file, rank)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sortsByRankThenFile() {
        Stream<Square> squares = Stream.of(new Square('a', 2), new Square('h', 1), new Square('a', 1));

        assertThat(squares.sorted())
                .containsExactly(new Square('a', 1), new Square('h', 1), new Square('a', 2));
    }

    @Test
    void offsetMovesByFileAndRank() {
        assertThat(new Square('e', 4).offset(new MoveOffset(1, -2))).contains(new Square('f', 2));
    }

    @ParameterizedTest
    @CsvSource({"a, 4, -1, 0", "h, 4, 1, 0", "e, 1, 0, -1", "e, 8, 0, 1"})
    void offsetOffTheBoardIsEmpty(char file, int rank, int fileOffset, int rankOffset) {
        assertThat(new Square(file, rank).offset(new MoveOffset(fileOffset, rankOffset))).isEmpty();
    }
}
