package com.example.lance;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class AdminDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TextField productNameField, productDescField, productPriceField,
                             productStockField, productCategoryField, productImagePathField;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, Integer> prodIdCol;
    @FXML private TableColumn<Product, String> prodNameCol, prodDescCol, prodCategoryCol;
    @FXML private TableColumn<Product, Double> prodPriceCol;
    @FXML private TableColumn<Product, Integer> prodStockCol;
    @FXML private Label statusLabel;

    private final IProductDAO productDAO = new ProductDAO();
    private ObservableList<Product> productList;

    @FXML
    public void initialize() {
        User user = Session.getInstance().getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername());
        }

        prodIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        prodNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        prodDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        prodPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
        prodStockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
        prodCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));

        productTable.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    productNameField.setText(newVal.getName());
                    productDescField.setText(newVal.getDescription());
                    productPriceField.setText(String.valueOf(newVal.getPrice()));
                    productStockField.setText(String.valueOf(newVal.getStock()));
                    productCategoryField.setText(newVal.getCategory());
                    productImagePathField.setText(newVal.getImagePath() != null ? newVal.getImagePath() : "");
                }
            });

        productTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Product selected = productTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    ProductDetailPopup.show(selected);
                }
            }
        });

        loadProducts();

        javafx.application.Platform.runLater(() -> Animations.slideUp(welcomeLabel.getScene().getRoot(), 500));
    }

    @FXML
    private void handleBrowseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Product Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp", "*.webp"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        File selectedFile = fileChooser.showOpenDialog(productImagePathField.getScene().getWindow());
        if (selectedFile != null) {
            productImagePathField.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    private void handleAddProduct() {
        if (!validateProductForm()) return;

        Product product = new Product(
            productNameField.getText().trim(),
            productDescField.getText().trim(),
            Double.parseDouble(productPriceField.getText().trim()),
            Integer.parseInt(productStockField.getText().trim()),
            productCategoryField.getText().trim()
        );
        product.setImagePath(productImagePathField.getText().trim());

        if (productDAO.create(product)) {
            showStatus("Product added successfully!");
            loadProducts();
            clearProductForm();
        } else {
            showStatus("Failed to add product.");
        }
    }

    @FXML
    private void handleUpdateProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Select a product to update.");
            return;
        }
        if (!validateProductForm()) return;

        selected.setName(productNameField.getText().trim());
        selected.setDescription(productDescField.getText().trim());
        selected.setPrice(Double.parseDouble(productPriceField.getText().trim()));
        selected.setStock(Integer.parseInt(productStockField.getText().trim()));
        selected.setCategory(productCategoryField.getText().trim());
        selected.setImagePath(productImagePathField.getText().trim());

        if (productDAO.update(selected)) {
            showStatus("Product updated successfully!");
            loadProducts();
            clearProductForm();
        } else {
            showStatus("Failed to update product.");
        }
    }

    @FXML
    private void handleDeleteProduct() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showStatus("Select a product to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Delete product: " + selected.getName() + "?");
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (productDAO.delete(selected.getId())) {
                    showStatus("Product deleted.");
                    loadProducts();
                    clearProductForm();
                } else {
                    showStatus("Failed to delete product.");
                }
            }
        });
    }

    @FXML
    private void handleClearProductForm() {
        clearProductForm();
    }

    @FXML
    private void handleLogout() {
        Session.getInstance().logout();
        Stage stage = (Stage) welcomeLabel.getScene().getWindow();
        NavigationHelper.navigateTo(stage, "login-view.fxml", "ThisIslance! - Login");
    }

    private void loadProducts() {
        productList = FXCollections.observableArrayList(productDAO.findAll());
        productTable.setItems(productList);
    }

    private boolean validateProductForm() {
        if (productNameField.getText().trim().isEmpty()) {
            showStatus("Product name is required.");
            return false;
        }
        try {
            double price = Double.parseDouble(productPriceField.getText().trim());
            if (price < 0) {
                showStatus("Price cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showStatus("Invalid price.");
            return false;
        }
        try {
            int stock = Integer.parseInt(productStockField.getText().trim());
            if (stock < 0) {
                showStatus("Stock cannot be negative.");
                return false;
            }
        } catch (NumberFormatException e) {
            showStatus("Invalid stock.");
            return false;
        }
        return true;
    }

    private void clearProductForm() {
        productNameField.clear();
        productDescField.clear();
        productPriceField.clear();
        productStockField.clear();
        productCategoryField.clear();
        productImagePathField.clear();
        productTable.getSelectionModel().clearSelection();
    }

    private void showStatus(String msg) {
        statusLabel.setText(msg);
    }
}
