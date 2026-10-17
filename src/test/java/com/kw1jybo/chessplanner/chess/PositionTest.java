package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class PositionTest {

    @Test
    void roundTripsFen() {
        assertThat(Position.initial().fen()).isEqualTo(Position.INITIAL_FEN);
    }

    @Test
    void doublePushSetsEnPassantTarget() {
        Position after = Position.initial().apply(new Move(Square.parse("e2"), Square.parse("e4")));
        assertThat(after.fen()).isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
    }

    @Test
    void enPassantRemovesCapturedPawn() {
        Position position = Position.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 2");
        Position after = position.apply(new Move(Square.parse("e5"), Square.parse("d6")));
        assertThat(after.pieceAt(Square.parse("d5"))).isEmpty();
        assertThat(after.pieceAt(Square.parse("d6"))).isPresent();
    }

    @Test
    void castlingMovesTheRook() {
        Position position = Position.fromFen("4k3/8/8/8/8/8/8/R3K2R w KQ - 0 1");
        Position after = position.apply(new Move(Square.parse("e1"), Square.parse("g1")));
        assertThat(after.pieceAt(Square.parse("f1"))).contains(new Piece(Side.WHITE, PieceType.ROOK));
        assertThat(after.castlingRights()).isEqualTo(CastlingRights.NONE);
    }

    @Test
    void cannotCastleThroughCheck() {
        Position position = Position.fromFen("4k3/8/8/8/8/8/5r2/R3K2R w KQ - 0 1");
        assertThat(position.legalMoves()).doesNotContain(new Move(Square.parse("e1"), Square.parse("g1")));
    }

    @Test
    void detectsStalemate() {
        assertThat(Position.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1").isStalemate()).isTrue();
    }

    @Test
    void rejectsMalformedFen() {
        assertThatThrownBy(() -> Position.fromFen("not a fen")).isInstanceOf(IllegalArgumentException.class);
    }
}
