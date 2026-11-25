package com.sustainablefashion;

import com.sustainablefashion.controller.ListingController;
import com.sustainablefashion.controller.OrderController;
import com.sustainablefashion.controller.RentalController;
import com.sustainablefashion.controller.ReturnController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * Main JavaFX application for the Sustainable Fashion system.
 */
public class App extends Application {

    /**
     * Creates the application window and navigation tabs.
     *
     * @param stage the main JavaFX window
     */
    @Override
    public void start(Stage stage) {
        ListingController listingController =
                new ListingController();

        OrderController orderController =
                new OrderController();

        RentalController rentalController =
                new RentalController();

        ReturnController returnController =
                new ReturnController();

        Tab listingsTab = new Tab(
                "Listings",
                listingController.getView()
        );

        Tab ordersTab = new Tab(
                "Orders",
                orderController.getView()
        );

        Tab rentalsTab = new Tab(
                "Rentals",
                rentalController.getView()
        );

        Tab returnsTab = new Tab(
                "Returns",
                returnController.getView()
        );

        // Prevents users from closing the application tabs.
        listingsTab.setClosable(false);
        ordersTab.setClosable(false);
        rentalsTab.setClosable(false);
        returnsTab.setClosable(false);

        TabPane tabPane = new TabPane(
                listingsTab,
                ordersTab,
                rentalsTab,
                returnsTab
        );

        Scene scene = new Scene(tabPane, 1100, 700);

        stage.setTitle(
                "Sustainable Fashion Management System"
        );
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}