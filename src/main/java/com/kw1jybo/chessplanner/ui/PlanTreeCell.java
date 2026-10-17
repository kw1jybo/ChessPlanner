package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.plan.PlanNode;
import java.util.function.Consumer;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TreeCell;
import javafx.scene.control.TreeItem;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import org.jspecify.annotations.Nullable;

final class PlanTreeCell extends TreeCell<PlanNode> {

    private static final Color PRUNED_COLOR = Color.GRAY;

    private final Consumer<TreeItem<PlanNode>> onTogglePrune;
    private final Consumer<TreeItem<PlanNode>> onPlay;

    PlanTreeCell(Consumer<TreeItem<PlanNode>> onTogglePrune, Consumer<TreeItem<PlanNode>> onPlay) {
        this.onTogglePrune = onTogglePrune;
        this.onPlay = onPlay;
    }

    @Override
    protected void updateItem(@Nullable PlanNode node, boolean empty) {
        super.updateItem(node, empty);
        if (empty || node == null) {
            setText(null);
            setGraphic(null);
            setContextMenu(null);
            return;
        }
        setText(null);
        setGraphic(label(node));
        setContextMenu(node.isRoot() ? null : menuFor(node));
    }

    private static Text label(PlanNode node) {
        Text text = new Text(node.displayText());
        if (node.isPruned()) {
            text.setFill(PRUNED_COLOR);
            text.setStrikethrough(true);
        }
        return text;
    }

    private ContextMenu menuFor(PlanNode node) {
        MenuItem prune = new MenuItem(node.isPruned() ? "Restore this move" : "Prune this move");
        prune.setOnAction(event -> onTogglePrune.accept(getTreeItem()));
        MenuItem play = new MenuItem("Play this move (make it the start position)");
        play.setOnAction(event -> onPlay.accept(getTreeItem()));
        play.setDisable(node.isPruned());
        return new ContextMenu(prune, play);
    }
}
