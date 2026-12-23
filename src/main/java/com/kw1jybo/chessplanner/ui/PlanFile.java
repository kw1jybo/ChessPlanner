package com.kw1jybo.chessplanner.ui;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.chess.PieceType;
import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.plan.PlanNode;

// Plain text: a versioned header, the starting FEN, then one line per pruned node with its moves from the start.
final class PlanFile {
    static final int MAX_CHARS = 100_000;

    private static final int MAX_BYTES_PER_CHAR = 4;
    private static final int MAX_PATH_MOVES = 1_000;
    private static final String HEADER = "ChessPlanner plan 1";
    private static final String FEN_PREFIX = "fen ";
    private static final String PRUNE_PREFIX = "prune ";
    private static final PlanLoad.Refused NOT_A_PLAN = new PlanLoad.Refused("That file is not a valid plan.");
    private static final PlanLoad.Refused UNREADABLE = new PlanLoad.Refused("That file could not be opened.");

    private PlanFile() {
    }

    static String format(PlanNode root) {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        lines.add(FEN_PREFIX + Fen.calculateFEN(root.position()));
        collectPruned(root, new ArrayList<>(), lines);
        return String.join("\n", lines) + "\n";
    }

    // Only nodes that already exist are visited, so saving never builds the rest of the tree.
    private static void collectPruned(PlanNode node, List<String> path, List<String> lines) {
        for (PlanNode child : node.builtChildren()) {
            path.add(coordinate(child.move().orElseThrow()));
            if (child.isPruned()) {
                lines.add(PRUNE_PREFIX + String.join(" ", path));
            }
            // A pruned node still keeps its built children, which come back if it is restored.
            collectPruned(child, path, lines);
            path.removeLast();
        }
    }

    static PlanLoad parse(String text) {
        if (text.length() > MAX_CHARS) {
            return NOT_A_PLAN;
        }

        List<String> lines = text.lines().map(String::strip).filter(line -> !line.isEmpty()).toList();
        if (lines.size() < 2 || !lines.get(0).equals(HEADER) || !lines.get(1).startsWith(FEN_PREFIX)) {
            return NOT_A_PLAN;
        }
        if (!(FenImport.read(lines.get(1).substring(FEN_PREFIX.length())) instanceof FenImport.Accepted(
                Position start))) {
            return NOT_A_PLAN;
        }

        // Every path is resolved before any node is pruned, because a pruned node hides its children.
        PlanNode root = PlanNode.root(start);
        List<PlanNode> toPrune = new ArrayList<>();
        for (String line : lines.subList(2, lines.size())) {
            Optional<PlanNode> node = line.startsWith(PRUNE_PREFIX)
                    ? follow(root, line.substring(PRUNE_PREFIX.length()).strip().split("\\s+"))
                    : Optional.empty();
            if (node.isEmpty()) {
                return NOT_A_PLAN;
            }
            toPrune.add(node.orElseThrow());
        }
        toPrune.forEach(node -> node.setPruned(true));
        return new PlanLoad.Loaded(root);
    }

    private static Optional<PlanNode> follow(PlanNode root, String[] moves) {
        if (moves.length > MAX_PATH_MOVES) {
            return Optional.empty();
        }

        PlanNode node = root;
        for (String move : moves) {
            Optional<PlanNode> next = node.children().stream()
                    .filter(child -> coordinate(child.move().orElseThrow()).equals(move))
                    .findFirst();
            if (next.isEmpty()) {
                return Optional.empty();
            }
            node = next.orElseThrow();
        }
        return Optional.of(node);
    }

    // Unlike the SAN names in the tree, a from-to pair names exactly one move.
    private static String coordinate(Move move) {
        return move.from().toString() + move.to() + promotionLetter(move.promotionType());
    }

    private static String promotionLetter(PieceType type) {
        if (type == null) {
            return "";
        }
        return switch (type) {
            case QUEEN -> "q";
            case ROOK -> "r";
            case BISHOP -> "b";
            case KNIGHT -> "n";
            case PAWN, KING -> throw new IllegalArgumentException("Cannot promote to " + type);
        };
    }

    static void save(Path file, PlanNode root) throws IOException {
        // Writing a sibling first means a failed save cannot leave a half-written plan behind.
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Files.writeString(temp, format(root));
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e) {
            Files.deleteIfExists(temp);
            throw e;
        }
    }

    static PlanLoad load(Path file) {
        try {
            if (Files.size(file) > (long) MAX_CHARS * MAX_BYTES_PER_CHAR) {
                return NOT_A_PLAN;
            }
            return parse(Files.readString(file));
        }
        catch (CharacterCodingException e) {
            return NOT_A_PLAN;
        }
        catch (IOException e) {
            return UNREADABLE;
        }
    }
}
