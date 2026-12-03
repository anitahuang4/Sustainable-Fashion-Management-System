package com.sustainablefashion.controller;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class LoginController {

    private final TextField emailField;
    private final PasswordField passwordField;

    public LoginController() {
        emailField = new TextField();
        passwordField = new PasswordField();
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
        passwordField.setPromptText("Password");

        emailField.setMaxWidth(300);
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Login");

        root.getChildren().addAll(
                title,
                emailField,
                passwordField,
                loginButton
        );

        return root;
    }
}
