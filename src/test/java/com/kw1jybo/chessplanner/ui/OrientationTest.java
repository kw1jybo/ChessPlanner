package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.kw1jybo.chessplanner.chess.Square;

@Tag("unit")
class OrientationTest {
    @Test
    void withWhiteAtTheBottomTheTopLeftIsA8() {
        assertThat(Orientation.WHITE_AT_BOTTOM.squareAt(0, 0)).isEqualTo(new Square('a', 8));
        assertThat(Orientation.WHITE_AT_BOTTOM.squareAt(7, 7)).isEqualTo(new Square('h', 1));
    }

    @Test
    void withBlackAtTheBottomTheTopLeftIsH1() {
        assertThat(Orientation.BLACK_AT_BOTTOM.squareAt(0, 0)).isEqualTo(new Square('h', 1));
        assertThat(Orientation.BLACK_AT_BOTTOM.squareAt(7, 7)).isEqualTo(new Square('a', 8));
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void everyCellIsFoundAgainFromItsSquare(Orientation orientation) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = orientation.squareAt(column, row);

                assertThat(orientation.columnOf(square)).isEqualTo(column);
                assertThat(orientation.rowOf(square)).isEqualTo(row);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(Orientation.class)
    void flippingTwiceReturnsToTheSameSide(Orientation orientation) {
        assertThat(orientation.flipped()).isNotEqualTo(orientation);
        assertThat(orientation.flipped().flipped()).isEqualTo(orientation);
    }
}
