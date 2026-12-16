package com.kw1jybo.chessplanner.chess;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("unit")
class BoardTest {

    private static Square square(String name) {
        return new Square(name.charAt(0), Character.getNumericValue(name.charAt(1)));
    }

    private static Square[] squares(String... names) {
        return Arrays.stream(names).map(BoardTest::square).toArray(Square[]::new);
    }

    private static List<Square> movesFrom(String fen, String from) {
        return TestBoards.boardFrom(fen).getPotentialMoves(square(from));
    }

    @Nested
    class Pieces {

        private final Board board = new Board();
        private final Piece knight = new Piece(PieceType.KNIGHT, ChessColor.WHITE);

        @Test
        void placedPieceCanBeRead() {
            board.placePiece(square("g1"), knight);

            assertThat(board.getPiece(square("g1"))).contains(knight);
        }

        @Test
        void removedPieceLeavesAnEmptySquare() {
            board.placePiece(square("g1"), knight);

            board.removePiece(square("g1"));

            assertThat(board.getPiece(square("g1"))).isEmpty();
        }

        @Test
        void pieceMapCannotBeChangedByCallers() {
            assertThatThrownBy(() -> board.getPieces().clear()).isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class FindKing {

        @Test
        void findsTheKingOfEachColor() {
            Board board = TestBoards.boardFrom("4k3/8/8/8/8/8/8/4K3");

            assertThat(board.findKing(ChessColor.WHITE)).isEqualTo(square("e1"));
            assertThat(board.findKing(ChessColor.BLACK)).isEqualTo(square("e8"));
        }

        @Test
        void throwsWhenTheKingIsMissing() {
            assertThatThrownBy(() -> new Board().findKing(ChessColor.WHITE))
                    .isInstanceOf(IllegalStateException.class);
        }
    }

    @Nested
    class PieceMoves {

        @Test
        void emptySquareHasNoMoves() {
            assertThat(movesFrom("8/8/8/8/8/8/8/8", "e4")).isEmpty();
        }

        @Test
        void knightJumpsFromTheCenter() {
            assertThat(movesFrom("8/8/8/8/4N3/8/8/8", "e4"))
                    .containsExactlyInAnyOrder(squares("d6", "f6", "c5", "g5", "c3", "g3", "d2", "f2"));
        }

        @Test
        void knightInTheCornerStaysOnTheBoard() {
            assertThat(movesFrom("8/8/8/8/8/8/8/N7", "a1")).containsExactlyInAnyOrder(squares("b3", "c2"));
        }

        @Test
        void knightCannotLandOnItsOwnPiece() {
            assertThat(movesFrom("8/8/8/8/8/1P6/8/N7", "a1")).containsExactly(square("c2"));
        }

        @Test
        void kingStepsOneSquareInEveryDirection() {
            assertThat(movesFrom("8/8/8/8/4K3/8/8/8", "e4"))
                    .containsExactlyInAnyOrder(squares("d3", "d4", "d5", "e3", "e5", "f3", "f4", "f5"));
        }

        @Test
        void rookStopsBeforeItsOwnPieceAndOnAnEnemy() {
            assertThat(movesFrom("8/8/8/8/8/P7/8/R1p5", "a1")).containsExactlyInAnyOrder(squares("a2", "b1", "c1"));
        }

        @Test
        void bishopSlidesDiagonally() {
            assertThat(movesFrom("8/8/8/8/8/8/8/2B5", "c1"))
                    .containsExactlyInAnyOrder(squares("b2", "a3", "d2", "e3", "f4", "g5", "h6"));
        }

        @Test
        void queenSlidesInEveryDirection() {
            assertThat(movesFrom("8/8/8/8/3Q4/8/8/8", "d4")).hasSize(27).doesNotHaveDuplicates();
        }
    }

    @Nested
    class PawnMoves {

        @Test
        void whiteCanMoveOneOrTwoFromItsStartingRank() {
            assertThat(movesFrom("8/8/8/8/8/8/4P3/8", "e2")).containsExactlyInAnyOrder(squares("e3", "e4"));
        }

        @Test
        void blackMovesDownTheBoard() {
            assertThat(movesFrom("8/4p3/8/8/8/8/8/8", "e7")).containsExactlyInAnyOrder(squares("e6", "e5"));
        }

        @Test
        void movesOneSquareAfterLeavingItsStartingRank() {
            assertThat(movesFrom("8/8/8/8/8/4P3/8/8", "e3")).containsExactly(square("e4"));
        }

        @Test
        void cannotMoveOrJumpWhenBlocked() {
            assertThat(movesFrom("8/8/8/8/8/4n3/4P3/8", "e2")).isEmpty();
        }

        @Test
        void cannotMoveTwoOntoAPiece() {
            assertThat(movesFrom("8/8/8/8/4n3/8/4P3/8", "e2")).containsExactly(square("e3"));
        }

        @Test
        void capturesEnemiesDiagonally() {
            assertThat(movesFrom("8/8/8/3p1p2/4P3/8/8/8", "e4"))
                    .containsExactlyInAnyOrder(squares("e5", "d5", "f5"));
        }

        @Test
        void doesNotCaptureItsOwnPieces() {
            assertThat(movesFrom("8/8/8/3P4/4P3/8/8/8", "e4")).containsExactly(square("e5"));
        }

        @Test
        void blackCapturesDownTheBoard() {
            assertThat(movesFrom("8/8/8/4p3/3P4/8/8/8", "e5")).containsExactlyInAnyOrder(squares("e4", "d4"));
        }

        @Test
        void pawnOnTheEdgeCapturesInwardOnly() {
            assertThat(movesFrom("8/8/8/8/8/1p6/P7/8", "a2"))
                    .containsExactlyInAnyOrder(squares("a3", "a4", "b3"));
        }
    }

    @Nested
    class Attacks {

        private static boolean isAttacked(String fen, String target, ChessColor byColor) {
            return TestBoards.boardFrom(fen).isSquareAttacked(square(target), byColor);
        }

        @ParameterizedTest
        @CsvSource({ "d3, true", "f3, true", "e3, false", "e4, false" })
        void whitePawnAttacksOnlyItsForwardDiagonals(String target, boolean attacked) {
            assertThat(isAttacked("8/8/8/8/8/8/4P3/8", target, ChessColor.WHITE)).isEqualTo(attacked);
        }

        @ParameterizedTest
        @CsvSource({ "d6, true", "f6, true", "e6, false", "d8, false" })
        void blackPawnAttacksDownTheBoard(String target, boolean attacked) {
            assertThat(isAttacked("8/4p3/8/8/8/8/8/8", target, ChessColor.BLACK)).isEqualTo(attacked);
        }

        @Test
        void slidingAttackStopsAtTheFirstPieceInTheWay() {
            String fen = "8/8/8/8/8/8/8/R2n4";

            assertThat(isAttacked(fen, "d1", ChessColor.WHITE)).isTrue();
            assertThat(isAttacked(fen, "e1", ChessColor.WHITE)).isFalse();
        }

        @Test
        void knightAttacksOverOtherPieces() {
            assertThat(isAttacked("8/8/8/8/8/1PPP4/1PNP4/1PPP4", "b4", ChessColor.WHITE)).isTrue();
        }

        @Test
        void ignoresPiecesOfTheOtherColor() {
            assertThat(isAttacked("8/8/8/8/8/8/8/R7", "a8", ChessColor.BLACK)).isFalse();
        }
    }

    @Nested
    class Check {

        @ParameterizedTest
        @ValueSource(strings = {
                "4r3/8/8/8/8/8/8/4K3",
                "8/8/8/8/1b6/8/8/4K3",
                "8/8/8/8/8/3n4/8/4K3",
                "8/8/8/8/7q/8/8/4K3",
                "8/8/8/8/8/8/3p4/4K3" })
        void whiteIsInCheckFromEachKindOfAttacker(String fen) {
            assertThat(TestBoards.boardFrom(fen).isInCheck(ChessColor.WHITE)).isTrue();
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "4r3/8/8/8/8/8/4P3/4K3", // rook blocked by a pawn
                "8/8/8/8/8/8/4p3/4K3", // pawn straight ahead does not attack
                "4R3/8/8/8/8/8/8/4K3" }) // own rook
        void whiteIsNotInCheck(String fen) {
            assertThat(TestBoards.boardFrom(fen).isInCheck(ChessColor.WHITE)).isFalse();
        }

        @Test
        void detectsCheckOnBlack() {
            Board board = TestBoards.boardFrom("4k3/8/8/8/8/8/8/4R2K");

            assertThat(board.isInCheck(ChessColor.BLACK)).isTrue();
            assertThat(board.isInCheck(ChessColor.WHITE)).isFalse();
        }
    }

    @Nested
    class Copying {

        private final Board original = TestBoards.boardFrom("4k3/8/8/8/8/8/4P3/4K3");
        private final Board copy = new Board(original);

        @Test
        void copyHasTheSamePieces() {
            assertThat(copy.getPieces()).isEqualTo(original.getPieces());
        }

        @Test
        void changingTheCopyLeavesTheOriginalAlone() {
            copy.removePiece(square("e2"));

            assertThat(original.getPiece(square("e2"))).isPresent();
        }

        @Test
        void changingTheOriginalLeavesTheCopyAlone() {
            original.removePiece(square("e2"));

            assertThat(copy.getPiece(square("e2"))).isPresent();
        }
    }
}
