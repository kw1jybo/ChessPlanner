package com.kw1jybo.chessplanner.ui;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;

final class PlannerPane extends BorderPane {
    PlannerPane(PlanNode root) {
        TreeView<PlanNode> tree = new TreeView<>(new PlanTreeItem(root));
        BoardView board = new BoardView(root, move -> play(tree, move));
        Label status = new Label();
        status.setWrapText(true);
        status.setPadding(new Insets(6, 10, 6, 10));
        status.setStyle("-fx-border-color: #c8c8c8 transparent transparent transparent;");
        status.setMaxWidth(Double.MAX_VALUE);

        tree.getRoot().setExpanded(true);
        tree.setCellFactory(view -> new PlanTreeCell());
        tree.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (selected != null) {
                board.show(selected.getValue());
                status.setText(MoveLabel.lineOf(lineTo(selected)));
            }
        });
        tree.getSelectionModel().selectFirst();

        SplitPane split = new SplitPane(board, tree);
        split.setDividerPositions(0.6);
        setCenter(split);
        setBottom(status);
    }

    private static List<PlanNode> lineTo(TreeItem<PlanNode> item) {
        Deque<PlanNode> line = new ArrayDeque<>();
        for (TreeItem<PlanNode> step = item; step != null; step = step.getParent()) {
            line.addFirst(step.getValue());
        }
        return List.copyOf(line);
    }

    private static void play(TreeView<PlanNode> tree, Move move) {
        TreeItem<PlanNode> current = tree.getSelectionModel().getSelectedItem();
        if (current == null) {
            return;
        }

        current.setExpanded(true);
        current.getChildren().stream()
                .filter(child -> child.getValue().move().filter(move::equals).isPresent())
                .findFirst()
                .ifPresent(child -> {
                    tree.getSelectionModel().select(child);
                    tree.scrollTo(Math.max(0, tree.getRow(child) - 3));
                });
    }
}
