package com.sustainablefashion;

import com.sustainablefashion.database.DatabaseConnection;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.sql.Connection;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        String message;

        try (Connection connection = DatabaseConnection.getConnection()) {
            message = "Database connection successful!";
            System.out.println(message);
        } catch (Exception exception) {
            message = "Database connection failed:\n"
                    + exception.getMessage();
            exception.printStackTrace();
        }

        Label label = new Label(message);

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