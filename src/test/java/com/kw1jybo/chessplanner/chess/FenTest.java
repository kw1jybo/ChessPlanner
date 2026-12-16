package com.kw1jybo.chessplanner.chess;

import static com.kw1jybo.chessplanner.chess.TestBoards.boardFrom;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
class FenTest {

    @ParameterizedTest
    @ValueSource(strings = {
        "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        "rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1",
        "r3k2r/p1ppqpb1/bn2pnp1/3PN3/1p2P3/2N2Q1p/PPPBBPPP/R3K2R w Kq - 12 40",
        "8/8/8/8/8/8/8/8 w - - 0 1"
    })
    void writesBackWhatItParsed(String fen) {
        assertThat(Fen.calculateFEN(Fen.parseFEN(fen))).isEqualTo(fen);
    }

    @Test
    void parsesPiecesOntoTheirSquares() {
        Board board = boardFrom("3qk3/8/8/8/8/8/8/4K3");

        assertThat(board.getPieces()).hasSize(3);
        assertThat(board.getPiece(new Square('d', 8))).contains(new Piece(PieceType.QUEEN, ChessColor.BLACK));
        assertThat(board.getPiece(new Square('e', 1))).contains(new Piece(PieceType.KING, ChessColor.WHITE));
    }

    @Test
    void parsesTheFieldsAfterTheBoard() {
        Position position = Fen.parseFEN("4k3/8/8/8/4P3/8/8/4K3 b Kq e3 12 40");

        assertThat(position.sideToMove()).isEqualTo(ChessColor.BLACK);
        assertThat(position.castlingRights()).isEqualTo(new CastlingRights(true, false, false, true));
        assertThat(position.enPassantSquare()).isEqualTo(new Square('e', 3));
        assertThat(position.halfMoveClock()).isEqualTo(12);
        assertThat(position.fullMoveNumber()).isEqualTo(40);
    }

    @Test
    void parsesDashesAsNoRightsAndNoEnPassantSquare() {
        Position position = Fen.parseFEN("4k3/8/8/8/8/8/8/4K3 w - - 0 1");

        assertThat(position.castlingRights()).isEqualTo(new CastlingRights(false, false, false, false));
        assertThat(position.enPassantSquare()).isNull();
    }

    @Test
    void acceptsTabsBetweenFields() {
        Position position = Fen.parseFEN("4k3/8/8/8/8/8/8/4K3\tb\t-\t-\t0\t1");

        assertThat(position.sideToMove()).isEqualTo(ChessColor.BLACK);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "4x3/8/8/8/8/8/8/4K3", // unknown piece
        "4k3/8/8/8", // too few ranks
        "4k3/8/8/8/8/8/8/8/4K3", // too many ranks
        "4k3/8/8/8/8/8/8/4K", // rank too short
        "4k3/8/8/8/8/8/8/K8", // rank too long
        "4k3/8/8/8/8/8/8/44" // two digits in a row
    })
    void rejectsBadPiecePlacement(String placement) {
        assertThatThrownBy(() -> Fen.parseFEN(placement + " w - - 0 1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        "4k3/8/8/8/8/8/8/4K3", // placement only
        "4k3/8/8/8/8/8/8/4K3 w - - 0", // missing a field
        "4k3/8/8/8/8/8/8/4K3 x - - 0 1", // unknown color
        "4k3/8/8/8/8/8/8/4K3 w qK - 0 1", // rights out of order
        "4k3/8/8/8/8/8/8/4K3 w - e4 0 1", // en passant on the wrong rank
        "4k3/8/8/8/8/8/8/4K3 w - - -1 1", // negative clock
        "4k3/8/8/8/8/8/8/4K3 w - - 0 0" // move numbers start at 1
    })
    void rejectsBadOrMissingFields(String fen) {
        assertThatThrownBy(() -> Fen.parseFEN(fen)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void writesAllSixFields() {
        Board board = boardFrom("4k3/8/8/8/4P3/8/8/4K3");
        Position position = new Position(board, ChessColor.BLACK, CastlingRights.ALL, new Square('e', 3), 12, 40);

        assertThat(Fen.calculateFEN(position)).isEqualTo("4k3/8/8/8/4P3/8/8/4K3 b KQkq e3 12 40");
    }

    @ParameterizedTest
    @CsvSource({
        "true,  true,  true,  true,  KQkq",
        "true,  false, false, true,  Kq",
        "false, true,  true,  false, Qk",
        "false, false, false, false, -"
    })
    void writesOnlyTheCastlingRightsStillHeld(boolean whiteKingside, boolean whiteQueenside, boolean blackKingside,
            boolean blackQueenside, String expected) {
        CastlingRights rights = new CastlingRights(whiteKingside, whiteQueenside, blackKingside, blackQueenside);
        Position position = new Position(new Board(), ChessColor.WHITE, rights, null, 0, 1);

        assertThat(Fen.calculateFEN(position).split(" ")[2]).isEqualTo(expected);
    }
}
