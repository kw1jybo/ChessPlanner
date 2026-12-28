# ChessPlanner implementation plan

Each step builds on the ones above it. Finish a step, with tests, before starting the next.

## Done

- `Square`, `MoveOffset`, `ChessColor`, `Piece`, `PieceType`
- `Board`: placing pieces, finding kings, potential moves (they ignore check)
- `Fen`: reads and writes the piece placement field only
- Tests for all of the above

## Tidy up first

- [x] Move `CastlingRights.java` from `src/test/java` to `src/main/java` (same package folder)
- [x] Commit the work on `clean-slate`

## Rules engine (`chess/`)

- [x] **1. Attacks and check.** `Board.isAttacked(Square, ChessColor attacker)` and `Board.isInCheck(ChessColor)`.
  Pawns attack only their two forward diagonals, so don't use their potential moves.
- [x] **2. Board copy.** A way to copy a `Board`, so trying a move never changes the original.
- [x] **3. `Move`.** A record: from, to, promotion piece (`null` unless promoting).
- [x] **4. `Position`.** A record: board, side to move, castling rights, en passant square,
  half-move clock, full move number. `CastlingRights` can currently be changed in place, so either
  make it a record or copy it along with the board.
- [x] **5. Full FEN.** Read and write all six fields as a `Position`. Reject a wrong number of ranks or
  squares, then remove `@Disabled` in `FenTest`.
- [x] **6. Make a move.** `Position` + `Move` gives a new `Position`:
  - switch sides
  - half-move clock: reset on a pawn move or capture, otherwise add 1
  - full move number: add 1 after Black moves
  - en passant square: set after a two-square pawn push, otherwise clear
  - castling rights: turn off when a move starts or ends on a king or rook home square
  - special cases: en passant capture, promotion, moving the rook when castling
- [x] **7. Legal moves.** Make each potential move, and drop it if the mover is left in check.
- [x] **8. Special moves.** Generate en passant, promotion (four choices) and castling.
  Castling needs empty squares between, and a king that is not in check and does not cross or land on
  an attacked square.
- [x] **9. Perft test.** Count all move sequences from the start position. This catches most rule bugs.

  | Depth | Expected |
  |---|---|
  | 1 | 20 |
  | 2 | 400 |
  | 3 | 8,902 |
  | 4 | 197,281 |

- [x] **10. Game end and notation.** Checkmate, stalemate, the 50-move rule, and move names such as `Nf3`
  for the tree.

## Planning tree (`plan/`)

- [x] **11. `PlanNode`.** A position, the move that led to it, and children created only when first asked for.
- [x] **12. Pruning.** A node can be pruned and restored. A pruned node does not expand.

## User interface (`ui/`, JavaFX)

- [x] **13. `ChessPlannerApp`.** An empty window. `./gradlew run` fails until this class exists.
- [x] **14. Board view** on the left.
- [x] **15. Move tree** on the right, filled lazily from `PlanNode`.
- [x] **16. Right-click to prune**, shown greyed and struck through.

## Positions and files

- [x] **17. Import and export FEN** ([#14](https://github.com/kw1jybo/ChessPlanner/issues/14)). Copy the FEN of
  the selected position, and start a new plan from a pasted FEN. Reject bad input, including a missing or
  extra king, with a short message.
- [x] **18. Save and reload a plan** ([#15](https://github.com/kw1jybo/ChessPlanner/issues/15)). Store the starting
  FEN and the pruned lines in a small versioned text file, and open it again. Needs step 17.
- [x] **19. Focus a line** ([#16](https://github.com/kw1jybo/ChessPlanner/issues/16)). Right-click to focus a move,
  shown with a dot, with the path to it in bold. Saved with the plan.
- [x] **20. Flip the board** ([#19](https://github.com/kw1jybo/ChessPlanner/issues/19)). View a plan from Black's side.
- [x] **21. Text size** ([#23](https://github.com/kw1jybo/ChessPlanner/issues/23)). Make the move tree and status bar
  text larger or smaller, and remember the size.
- [x] **22. Deep lines** ([#25](https://github.com/kw1jybo/ChessPlanner/issues/25)). Indent only the levels near the
  current move, so a long line stays on screen.

## Not planned

- Threefold repetition and other draw rules that need the game history
