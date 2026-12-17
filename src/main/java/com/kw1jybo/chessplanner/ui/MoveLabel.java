package com.kw1jybo.chessplanner.ui;

import java.util.ArrayList;
import java.util.List;

import com.kw1jybo.chessplanner.chess.ChessColor;
import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.plan.PlanNode;

final class MoveLabel {
    private MoveLabel() {
    }

    static String of(PlanNode node) {
        if (node.move().isEmpty()) {
            return "Start";
        }
        Position position = node.position();
        if (position.sideToMove() == ChessColor.BLACK) {
            return position.fullMoveNumber() + ". " + node.name();
        }
        return (position.fullMoveNumber() - 1) + "... " + node.name();
    }

    static String lineOf(List<PlanNode> nodes) {
        List<PlanNode> moves = nodes.stream().filter(node -> node.move().isPresent()).toList();
        if (moves.isEmpty()) {
            return "Start position";
        }

        List<String> parts = new ArrayList<>();
        for (int index = 0; index < moves.size(); index++) {
            PlanNode node = moves.get(index);
            boolean whiteMoved = node.position().sideToMove() == ChessColor.BLACK;
            // Only white's moves carry a number, unless the line starts on black's move.
            parts.add(whiteMoved || index == 0 ? of(node) : node.name());
        }
        return String.join(" ", parts);
    }
}
