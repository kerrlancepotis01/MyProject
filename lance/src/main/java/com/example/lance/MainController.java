package com.example.lance;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentArea;

    @FXML
    public void initialize() {
        showHome();
    }

    @FXML
    public void showHome() {
        loadView("home-view.fxml");
    }

    @FXML
    public void showCart() {
        loadView("cart-view.fxml");
    }

    @FXML
    public void showProductDetail() {
        loadView("product-detail-view.fxml");
    }

    @FXML
    public void showCheckout() {
        loadView("checkout-view.fxml");
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            contentArea.getChildren().setAll((javafx.scene.Node) loader.load());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
