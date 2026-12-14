package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class PieceTypeTest {

    @ParameterizedTest
    @CsvSource({
        "PAWN,   1, false, 0",
        "KNIGHT, 3, false, 8",
        "BISHOP, 3, true,  4",
        "ROOK,   5, true,  4",
        "QUEEN,  9, true,  8",
        "KING,   0, false, 8"
    })
    void describesHowEachPieceMoves(PieceType type, int value, boolean slides, int directions) {
        assertThat(type.value()).isEqualTo(value);
        assertThat(type.slides()).isEqualTo(slides);
        assertThat(type.moveOffsets()).hasSize(directions);
        assertThat(new Piece(type, ChessColor.WHITE).value()).isEqualTo(value);
    }
}
