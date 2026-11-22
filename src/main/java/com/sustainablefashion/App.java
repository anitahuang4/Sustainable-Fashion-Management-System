package com.sustainablefashion;

import com.sustainablefashion.controller.ListingController;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        ListingController listingController =
                new ListingController();

        Scene scene = new Scene(
                listingController.getView(),
                1000,
                650
        );

        stage.setTitle("Sustainable Fashion Management System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}