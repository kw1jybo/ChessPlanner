package com.kw1jybo.chessplanner.ui;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.plan.PlanNode;

@Tag("unit")
class MoveLabelTest {
    private static final String START = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static PlanNode child(PlanNode node, String name) {
        return node.children().stream()
                .filter(candidate -> candidate.name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void theStartPositionIsCalledStart() {
        assertThat(MoveLabel.of(PlanNode.root(Fen.parseFEN(START)))).isEqualTo("Start");
    }

    @Test
    void whiteMovesAreNumberedWithOneDot() {
        PlanNode e4 = child(PlanNode.root(Fen.parseFEN(START)), "e4");

        assertThat(MoveLabel.of(e4)).isEqualTo("1. e4");
    }

    @Test
    void blackMovesAreNumberedWithThreeDots() {
        PlanNode e5 = child(child(PlanNode.root(Fen.parseFEN(START)), "e4"), "e5");

        assertThat(MoveLabel.of(e5)).isEqualTo("1... e5");
    }

    @Test
    void aLineWithNoMovesIsTheStartPosition() {
        PlanNode root = PlanNode.root(Fen.parseFEN(START));

        assertThat(MoveLabel.lineOf(List.of(root))).isEqualTo("Start position");
    }

    @Test
    void aLineNumbersOnlyWhitesMoves() {
        PlanNode root = PlanNode.root(Fen.parseFEN(START));
        PlanNode e4 = child(root, "e4");
        PlanNode e5 = child(e4, "e5");
        PlanNode nf3 = child(e5, "Nf3");

        assertThat(MoveLabel.lineOf(List.of(root, e4, e5, nf3))).isEqualTo("1. e4 e5 2. Nf3");
    }

    @Test
    void aLineThatStartsOnBlacksMoveSaysSo() {
        PlanNode root = PlanNode.root(Fen.parseFEN("4k3/8/8/8/8/8/8/R3K3 b - - 0 7"));
        PlanNode kd7 = child(root, "Kd7");
        PlanNode ra7 = child(kd7, "Ra7+");

        assertThat(MoveLabel.lineOf(List.of(root, kd7, ra7))).isEqualTo("7... Kd7 8. Ra7+");
    }

    @Test
    void numbersFollowTheMoveNumberOfTheGame() {
        PlanNode root = PlanNode.root(Fen.parseFEN("4k3/8/8/8/8/8/8/R3K3 w - - 7 12"));
        PlanNode white = child(root, "Ra8+");

        assertThat(MoveLabel.of(white)).isEqualTo("12. Ra8+");
        assertThat(MoveLabel.of(child(white, "Kd7"))).isEqualTo("12... Kd7");
    }
}
