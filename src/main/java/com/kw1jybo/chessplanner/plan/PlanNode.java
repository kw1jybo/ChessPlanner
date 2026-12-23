package com.kw1jybo.chessplanner.plan;

import java.util.List;
import java.util.Optional;

import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.chess.SanFormatter;

public final class PlanNode {
    private final PlanNode parent;
    private List<PlanNode> children;
    private final Move move;
    private final Position position;
    private boolean pruned;

    private PlanNode(PlanNode parent, Move move, Position position) {
        this.parent = parent;
        this.move = move;
        this.position = position;
    }

    public static PlanNode root(Position position) {
        return new PlanNode(null, null, position);
    }

    public List<PlanNode> children() {
        if (pruned) {
            return List.of();
        }
        if (children == null) {
            children = position.legalMoves().stream()
                    .map(next -> new PlanNode(this, next, position.afterMove(next)))
                    .toList();
        }
        return children;
    }

    // Unlike children(), this never builds any, and it still answers for a pruned node.
    public List<PlanNode> builtChildren() {
        return children == null ? List.of() : children;
    }

    public Position position() {
        return position;
    }

    public Optional<Move> move() {
        return Optional.ofNullable(move);
    }

    public String name() {
        if (parent == null) {
            return "";
        }
        return SanFormatter.format(parent.position, move);
    }

    public boolean isPruned() {
        return pruned;
    }

    public void setPruned(boolean pruned) {
        this.pruned = pruned;
    }
}
