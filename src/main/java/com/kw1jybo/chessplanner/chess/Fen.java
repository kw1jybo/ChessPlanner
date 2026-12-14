package com.kw1jybo.chessplanner.chess;

public final class Fen {
    private Fen() {
    }

    public static String calculateFEN(Board board) {
        StringBuilder fen = new StringBuilder();
        for (int rank = 8; rank >= 1; rank--) {
            int emptyCount = 0;
            for (char file = 'a'; file <= 'h'; file++) {
                Square square = new Square(file, rank);
                Piece piece = board.getPiece(square).orElse(null);
                if (piece == null) {
                    emptyCount++;
                } else {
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

        // need to do castling rights, en passant, halfmove clock, fullmove number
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

    public static Board parseFEN(String fen) {
        // should validate the FEN string, but for now just assume it's valid

        Board board = new Board();
        String[] parts = fen.split(" ");
        String[] ranks = parts[0].split("/");
        for (int rankIndex = 0; rankIndex < ranks.length; rankIndex++) {
            String rankStr = ranks[rankIndex];
            int fileIndex = 0;
            for (char c : rankStr.toCharArray()) {
                if (Character.isDigit(c)) {
                    fileIndex += Character.getNumericValue(c);
                } else {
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
        return board;
    }
}
