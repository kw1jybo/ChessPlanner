package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class CastlingRightsTest {

    private static Square square(String name) {
        return new Square(name.charAt(0), Character.getNumericValue(name.charAt(1)));
    }

    @ParameterizedTest
    @CsvSource({
            // from, to, then the rights left: white king side, white queen side, black king side, black queen side
            "d2, d4, true,  true,  true,  true", // no king or rook square touched
            "e1, e2, false, false, true,  true", // white king moves
            "e1, g1, false, false, true,  true", // white castles
            "h1, h3, false, true,  true,  true",
            "a1, a3, true,  false, true,  true",
            "e8, e7, true,  true,  false, false", // black king moves
            "h8, h6, true,  true,  false, true",
            "a8, a6, true,  true,  true,  false",
            "b2, a1, true,  false, true,  true", // rook captured on its corner
            "h1, h8, false, true,  false, true" }) // rook takes rook
    void losesTheRightsTiedToTheSquaresAMoveTouches(String from, String to, boolean whiteKingside,
            boolean whiteQueenside, boolean blackKingside, boolean blackQueenside) {
        CastlingRights after = CastlingRights.ALL.afterMove(square(from), square(to));

        assertThat(after)
                .isEqualTo(new CastlingRights(whiteKingside, whiteQueenside, blackKingside, blackQueenside));
    }

    @Test
    void movingBackDoesNotRestoreARight() {
        CastlingRights after = CastlingRights.ALL
                .afterMove(square("e1"), square("e2"))
                .afterMove(square("e2"), square("e1"));

        assertThat(after).isEqualTo(new CastlingRights(false, false, true, true));
    }

    @Test
    void afterMoveLeavesTheOriginalUnchanged() {
        CastlingRights original = new CastlingRights(true, true, true, true);

        original.afterMove(square("e1"), square("e2"));

        assertThat(original).isEqualTo(new CastlingRights(true, true, true, true));
    }

    @Test
    void answersForTheAskedColor() {
        CastlingRights rights = new CastlingRights(true, false, false, true);

        assertThat(rights.canCastleKingside(ChessColor.WHITE)).isTrue();
        assertThat(rights.canCastleQueenside(ChessColor.WHITE)).isFalse();
        assertThat(rights.canCastleKingside(ChessColor.BLACK)).isFalse();
        assertThat(rights.canCastleQueenside(ChessColor.BLACK)).isTrue();
    }
}
