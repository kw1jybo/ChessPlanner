package com.kw1jybo.chessplanner.chess;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

public final class Position {

    public static final String INITIAL_FEN = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";


    private final Map<Square, Piece> pieces;
    private final Side sideToMove;
    private final CastlingRights castlingRights;
    private final @Nullable Square enPassantTarget;
    private final int halfmoveClock;
    private final int fullmoveNumber;
    private @Nullable List<Move> legalMoves;

    private Position(
            Map<Square, Piece> pieces,
            Side sideToMove,
            CastlingRights castlingRights,
            @Nullable Square enPassantTarget,
            int halfmoveClock,
            int fullmoveNumber) {
        this.pieces = Map.copyOf(pieces);
        this.sideToMove = sideToMove;
        this.castlingRights = castlingRights;
        this.enPassantTarget = enPassantTarget;
        this.halfmoveClock = halfmoveClock;
        this.fullmoveNumber = fullmoveNumber;
    }

    public static Position initial() {
        return fromFen(INITIAL_FEN);
    }

    public static Position fromFen(String fen) {
        String[] fields = fen.trim().split("\\s+");
        if (fields.length < 4) {
            throw new IllegalArgumentException("FEN needs at least 4 fields: " + fen);
        }
        Map<Square, Piece> placed = parsePlacement(fields[0]);
        Side side =
                switch (fields[1]) {
                    case "w" -> Side.WHITE;
                    case "b" -> Side.BLACK;
                    default -> throw new IllegalArgumentException("Bad side to move: " + fields[1]);
                };
        Square enPassant = fields[3].equals("-") ? null : Square.parse(fields[3]);
        int halfmove = fields.length > 4 ? Integer.parseInt(fields[4]) : 0;
        int fullmove = fields.length > 5 ? Integer.parseInt(fields[5]) : 1;
        return new Position(placed, side, CastlingRights.fromFen(fields[2]), enPassant, halfmove, fullmove);
    }

    private static Map<Square, Piece> parsePlacement(String placement) {
        String[] ranks = placement.split("/");
        if (ranks.length != 8) {
            throw new IllegalArgumentException("FEN placement needs 8 ranks: " + placement);
        }
        Map<Square, Piece> placed = new HashMap<>();
        for (int i = 0; i < 8; i++) {
            int rank = 7 - i;
            int file = 0;
            for (char c : ranks[i].toCharArray()) {
                if (Character.isDigit(c)) {
                    file += c - '0';
                } else {
                    placed.put(Square.of(file, rank), Piece.fromFenChar(c));
                    file++;
                }
            }
            if (file != 8) {
                throw new IllegalArgumentException("FEN rank does not total 8 files: " + ranks[i]);
            }
        }
        return placed;
    }

    public Side sideToMove() {
        return sideToMove;
    }

    public CastlingRights castlingRights() {
        return castlingRights;
    }

    public Optional<Square> enPassantTarget() {
        return Optional.ofNullable(enPassantTarget);
    }

    public int fullmoveNumber() {
        return fullmoveNumber;
    }

    public Map<Square, Piece> pieces() {
        return pieces;
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    public List<Move> legalMoves() {
        List<Move> cached = legalMoves;
        if (cached == null) {
            cached = MoveGenerator.legalMoves(this);
            legalMoves = cached;
        }
        return cached;
    }

    public boolean isInCheck(Side side) {
        return pieces.entrySet().stream()
                .filter(e -> e.getValue().equals(new Piece(side, PieceType.KING)))
                .anyMatch(e -> isAttacked(e.getKey(), side.opposite()));
    }

    public boolean isCheck() {
        return isInCheck(sideToMove);
    }

    public boolean isCheckmate() {
        return isCheck() && legalMoves().isEmpty();
    }

    public boolean isStalemate() {
        return !isCheck() && legalMoves().isEmpty();
    }

    public boolean isAttacked(Square target, Side by) {
        return isAttackedByPawn(target, by)
                || isAttackedByJumper(target, by, PieceType.KNIGHT, Directions.KNIGHT_JUMPS)
                || isAttackedByJumper(target, by, PieceType.KING, Directions.KING_STEPS)
                || isAttackedAlongRays(target, by, PieceType.BISHOP, Directions.DIAGONALS)
                || isAttackedAlongRays(target, by, PieceType.ROOK, Directions.ORTHOGONALS);
    }

    private boolean isAttackedByPawn(Square target, Side by) {
        int fromRank = target.rank() - by.pawnDirection();
        for (int df = -1; df <= 1; df += 2) {
            int file = target.file() + df;
            if (Square.isValid(file, fromRank) && holds(Square.of(file, fromRank), by, PieceType.PAWN)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAttackedByJumper(Square target, Side by, PieceType type, int[][] offsets) {
        for (int[] offset : offsets) {
            int file = target.file() + offset[0];
            int rank = target.rank() + offset[1];
            if (Square.isValid(file, rank) && holds(Square.of(file, rank), by, type)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAttackedAlongRays(Square target, Side by, PieceType slider, int[][] directions) {
        for (int[] direction : directions) {
            int file = target.file() + direction[0];
            int rank = target.rank() + direction[1];
            while (Square.isValid(file, rank)) {
                Piece found = pieces.get(Square.of(file, rank));
                if (found != null) {
                    if (found.side() == by && (found.type() == slider || found.type() == PieceType.QUEEN)) {
                        return true;
                    }
                    break;
                }
                file += direction[0];
                rank += direction[1];
            }
        }
        return false;
    }

    private boolean holds(Square square, Side side, PieceType type) {
        return new Piece(side, type).equals(pieces.get(square));
    }

    // Assumes the move is legal; callers get moves from legalMoves().
    public Position apply(Move move) {
        Piece moving = pieces.get(move.from());
        if (moving == null) {
            throw new IllegalArgumentException("No piece on " + move.from());
        }
        Map<Square, Piece> next = new HashMap<>(pieces);
        next.remove(move.from());
        boolean capture = pieces.containsKey(move.to());
        Square newEnPassant = null;
        if (moving.type() == PieceType.PAWN) {
            if (!capture && move.from().file() != move.to().file()) {
                next.remove(Square.of(move.to().file(), move.from().rank()));
                capture = true;
            }
            if (Math.abs(move.to().rank() - move.from().rank()) == 2) {
                newEnPassant = Square.of(move.from().file(), (move.from().rank() + move.to().rank()) / 2);
            }
        }
        PieceType promotion = move.promotion();
        next.put(move.to(), promotion == null ? moving : new Piece(moving.side(), promotion));
        if (moving.type() == PieceType.KING && Math.abs(move.to().file() - move.from().file()) == 2) {
            moveCastlingRook(next, move);
        }
        boolean resetClock = capture || moving.type() == PieceType.PAWN;
        return new Position(
                next,
                sideToMove.opposite(),
                castlingRights.revoke(move.from()).revoke(move.to()),
                newEnPassant,
                resetClock ? 0 : halfmoveClock + 1,
                sideToMove == Side.BLACK ? fullmoveNumber + 1 : fullmoveNumber);
    }

    private static void moveCastlingRook(Map<Square, Piece> board, Move kingMove) {
        int rank = kingMove.from().rank();
        boolean kingSide = kingMove.to().file() > kingMove.from().file();
        Square rookFrom = Square.of(kingSide ? 7 : 0, rank);
        Square rookTo = Square.of(kingSide ? 5 : 3, rank);
        Piece rook = board.remove(rookFrom);
        if (rook != null) {
            board.put(rookTo, rook);
        }
    }

    public String fen() {
        StringBuilder text = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                Piece piece = pieces.get(Square.of(file, rank));
                if (piece == null) {
                    empty++;
                    continue;
                }
                if (empty > 0) {
                    text.append(empty);
                    empty = 0;
                }
                text.append(piece.fenChar());
            }
            if (empty > 0) {
                text.append(empty);
            }
            if (rank > 0) {
                text.append('/');
            }
        }
        return "%s %s %s %s %d %d"
                .formatted(
                        text,
                        sideToMove == Side.WHITE ? "w" : "b",
                        castlingRights.fen(),
                        enPassantTarget == null ? "-" : enPassantTarget.algebraic(),
                        halfmoveClock,
                        fullmoveNumber);
    }
}
