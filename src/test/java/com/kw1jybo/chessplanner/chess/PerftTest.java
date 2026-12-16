package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Perft counts every sequence of legal moves to a fixed depth and compares it with the published number. One wrong or
 * missing move anywhere in the tree changes the total.
 *
 * <p>Positions and counts are from https://www.chessprogramming.org/Perft_Results
 */
@Tag("unit")
class PerftTest {

    private static long perft(Position position, int depth) {
        if (depth == 0) {
            return 1;
        }
        long count = 0;
        for (Move move : position.legalMoves()) {
            count += perft(position.afterMove(move), depth - 1);
        }
        return count;
    }

    @ParameterizedTest(name = "{0}, depth {2}")
    @CsvSource(textBlock = """
            start position,          rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,             1, 20
            start position,          rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,             2, 400
            start position,          rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,             3, 8902
            start position,          rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,             4, 197281
            castling and pins,       r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w KQkq - 0 1, 3, 97862
            en passant and pins,     8/2p5/3p4/KP5r/1R3p1k/8/4P1P1/8 w - - 0 1,                            4, 43238
            promotions under attack, r3k2r/Pppp1ppp/1b3nbN/nP6/BBP1P3/q4N2/Pp1P2PP/R2Q1RK1 w kq - 0 1,     3, 9467
            promotion and castling,  rnbq1k1r/pp1Pbppp/2p5/8/2B5/8/PPP1NnPP/RNBQK2R w KQ - 1 8,            3, 62379
            """)
    void countsMatchThePublishedNumbers(String name, String fen, int depth, long expected) {
        assertThat(perft(Fen.parseFEN(fen), depth)).isEqualTo(expected);
    }
}
