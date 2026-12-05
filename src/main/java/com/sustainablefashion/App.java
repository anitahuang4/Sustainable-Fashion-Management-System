package com.sustainablefashion;

import com.sustainablefashion.controller.BrowseListingsController;
import com.sustainablefashion.controller.ListingController;
import com.sustainablefashion.controller.LoginController;
import com.sustainablefashion.controller.OrderController;
import com.sustainablefashion.controller.PaymentController;
import com.sustainablefashion.controller.RentalController;
import com.sustainablefashion.controller.ReturnController;
import com.sustainablefashion.controller.ReviewController;
import com.sustainablefashion.model.User;
import com.sustainablefashion.session.UserSession;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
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

        // Creates the controllers for each application feature.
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

        ReviewController reviewController =
                new ReviewController();

        PaymentController paymentController =
                new PaymentController();

        // Creates the Listings tab.
        Tab listingsTab = new Tab(
                "Listings",
                listingController.getView()
        );

        // Creates the Browse tab.
        Tab browseListingsTab = new Tab(
                "Browse",
                browseListingsController.getView()
        );

        // Creates the Orders tab.
        Tab ordersTab = new Tab(
                "Orders",
                orderController.getView()
        );

        // Creates the Rentals tab.
        Tab rentalsTab = new Tab(
                "Rentals",
                rentalController.getView()
        );

        // Creates the Returns tab.
        Tab returnsTab = new Tab(
                "Returns",
                returnController.getView()
        );

        // Creates the Reviews tab.
        Tab reviewsTab = new Tab(
                "Reviews",
                reviewController.getView()
        );

        // Creates the Payments tab.
        Tab paymentsTab = new Tab(
                "Payments",
                paymentController.getView()
        );

        // Prevents users from closing the application tabs.
        listingsTab.setClosable(false);
        browseListingsTab.setClosable(false);
        ordersTab.setClosable(false);
        rentalsTab.setClosable(false);
        returnsTab.setClosable(false);
        reviewsTab.setClosable(false);
        paymentsTab.setClosable(false);

        // Adds all application tabs to the tab pane.
        TabPane tabPane = new TabPane(
                listingsTab,
                browseListingsTab,
                ordersTab,
                rentalsTab,
                returnsTab,
                reviewsTab,
                paymentsTab
        );

        // Displays the current user's email after login.
        Label userLabel = new Label();

        // Button used to open the login screen or log out.
        Button loginButton = new Button("Login");

        // Creates the top navigation bar.
        HBox topBar = new HBox(
                10,
                userLabel,
                loginButton
        );

        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(10));

        // Creates the main application layout.
        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        /*
         * Controls the Login, Back, and Logout actions.
         *
         * Since passwords are not being implemented, the login
         * screen identifies the user by email address.
         */
        loginButton.setOnAction(event -> {

            // Opens the login screen.
            if ("Login".equals(loginButton.getText())) {

                LoginController loginController =
                        new LoginController(() -> {

                            User currentUser =
                                    UserSession.getCurrentUser();

                            if (currentUser != null) {
                                userLabel.setText(
                                        currentUser.getEmail()
                                );
                            }

                            loginButton.setText("Logout");
                            root.setCenter(tabPane);
                        });

                root.setCenter(loginController.getView());
                loginButton.setText("Back");

            // Returns from the login screen to the main application.
            } else if ("Back".equals(loginButton.getText())) {

                root.setCenter(tabPane);
                loginButton.setText("Login");

            // Logs out the current user.
            } else if ("Logout".equals(loginButton.getText())) {

                UserSession.logout();

                userLabel.setText("");
                loginButton.setText("Login");
                root.setCenter(tabPane);
            }
        });

        // Creates the application scene.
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