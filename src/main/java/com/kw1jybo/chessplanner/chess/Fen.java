package com.kw1jybo.chessplanner.chess;

import java.util.regex.Pattern;

public final class Fen {
    private static final Pattern FEN_PATTERN = Pattern.compile(
            "^([rnbqkpRNBQKP1-8]{1,8}/){7}[rnbqkpRNBQKP1-8]{1,8}\\s" +
                    "[wb]\\s" +
                    "(-|(?=\\S)K?Q?k?q?)\\s" +
                    "(-|[a-h][36])\\s" +
                    "\\d+\\s" +
                    "[1-9]\\d*$");

    private Fen() {
    }

    public static String calculateFEN(Position position) {
        StringBuilder fen = new StringBuilder();
        for (int rank = 8; rank >= 1; rank--) {
            int emptyCount = 0;
            for (char file = 'a'; file <= 'h'; file++) {
                Square square = new Square(file, rank);
                Piece piece = position.board().getPiece(square).orElse(null);
                if (piece == null) {
                    emptyCount++;
                }
                else {
                    if (emptyCount > 0) {
                        fen.append(emptyCount);
                        emptyCount = 0;
                    }
                    fen.append(pieceToFENChar(piece));
                }
            }
            if (emptyCount > 0) {
                fen.append(emptyCount);
            }
            if (rank > 1) {
                fen.append('/');
            }
        }

        // color to move
        fen.append(' ').append(position.sideToMove() == ChessColor.WHITE ? "w " : "b ");

        // castling rights
        boolean noRights = true;
        if (position.castlingRights().whiteKingside()) {
            fen.append('K');
            noRights = false;
        }
        if (position.castlingRights().whiteQueenside()) {
            fen.append('Q');
            noRights = false;
        }
        if (position.castlingRights().blackKingside()) {
            fen.append('k');
            noRights = false;
        }
        if (position.castlingRights().blackQueenside()) {
            fen.append('q');
            noRights = false;
        }
        if (noRights) {
            fen.append('-');
        }
        fen.append(' ');

        // en passant square
        if (position.enPassantSquare() != null) {
            fen.append(position.enPassantSquare());
        }
        else {
            fen.append('-');
        }
        fen.append(' ');

        // halfmove clock
        fen.append(position.halfMoveClock()).append(' ');
        // fullmove number
        fen.append(position.fullMoveNumber());
        return fen.toString();
    }

    private static char pieceToFENChar(Piece piece) {
        char c = switch (piece.type()) {
            case PAWN -> 'p';
            case KNIGHT -> 'n';
            case BISHOP -> 'b';
            case ROOK -> 'r';
            case QUEEN -> 'q';
            case KING -> 'k';
        };
        return piece.color() == ChessColor.WHITE ? Character.toUpperCase(c) : c;
    }

    public static Position parseFEN(String fen) {
        if (!isValidFen(fen)) {
            throw new IllegalArgumentException("Invalid FEN string: " + fen);
        }

        Board board = new Board();
        String[] parts = fen.split("\\s+");

        // parse the board layout.
        String[] ranks = parts[0].split("/");
        for (int rankIndex = 0; rankIndex < ranks.length; rankIndex++) {
            String rankStr = ranks[rankIndex];
            int fileIndex = 0;
            for (char c : rankStr.toCharArray()) {
                if (Character.isDigit(c)) {
                    fileIndex += Character.getNumericValue(c);
                }
                else {
                    ChessColor color = Character.isUpperCase(c) ? ChessColor.WHITE : ChessColor.BLACK;
                    PieceType type = switch (Character.toLowerCase(c)) {
                        case 'p' -> PieceType.PAWN;
                        case 'n' -> PieceType.KNIGHT;
                        case 'b' -> PieceType.BISHOP;
                        case 'r' -> PieceType.ROOK;
                        case 'q' -> PieceType.QUEEN;
                        case 'k' -> PieceType.KING;
                        default -> throw new IllegalArgumentException("Invalid FEN character: " + c);
                    };
                    Square square = new Square((char) ('a' + fileIndex), 8 - rankIndex);
                    board.placePiece(square, new Piece(type, color));
                    fileIndex++;
                }
            }
        }

        // parse the side to move.
        ChessColor sideToMove = parts[1].equals("w") ? ChessColor.WHITE : ChessColor.BLACK;

        // parse castling rights.
        CastlingRights castlingRights = parseCastlingRights(parts[2]);

        // en passant square
        Square enPassantSquare = parts[3].equals("-") ? null
                : new Square(parts[3].charAt(0), Character.getNumericValue(parts[3].charAt(1)));

        // halfmove clock
        int halfMoveClock = Integer.parseInt(parts[4]);

        // fullmove number
        int fullMoveNumber = Integer.parseInt(parts[5]);

        return new Position(board, sideToMove, castlingRights, enPassantSquare, halfMoveClock, fullMoveNumber);
    }

    private static CastlingRights parseCastlingRights(String castlingPart) {
        if (castlingPart.equals("-")) {
            return new CastlingRights(false, false, false, false);
        }
        else {
            boolean whiteKingside = castlingPart.contains("K");
            boolean whiteQueenside = castlingPart.contains("Q");
            boolean blackKingside = castlingPart.contains("k");
            boolean blackQueenside = castlingPart.contains("q");
            return new CastlingRights(whiteKingside, whiteQueenside, blackKingside,
                    blackQueenside);
        }
    }

    private static boolean isValidFen(String fen) {
        if (fen == null || !FEN_PATTERN.matcher(fen).matches()) {
            return false;
        }

        // Verify each of the 8 ranks sums to exactly 8 squares
        String boardPart = fen.split("\\s+")[0];
        String[] ranks = boardPart.split("/");

        for (String rank : ranks) {
            int squareCount = 0;
            boolean lastWasDigit = false;

            for (char c : rank.toCharArray()) {
                if (Character.isDigit(c)) {
                    // Reject consecutive digits like "33" (must be "6")
                    if (lastWasDigit) {
                        return false;
                    }
                    squareCount += Character.getNumericValue(c);
                    lastWasDigit = true;
                }
                else {
                    squareCount++;
                    lastWasDigit = false;
                }
            }

            if (squareCount != 8) {
                return false;
            }
        }

        return true;
    }
}
