package com.example.lance;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AccountController {

    @FXML private Label usernameLabel;
    @FXML private Label roleDisplayLabel;
    @FXML private Label avatarLabel;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private ChoiceBox<String> customerTypeChoice;
    @FXML private VBox idNumberBox;
    @FXML private Label idNumberLabel;
    @FXML private TextField customerIdField;
    @FXML private Label discountInfoLabel;
    @FXML private Label discountDetailLabel;
    @FXML private Label statusLabel;

    private final IUserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        customerTypeChoice.setItems(FXCollections.observableArrayList("REGULAR", "STUDENT", "SENIOR", "PDW"));

        customerTypeChoice.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> updateDiscountInfo(newVal)
        );

        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            usernameLabel.setText(user.getUsername());
            avatarLabel.setText(user.getUsername().substring(0, 1).toUpperCase());
            roleDisplayLabel.setText(user.getRole());
            emailField.setText(user.getEmail() != null ? user.getEmail() : "");
            phoneField.setText(user.getPhone() != null ? user.getPhone() : "");
            addressField.setText(user.getAddress() != null ? user.getAddress() : "");
            customerIdField.setText(user.getCustomerIdNumber() != null ? user.getCustomerIdNumber() : "");

            String type = user.getCustomerType() != null ? user.getCustomerType() : "REGULAR";
            customerTypeChoice.setValue(type);
            updateDiscountInfo(type);
        }

        javafx.application.Platform.runLater(() -> Animations.fadeIn(usernameLabel.getScene().getRoot(), 500));
    }

    private void updateDiscountInfo(String type) {
        boolean isDiscountType = "STUDENT".equals(type) || "SENIOR".equals(type) || "PDW".equals(type);

        if (isDiscountType) {
            String label = "STUDENT".equals(type) ? "Student" :
                           "SENIOR".equals(type) ? "Senior Citizen" : "Person with Disability";
            String idLabel = "STUDENT".equals(type) ? "Student ID Number" :
                             "SENIOR".equals(type) ? "Senior Citizen ID Number" : "PDW ID Number";
            String prompt = "STUDENT".equals(type) ? "e.g. 12-1234-123" :
                            "SENIOR".equals(type) ? "e.g. PSA-12345678" : "e.g. PWD-123456";

            idNumberLabel.setText(idLabel);
            customerIdField.setPromptText(prompt);
            idNumberBox.setVisible(true);
            idNumberBox.setManaged(true);

            String idNum = customerIdField.getText().trim();
            if (!idNum.isEmpty()) {
                discountInfoLabel.setText(label + " - 10% Discount Active");
                discountInfoLabel.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 13; -fx-font-weight: bold;");
                discountDetailLabel.setText("ID: " + idNum + " - All orders receive 10% discount.");
                discountDetailLabel.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 12;");
            } else {
                discountInfoLabel.setText(label + " - ID Required");
                discountInfoLabel.setStyle("-fx-text-fill: #f39c12; -fx-font-size: 13; -fx-font-weight: bold;");
                discountDetailLabel.setText("Enter your " + label.toLowerCase() + " ID number to activate 10% discount.");
                discountDetailLabel.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 12;");
            }
        } else {
            idNumberBox.setVisible(false);
            idNumberBox.setManaged(false);
            customerIdField.clear();
            discountInfoLabel.setText("No discount (Regular)");
            discountInfoLabel.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 13; -fx-font-weight: bold;");
            discountDetailLabel.setText("Select Student, Senior, or PDW and enter your ID to get 10% off all orders.");
            discountDetailLabel.setStyle("-fx-text-fill: #3a4060; -fx-font-size: 12;");
        }
    }

    @FXML
    private void handleSave() {
        User user = Session.getInstance().getCurrentUser();
        if (user == null) return;

        user.setEmail(emailField.getText().trim());
        user.setPhone(phoneField.getText().trim());
        user.setAddress(addressField.getText().trim());

        String type = customerTypeChoice.getValue();
        String idNum = customerIdField.getText().trim();
        boolean isDiscountType = "STUDENT".equals(type) || "SENIOR".equals(type) || "PDW".equals(type);

        if (isDiscountType && idNum.isEmpty()) {
            user.setCustomerType("REGULAR");
            user.setCustomerIdNumber(null);
            if (userDAO.updateProfile(user)) {
                showStatus("Profile saved. Discount requires a valid ID number.");
            } else {
                showStatus("Failed to update profile.");
            }
            return;
        }

        if ("STUDENT".equals(type) && !idNum.isEmpty() && !idNum.matches("\\d{2}-\\d{4}-\\d{3}")) {
            showStatus("Invalid Student ID format. Use format: 12-1234-123");
            return;
        }

        user.setCustomerType(type);
        user.setCustomerIdNumber(isDiscountType ? idNum : null);

        if (userDAO.updateProfile(user)) {
            if (isDiscountType) {
                String label = "STUDENT".equals(type) ? "Student" :
                               "SENIOR".equals(type) ? "Senior" : "PDW";
                showStatus("Profile updated! " + label + " 10% discount activated.");
            } else {
                showStatus("Profile updated successfully!");
            }
        } else {
            showStatus("Failed to update profile.");
        }
    }

    @FXML
    private void handleCancel() {
        initialize();
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
    }

    @FXML
    private void goToDashboard() {
        Stage stage = (Stage) usernameLabel.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "customer-dashboard.fxml", "ThisIslance! - Customer Dashboard");
    }

    @FXML
    private void handleLogout() {
        Session.getInstance().logout();
        Stage stage = (Stage) usernameLabel.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "login-view.fxml", "ThisIslance! - Login");
    }

    private void showStatus(String message) {
        statusLabel.setText(message);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }
}
