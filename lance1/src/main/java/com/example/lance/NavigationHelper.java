package com.example.lance;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

public class NavigationHelper {

    public static void navigateTo(Stage stage, String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(fxmlFile));
            Parent newRoot = loader.load();

            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), stage.getScene().getRoot());
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setInterpolator(Interpolator.EASE_IN);
            fadeOut.setOnFinished(e -> {
                Scene scene = new Scene(newRoot, 1100, 720);
                scene.getStylesheets().add(NavigationHelper.class.getResource("styles.css").toExternalForm());
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
                Animations.fadeIn(newRoot, 400);
            });
            fadeOut.play();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void navigateToWithFade(Stage stage, String fxmlFile, String title, double fadeInDuration) {
        try {
            FXMLLoader loader = new FXMLLoader(NavigationHelper.class.getResource(fxmlFile));
            Parent newRoot = loader.load();

            FadeTransition fadeOut = new FadeTransition(Duration.millis(300), stage.getScene().getRoot());
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setInterpolator(Interpolator.EASE_IN);
            fadeOut.setOnFinished(e -> {
                Scene scene = new Scene(newRoot, 1100, 720);
                scene.getStylesheets().add(NavigationHelper.class.getResource("styles.css").toExternalForm());
                stage.setTitle(title);
                stage.setScene(scene);
                stage.show();
                Animations.fadeIn(newRoot, fadeInDuration);
            });
            fadeOut.play();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
