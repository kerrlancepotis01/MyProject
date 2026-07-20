package com.example.lance;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;

public class ProductDetailPopup {

    public static void show(Product product) {
        Stage popup = new Stage();
        popup.initModality(Modality.APPLICATION_MODAL);
        popup.initStyle(StageStyle.UNDECORATED);

        VBox root = new VBox();
        root.setStyle("-fx-background-color: #1a1e4a; -fx-background-radius: 16;");
        root.setSpacing(0);
        root.setMaxWidth(500);
        root.setMaxHeight(620);

        // Header with gradient
        StackPane header = new StackPane();
        header.setStyle("-fx-background-color: linear-gradient(to right, #121358, #232F72, #2F578A, #36ADA3);");
        header.setPrefHeight(50);

        Label title = new Label(product.getName());
        title.setStyle("-fx-text-fill: white; -fx-font-size: 22; -fx-font-weight: bold;");
        StackPane.setAlignment(title, Pos.CENTER);
        header.getChildren().add(title);

        // Close button
        Button closeBtn = new Button("X");
        closeBtn.setStyle("-fx-background-color: rgba(54,173,163,0.4); -fx-text-fill: white; " +
                "-fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 20; " +
                "-fx-padding: 4 10 4 10; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> popup.close());
        StackPane.setAlignment(closeBtn, Pos.CENTER_RIGHT);
        StackPane.setMargin(closeBtn, new Insets(0, 12, 0, 0));
        header.getChildren().add(closeBtn);

        // Image area
        VBox imageBox = new VBox();
        imageBox.setAlignment(Pos.CENTER);
        imageBox.setPadding(new Insets(20, 20, 10, 20));

        ImageView imageView = new ImageView();
        imageView.setFitWidth(420);
        imageView.setFitHeight(280);
        imageView.setPreserveRatio(true);

        Rectangle clip = new Rectangle(420, 280);
        clip.setArcWidth(12);
        clip.setArcHeight(12);
        imageView.setClip(clip);

        String imagePath = product.getImagePath();
        if (imagePath != null && !imagePath.isEmpty()) {
            File file = new File(imagePath);
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
            } else {
                imageView.setImage(new Image(imagePath));
            }
        }
        if (imageView.getImage() == null) {
            Label placeholder = new Label("No Image Available");
            placeholder.setStyle("-fx-text-fill: #5a6e8a; -fx-font-size: 16;");
            imageBox.getChildren().add(placeholder);
        } else {
            imageBox.getChildren().add(imageView);
        }

        // Details
        VBox details = new VBox();
        details.setSpacing(12);
        details.setPadding(new Insets(10, 30, 20, 30));

        details.getChildren().add(createDivider());

        details.getChildren().add(createDetailRow("Category", product.getCategory() != null ? product.getCategory() : "N/A"));
        details.getChildren().add(createDetailRow("Price", "₱" + String.format("%.2f", product.getPrice())));
        details.getChildren().add(createDetailRow("Stock", String.valueOf(product.getStock()) + " units"));
        details.getChildren().add(createDetailRow("Status", product.getStock() > 0 ? "In Stock" : "Out of Stock"));

        if (product.getDescription() != null && !product.getDescription().isEmpty()) {
            details.getChildren().add(createDivider());
            Label descTitle = new Label("Description");
            descTitle.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 13; -fx-font-weight: bold;");
            details.getChildren().add(descTitle);

            Label desc = new Label(product.getDescription());
            desc.setWrapText(true);
            desc.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");
            details.getChildren().add(desc);
        }

        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(new VBox(header, imageBox, details));
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(600);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent; -fx-background-radius: 16;");

        root.getChildren().add(scrollPane);

        Scene scene = new Scene(root, 500, 620);
        scene.setFill(null);
        popup.setScene(scene);
        popup.setTitle(product.getName());
        popup.show();
        Animations.fadeIn(root, 350);
    }

    private static HBox createDetailRow(String label, String value) {
        HBox row = new HBox();
        row.setAlignment(Pos.CENTER_LEFT);
        row.setSpacing(10);

        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-text-fill: #36ADA3; -fx-font-size: 13; -fx-font-weight: bold; -fx-min-width: 80;");

        Label val = new Label(value);
        val.setStyle("-fx-text-fill: #c8d6e5; -fx-font-size: 13;");

        row.getChildren().addAll(lbl, val);
        return row;
    }

    private static Region createDivider() {
        Region divider = new Region();
        divider.setPrefHeight(1);
        divider.setStyle("-fx-background-color: #2F578A; -fx-max-width: infinity;");
        return divider;
    }
}
