package com.kw1jybo.chessplanner.chess;

// enPassant square will be null if there is no en passant square
public record Position(Board board, ChessColor sideToMove, CastlingRights castlingRights, Square enPassantSquare,
        int halfMoveClock, int fullMoveNumber) {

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
