package com.kw1jybo.chessplanner.plan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.chess.Position;

@Tag("unit")
class PlanNodeTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static PlanNode rootOf(String fen) {
        return PlanNode.root(Fen.parseFEN(fen));
    }

    private static PlanNode child(PlanNode node, String name) {
        return node.children().stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static List<String> namesOf(PlanNode node) {
        return node.children().stream().map(PlanNode::name).toList();
    }

    @Nested
    class Focus {
        private final PlanNode root = rootOf(START);
        private final PlanNode e4 = child(root, "e4");
        private final PlanNode e5 = child(e4, "e5");

        @Test
        void aNewNodeIsNotFocused() {
            assertThat(e4.isFocused()).isFalse();
            assertThat(e4.isOnFocusedLine()).isFalse();
        }

        @Test
        void marksTheMoveAndThePathToItButNotWhatFollows() {
            e5.setFocused(true);

            assertThat(e5.isFocused()).isTrue();
            assertThat(e4.isFocused()).isFalse();
            assertThat(e4.isOnFocusedLine()).isTrue();
            assertThat(child(e5, "Nf3").isOnFocusedLine()).isFalse();
            assertThat(child(root, "d4").isOnFocusedLine()).isFalse();
        }

        @Test
        void severalLinesCanBeFocused() {
            PlanNode d4 = child(root, "d4");

            e5.setFocused(true);
            d4.setFocused(true);

            assertThat(e5.isFocused()).isTrue();
            assertThat(d4.isFocused()).isTrue();
        }

        @Test
        void removingFocusUnmarksThePath() {
            e5.setFocused(true);

            e5.setFocused(false);

            assertThat(e4.isOnFocusedLine()).isFalse();
        }

        @Test
        void theStartPositionCannotBeFocused() {
            assertThat(root.canBeFocused()).isFalse();
            assertThatThrownBy(() -> root.setFocused(true)).isInstanceOf(IllegalStateException.class);
        }

        @Test
        void aPrunedMoveAndTheMovesBelowItCannotBeFocused() {
            e4.setPruned(true);

            assertThat(e4.canBeFocused()).isFalse();
            assertThat(e5.canBeFocused()).isFalse();
            assertThatThrownBy(() -> e4.setFocused(true)).isInstanceOf(IllegalStateException.class);
            assertThatThrownBy(() -> e5.setFocused(true)).isInstanceOf(IllegalStateException.class);
        }

        @Test
        void pruningClearsTheFocusOnTheMoveAndEverythingBelowIt() {
            PlanNode nf3 = child(e5, "Nf3");
            e4.setFocused(true);
            nf3.setFocused(true);

            e4.setPruned(true);

            assertThat(e4.isFocused()).isFalse();
            assertThat(nf3.isFocused()).isFalse();
            assertThat(root.isOnFocusedLine()).isFalse();
        }

        @Test
        void restoringDoesNotBringFocusBack() {
            e5.setFocused(true);
            e4.setPruned(true);

            e4.setPruned(false);

            assertThat(e5.isFocused()).isFalse();
            assertThat(e4.isOnFocusedLine()).isFalse();
        }
    }

    @Nested
    class Root {
        @Test
        void keepsThePositionItWasGiven() {
            Position position = Fen.parseFEN(START);

            assertThat(PlanNode.root(position).position()).isSameAs(position);
        }

        @Test
        void hasNoMove() {
            assertThat(rootOf(START).move()).isEmpty();
        }

        @Test
        void hasNoName() {
            assertThat(rootOf(START).name()).isEmpty();
        }
    }

    @Nested
    class Children {
        @Test
        void areTheLegalMovesFromThePosition() {
            assertThat(rootOf(START).children()).hasSize(20);
        }

        @Test
        void areNamedInSan() {
            assertThat(namesOf(rootOf(START)))
                    .contains("e4", "a3", "Nf3", "Nc3")
                    .doesNotContain("Ke2", "e5");
        }

        @Test
        void areOnlyBuiltOnce() {
            PlanNode root = rootOf(START);

            assertThat(root.children()).isSameAs(root.children());
        }

        @Test
        void cannotBeChangedByTheCaller() {
            List<PlanNode> children = rootOf(START).children();

            assertThatThrownBy(() -> children.clear()).isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void eachHoldTheirMoveAndThePositionAfterIt() {
            PlanNode root = rootOf(START);

            for (PlanNode node : root.children()) {
                assertThat(node.move()).isPresent();
                assertThat(Fen.calculateFEN(node.position()))
                        .isEqualTo(Fen.calculateFEN(root.position().afterMove(node.move().get())));
            }
        }

        @Test
        void passTheTurnToTheOtherSide() {
            PlanNode e4 = child(rootOf(START), "e4");

            assertThat(Fen.calculateFEN(e4.position()))
                    .isEqualTo("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
        }

        @Test
        void areEmptyWhenTheGameIsOver() {
            PlanNode checkmate = rootOf("R5k1/5ppp/8/8/8/8/8/4K3 b - - 0 1");

            assertThat(checkmate.children()).isEmpty();
        }
    }

    @Nested
    class Names {
        @Test
        void useThePositionBeforeTheMove() {
            PlanNode root = rootOf("4k3/8/8/3p4/4P3/8/8/4K3 w - - 0 1");

            assertThat(namesOf(root)).contains("exd5", "e5", "Kd2");
        }

        @Test
        void followTheLineBeingPlayed() {
            PlanNode afterE4 = child(rootOf(START), "e4");

            assertThat(namesOf(afterE4)).contains("e5", "Nf6", "c5").hasSize(20);
            assertThat(namesOf(child(afterE4, "e5"))).contains("Nf3", "Bc4", "f4");
        }

        @Test
        void markCheckAndCheckmate() {
            PlanNode root = rootOf("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1");

            assertThat(namesOf(root)).contains("Ra8#");
            assertThat(namesOf(rootOf("4k3/8/8/8/8/8/8/R3K3 w - - 0 1"))).contains("Ra8+");
        }
    }

    @Nested
    class Pruning {
        @Test
        void isOffByDefault() {
            assertThat(rootOf(START).isPruned()).isFalse();
        }

        @Test
        void hidesTheChildren() {
            PlanNode e4 = child(rootOf(START), "e4");

            e4.setPruned(true);

            assertThat(e4.isPruned()).isTrue();
            assertThat(e4.children()).isEmpty();
        }

        @Test
        void bringsTheSameChildrenBackWhenRestored() {
            PlanNode e4 = child(rootOf(START), "e4");
            List<PlanNode> before = e4.children();

            e4.setPruned(true);
            e4.setPruned(false);

            assertThat(e4.children()).isSameAs(before);
        }

        @Test
        void canBeRestoredBeforeEverBeingExpanded() {
            PlanNode e4 = child(rootOf(START), "e4");

            e4.setPruned(true);
            e4.setPruned(false);

            assertThat(e4.children()).hasSize(20);
        }

        @Test
        void leavesSiblingsAlone() {
            PlanNode root = rootOf(START);

            child(root, "e4").setPruned(true);

            assertThat(child(root, "d4").isPruned()).isFalse();
            assertThat(child(root, "d4").children()).hasSize(20);
        }

        @Test
        void keepsWhatWasPrunedDeeperDownAcrossARestore() {
            PlanNode e4 = child(rootOf(START), "e4");
            PlanNode e5 = child(e4, "e5");
            e5.setPruned(true);

            e4.setPruned(true);
            e4.setPruned(false);

            assertThat(e5.isPruned()).isTrue();
            assertThat(e5.children()).isEmpty();
        }
    }

    @Test
    void twoMovesDeepHasEveryReply() {
        int positions = rootOf(START).children().stream()
                .mapToInt(first -> first.children().size())
                .sum();

        assertThat(positions).isEqualTo(400);
    }
}
