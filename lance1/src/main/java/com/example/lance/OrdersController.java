package com.example.lance;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class OrdersController {

    @FXML private FlowPane orderFlowPane;
    @FXML private Label emptyLabel, statusLabel;

    private final IOrderDAO orderDAO = new OrderDAO();
    private final IProductDAO productDAO = new ProductDAO();

    @FXML
    public void initialize() {
        loadOrders();

        javafx.application.Platform.runLater(() -> {
            Animations.fadeIn(orderFlowPane.getScene().getRoot(), 500);
            for (int i = 0; i < orderFlowPane.getChildren().size(); i++) {
                Animations.scaleIn(orderFlowPane.getChildren().get(i), 350, i * 60);
            }
        });
    }

    private void loadOrders() {
        User user = Session.getInstance().getCurrentUser();
        if (user == null) return;

        List<Order> orders = orderDAO.findByUserId(user.getId());
        orderFlowPane.getChildren().clear();

        if (orders.isEmpty()) {
            emptyLabel.setVisible(true);
            emptyLabel.setManaged(true);
        } else {
            emptyLabel.setVisible(false);
            emptyLabel.setManaged(false);
            for (Order order : orders) {
                orderFlowPane.getChildren().add(createOrderCard(order));
            }
        }
    }

    private VBox createOrderCard(Order order) {
        VBox card = new VBox();
        card.setSpacing(0);
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: #1a1e4a; -fx-background-radius: 12; " +
                "-fx-border-color: #2F578A; -fx-border-radius: 12; -fx-border-width: 1;");

        StackPane imageContainer = new StackPane();
        imageContainer.setPrefHeight(90);
        imageContainer.setStyle("-fx-background-color: #1e2352; -fx-background-radius: 12 12 0 0;");

        Product product = productDAO.findById(order.getProductId());
        if (product != null) {
            ImageView imageView = new ImageView();
            imageView.setFitWidth(200);
            imageView.setFitHeight(90);
            imageView.setPreserveRatio(false);

            Rectangle clip = new Rectangle(200, 90);
            clip.setArcWidth(24);
            clip.setArcHeight(24);
            imageView.setClip(clip);

            boolean hasImage = loadProductImage(imageView, product.getImagePath());
            if (hasImage) {
                imageContainer.getChildren().add(imageView);
            } else {
                Label placeholder = new Label(product.getName().substring(0, 1).toUpperCase());
                placeholder.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 28; -fx-font-weight: bold;");
                imageContainer.getChildren().add(placeholder);
            }
        }

        VBox info = new VBox();
        info.setSpacing(4);
        info.setPadding(new Insets(8, 12, 10, 12));

        String productName = product != null ? product.getName() : "Product #" + order.getProductId();
        Label nameLabel = new Label(productName);
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 12; -fx-font-weight: bold;");

        Label qtyLabel = new Label("Qty: " + order.getQuantity());
        qtyLabel.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 12;");

        Label totalLabel = new Label("\u20B1" + String.format("%.2f", order.getTotalPrice()));
        totalLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold;");

        String statusColor;
        switch (order.getStatus()) {
            case "DELIVERED": statusColor = "#36ADA3"; break;
            case "CANCELLED": statusColor = "#e74c3c"; break;
            default: statusColor = "#f39c12"; break;
        }
        Label statusValue = new Label(order.getStatus());
        statusValue.setStyle("-fx-text-fill: " + statusColor + "; -fx-font-size: 11; -fx-font-weight: bold;");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
        String dateStr = order.getOrderDate() != null ? order.getOrderDate().format(fmt) : "N/A";
        Label dateLabel = new Label(dateStr);
        dateLabel.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 10;");

        info.getChildren().addAll(nameLabel, qtyLabel, totalLabel, statusValue, dateLabel);
        card.getChildren().addAll(imageContainer, info);

        return card;
    }

    private boolean loadProductImage(ImageView imageView, String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) return false;

        File file = new File(imagePath);
        if (file.exists()) {
            imageView.setImage(new Image(file.toURI().toString()));
            return true;
        }
        try {
            imageView.setImage(new Image(imagePath));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) orderFlowPane.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "customer-dashboard.fxml", "ThisIslance! - Customer Dashboard");
    }

    @FXML
    private void handleLogout() {
        Session.getInstance().logout();
        Stage stage = (Stage) orderFlowPane.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "login-view.fxml", "ThisIslance! - Login");
    }
}
