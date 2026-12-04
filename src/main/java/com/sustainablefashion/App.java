package com.sustainablefashion;

import com.sustainablefashion.controller.BrowseListingsController;
import com.sustainablefashion.controller.ListingController;
import com.sustainablefashion.controller.OrderController;
import com.sustainablefashion.controller.RentalController;
import com.sustainablefashion.controller.ReturnController;
import com.sustainablefashion.model.User;
import com.sustainablefashion.session.UserSession;
import com.sustainablefashion.controller.LoginController;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;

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

        BrowseListingsController browseListingsController =
                new BrowseListingsController();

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

        Tab browseListingsTab = new Tab(
                "Browse",
                browseListingsController.getView()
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
        browseListingsTab.setClosable(false);
        ordersTab.setClosable(false);
        rentalsTab.setClosable(false);
        returnsTab.setClosable(false);

        TabPane tabPane = new TabPane(
                listingsTab,
                browseListingsTab,
                ordersTab,
                rentalsTab,
                returnsTab
        );

        Label userLabel = new Label();
        Button loginButton = new Button("Login");
        
        HBox topBar = new HBox(10, userLabel, loginButton);
        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(10));

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        loginButton.setOnAction(event -> {
                if ("Login".equals(loginButton.getText())) {

                        LoginController loginController =
                                new LoginController(() -> {
                                        User currentUser = UserSession.getCurrentUser();
                                
                                        userLabel.setText(currentUser.getEmail());
                                        loginButton.setText("Logout");
                                        root.setCenter(tabPane);
                                });
                        root.setCenter(loginController.getView());
                        loginButton.setText("Back");

                } else if ("Back".equals(loginButton.getText())) {
                        root.setCenter(tabPane);
                        loginButton.setText("Login");
                } else if ("Logout".equals(loginButton.getText())) {
                        UserSession.logout();

                        userLabel.setText("");
                        loginButton.setText("Login");
                        root.setCenter(tabPane);
                }
        });

        Scene scene = new Scene(root, 1100, 700);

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