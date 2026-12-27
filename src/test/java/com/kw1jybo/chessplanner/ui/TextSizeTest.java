package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class TextSizeTest {
    @Test
    void largerAndSmallerUndoEachOther() {
        assertThat(TextSize.DEFAULT.larger().pixels()).isGreaterThan(TextSize.DEFAULT.pixels());
        assertThat(TextSize.DEFAULT.smaller().pixels()).isLessThan(TextSize.DEFAULT.pixels());
        assertThat(TextSize.DEFAULT.larger().smaller()).isEqualTo(TextSize.DEFAULT);
    }

    @Test
    void stopsAtTheLimits() {
        TextSize largest = new TextSize(TextSize.LARGEST);
        TextSize smallest = new TextSize(TextSize.SMALLEST);

        assertThat(largest.larger()).isEqualTo(largest);
        assertThat(smallest.smaller()).isEqualTo(smallest);
    }

    @ParameterizedTest
    @CsvSource({ "-5, 10", "0, 10", "16, 16", "500, 28" })
    void aStoredSizeOutsideTheLimitsIsBroughtInside(int stored, int expected) {
        assertThat(new TextSize(stored).pixels()).isEqualTo(expected);
    }

    @Test
    void theStyleCarriesTheSize() {
        assertThat(new TextSize(18).style()).isEqualTo("-fx-font-size: 18px;");
    }
}
