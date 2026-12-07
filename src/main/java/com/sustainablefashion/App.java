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

    private BorderPane root;
    private HBox topBar;
    private Label userLabel;
    private Button loginButton;

    /**
     * Creates the application window.
     *
     * @param stage the main JavaFX window
     */
    @Override
    public void start(Stage stage) {

        root = new BorderPane();

        // Creates the top bar but keeps it hidden until login.
        createTopBar();
        root.setTop(null);

        // Displays the login screen first.
        showLoginScreen();

        Scene scene = new Scene(root, 1150, 750);

        if (getClass().getResource("/styles.css") != null) {
            scene.getStylesheets().add(
                    getClass()
                            .getResource("/styles.css")
                            .toExternalForm()
            );
        }

        stage.setTitle(
                "Sustainable Fashion Management System"
        );

        stage.setScene(scene);
        stage.show();
    }

    /**
     * Creates the top navigation bar used after login.
     */
    private void createTopBar() {
        Label applicationTitle =
                new Label("Sustainable Fashion Management System");

        applicationTitle.setStyle(
                "-fx-font-size: 18px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: white;"
        );

        userLabel = new Label();

        userLabel.setStyle(
                "-fx-text-fill: white;"
        );

        loginButton = new Button("Login");

        topBar = new HBox(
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

        loginButton.setOnAction(event -> {
            if ("Logout".equals(loginButton.getText())) {
                logout();
            }
        });
    }

    /**
     * Displays the login page.
     */
    private void showLoginScreen() {
        LoginController loginController =
                new LoginController(this::handleLoginSuccess);

        // Hides the top bar while the user is logging in.
        root.setTop(null);

        root.setCenter(loginController.getView());
        loginButton.setText("Login");
    }

    /**
     * Displays the application tabs after a successful login.
     */
    private void handleLoginSuccess() {
        User currentUser =
                UserSession.getCurrentUser();

        if (currentUser != null) {
            userLabel.setText(
                    "Logged in as: " + currentUser.getEmail()
            );
        }

        // Shows the top bar after login.
        root.setTop(topBar);

        loginButton.setText("Logout");
        root.setCenter(createTabPane());
    }

    /**
     * Logs out the current user and returns to the login screen.
     */
    private void logout() {
        UserSession.logout();
        userLabel.setText("");
        showLoginScreen();
    }

    /**
     * Creates all application tabs.
     *
     * @return the application tab pane
     */
    private TabPane createTabPane() {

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

        browseListingsTab.setOnSelectionChanged(event -> {
                if (browseListingsTab.isSelected()) {
                        browseListingsController.loadListings();
                }
        });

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

        // Prevents users from closing the application tabs.
        listingsTab.setClosable(false);
        browseListingsTab.setClosable(false);
        ordersTab.setClosable(false);
        rentalsTab.setClosable(false);
        returnsTab.setClosable(false);
        reviewsTab.setClosable(false);
        paymentsTab.setClosable(false);

        return new TabPane(
                listingsTab,
                browseListingsTab,
                ordersTab,
                rentalsTab,
                returnsTab,
                reviewsTab,
                paymentsTab
        );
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