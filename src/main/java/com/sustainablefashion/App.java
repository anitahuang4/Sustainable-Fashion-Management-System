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
import javafx.scene.layout.VBox;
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

        Tab reviewsTab = new Tab(
                "Reviews",
                reviewController.getView()
        );

        Tab paymentsTab = new Tab(
                "Payments",
                paymentController.getView()
        );

        // Prevents users from closing application tabs.
        listingsTab.setClosable(false);
        browseListingsTab.setClosable(false);
        ordersTab.setClosable(false);
        rentalsTab.setClosable(false);
        returnsTab.setClosable(false);
        reviewsTab.setClosable(false);
        paymentsTab.setClosable(false);

        TabPane tabPane = new TabPane(
                listingsTab,
                browseListingsTab,
                ordersTab,
                rentalsTab,
                returnsTab,
                reviewsTab,
                paymentsTab
        );

        Label applicationTitle =
                new Label("Sustainable Fashion Management System");
        applicationTitle.getStyleClass().add("application-title");

        Label userLabel = new Label();

        Button loginButton = new Button("Login");

        HBox topBar = new HBox(
                15,
                applicationTitle,
                userLabel,
                loginButton
        );

        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.setPadding(new Insets(12, 18, 12, 18));
        topBar.setStyle(
                "-fx-background-color: #214d3b;"
        );

        applicationTitle.setStyle(
                "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: white;"
        );

        userLabel.setStyle(
                "-fx-text-fill: white;"
        );

        BorderPane root = new BorderPane();
        root.setTop(topBar);
        root.setCenter(tabPane);

        loginButton.setOnAction(event -> {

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

        Scene scene = new Scene(root, 1150, 750);

        // Loads the global JavaFX stylesheet.
        scene.getStylesheets().add(
                getClass()
                        .getResource("/styles.css")
                        .toExternalForm()
        );

        stage.setTitle(
                "Sustainable Fashion Management System"
        );

        stage.setScene(scene);
        stage.show();
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args application arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}