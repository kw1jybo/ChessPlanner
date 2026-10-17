package com.kw1jybo.chessplanner.plan;

import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.chess.SanFormatter;
import com.kw1jybo.chessplanner.chess.Side;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;

public final class PlanNode {

    private @Nullable PlanNode parent;
    private final @Nullable Move move;
    private final Side mover;
    private final int moveNumber;
    private final String san;
    private final Position position;
    private @Nullable List<PlanNode> children;
    private boolean pruned;

    private PlanNode(@Nullable PlanNode parent, @Nullable Move move, Position before, Position position) {
        this.parent = parent;
        this.move = move;
        this.mover = before.sideToMove();
        this.moveNumber = before.fullmoveNumber();
        this.san = move == null ? "" : SanFormatter.format(before, move);
        this.position = position;
    }

    public static PlanNode root(Position position) {
        return new PlanNode(null, null, position, position);
    }

    public Position position() {
        return position;
    }

    public @Nullable Move move() {
        return move;
    }

    public boolean isRoot() {
        return parent == null;
    }

    public boolean isPruned() {
        return pruned;
    }

    public void setPruned(boolean pruned) {
        this.pruned = pruned;
    }

    public List<PlanNode> children() {
        List<PlanNode> cached = children;
        if (cached == null) {
            cached = position.legalMoves().stream()
                    .map(m -> new PlanNode(this, m, position, position.apply(m)))
                    .toList();
            children = cached;
        }
        return cached;
    }

    // Detaching keeps the subtree (including pruning decisions) while making this node the start of the plan.
    public void detach() {
        parent = null;
    }

    public String moveLabel() {
        return mover == Side.WHITE ? moveNumber + ". " + san : moveNumber + "... " + san;
    }

    public String lineText() {
        List<PlanNode> path = new ArrayList<>();
        for (PlanNode node = this; node != null && node.move != null; node = node.parent) {
            path.addFirst(node);
        }
        StringBuilder text = new StringBuilder();
        for (PlanNode node : path) {
            if (!text.isEmpty()) {
                text.append(' ');
            }
            boolean needsNumber = node.mover == Side.WHITE || node == path.getFirst();
            text.append(needsNumber ? node.moveLabel() : node.san);
        }
        return text.toString();
    }

    public String displayText() {
        if (move == null) {
            return "%s to move (move %d)".formatted(position.sideToMove().title(), position.fullmoveNumber());
        }
        return pruned ? moveLabel() + "  (pruned)" : moveLabel();
    }
}
