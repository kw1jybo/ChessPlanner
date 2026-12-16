package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Objects;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class SanFormatterTest {

    private static String san(String fen, String from, String to) {
        return san(fen, from, to, null);
    }

    private static String san(String fen, String from, String to, PieceType promotionType) {
        Position position = Fen.parseFEN(fen);
        Move move = position.legalMoves().stream()
                .filter(candidate -> candidate.from().toString().equals(from)
                        && candidate.to().toString().equals(to)
                        && Objects.equals(candidate.promotionType(), promotionType))
                .findFirst()
                .orElseThrow();
        return SanFormatter.format(position, move);
    }

    @Nested
    class PlainMoves {

        @ParameterizedTest
        @CsvSource(textBlock = """
                rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,    e2, e4, e4
                rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,    g1, f3, Nf3
                4k3/8/8/3p4/8/8/8/3RK3 w - - 0 1,                            d1, d5, Rxd5
                rnbqkbnr/ppp1pppp/8/3p4/4P3/8/PPPP1PPP/RNBQKBNR w KQkq d6 0 2, e4, d5, exd5
                4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1,                           e5, d6, exd6
                """)
        void namesThePieceAndTheTargetSquare(String fen, String from, String to, String expected) {
            assertThat(san(fen, from, to)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1, e1, g1, O-O
                r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 0 1, e1, c1, O-O-O
                r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1, e8, g8, O-O
                r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 0 1, e8, c8, O-O-O
                5k2/8/8/8/8/8/8/4K2R w K - 0 1,       e1, g1, O-O+
                """)
        void namesCastling(String fen, String from, String to, String expected) {
            assertThat(san(fen, from, to)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/P7/8/8/8/8/8/4K3 w - - 0 1,  a7, a8, QUEEN,  a8=Q+
                4k3/P7/8/8/8/8/8/4K3 w - - 0 1,  a7, a8, KNIGHT, a8=N
                3r3k/4P3/8/8/8/8/8/4K3 w - - 0 1, e7, d8, ROOK,   exd8=R+
                """)
        void namesThePromotionPiece(String fen, String from, String to, PieceType promotionType, String expected) {
            assertThat(san(fen, from, to, promotionType)).isEqualTo(expected);
        }
    }

    @Nested
    class CheckAndMate {

        @ParameterizedTest
        @CsvSource(textBlock = """
                4k3/8/8/8/8/8/8/R3K3 w - - 0 1,                              a1, a8, Ra8+
                rnbqkbnr/pppp1ppp/8/4p3/6P1/5P2/PPPPP2P/RNBQKBNR b KQkq g3 0 2, d8, h4, Qh4#
                """)
        void marksCheckAndCheckmate(String fen, String from, String to, String expected) {
            assertThat(san(fen, from, to)).isEqualTo(expected);
        }
    }

    @Nested
    class Disambiguation {

        @ParameterizedTest
        @CsvSource(textBlock = """
                # different files, so the file is enough
                4k3/8/8/8/8/8/8/1N2KN2 w - - 0 1,   b1, d2, Nbd2
                4k3/8/8/8/8/8/3p4/1N2KN2 w - - 0 1, f1, d2, Nfxd2
                # same file, so the rank is needed
                4k3/8/8/1N6/8/1N6/8/4K3 w - - 0 1,  b5, d4, N5d4
                4k3/8/8/1N6/8/1N6/8/4K3 w - - 0 1,  b3, d4, N3d4
                # the other knight is pinned, so it does not count
                4r2k/8/8/8/8/8/4N3/1N2K3 w - - 0 1, b1, c3, Nc3
                """)
        void addsOnlyWhatIsNeededToTellTwoPiecesApart(String fen, String from, String to, String expected) {
            assertThat(san(fen, from, to)).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
            "a4, Rad4",
            "d8, R8d4",
            "d1, R1d4"
        })
        void tellsThreeRooksApart(String from, String expected) {
            assertThat(san("3R4/7k/8/8/R7/8/8/3R3K w - - 0 1", from, "d4")).isEqualTo(expected);
        }

        @ParameterizedTest
        @CsvSource({
            "a1, Qae1+",   // only queen on the a file
            "e4, Qee1+",   // only queen on the e file
            "h1, Qh1e1#",  // shares the h file and rank 1
            "h4, Qh4e1+"   // shares the h file and rank 4
        })
        void tellsFourQueensApart(String from, String expected) {
            assertThat(san("8/8/7k/8/4Q2Q/8/K7/Q6Q w - - 0 1", from, "e1")).isEqualTo(expected);
        }
    }
}
