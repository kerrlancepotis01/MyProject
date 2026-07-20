package com.example.lance;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LanceApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        DatabaseConnector.initializeDatabase();

        FXMLLoader fxmlLoader;
        String title;

        if (Session.getInstance().restoreSession()) {
            User user = Session.getInstance().getCurrentUser();
            if (Session.getInstance().isAdmin()) {
                fxmlLoader = new FXMLLoader(LanceApplication.class.getResource("admin-dashboard.fxml"));
                title = "ThisIslance! - Admin Dashboard";
            } else {
                fxmlLoader = new FXMLLoader(LanceApplication.class.getResource("customer-dashboard.fxml"));
                title = "ThisIslance! - Customer Dashboard";
            }
        } else {
            fxmlLoader = new FXMLLoader(LanceApplication.class.getResource("login-view.fxml"));
            title = "ThisIslance! - Login";
        }

        Scene scene = new Scene(fxmlLoader.load(), 1100, 720);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
