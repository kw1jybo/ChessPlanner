package com.kw1jybo.chessplanner.ui;

/**
 * How far the move tree indents its rows. Every ply is a level, so indenting all of them would push a
 * game's later moves off the right edge. Only the levels near the current one are indented.
 */
final class TreeIndent {
    static final int LEVELS_SHOWN = 8;

    private TreeIndent() {
    }

    /** The number of shallow levels drawn flush left while the user is at {@code currentLevel}. */
    static int flatLevels(int currentLevel) {
        return Math.max(0, currentLevel - LEVELS_SHOWN);
    }

    /** The indent per level, in ems, for a row at {@code level}. The tree multiplies it by the level. */
    static double emsPerLevel(int level, int flatLevels) {
        return level <= 0 ? 0 : (double) Math.max(0, level - flatLevels) / level;
    }
}
