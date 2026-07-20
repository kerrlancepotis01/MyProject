package com.example.lance;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final AuthService authService = new AuthService(new UserDAO());

    @FXML
    public void initialize() {
        Platform.runLater(() -> Animations.fadeIn(usernameField.getScene().getRoot(), 500));

        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) emailField.requestFocus();
        });
        emailField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) passwordField.requestFocus();
        });
        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) handleRegister();
        });
    }

    @FXML
    private void handleRegister() {
        String error = authService.register(
            usernameField.getText(),
            emailField.getText(),
            passwordField.getText()
        );

        if (error != null) {
            showMessage(error, true);
        } else {
            showMessage("Account created! Redirecting to login...", false);
            PauseTransition delay = new PauseTransition(Duration.millis(1500));
            delay.setOnFinished(e -> goToLogin());
            delay.play();
        }
    }

    @FXML
    private void goToLogin() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "login-view.fxml", "ThisIslance! - Login");
    }

    private void showMessage(String message, boolean isError) {
        messageLabel.setText(message);
        messageLabel.setStyle(isError
                ? "-fx-text-fill: #e53935; -fx-font-size: 12;"
                : "-fx-text-fill: #43a047; -fx-font-size: 12;");
        messageLabel.setVisible(true);
        messageLabel.setManaged(true);
    }
}
