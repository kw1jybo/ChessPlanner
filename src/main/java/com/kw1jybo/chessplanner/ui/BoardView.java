package com.kw1jybo.chessplanner.ui;

import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.kw1jybo.chessplanner.chess.ChessColor;
import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.chess.Piece;
import com.kw1jybo.chessplanner.chess.PieceType;
import com.kw1jybo.chessplanner.chess.Square;
import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

final class BoardView extends Pane {
    private static final Color LIGHT = Color.web("#f0d9b5");
    private static final Color DARK = Color.web("#b58863");
    private static final Color LAST_MOVE = Color.web("#f7ec5a", 0.5);
    private static final Color SELECTED = Color.web("#4aa3ff", 0.55);
    private static final Color TARGET = Color.web("#1f6f3f", 0.75);
    private static final Color WHITE_PIECE = Color.web("#ffffff");
    private static final Color BLACK_PIECE = Color.web("#000000");

    private final Canvas canvas = new Canvas();
    private final Consumer<Move> onMove;
    private PlanNode node;
    private @Nullable Square selected;
    private List<Move> selectedMoves = List.of();
    private Orientation orientation = Orientation.WHITE_AT_BOTTOM;

    BoardView(PlanNode node, Consumer<Move> onMove) {
        this.node = node;
        this.onMove = onMove;
        setMinSize(240, 240);
        getChildren().add(canvas);
        canvas.setOnMouseClicked(event -> {
            double size = canvas.getWidth() / 8;
            int column = (int) (event.getX() / size);
            int row = (int) (event.getY() / size);
            if (column >= 0 && column < 8 && row >= 0 && row < 8) {
                clickSquare(orientation.squareAt(column, row));
            }
        });
    }

    void show(PlanNode node) {
        this.node = node;
        clearSelection();
        draw();
    }

    void flip() {
        orientation = orientation.flipped();
        draw();
    }

    void clickSquare(Square square) {
        List<Move> arriving = selectedMoves.stream().filter(move -> move.to().equals(square)).toList();
        if (!arriving.isEmpty()) {
            play(arriving, square);
            return;
        }

        boolean ownPiece = node.position().board().getPiece(square)
                .filter(piece -> piece.color() == node.position().sideToMove())
                .isPresent();
        if (!ownPiece || square.equals(selected)) {
            clearSelection();
        }
        else {
            selected = square;
            // Taken from the tree's children, so a pruned node offers no moves.
            selectedMoves = node.children().stream()
                    .flatMap(child -> child.move().stream())
                    .filter(move -> move.from().equals(square))
                    .toList();
        }
        draw();
    }

    private void play(List<Move> moves, Square target) {
        if (moves.size() == 1) {
            onMove.accept(moves.get(0));
            return;
        }

        // Several moves to one square can only be the four promotions.
        ContextMenu menu = new ContextMenu();
        moves.stream()
                .sorted(Comparator.comparingInt((Move move) -> move.promotionType().value()).reversed())
                .forEach(move -> {
                    MenuItem item = new MenuItem(promotionName(move.promotionType()));
                    item.setOnAction(event -> onMove.accept(move));
                    menu.getItems().add(item);
                });
        double size = canvas.getWidth() / 8;
        Point2D corner = canvas.localToScreen(orientation.columnOf(target) * size, orientation.rowOf(target) * size);
        if (corner != null) {
            menu.show(canvas, corner.getX(), corner.getY());
        }
    }

    private static String promotionName(PieceType type) {
        return type.name().charAt(0) + type.name().substring(1).toLowerCase();
    }

    private void clearSelection() {
        selected = null;
        selectedMoves = List.of();
    }

    @Override
    protected void layoutChildren() {
        double side = Math.min(getWidth(), getHeight());
        canvas.setWidth(side);
        canvas.setHeight(side);
        canvas.relocate((getWidth() - side) / 2, (getHeight() - side) / 2);
        draw();
    }

    private void draw() {
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        double size = canvas.getWidth() / 8;
        graphics.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                drawSquare(graphics, orientation.squareAt(column, row), column * size, row * size, size);
            }
        }
    }

    private void drawSquare(GraphicsContext graphics, Square square, double x, double y, double size) {
        boolean light = square.getSquareColor() == ChessColor.WHITE;
        graphics.setFill(light ? LIGHT : DARK);
        graphics.fillRect(x, y, size, size);

        if (isPartOfLastMove(square)) {
            graphics.setFill(LAST_MOVE);
            graphics.fillRect(x, y, size, size);
        }
        if (square.equals(selected)) {
            graphics.setFill(SELECTED);
            graphics.fillRect(x, y, size, size);
        }

        node.position().board().getPiece(square).ifPresent(piece -> drawPiece(graphics, piece, x, y, size));
        drawTarget(graphics, square, x, y, size);
        drawCoordinates(graphics, square, light ? DARK : LIGHT, x, y, size);
    }

    private boolean isPartOfLastMove(Square square) {
        return node.move().map(move -> move.from().equals(square) || move.to().equals(square)).orElse(false);
    }

    private void drawTarget(GraphicsContext graphics, Square square, double x, double y, double size) {
        List<Move> arriving = selectedMoves.stream().filter(move -> move.to().equals(square)).toList();
        if (arriving.isEmpty()) {
            return;
        }
        graphics.setFill(TARGET);
        graphics.setStroke(TARGET);
        if (arriving.get(0).isCapture()) {
            // A ring, so the piece being taken stays visible.
            graphics.setLineWidth(size / 12);
            graphics.strokeOval(x + size * 0.08, y + size * 0.08, size * 0.84, size * 0.84);
        }
        else {
            graphics.fillOval(x + size * 0.36, y + size * 0.36, size * 0.28, size * 0.28);
        }
    }

    private static void drawPiece(GraphicsContext graphics, Piece piece, double x, double y, double size) {
        graphics.setFont(Font.font(size * 0.85));
        graphics.setTextAlign(TextAlignment.CENTER);
        graphics.setTextBaseline(VPos.CENTER);

        // The solid glyphs are used for both colours so white pieces are not hollow.
        // The outline goes underneath so it only adds a halo and never eats into the fill.
        String glyph = glyphFor(piece.type());
        boolean white = piece.color() == ChessColor.WHITE;
        double centreX = x + size / 2;
        double centreY = y + size / 2;
        graphics.setLineWidth(size / 14);
        graphics.setStroke(white ? BLACK_PIECE : WHITE_PIECE);
        graphics.strokeText(glyph, centreX, centreY);
        graphics.setFill(white ? WHITE_PIECE : BLACK_PIECE);
        graphics.fillText(glyph, centreX, centreY);
    }

    private void drawCoordinates(GraphicsContext graphics, Square square, Color color, double x, double y,
            double size) {
        graphics.setFont(Font.font(null, FontWeight.BOLD, size * 0.16));
        graphics.setFill(color);
        graphics.setTextBaseline(VPos.TOP);
        if (orientation.columnOf(square) == 0) {
            graphics.setTextAlign(TextAlignment.LEFT);
            graphics.fillText(String.valueOf(square.rank()), x + size * 0.05, y + size * 0.03);
        }
        if (orientation.rowOf(square) == 7) {
            graphics.setTextAlign(TextAlignment.RIGHT);
            graphics.fillText(String.valueOf(square.file()), x + size * 0.95, y + size * 0.8);
        }
    }

    private static String glyphFor(PieceType type) {
        return switch (type) {
            case KING -> "♚";
            case QUEEN -> "♛";
            case ROOK -> "♜";
            case BISHOP -> "♝";
            case KNIGHT -> "♞";
            case PAWN -> "♟";
        };
    }
}
