package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag("unit")
class GameStatusTest {

    @ParameterizedTest
    @CsvSource(textBlock = """
            rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1,      IN_PROGRESS
            # in check, but the king can step away
            4k3/8/8/8/8/8/8/4R1K1 b - - 0 1,                               IN_PROGRESS
            rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3, CHECKMATE
            R5k1/5ppp/8/8/8/8/8/4K3 b - - 0 1,                             CHECKMATE
            7k/5Q2/6K1/8/8/8/8/8 b - - 0 1,                                STALEMATE
            # the clock counts half moves, so 100 is fifty moves each
            4k3/8/8/8/8/8/8/R3K3 w - - 99 80,                              IN_PROGRESS
            4k3/8/8/8/8/8/8/R3K3 w - - 100 80,                             FIFTY_MOVE_DRAW
            # the game is already over, whatever the clock says
            R5k1/5ppp/8/8/8/8/8/4K3 b - - 100 80,                          CHECKMATE
            7k/5Q2/6K1/8/8/8/8/8 b - - 100 80,                             STALEMATE
            """)
    void reportsHowTheGameStands(String fen, GameStatus expected) {
        assertThat(Fen.parseFEN(fen).status()).isEqualTo(expected);
    }

    @Test
    void theHundredthQuietHalfMoveDrawsTheGame() {
        Position position = Fen.parseFEN("4k3/8/8/8/8/8/8/R3K3 w - - 99 80");
        Move move = position.legalMoves().stream()
                .filter(candidate -> candidate.from().equals(new Square('a', 1))
                        && candidate.to().equals(new Square('a', 2)))
                .findFirst()
                .orElseThrow();

        assertThat(position.afterMove(move).status()).isEqualTo(GameStatus.FIFTY_MOVE_DRAW);
    }
}
