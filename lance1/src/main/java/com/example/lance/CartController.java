package com.example.lance;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CartController {

    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String> prodNameCol;
    @FXML private TableColumn<CartItem, Double> prodPriceCol;
    @FXML private TableColumn<CartItem, Integer> quantityCol;
    @FXML private TableColumn<CartItem, Double> subtotalCol;
    @FXML private Label totalLabel;
    @FXML private Label statusLabel;

    private final IOrderDAO orderDAO = new OrderDAO();
    private final IProductDAO productDAO = new ProductDAO();

    @FXML
    public void initialize() {
        prodNameCol.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleStringProperty(cell.getValue().getProduct().getName()));
        prodPriceCol.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getProduct().getPrice()).asObject());
        quantityCol.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleIntegerProperty(cell.getValue().getQuantity()).asObject());
        subtotalCol.setCellValueFactory(cell ->
            new javafx.beans.property.SimpleDoubleProperty(cell.getValue().getSubtotal()).asObject());

        loadCart();

        javafx.application.Platform.runLater(() -> Animations.fadeIn(cartTable.getScene().getRoot(), 500));
    }

    private void loadCart() {
        ObservableList<CartItem> items = Cart.getInstance().getItems();
        cartTable.setItems(items);

        User user = Session.getInstance().getCurrentUser();
        boolean hasDiscount = user != null && user.hasDiscount();
        double total = Cart.getInstance().getTotal();
        double displayTotal = hasDiscount ? total * 0.90 : total;

        if (hasDiscount) {
            String typeLabel = "STUDENT".equals(user.getCustomerType()) ? "Student" :
                               "SENIOR".equals(user.getCustomerType()) ? "Senior" : "PDW";
            totalLabel.setText("Total: \u20B1" + String.format("%.2f", displayTotal) +
                    " (10% " + typeLabel + " discount)");
        } else {
            totalLabel.setText("Total: \u20B1" + String.format("%.2f", total));
        }
    }

    @FXML
    private void handleRemoveItem() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Select an item to remove.");
            return;
        }
        Cart.getInstance().removeItem(selected);
        loadCart();
        showStatus("Item removed from cart.");
    }

    @FXML
    private void handleClearCart() {
        if (Cart.getInstance().getItems().isEmpty()) {
            showStatus("Cart is already empty.");
            return;
        }
        Cart.getInstance().clear();
        loadCart();
        showStatus("Cart cleared.");
    }

    @FXML
    private void handleCheckout() {
        if (Cart.getInstance().getItems().isEmpty()) {
            showStatus("Your cart is empty.");
            return;
        }

        User user = Session.getInstance().getCurrentUser();
        double total = Cart.getInstance().getTotal();
        boolean hasDiscount = user != null && user.hasDiscount();
        double finalTotal = hasDiscount ? total * 0.90 : total;
        double shippingFee = 80 + Math.random() * 41;
        double grandTotal = finalTotal + shippingFee;

        StringBuilder sb = new StringBuilder();
        sb.append("Subtotal:  \u20B1").append(String.format("%.2f", total)).append("\n");
        if (hasDiscount) {
            String typeLabel = "STUDENT".equals(user.getCustomerType()) ? "Student" :
                               "SENIOR".equals(user.getCustomerType()) ? "Senior" : "PDW";
            sb.append("Discount (").append(typeLabel).append(" -10%):  -\u20B1").append(String.format("%.2f", total - finalTotal)).append("\n");
        }
        sb.append("Shipping Fee:  \u20B1").append(String.format("%.2f", shippingFee)).append("\n");
        sb.append("─────────────────\n");
        sb.append("Grand Total:  \u20B1").append(String.format("%.2f", grandTotal));

        Label headerIcon = new Label("\uD83D\uDED2");
        headerIcon.setStyle("-fx-font-size: 32;");

        Label titleL = new Label("Checkout");
        titleL.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 18; -fx-font-weight: bold;");

        Label itemCountL = new Label(Cart.getInstance().getItemCount() + " item(s) in cart");
        itemCountL.setStyle("-fx-text-fill: #e8e8e8; -fx-font-size: 14;");

        Label detailsL = new Label(sb.toString());
        detailsL.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        Label question = new Label("Place this order?");
        question.setStyle("-fx-text-fill: #e8e8e8; -fx-font-size: 14; -fx-font-weight: bold;");

        VBox content = new VBox(8, headerIcon, titleL, itemCountL, detailsL, question);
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
        confirm.setTitle("Checkout");
        confirm.setResultConverter(button -> button == yesBtn);

        confirm.showAndWait().ifPresent(yesPressed -> {
            if (yesPressed) {
                boolean allSuccess = true;
                for (CartItem item : Cart.getInstance().getItems()) {
                    if (item.getQuantity() > item.getProduct().getStock()) {
                        showStatus("Insufficient stock for " + item.getProduct().getName() + ".");
                        allSuccess = false;
                        break;
                    }
                    double itemPrice = hasDiscount ? item.getProduct().getPrice() * 0.90 : item.getProduct().getPrice();
                    double itemTotal = itemPrice * item.getQuantity();
                    Order order = new Order(user.getId(), item.getProduct().getId(),
                        item.getQuantity(), itemTotal, "ON THE WAY");
                    if (!orderDAO.create(order) || !productDAO.updateStock(item.getProduct().getId(), -item.getQuantity())) {
                        showStatus("Failed to place order for " + item.getProduct().getName() + ".");
                        allSuccess = false;
                        break;
                    }
                }
                if (allSuccess) {
                    Cart.getInstance().clear();
                    loadCart();
                    showOrderSuccessDialog(grandTotal, shippingFee, hasDiscount);
                }
            }
        });
    }

    private void showOrderSuccessDialog(double grandTotal, double shippingFee, boolean hasDiscount) {
        Label icon = new Label("\u2714");
        icon.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 36; -fx-font-weight: bold;");

        Label title = new Label("All Orders Placed!");
        title.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 18; -fx-font-weight: bold;");

        Label priceL = new Label("Grand Total: \u20B1" + String.format("%.2f", grandTotal) +
                "\nShipping: \u20B1" + String.format("%.2f", shippingFee) +
                (hasDiscount ? "\n10% discount applied!" : ""));
        priceL.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        VBox content = new VBox(10, icon, title, priceL);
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
    private void goToDashboard() {
        navigateTo("customer-dashboard.fxml", "ThisIslance! - Customer Dashboard");
    }

    @FXML
    private void handleLogout() {
        Session.getInstance().logout();
        Cart.getInstance().clear();
        navigateTo("login-view.fxml", "ThisIslance! - Login");
    }

    private void navigateTo(String fxmlFile, String title) {
        Stage stage = (Stage) cartTable.getScene().getWindow();
        NavigationHelper.navigateTo(stage, fxmlFile, title);
    }

    private void showStatus(String msg) {
        statusLabel.setText(msg);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }
}
