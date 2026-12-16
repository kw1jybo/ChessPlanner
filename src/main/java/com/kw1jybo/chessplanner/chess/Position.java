package com.kw1jybo.chessplanner.chess;

// enPassant square will be null if there is no en passant square
public record Position(Board board, ChessColor sideToMove, CastlingRights castlingRights, Square enPassantSquare,
        int halfMoveClock, int fullMoveNumber) {
}
