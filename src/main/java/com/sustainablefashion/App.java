package com.sustainablefashion;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        Label label = new Label("Sustainable Fashion");

        StackPane root = new StackPane(label);

        Scene scene = new Scene(root, 800, 600);

        stage.setTitle("Sustainable Fashion");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}