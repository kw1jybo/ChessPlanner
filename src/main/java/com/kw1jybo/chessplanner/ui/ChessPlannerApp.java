package com.kw1jybo.chessplanner.ui;

import com.kw1jybo.chessplanner.chess.Fen;
import com.kw1jybo.chessplanner.plan.PlanNode;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class ChessPlannerApp extends Application {
    private static final String START_POSITION = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    @Override
    public void start(Stage stage) {
        PlanNode root = PlanNode.root(Fen.parseFEN(START_POSITION));
        stage.setTitle("Chess Planner");
        stage.setScene(new Scene(new PlannerPane(root), 900, 600));
        stage.show();
    }
}
