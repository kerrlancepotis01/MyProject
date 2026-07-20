package com.example.lance;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;

public class CustomerDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TextField searchField;
    @FXML private FlowPane productFlowPane;
    @FXML private Label statusLabel;

    private final IProductDAO productDAO = new ProductDAO();
    private final IOrderDAO orderDAO = new OrderDAO();

    @FXML
    public void initialize() {
        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername());
        }

        loadProducts();

        searchField.textProperty().addListener((obs, oldVal, newVal) -> filterProducts(newVal));

        javafx.application.Platform.runLater(() -> {
            Animations.slideUp(welcomeLabel.getScene().getRoot(), 500);
            for (int i = 0; i < productFlowPane.getChildren().size(); i++) {
                Animations.scaleIn(productFlowPane.getChildren().get(i), 350, i * 50);
            }
        });
    }

    private void filterProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            statusLabel.setVisible(false);
            statusLabel.setManaged(false);
            loadProducts();
            return;
        }

        String search = keyword.trim().toLowerCase();
        List<Product> results = productDAO.findAll().stream()
                .filter(p -> p.getName().toLowerCase().contains(search))
                .toList();

        productFlowPane.getChildren().clear();

        if (results.isEmpty()) {
            Label noResult = new Label("That Product Are Wala Here.");
            noResult.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 18; -fx-font-weight: bold;");
            productFlowPane.getChildren().add(noResult);
            Animations.fadeIn(noResult, 400);
            statusLabel.setText("No products found for \"" + keyword.trim() + "\"");
        } else {
            for (int i = 0; i < results.size(); i++) {
                VBox card = createProductCard(results.get(i));
                productFlowPane.getChildren().add(card);
                Animations.scaleIn(card, 300, i * 40);
            }
            statusLabel.setText("Found " + results.size() + " product(s)");
        }
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }

    private void loadProducts() {
        List<Product> products = productDAO.findAll();
        productFlowPane.getChildren().clear();
        for (Product product : products) {
            productFlowPane.getChildren().add(createProductCard(product));
        }
    }

    private VBox createProductCard(Product product) {
        VBox card = new VBox();
        card.setSpacing(0);
        card.setPrefWidth(160);
        card.setStyle("-fx-background-color: #1a1e4a; -fx-background-radius: 12; " +
                "-fx-border-color: #2F578A; -fx-border-radius: 12; -fx-border-width: 1;");

        StackPane imageContainer = new StackPane();
        imageContainer.setPrefHeight(100);
        imageContainer.setStyle("-fx-background-color: #1e2352; -fx-background-radius: 12 12 0 0;");

        ImageView imageView = new ImageView();
        imageView.setFitWidth(160);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(false);

        Rectangle clip = new Rectangle(160, 100);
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

        VBox info = new VBox();
        info.setSpacing(4);
        info.setPadding(new Insets(6, 8, 6, 8));

        Label nameLabel = new Label(product.getName());
        nameLabel.setWrapText(true);
        nameLabel.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 11; -fx-font-weight: bold;");

        User currentUser = Session.getInstance().getCurrentUser();
        boolean hasDiscount = currentUser != null && currentUser.hasDiscount();
        double displayPrice = hasDiscount ? currentUser.getDiscountedPrice(product.getPrice()) : product.getPrice();

        HBox priceBox = new HBox(6);
        priceBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        if (hasDiscount) {
            Label origPrice = new Label("\u20B1" + String.format("%.2f", product.getPrice()));
            origPrice.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 10; -fx-strikethrough: true;");
            Label discPrice = new Label("\u20B1" + String.format("%.2f", displayPrice));
            discPrice.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 12; -fx-font-weight: bold;");
            priceBox.getChildren().addAll(discPrice, origPrice);
        } else {
            Label priceLbl = new Label("\u20B1" + String.format("%.2f", product.getPrice()));
            priceLbl.setStyle("-fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold;");
            priceBox.getChildren().add(priceLbl);
        }

        Label stockLabel = new Label("Stock: " + product.getStock());
        stockLabel.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 10;");

        HBox buttonBar = new HBox(6);
        buttonBar.setAlignment(javafx.geometry.Pos.CENTER);

        Button addToCartBtn = new Button("Add to Cart");
        addToCartBtn.setStyle("-fx-background-color: linear-gradient(to right, #2F578A, #3d79a3); -fx-text-fill: white;" +
                "-fx-font-size: 10; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;" +
                "-fx-padding: 5 8 5 8;");
        addToCartBtn.setOnAction(e -> handleAddToCart(product));

        Button orderBtn = new Button("Order");
        orderBtn.setStyle("-fx-background-color: linear-gradient(to right, #36ADA3, #2d968d); -fx-text-fill: white;" +
                "-fx-font-size: 10; -fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;" +
                "-fx-padding: 5 8 5 8;");
        orderBtn.setOnAction(e -> handleOrder(product));

        buttonBar.getChildren().addAll(addToCartBtn, orderBtn);

        Label descLabel = new Label(product.getDescription() != null ? product.getDescription() : "No description available.");
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 11; -fx-padding: 10;");
        descLabel.setMaxWidth(144);
        descLabel.setOpacity(0);

        StackPane overlay = new StackPane(descLabel);
        overlay.setStyle("-fx-background-color: rgba(18,19,88,0.95); -fx-background-radius: 0 0 12 12;");
        overlay.setMaxWidth(160);
        overlay.setPrefHeight(0);
        overlay.setClip(null);

        info.getChildren().addAll(nameLabel, priceBox, stockLabel, buttonBar);
        card.getChildren().addAll(imageContainer, info, overlay);

        card.setOnMouseEntered(e -> {
            javafx.animation.FadeTransition fadeIn = new javafx.animation.FadeTransition(
                    javafx.util.Duration.millis(250), descLabel);
            fadeIn.setFromValue(0);
            fadeIn.setToValue(1);
            fadeIn.play();

            overlay.setOpacity(1);
            overlay.setPrefHeight(60);
            overlay.setMinHeight(60);
            overlay.setMaxHeight(60);
            info.setOpacity(0.3);
            card.setStyle("-fx-background-color: #1a1e4a; -fx-background-radius: 12; " +
                    "-fx-border-color: #36ADA3; -fx-border-radius: 12; -fx-border-width: 2; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(54,173,163,0.4), 18, 0, 0, 3);");
        });

        card.setOnMouseExited(e -> {
            overlay.setPrefHeight(0);
            overlay.setMinHeight(0);
            overlay.setMaxHeight(0);
            overlay.setOpacity(0);
            descLabel.setOpacity(0);
            info.setOpacity(1.0);
            card.setStyle("-fx-background-color: #1a1e4a; -fx-background-radius: 12; " +
                    "-fx-border-color: #2F578A; -fx-border-radius: 12; -fx-border-width: 1;");
        });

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

    private void handleAddToCart(Product product) {
        if (product.getStock() <= 0) {
            showStatus("Out of stock: " + product.getName());
            return;
        }

        Cart.getInstance().addItem(product, 1);

        Dialog<String> popup = new Dialog<>();
        popup.setTitle("Added to Cart");
        popup.setHeaderText(null);

        Label icon = new Label("\u2714");
        icon.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 36; -fx-font-weight: bold;");

        Label title = new Label(product.getName() + " added to cart!");
        title.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 16; -fx-font-weight: bold;");

        Label details = new Label("Cart: " + Cart.getInstance().getItemCount() + " item(s)\nSubtotal: \u20B1" +
                String.format("%.2f", Cart.getInstance().getTotal()));
        details.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        VBox content = new VBox(10, icon, title, details);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setStyle("-fx-background-color: #1a1e4a; -fx-padding: 30 40 30 40;");

        popup.getDialogPane().setContent(content);
        popup.getDialogPane().setStyle("-fx-background-color: #121358; -fx-border-color: #36ADA3; " +
                "-fx-border-width: 2; -fx-background-radius: 16; -fx-border-radius: 16;");
        popup.getDialogPane().getStylesheets().add(getClass().getResource("styles.css").toExternalForm());

        ButtonType okBtn = new ButtonType("OK", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        popup.getDialogPane().getButtonTypes().add(okBtn);

        popup.showAndWait();
    }

    private void handleOrder(Product product) {
        if (product.getStock() <= 0) {
            showStatus("Out of stock: " + product.getName());
            return;
        }

        User user = Session.getInstance().getCurrentUser();
        if (user == null) return;

        boolean hasDiscount = user.hasDiscount();
        double finalPrice = hasDiscount ? user.getDiscountedPrice(product.getPrice()) : product.getPrice();
        double shippingFee = 80 + Math.random() * 41;
        double grandTotal = finalPrice + shippingFee;

        StringBuilder sb = new StringBuilder();
        if (hasDiscount) {
            String typeLabel = "STUDENT".equals(user.getCustomerType()) ? "Student" :
                               "SENIOR".equals(user.getCustomerType()) ? "Senior" : "PDW";
            sb.append("Original:   \u20B1").append(String.format("%.2f", product.getPrice())).append("\n");
            sb.append("Discount (").append(typeLabel).append(" -10%):  -\u20B1").append(String.format("%.2f", product.getPrice() - finalPrice)).append("\n");
        } else {
            sb.append("Price:  \u20B1").append(String.format("%.2f", product.getPrice())).append("\n");
        }
        sb.append("Shipping Fee:  \u20B1").append(String.format("%.2f", shippingFee)).append("\n");
        sb.append("─────────────────\n");
        sb.append("Total:  \u20B1").append(String.format("%.2f", grandTotal));

        Label headerIcon = new Label("\uD83D\uDED2");
        headerIcon.setStyle("-fx-font-size: 32;");

        Label titleL = new Label("Confirm Order");
        titleL.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 18; -fx-font-weight: bold;");

        Label productL = new Label(product.getName());
        productL.setStyle("-fx-text-fill: #e8e8e8; -fx-font-size: 14;");

        Label detailsL = new Label(sb.toString());
        detailsL.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        VBox content = new VBox(8, headerIcon, titleL, productL, detailsL);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setStyle("-fx-background-color: #1a1e4a; -fx-padding: 28 40 28 40;");

        ButtonType yesBtn = new ButtonType("Place Order", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelBtn = new ButtonType("Cancel", javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);

        DialogPane dialogPane = new DialogPane();
        dialogPane.setContent(content);
        dialogPane.setStyle("-fx-background-color: #121358; -fx-border-color: #36ADA3; " +
                "-fx-border-width: 2; -fx-background-radius: 16; -fx-border-radius: 16;");
        dialogPane.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        dialogPane.getButtonTypes().addAll(yesBtn, cancelBtn);

        Dialog<Boolean> confirm = new Dialog<>();
        confirm.setDialogPane(dialogPane);
        confirm.setTitle("Place Order");
        confirm.setResultConverter(button -> button == yesBtn);

        confirm.showAndWait().ifPresent(yesPressed -> {
            if (yesPressed) {
                Order order = new Order(user.getId(), product.getId(), 1, grandTotal, "ON THE WAY");
                if (orderDAO.create(order) && productDAO.updateStock(product.getId(), -1)) {
                    showOrderSuccessDialog(product, grandTotal, shippingFee, hasDiscount);
                } else {
                    showStatus("Failed to place order for " + product.getName());
                }
            }
        });
    }

    private void showOrderSuccessDialog(Product product, double grandTotal, double shippingFee, boolean hasDiscount) {
        Label icon = new Label("\u2714");
        icon.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 36; -fx-font-weight: bold;");

        Label title = new Label("Order Placed!");
        title.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 18; -fx-font-weight: bold;");

        Label productL = new Label(product.getName() + " ordered successfully!");
        productL.setStyle("-fx-text-fill: #e8e8e8; -fx-font-size: 13;");
        productL.setWrapText(true);

        Label priceL = new Label("Total: \u20B1" + String.format("%.2f", grandTotal) +
                "\nShipping: \u20B1" + String.format("%.2f", shippingFee) +
                (hasDiscount ? "\n10% discount applied!" : ""));
        priceL.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        VBox content = new VBox(10, icon, title, productL, priceL);
        content.setAlignment(javafx.geometry.Pos.CENTER);
        content.setStyle("-fx-background-color: #1a1e4a; -fx-padding: 30 40 30 40;");

        ButtonType okBtn = new ButtonType("OK", javafx.scene.control.ButtonBar.ButtonData.OK_DONE);

        DialogPane dialogPane = new DialogPane();
        dialogPane.setContent(content);
        dialogPane.setStyle("-fx-background-color: #121358; -fx-border-color: #36ADA3; " +
                "-fx-border-width: 2; -fx-background-radius: 16; -fx-border-radius: 16;");
        dialogPane.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        dialogPane.getButtonTypes().add(okBtn);

        Dialog<String> success = new Dialog<>();
        success.setDialogPane(dialogPane);
        success.setTitle("Order Placed");
        success.showAndWait();
        navigateTo("orders-view.fxml", "ThisIslance! - Ordered Items");
    }

    @FXML
    private void handleSearch() {
        filterProducts(searchField.getText());
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
        loadProducts();
    }

    @FXML
    private void handleLogout() {
        Session.getInstance().logout();
        navigateTo("login-view.fxml", "ThisIslance! - Login");
    }

    @FXML
    private void goToAccount() {
        navigateTo("account-view.fxml", "ThisIslance! - My Account");
    }

    @FXML
    private void goToCart() {
        navigateTo("cart-view.fxml", "ThisIslance! - Shopping Cart");
    }

    @FXML
    private void goToOrders() {
        navigateTo("orders-view.fxml", "ThisIslance! - Ordered Items");
    }

    private void navigateTo(String fxmlFile, String title) {
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        NavigationHelper.navigateTo(stage, fxmlFile, title);
    }

    private void showStatus(String msg) {
        statusLabel.setText(msg);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }
}
