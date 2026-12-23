package com.kw1jybo.chessplanner.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public final class ChessPlannerApp extends Application {
    @Override
    public void start(Stage stage) {
        PlannerPane pane = new PlannerPane();
        stage.titleProperty().bind(pane.titleProperty());
        stage.setOnCloseRequest(event -> {
            if (!pane.confirmDiscarding()) {
                event.consume();
            }
        });
        stage.setScene(new Scene(pane, 900, 600));
        stage.show();
    }
}
