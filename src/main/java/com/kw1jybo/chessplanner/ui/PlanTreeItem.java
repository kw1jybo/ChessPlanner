package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.plan.PlanNode;
import java.util.List;
import javafx.collections.ObservableList;
import javafx.scene.control.TreeItem;

// Children are built on first access so only the branches the player opens are ever generated.
final class PlanTreeItem extends TreeItem<PlanNode> {

    private boolean childrenBuilt;

    PlanTreeItem(PlanNode node) {
        super(node);
    }

    @Override
    public ObservableList<TreeItem<PlanNode>> getChildren() {
        if (!childrenBuilt) {
            childrenBuilt = true;
            List<TreeItem<PlanNode>> items = getValue().children().stream()
                    .<TreeItem<PlanNode>>map(PlanTreeItem::new)
                    .toList();
            super.getChildren().setAll(items);
        }
        return super.getChildren();
    }

    @Override
    public boolean isLeaf() {
        PlanNode node = getValue();
        return node.isPruned() || node.children().isEmpty();
    }
}
