package com.example.lance;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField showPasswordField;
    @FXML private Button togglePasswordBtn;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService(new UserDAO());

    @FXML
    private void initialize() {
        Platform.runLater(() -> Animations.fadeIn(usernameField.getScene().getRoot(), 500));

        showPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!passwordField.isManaged()) {
                passwordField.setText(newVal);
            }
        });
        passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (passwordField.isManaged()) {
                showPasswordField.setText(newVal);
            }
        });

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) handleLogin();
        });
        showPasswordField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) handleLogin();
        });
        usernameField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) passwordField.requestFocus();
        });
    }

    @FXML
    private void togglePasswordVisibility() {
        boolean isHidden = passwordField.isManaged();
        if (isHidden) {
            showPasswordField.setText(passwordField.getText());
            showPasswordField.setVisible(true);
            showPasswordField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordBtn.setText("Hide");
        } else {
            passwordField.setText(showPasswordField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            showPasswordField.setVisible(false);
            showPasswordField.setManaged(false);
            togglePasswordBtn.setText("Show");
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.isManaged() ? passwordField.getText().trim() : showPasswordField.getText().trim();

        String error = authService.login(username, password);
        if (error != null) {
            showError(error);
        } else {
            navigateToDashboard();
        }
    }

    private void navigateToDashboard() {
        Stage stage = (Stage) usernameField.getScene().getWindow();

        if (Session.getInstance().isAdmin()) {
            NavigationHelper.navigateTo(stage, "admin-dashboard.fxml", "ThisIslance! - Admin Dashboard");
        } else {
            NavigationHelper.navigateTo(stage, "customer-dashboard.fxml", "ThisIslance! - Customer Dashboard");
        }
    }

    @FXML
    private void goToRegister() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "register-view.fxml", "ThisIslance! - Register");
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
