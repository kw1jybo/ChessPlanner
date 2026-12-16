package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class PositionTest {

    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static Square square(String name) {
        return new Square(name.charAt(0), Character.getNumericValue(name.charAt(1)));
    }

    private static Position play(Position position, String from, String to, boolean isCapture,
            PieceType promotionType) {
        Piece piece = position.board().getPiece(square(from)).orElseThrow();
        return position.afterMove(new Move(piece, square(from), square(to), isCapture, promotionType));
    }

    private static String fenAfter(String fen, String from, String to, boolean isCapture, PieceType promotionType) {
        return Fen.calculateFEN(play(Fen.parseFEN(fen), from, to, isCapture, promotionType));
    }

    @Nested
    class TurnsAndClocks {

        @ParameterizedTest
        @CsvSource(textBlock = """
                # white piece move: half-move clock goes up, move number stays
                4k3/8/8/8/8/8/8/4K1N1 w - - 4 10,  g1, f3, false, 4k3/8/8/8/8/5N2/8/4K3 b - - 5 10
                # black piece move: move number goes up
                4k1n1/8/8/8/8/8/8/4K3 b - - 4 10,  g8, f6, false, 4k3/8/5n2/8/8/8/8/4K3 w - - 5 11
                # pawn move resets the clock
                4k3/8/8/8/8/4P3/8/4K3 w - - 7 10,  e3, e4, false, 4k3/8/8/8/4P3/8/8/4K3 b - - 0 10
                # capture resets the clock
                4k3/8/8/3r4/8/8/8/3RK3 w - - 7 10, d1, d5, true,  4k3/8/8/3R4/8/8/8/4K3 b - - 0 10
                """)
        void switchesSidesAndCounts(String before, String from, String to, boolean isCapture, String after) {
            assertThat(fenAfter(before, from, to, isCapture, null)).isEqualTo(after);
        }

        @Test
        void leavesTheOriginalPositionUnchanged() {
            Position original = Fen.parseFEN(START);

            play(original, "e2", "e4", false, null);

            assertThat(Fen.calculateFEN(original)).isEqualTo(START);
        }
    }

    @Nested
    class EnPassant {

        @ParameterizedTest
        @CsvSource(textBlock = """
                rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,     e2, e4, \
                rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1
                rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1,  c7, c5, \
                rnbqkbnr/pp1ppppp/8/2p5/4P3/8/PPPP1PPP/RNBQKBNR w KQkq c6 0 2
                """)
        void isOfferedAfterATwoSquarePawnPush(String before, String from, String to, String after) {
            assertThat(fenAfter(before, from, to, false, null)).isEqualTo(after);
        }

        @Test
        void isClearedByTheNextMove() {
            String after = fenAfter("4k1n1/8/8/8/4P3/8/8/4K3 b - e3 0 1", "g8", "f6", false, null);

            assertThat(after).isEqualTo("4k3/8/5n2/8/4P3/8/8/4K3 w - - 1 2");
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 3, e5, d6, 4k3/8/3P4/8/8/8/8/4K3 b - - 0 3
                4k3/8/8/8/3Pp3/8/8/4K3 b - d3 0 3, e4, d3, 4k3/8/8/8/8/3p4/8/4K3 w - - 0 4
                """)
        void captureRemovesThePawnBesideTheTarget(String before, String from, String to, String after) {
            assertThat(fenAfter(before, from, to, true, null)).isEqualTo(after);
        }

        @Test
        void aPieceMovingToTheTargetSquareCapturesNothing() {
            String after = fenAfter("4k3/8/8/3p4/4N3/8/8/4K3 w - d6 0 3", "e4", "d6", false, null);

            assertThat(after).isEqualTo("4k3/8/3N4/3p4/8/8/8/4K3 b - - 1 3");
        }
    }

    @Nested
    class Promotion {

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/P7/8/8/8/8/8/4K3 w - - 0 1,   a7, a8, false, QUEEN,  Q3k3/8/8/8/8/8/8/4K3 b - - 0 1
                4k3/P7/8/8/8/8/8/4K3 w - - 0 1,   a7, a8, false, KNIGHT, N3k3/8/8/8/8/8/8/4K3 b - - 0 1
                4k3/8/8/8/8/8/1p6/R3K3 b Q - 0 10, b2, a1, true, ROOK,   4k3/8/8/8/8/8/8/r3K3 w - - 0 11
                """)
        void replacesThePawnWithTheChosenPiece(String before, String from, String to, boolean isCapture,
                PieceType promotionType, String after) {
            assertThat(fenAfter(before, from, to, isCapture, promotionType)).isEqualTo(after);
        }
    }

    @Nested
    class Castling {

        @ParameterizedTest
        @CsvSource(textBlock = """
                r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1, e1, g1, r3k2r/8/8/8/8/8/8/R4RK1 b kq - 1 1
                r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1, e1, c1, r3k2r/8/8/8/8/8/8/2KR3R b kq - 1 1
                r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1, e8, g8, r4rk1/8/8/8/8/8/8/R3K2R w KQ - 1 2
                r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1, e8, c8, 2kr3r/8/8/8/8/8/8/R3K2R w KQ - 1 2
                """)
        void movesTheRookAlongWithTheKing(String before, String from, String to, String after) {
            assertThat(fenAfter(before, from, to, false, null)).isEqualTo(after);
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/8/8/8/8/8/8/5K1R w - - 0 1, f1, g1, 4k3/8/8/8/8/8/8/6KR b - - 1 1
                4k3/8/8/8/8/8/8/R2K4 w - - 0 1, d1, c1, 4k3/8/8/8/8/8/8/R1K5 b - - 1 1
                """)
        void aOneSquareKingMoveLeavesTheRooksAlone(String before, String from, String to, String after) {
            assertThat(fenAfter(before, from, to, false, null)).isEqualTo(after);
        }
    }
}
