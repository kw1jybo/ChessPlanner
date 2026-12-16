package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
class LegalMovesTest {

    private static List<Move> legalMoves(String fen) {
        return Fen.parseFEN(fen).legalMoves();
    }

    /** Writes a move as "e2e4", with "x" for a capture and "=QUEEN" for a promotion. */
    private static String describe(Move move) {
        String capture = move.isCapture() ? "x" : "";
        String promotion = move.promotionType() == null ? "" : "=" + move.promotionType();
        return move.from() + capture + move.to() + promotion;
    }

    private static List<String> movesFrom(String fen, String from) {
        return legalMoves(fen).stream()
                .filter(move -> move.from().toString().equals(from))
                .map(LegalMovesTest::describe)
                .toList();
    }

    @Nested
    class Basics {

        @Test
        void theStartingPositionHasTwentyMoves() {
            assertThat(legalMoves("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")).hasSize(20);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3", // checkmate
                "7k/5Q2/6K1/8/8/8/8/8 b - - 0 1" }) // stalemate
        void thereAreNoneWhenTheGameIsOver(String fen) {
            assertThat(legalMoves(fen)).isEmpty();
        }
    }

    @Nested
    class KingSafety {

        @Test
        void aPinnedPieceCannotLeaveTheLine() {
            assertThat(movesFrom("4r2k/8/8/8/8/8/4B3/4K3 w - - 0 1", "e2")).isEmpty();
        }

        @Test
        void aPinnedPieceCanMoveAlongTheLine() {
            assertThat(movesFrom("4r2k/8/8/8/8/8/4R3/4K3 w - - 0 1", "e2"))
                    .containsExactlyInAnyOrder("e2e3", "e2e4", "e2e5", "e2e6", "e2e7", "e2xe8");
        }

        @Test
        void theKingCannotStepOntoAnAttackedSquare() {
            assertThat(movesFrom("3r3k/8/8/8/8/8/8/4K3 w - - 0 1", "e1"))
                    .containsExactlyInAnyOrder("e1e2", "e1f1", "e1f2");
        }

        @Test
        void onlyMovesThatEscapeCheckAreLegal() {
            assertThat(legalMoves("4r2k/8/8/8/8/8/R7/4K3 w - - 0 1"))
                    .extracting(LegalMovesTest::describe)
                    .containsExactlyInAnyOrder("a2e2", "e1d1", "e1d2", "e1f1", "e1f2");
        }
    }

    @Nested
    class Pawns {

        @Test
        void reachingTheLastRankOffersFourPiecesForEachTarget() {
            assertThat(movesFrom("3r3k/4P3/8/8/8/8/8/4K3 w - - 0 1", "e7"))
                    .containsExactlyInAnyOrder(
                            "e7e8=QUEEN", "e7e8=ROOK", "e7e8=BISHOP", "e7e8=KNIGHT",
                            "e7xd8=QUEEN", "e7xd8=ROOK", "e7xd8=BISHOP", "e7xd8=KNIGHT");
        }

        @Test
        void blackPromotesOnTheFirstRank() {
            assertThat(movesFrom("4k3/8/8/8/8/8/1p6/4K3 b - - 0 1", "b2"))
                    .containsExactlyInAnyOrder("b2b1=QUEEN", "b2b1=ROOK", "b2b1=BISHOP", "b2b1=KNIGHT");
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1, e5, e5e6, e5xd6
                4k3/8/8/8/3Pp3/8/8/4K3 b - d3 0 1, e4, e4e3, e4xd3
                """)
        void canCaptureEnPassant(String fen, String from, String push, String capture) {
            assertThat(movesFrom(fen, from)).containsExactlyInAnyOrder(push, capture);
        }

        @Test
        void cannotCaptureEnPassantWhenThatExposesTheKing() {
            assertThat(movesFrom("4k3/8/8/K2pP2r/8/8/8/8 w - d6 0 1", "e5")).containsExactly("e5e6");
        }
    }

    @Nested
    class Castling {

        private static boolean canCastleTo(String fen, char file) {
            return legalMoves(fen).stream()
                    .anyMatch(move -> move.piece().type() == PieceType.KING
                            && Math.abs(move.to().file() - move.from().file()) == 2
                            && move.to().file() == file);
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                # position, king side allowed, queen side allowed
                r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1, true,  true
                r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1, true,  true
                # rights
                r3k2r/8/8/8/8/8/8/R3K2R w - - 0 1,    false, false
                r3k2r/8/8/8/8/8/8/R3K2R w Q - 0 1,    false, true
                # pieces in the way
                r3k2r/8/8/8/8/8/8/R3KB1R w KQkq - 0 1, false, true
                r3k2r/8/8/8/8/8/8/RN2K2R w KQkq - 0 1, true,  false
                # in check
                4r1k1/8/8/8/8/8/8/R3K2R w KQ - 0 1,   false, false
                # crossing an attacked square
                5rk1/8/8/8/8/8/8/R3K2R w KQ - 0 1,    false, true
                3r2k1/8/8/8/8/8/8/R3K2R w KQ - 0 1,   true,  false
                4k3/8/8/8/8/8/6p1/R3K2R w KQ - 0 1,   false, true
                # landing on an attacked square
                6rk/8/8/8/8/8/8/R3K2R w KQ - 0 1,     false, true
                2r3k1/8/8/8/8/8/8/R3K2R w KQ - 0 1,   true,  false
                # only the rook crosses the attacked square
                1r4k1/8/8/8/8/8/8/R3K2R w KQ - 0 1,   true,  true
                """)
        void isOfferedOnlyWhenAllowed(String fen, boolean kingside, boolean queenside) {
            assertThat(canCastleTo(fen, 'g')).isEqualTo(kingside);
            assertThat(canCastleTo(fen, 'c')).isEqualTo(queenside);
        }
    }
}
