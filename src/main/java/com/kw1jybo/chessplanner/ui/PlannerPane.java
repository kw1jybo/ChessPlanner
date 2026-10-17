package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.plan.PlanNode;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import org.jspecify.annotations.Nullable;

final class PlannerPane extends BorderPane {

    private final BoardView board = new BoardView();
    private final TreeView<PlanNode> tree = new TreeView<>();
    private final Label status = new Label();
    private final TextField fenField = new TextField();

    PlannerPane() {
        setPadding(new Insets(8));
        setTop(buildToolbar());
        setCenter(board);
        setRight(buildTreePanel());
        setBottom(status);
        BorderPane.setMargin(status, new Insets(8, 0, 0, 0));
        tree.setCellFactory(view -> new PlanTreeCell(this::togglePrune, this::playMove));
        tree.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> showSelection(item));
        startPlan(PlanNode.root(Position.initial()));
    }

    private HBox buildToolbar() {
        Button reset = new Button("New game");
        reset.setOnAction(event -> startPlan(PlanNode.root(Position.initial())));
        ToggleButton flip = new ToggleButton("Flip board");
        flip.selectedProperty().addListener((obs, old, selected) -> board.setFlipped(selected));
        fenField.setPromptText("Paste a FEN to plan from any position");
        Button load = new Button("Load FEN");
        load.setOnAction(event -> loadFen());
        fenField.setOnAction(event -> loadFen());
        HBox.setHgrow(fenField, Priority.ALWAYS);
        HBox bar = new HBox(8, reset, flip, fenField, load);
        bar.setPadding(new Insets(0, 0, 8, 0));
        return bar;
    }

    private HBox buildTreePanel() {
        tree.setPrefWidth(380);
        HBox panel = new HBox(tree);
        panel.setPadding(new Insets(0, 0, 0, 8));
        HBox.setHgrow(tree, Priority.ALWAYS);
        return panel;
    }

    private void loadFen() {
        try {
            startPlan(PlanNode.root(Position.fromFen(fenField.getText())));
        } catch (IllegalArgumentException e) {
            status.setText("Could not read that FEN: " + e.getMessage());
        }
    }

    private void startPlan(PlanNode root) {
        PlanTreeItem rootItem = new PlanTreeItem(root);
        rootItem.setExpanded(true);
        tree.setRoot(rootItem);
        tree.getSelectionModel().select(rootItem);
        showSelection(rootItem);
    }

    private void showSelection(@Nullable TreeItem<PlanNode> item) {
        if (item == null) {
            return;
        }
        PlanNode node = item.getValue();
        board.show(node.position(), node.move());
        status.setText(describe(node));
    }

    private static String describe(PlanNode node) {
        Position position = node.position();
        String state;
        if (position.isCheckmate()) {
            state = "Checkmate - " + position.sideToMove().opposite().title() + " wins";
        } else if (position.isStalemate()) {
            state = "Stalemate";
        } else {
            state = position.sideToMove().title() + " to move" + (position.isCheck() ? " (in check)" : "");
        }
        String line = node.lineText();
        return line.isEmpty() ? state : line + "   |   " + state;
    }

    private void togglePrune(TreeItem<PlanNode> item) {
        PlanNode node = item.getValue();
        node.setPruned(!node.isPruned());
        if (node.isPruned()) {
            item.setExpanded(false);
        }
        tree.refresh();
    }

    private void playMove(TreeItem<PlanNode> item) {
        PlanNode node = item.getValue();
        node.detach();
        startPlan(node);
    }
}
