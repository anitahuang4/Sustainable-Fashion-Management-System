package com.sustainablefashion.controller;

import com.sustainablefashion.model.User;
import com.sustainablefashion.service.UserService;
import com.sustainablefashion.session.UserSession;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

/**
 * JavaFX controller for the email-based login screen.
 */
public class LoginController {

    private final TextField emailField;
    private final UserService userService;
    private final Runnable onLoginSuccess;

    /**
     * Creates the login controller.
     *
     * @param onLoginSuccess action performed after a successful login
     */
    public LoginController(Runnable onLoginSuccess) {
        emailField = new TextField();
        userService = new UserService();
        this.onLoginSuccess = onLoginSuccess;
    }

    /**
     * Creates the login screen.
     *
     * @return the login screen
     */
    public Parent getView() {
        VBox root = new VBox(15);

        root.setPadding(new Insets(50));
        root.setAlignment(Pos.CENTER);
        root.setMaxWidth(500);

        Label title =
                new Label("Welcome to Sustainable Fashion");

        title.setStyle(
                "-fx-font-size: 26px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #214d3b;"
        );

        Label subtitle =
                new Label(
                        "Log in with your email to manage fashion listings, "
                                + "orders, rentals, and reviews."
                );

        subtitle.setWrapText(true);
        subtitle.setMaxWidth(380);
        subtitle.setAlignment(Pos.CENTER);

        emailField.setPromptText("Enter your email");
        emailField.setMaxWidth(320);

        Button loginButton =
                new Button("Continue");

        loginButton.setDefaultButton(true);
        loginButton.setOnAction(event -> login());

        root.getChildren().addAll(
                title,
                subtitle,
                emailField,
                loginButton
        );

        return root;
    }

    /**
     * Attempts to identify the user using their email.
     */
    private void login() {
        String email = emailField.getText().trim();

        try {
            User user =
                    userService.getUserByEmail(email);

            if (user == null) {
                showError(
                        "Login Error",
                        "No user was found with that email."
                );
                return;
            }

            UserSession.setCurrentUser(user);
            onLoginSuccess.run();

        } catch (IllegalArgumentException exception) {
            showError(
                    "Invalid Email",
                    "Please enter an email address."
            );

        } catch (SQLException exception) {
            showError(
                    "Database Error",
                    "A database error occurred while logging in."
            );
        }
    }

    /**
     * Displays an error alert.
     *
     * @param title the alert title
     * @param message the error message
     */
    private void showError(String title, String message) {
        Alert alert =
                new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
