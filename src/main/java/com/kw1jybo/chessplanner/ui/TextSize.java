package com.kw1jybo.chessplanner.ui;

/** The size, in pixels, of the text in the move tree and the status bar. */
record TextSize(int pixels) {
    static final int SMALLEST = 10;
    static final int LARGEST = 28;
    private static final int STEP = 2;
    static final TextSize DEFAULT = new TextSize(12);

    /** A size outside the limits is moved to the nearest one. */
    TextSize {
        pixels = Math.clamp(pixels, SMALLEST, LARGEST);
    }

    TextSize larger() {
        return new TextSize(pixels + STEP);
    }

    TextSize smaller() {
        return new TextSize(pixels - STEP);
    }

    String style() {
        return "-fx-font-size: " + pixels + "px;";
    }
}
