package org.example.lfrs_group_4_oop.util;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.util.Duration;

public class AnimationUtils {
    private AnimationUtils() {}

    public static void applyFadeTransition(Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(500), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    public static void makeTactile(Node node) {
        ScaleTransition stEnter = new ScaleTransition(Duration.millis(100), node);
        stEnter.setToX(1.03);
        stEnter.setToY(1.03);

        ScaleTransition stExit = new ScaleTransition(Duration.millis(100), node);
        stExit.setToX(1.0);
        stExit.setToY(1.0);

        node.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> stEnter.playFromStart());
        node.addEventHandler(MouseEvent.MOUSE_EXITED, e -> stExit.playFromStart());
    }

    public static void shake(Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(50), node);
        tt.setFromX(0);
        tt.setByX(10);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setOnFinished(e -> node.setTranslateX(0));
        tt.playFromStart();
    }
}
