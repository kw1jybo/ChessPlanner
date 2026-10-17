package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class SanFormatterTest {

    private static String san(String fen, String from, String to, PieceType promotion) {
        Position position = Position.fromFen(fen);
        return SanFormatter.format(position, new Move(Square.parse(from), Square.parse(to), promotion));
    }

    @Test
    void formatsPawnPush() {
        assertThat(san(Position.INITIAL_FEN, "e2", "e4", null)).isEqualTo("e4");
    }

    @Test
    void formatsKnightMove() {
        assertThat(san(Position.INITIAL_FEN, "g1", "f3", null)).isEqualTo("Nf3");
    }

    @Test
    void formatsPawnCapture() {
        assertThat(san("rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq - 0 2", "e4", "d5", null))
                .isEqualTo("exd5");
    }

    @Test
    void formatsCastling() {
        assertThat(san("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1", "g1", null)).isEqualTo("O-O");
        assertThat(san("r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1", "e1", "c1", null)).isEqualTo("O-O-O");
    }

    @Test
    void formatsPromotionWithAndWithoutCheck() {
        assertThat(san("8/P6k/8/8/8/8/8/K7 w - - 0 1", "a7", "a8", PieceType.QUEEN)).isEqualTo("a8=Q");
        assertThat(san("7k/P7/8/8/8/8/8/K7 w - - 0 1", "a7", "a8", PieceType.QUEEN)).isEqualTo("a8=Q+");
    }

    @Test
    void disambiguatesByFile() {
        assertThat(san("4k3/8/8/8/8/8/4K3/R6R w - - 0 1", "a1", "d1", null)).isEqualTo("Rad1");
    }

    @Test
    void disambiguatesByRank() {
        assertThat(san("4k3/R7/8/8/8/8/R7/4K3 w - - 0 1", "a2", "a4", null)).isEqualTo("R2a4");
    }

    @Test
    void formatsCheckmate() {
        assertThat(san("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1", "a1", "a8", null)).isEqualTo("Ra8#");
    }

    @Test
    void formatsEnPassant() {
        assertThat(san("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2", "e5", "d6", null)).isEqualTo("exd6");
    }
}
