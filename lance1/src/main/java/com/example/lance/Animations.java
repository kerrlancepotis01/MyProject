package com.example.lance;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.util.Duration;

public class Animations {

    public static void fadeIn(Parent root, double durationMs) {
        root.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);
        fade.play();
    }

    public static void slideUp(Parent root, double durationMs) {
        root.setTranslateY(30);
        root.setOpacity(0);
        ParallelTransition parallel = new ParallelTransition();

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), root);
        slide.setFromY(30);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        parallel.getChildren().addAll(fade, slide);
        parallel.play();
    }

    public static void scaleIn(Node node, double durationMs, double delayMs) {
        node.setScaleX(0.8);
        node.setScaleY(0.8);
        node.setOpacity(0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(durationMs), node);
        scale.setFromX(0.8);
        scale.setFromY(0.8);
        scale.setToX(1.0);
        scale.setToY(1.0);
        scale.setInterpolator(Interpolator.EASE_OUT);
        scale.setDelay(Duration.millis(delayMs));

        FadeTransition fade = new FadeTransition(Duration.millis(durationMs), node);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setInterpolator(Interpolator.EASE_OUT);
        fade.setDelay(Duration.millis(delayMs));

        ParallelTransition parallel = new ParallelTransition(scale, fade);
        parallel.play();
    }

    public static void staggeredFadeIn(javafx.collections.ObservableList<Node> children, double durationMs, double staggerMs) {
        for (int i = 0; i < children.size(); i++) {
            Node child = children.get(i);
            child.setOpacity(0);
            child.setTranslateY(15);

            int index = i;
            PauseTransition pause = new PauseTransition(Duration.millis(staggerMs * index));
            pause.setOnFinished(e -> {
                ParallelTransition parallel = new ParallelTransition();
                FadeTransition fade = new FadeTransition(Duration.millis(durationMs), child);
                fade.setFromValue(0.0);
                fade.setToValue(1.0);
                fade.setInterpolator(Interpolator.EASE_OUT);

                TranslateTransition slide = new TranslateTransition(Duration.millis(durationMs), child);
                slide.setFromY(15);
                slide.setToY(0);
                slide.setInterpolator(Interpolator.EASE_OUT);

                parallel.getChildren().addAll(fade, slide);
                parallel.play();
            });
            pause.play();
        }
    }

    public static void pulse(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(600), node);
        pulse.setFromX(1.0);
        pulse.setFromY(1.0);
        pulse.setToX(1.3);
        pulse.setToY(1.3);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.setInterpolator(Interpolator.EASE_BOTH);
        pulse.play();
    }

    public static void pulseOpacity(Node node) {
        FadeTransition fade = new FadeTransition(Duration.millis(800), node);
        fade.setFromValue(1.0);
        fade.setToValue(0.3);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.setAutoReverse(true);
        fade.setInterpolator(Interpolator.EASE_BOTH);
        fade.play();
    }

    public static void glowPulse(Node node) {
        FadeTransition fade = new FadeTransition(Duration.millis(1200), node);
        fade.setFromValue(0.6);
        fade.setToValue(1.0);
        fade.setCycleCount(Animation.INDEFINITE);
        fade.setAutoReverse(true);
        fade.setInterpolator(Interpolator.EASE_BOTH);
        fade.play();
    }

}
