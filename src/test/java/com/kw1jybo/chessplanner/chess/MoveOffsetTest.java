package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class MoveOffsetTest {

    @ParameterizedTest
    @CsvSource({"8, 0", "-8, 0", "0, 8", "0, -8"})
    void rejectsOffsetsLongerThanTheBoard(int fileOffset, int rankOffset) {
        assertThatThrownBy(() -> new MoveOffset(fileOffset, rankOffset))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void allCombinesStraightAndDiagonal() {
        assertThat(MoveOffset.ALL)
                .hasSize(8)
                .containsAll(MoveOffset.STRAIGHT)
                .containsAll(MoveOffset.DIAGONAL);
    }

    @Test
    void knightHasEightDistinctJumps() {
        assertThat(MoveOffset.KNIGHT).hasSize(8).doesNotHaveDuplicates();
    }
}
