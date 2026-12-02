package com.cardchess;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Card Chess");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(Main.class, args);
    }
}
