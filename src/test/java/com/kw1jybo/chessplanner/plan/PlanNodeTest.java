package com.kw1jybo.chessplanner.plan;

import static org.assertj.core.api.Assertions.assertThat;

import com.kw1jybo.chessplanner.chess.Position;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("unit")
class PlanNodeTest {

    private static PlanNode child(PlanNode node, String label) {
        return node.children().stream()
                .filter(c -> c.moveLabel().equals(label))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void rootListsAllLegalMovesAsChildren() {
        assertThat(PlanNode.root(Position.initial()).children()).hasSize(20);
    }

    @Test
    void childrenAreRepliesForTheOpponent() {
        PlanNode e4 = child(PlanNode.root(Position.initial()), "1. e4");
        assertThat(e4.children()).hasSize(20);
        assertThat(e4.children()).extracting(PlanNode::moveLabel).contains("1... e5", "1... c5");
    }

    @Test
    void lineTextNumbersMovesLikeScoresheet() {
        PlanNode e4 = child(PlanNode.root(Position.initial()), "1. e4");
        PlanNode e5 = child(e4, "1... e5");
        PlanNode nf3 = child(e5, "2. Nf3");
        assertThat(nf3.lineText()).isEqualTo("1. e4 e5 2. Nf3");
        assertThat(e5.lineText()).isEqualTo("1. e4 e5");
    }

    @Test
    void lineStartingWithBlackShowsEllipsis() {
        Position black = Position.fromFen("rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1");
        PlanNode root = PlanNode.root(black);
        assertThat(child(root, "1... e5").lineText()).isEqualTo("1... e5");
    }

    @Test
    void pruningMarksOnlyThatNode() {
        PlanNode root = PlanNode.root(Position.initial());
        PlanNode a3 = child(root, "1. a3");
        a3.setPruned(true);
        assertThat(a3.isPruned()).isTrue();
        assertThat(a3.displayText()).endsWith("(pruned)");
        List<PlanNode> others = root.children().stream().filter(c -> c != a3).toList();
        assertThat(others).noneMatch(PlanNode::isPruned);
        a3.setPruned(false);
        assertThat(a3.displayText()).isEqualTo("1. a3");
    }

    @Test
    void pruningSurvivesRepeatedChildAccess() {
        PlanNode root = PlanNode.root(Position.initial());
        child(root, "1. h4").setPruned(true);
        assertThat(child(root, "1. h4").isPruned()).isTrue();
    }

    @Test
    void detachMakesNodeTheRootAndKeepsItsSubtreeState() {
        PlanNode e4 = child(PlanNode.root(Position.initial()), "1. e4");
        child(e4, "1... a6").setPruned(true);
        e4.detach();
        assertThat(e4.isRoot()).isTrue();
        assertThat(child(e4, "1... a6").isPruned()).isTrue();
    }

    @Test
    void checkmateNodeHasNoChildren() {
        Position almostMate = Position.fromFen("6k1/5ppp/8/8/8/8/8/R3K3 w - - 0 1");
        PlanNode mate = child(PlanNode.root(almostMate), "1. Ra8#");
        assertThat(mate.children()).isEmpty();
    }
}
