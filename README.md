# ChessPlanner

A learning project: plan chess moves as a tree.

- Board on the left; move tree on the right.
- The first level of the tree is every legal move in the current position. Expand a move to see the opponent's replies, expand a reply to see your next options, and so on.
- Selecting any node shows that position on the board.
- Right-click a move: **Prune** (greyed and struck through, can't be expanded), **Restore**, or **Play this move** (makes it the new start position, keeping its subtree).
- Load any position from a FEN; flip the board.

Not yet implemented: draws by repetition, 50-move rule and insufficient material.

## Run

Requires JDK 25.

```
./gradlew run
./gradlew test
```
