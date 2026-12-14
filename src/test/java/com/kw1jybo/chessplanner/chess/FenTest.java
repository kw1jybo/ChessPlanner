package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
class FenTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR",
        "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R",
        "4k3/8/8/8/8/8/8/4K3",
        "8/8/8/8/8/8/8/8"
    })
    void writesBackWhatItParsed(String placement) {
        assertThat(Fen.calculateFEN(Fen.parseFEN(placement))).isEqualTo(placement);
    }

    @Test
    void parsesPiecesOntoTheirSquares() {
        Board board = Fen.parseFEN("3qk3/8/8/8/8/8/8/4K3");

        assertThat(board.getPieces()).hasSize(3);
        assertThat(board.getPiece(new Square('d', 8))).contains(new Piece(PieceType.QUEEN, ChessColor.BLACK));
        assertThat(board.getPiece(new Square('e', 1))).contains(new Piece(PieceType.KING, ChessColor.WHITE));
    }

    @Test
    void readsOnlyThePlacementFromAFullFen() {
        Board board = Fen.parseFEN("4k3/8/8/8/8/8/8/4K3 w - - 0 1");

        assertThat(Fen.calculateFEN(board)).isEqualTo("4k3/8/8/8/8/8/8/4K3");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "4x3/8/8/8/8/8/8/4K3",
        "4k3/8/8/8/8/8/8/9K",
        "4k3/8/8/8/8/8/8/8/4K3"
    })
    void rejectsUnknownPiecesAndExtraSquares(String placement) {
        assertThatThrownBy(() -> Fen.parseFEN(placement)).isInstanceOf(IllegalArgumentException.class);
    }

    @Disabled("parseFEN does not check the number of ranks or squares yet")
    @ParameterizedTest
    @ValueSource(strings = {"4k3/8/8/8", "4k3/8/8/8/8/8/8/4K", "4k3/8/8/8/8/8/8/K8"})
    void rejectsMissingOrMiscountedRanks(String placement) {
        assertThatThrownBy(() -> Fen.parseFEN(placement)).isInstanceOf(IllegalArgumentException.class);
    }
}
