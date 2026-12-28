package com.kw1jybo.chessplanner.ui;

import java.util.function.IntSupplier;

import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.beans.binding.Bindings;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TreeCell;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

final class PlanTreeCell extends TreeCell<PlanNode> {
    private final MenuItem focusToggle = new MenuItem();
    private final MenuItem pruneToggle = new MenuItem();
    private final ContextMenu menu = new ContextMenu(focusToggle, pruneToggle);
    private final Runnable onPlanChanged;
    private final IntSupplier flatLevels;

    PlanTreeCell(Runnable onPlanChanged, IntSupplier flatLevels) {
        this.onPlanChanged = onPlanChanged;
        this.flatLevels = flatLevels;
        focusToggle.setOnAction(event -> toggleFocused());
        pruneToggle.setOnAction(event -> togglePruned());
    }

    @Override
    protected void updateItem(PlanNode node, boolean empty) {
        super.updateItem(node, empty);
        if (empty || node == null) {
            setText(null);
            setGraphic(null);
            setContextMenu(null);
            setStyle("");
            return;
        }

        // The dot tells the focused move apart from the moves that only lead to one.
        String label = node.isFocused() ? "\u25cf " + MoveLabel.of(node) : MoveLabel.of(node);
        boolean onFocusedLine = node.move().isPresent() && node.isOnFocusedLine();
        int level = getTreeView().getTreeItemLevel(getTreeItem());
        String indent = "-fx-indent: " + TreeIndent.emsPerLevel(level, flatLevels.getAsInt()) + "em;";
        setStyle(onFocusedLine ? indent + "-fx-font-weight: bold;" : indent);
        if (node.isPruned()) {
            // Labeled has no strikethrough style, so a Text node carries it.
            Text struck = new Text(label);
            struck.setStrikethrough(true);
            struck.fillProperty().bind(Bindings.when(selectedProperty()).then(Color.BLACK).otherwise(Color.GRAY));
            setText(null);
            setGraphic(struck);
        }
        else {
            setText(label);
            setGraphic(null);
        }

        focusToggle.setText(node.isFocused() ? "Remove focus" : "Focus");
        focusToggle.setVisible(node.canBeFocused());
        pruneToggle.setText(node.isPruned() ? "Restore" : "Prune");
        // The start position has no move to focus or prune.
        setContextMenu(node.move().isPresent() ? menu : null);
    }

    private void toggleFocused() {
        PlanNode node = getItem();
        node.setFocused(!node.isFocused());
        onPlanChanged.run();
        // The path above changes too, so every visible cell is redrawn.
        getTreeView().refresh();
    }

    private void togglePruned() {
        PlanNode node = getItem();
        boolean pruned = !node.isPruned();
        if (pruned) {
            // Collapse before pruning: a leaf, which a pruned node is, fires no collapse event.
            getTreeItem().setExpanded(false);
            getTreeView().getSelectionModel().select(getTreeItem());
        }
        node.setPruned(pruned);
        onPlanChanged.run();
        getTreeView().refresh();
    }
}
