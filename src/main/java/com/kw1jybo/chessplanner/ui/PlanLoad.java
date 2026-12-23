package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.plan.PlanNode;

sealed interface PlanLoad {
    record Loaded(PlanNode root) implements PlanLoad {
    }

    // The message is safe to show: it never repeats file contents, paths or exception text.
    record Refused(String message) implements PlanLoad {
    }
}
