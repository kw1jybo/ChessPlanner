package com.kw1jybo.chessplanner.ui;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import java.util.prefs.Preferences;

import org.jspecify.annotations.Nullable;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;

final class PlannerPane extends BorderPane {
    private static final String APP_NAME = "Chess Planner";
    private static final String EXTENSION = ".chessplan";
    private static final String START_POSITION = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private static final String TEXT_SIZE_KEY = "textSize";
    private static final String STATUS_BORDER = "-fx-border-color: #c8c8c8 transparent transparent transparent;";

    private final Preferences preferences = Preferences.userNodeForPackage(PlannerPane.class);
    private final TreeView<PlanNode> tree = new TreeView<>();
    private final BoardView board;
    private final Label status = new Label();
    private final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper(APP_NAME);
    private @Nullable Path currentFile;
    private boolean unsavedChanges;
    private int flatLevels;
    private TextSize textSize = new TextSize(preferences.getInt(TEXT_SIZE_KEY, TextSize.DEFAULT.pixels()));

    PlannerPane() {
        PlanNode root = newPlan();
        board = new BoardView(root, move -> play(tree, move));
        status.setWrapText(true);
        status.setPadding(new Insets(6, 10, 6, 10));
        status.setMaxWidth(Double.MAX_VALUE);

        tree.setCellFactory(view -> new PlanTreeCell(this::markUnsaved, () -> flatLevels));
        tree.getSelectionModel().selectedItemProperty().addListener((observable, previous, selected) -> {
            if (selected != null) {
                board.show(selected.getValue());
                status.setText(MoveLabel.lineOf(lineTo(selected)));
                indentAround(tree.getTreeItemLevel(selected));
            }
        });
        load(root, null);
        applyTextSize();

        SplitPane split = new SplitPane(board, tree);
        split.setDividerPositions(0.6);
        setTop(buildMenuBar());
        setCenter(split);
        setBottom(status);
    }

    ReadOnlyStringProperty titleProperty() {
        return title.getReadOnlyProperty();
    }

    private static PlanNode newPlan() {
        return PlanNode.root(Fen.parseFEN(START_POSITION));
    }

    private MenuBar buildMenuBar() {
        Menu file = new Menu("File", null,
                menuItem("New", KeyCode.N, false, this::startNewPlan),
                menuItem("Open...", KeyCode.O, false, this::open),
                new SeparatorMenuItem(),
                menuItem("Save", KeyCode.S, false, this::save),
                menuItem("Save As...", KeyCode.S, true, this::saveAs));
        Menu plan = new Menu("Plan", null,
                menuItem("New Plan from Pasted FEN", KeyCode.V, true, this::startFromClipboardFen),
                menuItem("Copy FEN of Selected Position", KeyCode.C, true, this::copyFen));
        Menu view = new Menu("View", null,
                menuItem("Flip Board", KeyCode.F, false, board::flip),
                new SeparatorMenuItem(),
                menuItem("Larger Text", KeyCode.EQUALS, false, () -> changeTextSize(textSize.larger())),
                menuItem("Smaller Text", KeyCode.MINUS, false, () -> changeTextSize(textSize.smaller())),
                menuItem("Reset Text Size", KeyCode.DIGIT0, false, () -> changeTextSize(TextSize.DEFAULT)));
        return new MenuBar(file, plan, view);
    }

    private static MenuItem menuItem(String text, KeyCode key, boolean shift, Runnable action) {
        MenuItem item = new MenuItem(text);
        KeyCombination.Modifier[] modifiers = shift
                ? new KeyCombination.Modifier[] { KeyCombination.SHORTCUT_DOWN, KeyCombination.SHIFT_DOWN }
                : new KeyCombination.Modifier[] { KeyCombination.SHORTCUT_DOWN };
        item.setAccelerator(new KeyCodeCombination(key, modifiers));
        item.setOnAction(event -> action.run());
        return item;
    }

    private void changeTextSize(TextSize size) {
        textSize = size;
        preferences.putInt(TEXT_SIZE_KEY, size.pixels());
        applyTextSize();
    }

    private void applyTextSize() {
        tree.setStyle(textSize.style());
        status.setStyle(STATUS_BORDER + textSize.style());
    }

    /** Keeps the rows around {@code level} on screen by flattening the ones far above it. */
    private void indentAround(int level) {
        int flat = TreeIndent.flatLevels(level);
        if (flat != flatLevels) {
            flatLevels = flat;
            tree.refresh();
        }
    }

    private void load(PlanNode root, @Nullable Path file) {
        TreeItem<PlanNode> rootItem = new PlanTreeItem(root);
        // A tree item passes its events up to the root, so these see every expand and collapse.
        rootItem.addEventHandler(TreeItem.<PlanNode>branchExpandedEvent(),
                event -> indentAround(tree.getTreeItemLevel(event.getTreeItem()) + 1));
        rootItem.addEventHandler(TreeItem.<PlanNode>branchCollapsedEvent(),
                event -> indentAround(tree.getTreeItemLevel(event.getTreeItem())));
        tree.setRoot(rootItem);
        tree.getRoot().setExpanded(true);
        tree.getSelectionModel().selectFirst();
        currentFile = file;
        unsavedChanges = false;
        updateTitle();
    }

    private void markUnsaved() {
        unsavedChanges = true;
        updateTitle();
    }

    private void updateTitle() {
        String name = currentFile == null ? "Untitled" : currentFile.getFileName().toString();
        title.set((unsavedChanges ? "*" : "") + name + " - " + APP_NAME);
    }

    private void startNewPlan() {
        if (confirmDiscarding()) {
            load(newPlan(), null);
        }
    }

    private void open() {
        FileChooser chooser = chooser("Open Plan");
        File chosen = chooser.showOpenDialog(getScene().getWindow());
        if (chosen == null) {
            return;
        }

        switch (PlanFile.load(chosen.toPath())) {
            case PlanLoad.Refused refused -> alert(Alert.AlertType.WARNING, refused.message());
            case PlanLoad.Loaded loaded -> {
                if (confirmDiscarding()) {
                    load(loaded.root(), chosen.toPath());
                }
            }
        }
    }

    private void save() {
        if (currentFile == null) {
            saveAs();
            return;
        }
        write(currentFile);
    }

    private void saveAs() {
        File chosen = chooser("Save Plan").showSaveDialog(getScene().getWindow());
        if (chosen == null) {
            return;
        }

        Path path = chosen.toPath();
        String name = path.getFileName().toString();
        write(name.endsWith(EXTENSION) ? path : path.resolveSibling(name + EXTENSION));
    }

    private void write(Path file) {
        try {
            PlanFile.save(file, tree.getRoot().getValue());
        }
        catch (IOException e) {
            alert(Alert.AlertType.WARNING, "The plan could not be saved.");
            return;
        }
        currentFile = file;
        unsavedChanges = false;
        updateTitle();
        status.setText("Saved the plan.");
    }

    private FileChooser chooser(String chooserTitle) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(chooserTitle);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Chess plans", "*" + EXTENSION));
        if (currentFile != null && currentFile.getParent() != null) {
            File directory = currentFile.getParent().toFile();
            if (directory.isDirectory()) {
                chooser.setInitialDirectory(directory);
            }
        }
        return chooser;
    }

    private void startFromClipboardFen() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        if (!clipboard.hasString()) {
            alert(Alert.AlertType.WARNING, "The clipboard has no text.");
            return;
        }

        switch (FenImport.read(clipboard.getString())) {
            case FenImport.Rejected rejected -> alert(Alert.AlertType.WARNING, rejected.message());
            case FenImport.Accepted accepted -> {
                if (confirmDiscarding()) {
                    load(PlanNode.root(accepted.position()), null);
                    markUnsaved();
                }
            }
        }
    }

    private void copyFen() {
        TreeItem<PlanNode> selected = tree.getSelectionModel().getSelectedItem();
        if (selected == null) {
            return;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(Fen.calculateFEN(selected.getValue().position()));
        Clipboard.getSystemClipboard().setContent(content);
        status.setText("Copied the FEN of this position.");
    }

    boolean confirmDiscarding() {
        if (!unsavedChanges) {
            return true;
        }
        return alert(Alert.AlertType.CONFIRMATION, "This plan has unsaved changes, and they will be lost.")
                .filter(ButtonType.OK::equals)
                .isPresent();
    }

    private Optional<ButtonType> alert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        if (type == Alert.AlertType.CONFIRMATION) {
            alert.getButtonTypes().add(ButtonType.CANCEL);
        }
        alert.setHeaderText(null);
        alert.initOwner(getScene().getWindow());
        return alert.showAndWait();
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
