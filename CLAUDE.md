# ChessPlanner

Java / JavaFX app for planning chess lines: a board on the left, and on the right a lazy tree of legal moves
(my move -> opponent replies -> ...). Any move can be pruned (greyed, struck through, not expandable) via right-click.


Issue prefix: `CP` (kw1jybo/ChessPlanner).

## Layout
- `chess/` - own rules engine (Position, MoveGenerator, SanFormatter). Validated by perft tests.
- `plan/` - `PlanNode`, the lazy move tree with pruning. No UI dependencies.
- `ui/` - JavaFX only (BoardView, PlanTreeItem/PlanTreeCell, PlannerPane).

## Commands (JDK 25 required; set JAVA_HOME if not on PATH)
- Test: `./gradlew test`
- Run: `./gradlew run`

## Java formatting

This overrides the Google Java Format rule in the shared Java rules.

- `else`, `catch` and `finally` go on their own line, not after the closing `}`.
- The formatter profile is `config/java-formatter.xml` (Eclipse format). If a format check is added to the build, use this file.

## Mutation Testing Branch Isolation

**This rule applies with NO EXCEPTIONS.**

If any work involves running a mutation testing tool (Stryker, PIT, or equivalent), that work MUST be done on a branch that will not affect `master` or the current working branch:

- **If you are on `master`**: create a new branch for the mutation work before running the tool.
- **If you are on a feature branch**: branch off that feature branch, do the mutation work on that subbranch, then merge the subbranch back when complete.

Never run mutation testing on `master` or on a branch intended to accumulate feature work.

## Language rules (shared)

The language rules live once, in `C:\Code\.claude\lang\`, and this repo imports only the ones it uses. Do not copy them here, and do not use symlinks (Windows checks them out as plain text).

@../.claude/lang/common.md
@../.claude/lang/java.md
