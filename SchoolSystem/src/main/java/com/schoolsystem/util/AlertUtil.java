package com.schoolsystem.util;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import java.util.Optional;

public class AlertUtil {
    public static void info(String title, String msg) { show(Alert.AlertType.INFORMATION, title, msg); }
    public static void error(String title, String msg) { show(Alert.AlertType.ERROR, title, msg); }
    public static void warning(String title, String msg) { show(Alert.AlertType.WARNING, title, msg); }
    public static boolean confirm(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle(title); a.setHeaderText(null); a.setContentText(msg);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == ButtonType.OK;
    }
    private static void show(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type); a.setTitle(title); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
