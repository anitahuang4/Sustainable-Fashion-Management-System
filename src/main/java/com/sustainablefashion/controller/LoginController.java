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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import java.sql.SQLException;

public class LoginController {

    private final TextField emailField;
    private final UserService userService;
    private final Runnable onLoginSuccess;

    public LoginController(Runnable onLoginSuccess) {
        emailField = new TextField();
        userService = new UserService();
        this.onLoginSuccess = onLoginSuccess;
    }

    public Parent getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        Label title = new Label("Login");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        emailField.setPromptText("Email");

        emailField.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setOnAction(event -> login());

        root.getChildren().addAll(
                title,
                emailField,
                loginButton
        );

        return root;
    }

    private void login() {
        String email = emailField.getText().trim();

        try {
            User user = userService.getUserByEmail(email);

            if (user == null) {
                // invalid email / user not found
                showError("No user found with this email.");
            } else {
                // valid user
                UserSession.setCurrentUser(user);
                onLoginSuccess.run();
                System.out.println("Success! Logged in as " + user.getName());
            }

        } catch (IllegalArgumentException exception) {
            // blank/invalid input from service
            showError("Email cannot be blank.");
        } catch (SQLException exception) {
            // database error
            showError("A database error has occurred.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
