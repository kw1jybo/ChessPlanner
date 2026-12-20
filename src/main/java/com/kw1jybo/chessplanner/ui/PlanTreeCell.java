package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.beans.binding.Bindings;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TreeCell;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

final class PlanTreeCell extends TreeCell<PlanNode> {
    private final MenuItem toggle = new MenuItem();
    private final ContextMenu menu = new ContextMenu(toggle);
    private final Runnable onPruneChanged;

    PlanTreeCell(Runnable onPruneChanged) {
        this.onPruneChanged = onPruneChanged;
        toggle.setOnAction(event -> togglePruned());
    }

    @Override
    protected void updateItem(PlanNode node, boolean empty) {
        super.updateItem(node, empty);
        if (empty || node == null) {
            setText(null);
            setGraphic(null);
            setContextMenu(null);
            return;
        }

        String label = MoveLabel.of(node);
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

        toggle.setText(node.isPruned() ? "Restore" : "Prune");
        // The start position has no move to prune.
        setContextMenu(node.move().isPresent() ? menu : null);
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
        onPruneChanged.run();
        getTreeView().refresh();
    }
}
