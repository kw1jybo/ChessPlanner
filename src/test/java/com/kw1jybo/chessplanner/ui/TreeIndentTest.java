package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class TreeIndentTest {
    @ParameterizedTest
    @CsvSource({ "0, 0", "8, 0", "9, 1", "40, 32" })
    void levelsGoFlatOnlyBeyondTheOnesShown(int currentLevel, int expected) {
        assertThat(TreeIndent.flatLevels(currentLevel)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({
            // level, flat levels, total indent in ems
            "0, 0, 0", "5, 0, 5", "5, 16, 0", "16, 16, 0", "17, 16, 1", "24, 16, 8" })
    void aRowIsIndentedByItsDepthBelowTheFlatLevels(int level, int flatLevels, double expected) {
        assertThat(level * TreeIndent.emsPerLevel(level, flatLevels)).isCloseTo(expected, within(1e-9));
    }

    @Test
    void theCurrentMoveIsNeverIndentedFurtherThanTheLevelsShown() {
        for (int level = 1; level <= 200; level++) {
            double indent = level * TreeIndent.emsPerLevel(level, TreeIndent.flatLevels(level));

            assertThat(indent).isLessThanOrEqualTo(TreeIndent.LEVELS_SHOWN + 1e-9);
        }
    }
}
