package com.kw1jybo.chessplanner.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class ChessPlannerApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Chess Planner");
        stage.setScene(new Scene(new PlannerPane(), 1120, 740));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
