package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.chess.Move;
import com.kw1jybo.chessplanner.chess.Piece;
import com.kw1jybo.chessplanner.chess.PieceType;
import com.kw1jybo.chessplanner.chess.Position;
import com.kw1jybo.chessplanner.chess.Side;
import com.kw1jybo.chessplanner.chess.Square;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import org.jspecify.annotations.Nullable;

final class BoardView extends Pane {

    private static final Color LIGHT = Color.web("#f0d9b5");
    private static final Color DARK = Color.web("#b58863");
    private static final Color LIGHT_HIGHLIGHT = Color.web("#cdd26a");
    private static final Color DARK_HIGHLIGHT = Color.web("#aaa23a");
    private static final String TEXT_PRESENTATION = "︎";

    private final Rectangle[][] tiles = new Rectangle[8][8];
    private final Text[][] glyphs = new Text[8][8];
    private final Text[] rankLabels = new Text[8];
    private final Text[] fileLabels = new Text[8];
    private Position position = Position.initial();
    private @Nullable Move lastMove;
    private boolean flipped;

    BoardView() {
        setMinSize(320, 320);
        setPrefSize(640, 640);
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                tiles[file][rank] = new Rectangle();
                glyphs[file][rank] = new Text();
                glyphs[file][rank].setMouseTransparent(true);
                getChildren().add(tiles[file][rank]);
            }
        }
        for (int i = 0; i < 8; i++) {
            rankLabels[i] = coordinateLabel(String.valueOf(i + 1));
            fileLabels[i] = coordinateLabel(String.valueOf((char) ('a' + i)));
        }
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                getChildren().add(glyphs[file][rank]);
            }
        }
        getChildren().addAll(rankLabels);
        getChildren().addAll(fileLabels);
        refresh();
    }

    void show(Position newPosition, @Nullable Move newLastMove) {
        position = newPosition;
        lastMove = newLastMove;
        refresh();
        requestLayout();
    }

    void setFlipped(boolean newFlipped) {
        flipped = newFlipped;
        refresh();
        requestLayout();
    }

    private static Text coordinateLabel(String value) {
        Text label = new Text(value);
        label.setMouseTransparent(true);
        return label;
    }

    private void refresh() {
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                Square square = Square.of(file, rank);
                tiles[file][rank].setFill(tileColor(square));
                applyGlyph(glyphs[file][rank], position.pieceAt(square).orElse(null));
            }
        }
    }

    private Color tileColor(Square square) {
        boolean light = (square.file() + square.rank()) % 2 == 1;
        Move move = lastMove;
        boolean highlighted = move != null && (square.equals(move.from()) || square.equals(move.to()));
        if (highlighted) {
            return light ? LIGHT_HIGHLIGHT : DARK_HIGHLIGHT;
        }
        return light ? LIGHT : DARK;
    }

    private static void applyGlyph(Text text, @Nullable Piece piece) {
        if (piece == null) {
            text.setText("");
            return;
        }
        text.setText(glyphFor(piece.type()) + TEXT_PRESENTATION);
        boolean white = piece.side() == Side.WHITE;
        text.setFill(white ? Color.WHITE : Color.web("#1c1c1c"));
        text.setStroke(white ? Color.web("#2b2b2b") : Color.web("#1c1c1c"));
        text.setStrokeWidth(white ? 0.8 : 0.3);
    }

    // Filled glyphs for both sides so the fill colour carries the side.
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

    @Override
    protected void layoutChildren() {
        double size = Math.min(getWidth(), getHeight());
        double cell = size / 8;
        double originX = (getWidth() - size) / 2;
        double originY = (getHeight() - size) / 2;
        Font pieceFont = Font.font("Segoe UI Symbol", cell * 0.78);
        Font labelFont = Font.font("System", FontWeight.BOLD, Math.max(9, cell * 0.16));
        for (int file = 0; file < 8; file++) {
            for (int rank = 0; rank < 8; rank++) {
                double x = originX + column(file) * cell;
                double y = originY + row(rank) * cell;
                Rectangle tile = tiles[file][rank];
                tile.setX(x);
                tile.setY(y);
                tile.setWidth(cell);
                tile.setHeight(cell);
                Text glyph = glyphs[file][rank];
                glyph.setFont(pieceFont);
                double glyphWidth = glyph.getLayoutBounds().getWidth();
                glyph.setX(x + (cell - glyphWidth) / 2);
                glyph.setY(y + cell * 0.78);
            }
        }
        layoutCoordinates(originX, originY, cell, labelFont);
    }

    private void layoutCoordinates(double originX, double originY, double cell, Font font) {
        int leftFile = flipped ? 7 : 0;
        int bottomRank = flipped ? 7 : 0;
        for (int i = 0; i < 8; i++) {
            Text rankLabel = rankLabels[i];
            rankLabel.setFont(font);
            rankLabel.setFill(coordinateColor(leftFile, i));
            rankLabel.setX(originX + cell * 0.05);
            rankLabel.setY(originY + row(i) * cell + cell * 0.2);
            Text fileLabel = fileLabels[i];
            fileLabel.setFont(font);
            fileLabel.setFill(coordinateColor(i, bottomRank));
            fileLabel.setX(originX + column(i) * cell + cell * 0.82);
            fileLabel.setY(originY + cell * 8 - cell * 0.05);
        }
    }

    private static Color coordinateColor(int file, int rank) {
        return (file + rank) % 2 == 1 ? DARK : LIGHT;
    }

    private int column(int file) {
        return flipped ? 7 - file : file;
    }

    private int row(int rank) {
        return flipped ? rank : 7 - rank;
    }
}
