package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.collections.ObservableList;
import javafx.scene.control.TreeItem;

final class PlanTreeItem extends TreeItem<PlanNode> {
    private boolean loaded;

    PlanTreeItem(PlanNode node) {
        super(node);
    }

    @Override
    public ObservableList<TreeItem<PlanNode>> getChildren() {
        // A pruned node stays unloaded so that restoring it can still fill the list.
        if (!loaded && !getValue().isPruned()) {
            loaded = true;
            super.getChildren().setAll(getValue().children().stream().map(PlanTreeItem::new).toList());
        }
        return super.getChildren();
    }

    @Override
    public boolean isLeaf() {
        return getValue().children().isEmpty();
    }
}
