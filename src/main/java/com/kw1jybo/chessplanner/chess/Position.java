package com.kw1jybo.chessplanner.chess;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// enPassant square will be null if there is no en passant square
public record Position(Board board, ChessColor sideToMove, CastlingRights castlingRights, Square enPassantSquare,
        int halfMoveClock, int fullMoveNumber) {

    private static final List<PieceType> PROMOTION_TYPES = List.of(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP,
            PieceType.KNIGHT);

    public List<Move> legalMoves() {
        List<Move> legalMoves = new ArrayList<>();
        for (Map.Entry<Square, Piece> entry : board.getPieces().entrySet()) {
            Square from = entry.getKey();
            Piece piece = entry.getValue();
            if (piece.color() != sideToMove) {
                continue;
            }

            if (piece.type() == PieceType.PAWN) {
                legalMoves.addAll(processPawnMoves(from, piece));
                continue;
            }

            for (Square to : board.getPotentialMoves(from)) {
                boolean isCapture = board.getPiece(to).isPresent();
                Move move = new Move(piece, from, to, isCapture, null);
                if (leavesKingInCheck(move)) {
                    continue;
                }

                legalMoves.add(move);
            }
        }
        addCastlingMoves(legalMoves);
        return legalMoves;
    }

    private List<Move> processPawnMoves(Square from, Piece pawn) {
        List<Square> targets = new ArrayList<>(board.getPotentialMoves(from));
        if (canCaptureEnPassant(from, pawn)) {
            targets.add(enPassantSquare);
        }

        List<Move> moves = new ArrayList<>();
        for (Square to : targets) {
            boolean isCapture = from.file() != to.file(); // pawns only change file to capture
            Move move = new Move(pawn, from, to, isCapture, null);
            if (leavesKingInCheck(move)) {
                continue;
            }
            if (to.rank() == 8 || to.rank() == 1) {
                for (PieceType type : PROMOTION_TYPES) {
                    moves.add(new Move(pawn, from, to, isCapture, type));
                }
            }
            else {
                moves.add(move);
            }
        }
        return moves;
    }

    private boolean canCaptureEnPassant(Square from, Piece pawn) {
        if (enPassantSquare == null) {
            return false;
        }
        int direction = pawn.color() == ChessColor.WHITE ? 1 : -1;
        return enPassantSquare.rank() == from.rank() + direction
                && Math.abs(enPassantSquare.file() - from.file()) == 1;
    }

    private boolean leavesKingInCheck(Move move) {
        return afterMove(move).board().isInCheck(sideToMove);
    }

    private void addCastlingMoves(List<Move> moves) {
        int rank = sideToMove == ChessColor.WHITE ? 1 : 8;
        if (castlingRights.canCastleKingside(sideToMove)
                && areEmpty(rank, 'f', 'g')
                && areSafe(rank, 'e', 'f', 'g')) {
            moves.add(castle(rank, 'g'));
        }
        if (castlingRights.canCastleQueenside(sideToMove)
                && areEmpty(rank, 'b', 'c', 'd')
                && areSafe(rank, 'c', 'd', 'e')) {
            moves.add(castle(rank, 'c'));
        }
    }

    private boolean areEmpty(int rank, char... files) {
        for (char file : files) {
            if (board.getPiece(new Square(file, rank)).isPresent()) {
                return false;
            }
        }
        return true;
    }

    private boolean areSafe(int rank, char... files) {
        for (char file : files) {
            if (board.isSquareAttacked(new Square(file, rank), sideToMove.opposite())) {
                return false;
            }
        }
        return true;
    }

    private Move castle(int rank, char kingFile) {
        Piece king = new Piece(PieceType.KING, sideToMove);
        return new Move(king, new Square('e', rank), new Square(kingFile, rank), false, null);
    }

    public GameStatus status() {
        if(legalMoves().isEmpty()) {
            return board.isInCheck(sideToMove) ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return halfMoveClock >= 100 ? GameStatus.FIFTY_MOVE_DRAW : GameStatus.IN_PROGRESS;
    }

    public Position afterMove(Move move) {
        Board nextBoard = new Board(board);
        nextBoard.removePiece(move.from());
        Piece arriving = move.promotionType() == null ? move.piece()
                : new Piece(move.promotionType(), move.piece().color());
        nextBoard.placePiece(move.to(), arriving); // this will also remove the captured piece.

        // castling.
        checkForAndDoCastling(move, nextBoard);

        boolean isPawn = move.piece().type() == PieceType.PAWN;
        if (isPawn && move.to().equals(enPassantSquare)) {
            nextBoard.removePiece(new Square(move.to().file(), move.from().rank()));
        }

        // en passant target.
        Square enPassant = calculateEnPassant(isPawn, move);

        CastlingRights newCastle = castlingRights.afterMove(move.from(), move.to());
        int halfClock = isPawn || move.isCapture() ? 0 : halfMoveClock + 1;
        int moveNumber = sideToMove == ChessColor.BLACK ? fullMoveNumber + 1 : fullMoveNumber;
        return new Position(nextBoard, sideToMove.opposite(), newCastle, enPassant, halfClock, moveNumber);
    }

    private void checkForAndDoCastling(Move move, Board nextBoard) {
        boolean isCastle = move.piece().type() == PieceType.KING
                && Math.abs(move.to().file() - move.from().file()) == 2;
        if (isCastle) {
            int kingRank = move.to().rank();
            // king has already been moved....
            if (move.to().file() == 'g') {
                // O-O, move h rook to f
                nextBoard.removePiece(new Square('h', kingRank));
                nextBoard.placePiece(new Square('f', kingRank), new Piece(PieceType.ROOK, sideToMove));
            }
            else if (move.to().file() == 'c') {
                // O-O-O, move a rook to d
                nextBoard.removePiece(new Square('a', kingRank));
                nextBoard.placePiece(new Square('d', kingRank), new Piece(PieceType.ROOK, sideToMove));
            }
        }
    }

    private Square calculateEnPassant(boolean isPawn, Move move) {
        if (isPawn && Math.abs(move.from().rank() - move.to().rank()) == 2) {
            return new Square(move.from().file(),
                    move.from().rank() + ((sideToMove == ChessColor.WHITE) ? +1 : -1));
        }
        return null;
    }
}
