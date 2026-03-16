package com.schoolsystem.util;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

/**
 * Slide-in toast/snackbar notifications.
 */
public class ToastUtil {

    public enum Type { SUCCESS, ERROR, WARNING, INFO }

    public static void show(Window owner, String message, Type type) {
        if (owner == null) return;
        Platform.runLater(() -> {
            Popup popup = new Popup();

            String icon;
            String bg;
            switch (type) {
                case SUCCESS: icon = "\u2714"; bg = "#16a34a"; break;
                case ERROR:   icon = "\u2716"; bg = "#dc2626"; break;
                case WARNING: icon = "\u26A0"; bg = "#d97706"; break;
                default:      icon = "\u2139"; bg = "#2563eb"; break;
            }

            HBox box = new HBox(10);
            box.setAlignment(Pos.CENTER_LEFT);
            box.setPadding(new Insets(14, 20, 14, 20));
            box.setStyle(
                "-fx-background-color: " + bg + ";" +
                "-fx-background-radius: 10;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 14, 0, 0, 4);"
            );

            Label iconLbl = new Label(icon);
            iconLbl.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

            Label msgLbl = new Label(message);
            msgLbl.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
            msgLbl.setWrapText(true);
            msgLbl.setMaxWidth(360);

            box.getChildren().addAll(iconLbl, msgLbl);
            popup.getContent().add(box);
            popup.setAutoHide(true);

            double x = owner.getX() + owner.getWidth()  - 440;
            double y = owner.getY() + owner.getHeight() - 100;
            popup.show(owner, x, y);

            // Fade + slide in
            FadeTransition     fadeIn  = new FadeTransition(Duration.millis(200), box);
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(200), box);
            fadeIn.setFromValue(0); fadeIn.setToValue(1);
            slideIn.setFromY(20);   slideIn.setToY(0);
            new ParallelTransition(fadeIn, slideIn).play();

            // Auto-dismiss after 3 seconds
            PauseTransition pause = new PauseTransition(Duration.seconds(3));
            pause.setOnFinished(e -> {
                FadeTransition fadeOut = new FadeTransition(Duration.millis(250), box);
                fadeOut.setFromValue(1);
                fadeOut.setToValue(0);
                fadeOut.setOnFinished(ev -> popup.hide());
                fadeOut.play();
            });
            pause.play();
        });
    }

    public static void success(Window w, String msg) { show(w, msg, Type.SUCCESS); }
    public static void error  (Window w, String msg) { show(w, msg, Type.ERROR);   }
    public static void warning(Window w, String msg) { show(w, msg, Type.WARNING); }
    public static void info   (Window w, String msg) { show(w, msg, Type.INFO);    }
}
