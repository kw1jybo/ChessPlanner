package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class ChessColorTest {

    @Test
    void oppositeSwapsColors() {
        assertThat(ChessColor.WHITE.opposite()).isEqualTo(ChessColor.BLACK);
        assertThat(ChessColor.BLACK.opposite()).isEqualTo(ChessColor.WHITE);
    }
}
