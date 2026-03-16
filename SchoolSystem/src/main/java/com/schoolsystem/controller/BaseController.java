package com.schoolsystem.controller;

import com.schoolsystem.service.AuditService;
import com.schoolsystem.util.*;
import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.util.Objects;

/**
 * Shared behaviour for Admin and Lecturer dashboard controllers.
 */
public abstract class BaseController {

    protected abstract BorderPane getMainPane();
    protected abstract StackPane  getContentArea();
    protected abstract Label      getWelcomeLabel();
    protected abstract Label      getDbStatusLabel();
    protected abstract Button     getThemeBtn();

    protected Button activeBtn;

    protected void initHeader() {
        var user  = SessionManager.getInstance().getCurrentUser();
        getWelcomeLabel().setText("Welcome, " + user.getFullName());

        boolean mysql = com.schoolsystem.config.DatabaseConfig.isMySQL();
        getDbStatusLabel().setText(mysql ? "\u25CF MySQL" : "\u25CF SQLite");
        getDbStatusLabel().setStyle(mysql
                ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;"
                : "-fx-text-fill: #f59e0b; -fx-font-weight: bold;");

        updateThemeBtn();
    }

    protected void loadView(String viewName, Button navButton) {
        if (activeBtn != null) activeBtn.getStyleClass().remove("nav-active");
        if (navButton != null) { navButton.getStyleClass().add("nav-active"); activeBtn = navButton; }

        try {
            String resource = "/com/schoolsystem/fxml/" + viewName + ".fxml";
            Parent view = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(resource)));
            getContentArea().getChildren().setAll(view);

            FadeTransition fade = new FadeTransition(Duration.millis(200), view);
            fade.setFromValue(0);
            fade.setToValue(1);
            fade.play();
        } catch (IOException e) {
            ToastUtil.error(getMainPane().getScene().getWindow(), "Cannot load view: " + viewName);
            e.printStackTrace();
        }
    }

    protected void doLogout() {
        if (!AlertUtil.confirm("Logout", "Are you sure you want to log out?")) return;

        AuditService.log("LOGOUT", "User logged out");
        SessionManager.getInstance().logout();

        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(
                    getClass().getResource("/com/schoolsystem/fxml/Login.fxml")));
            Stage stage = (Stage) getMainPane().getScene().getWindow();
            Scene scene = new Scene(root, 920, 620);
            ThemeManager.register(scene);
            stage.setScene(scene);
            stage.setMaximized(false);
            stage.setResizable(false);
            stage.centerOnScreen();
        } catch (IOException e) {
            AlertUtil.error("Error", "Cannot navigate to login screen.");
        }
    }

    protected void doThemeToggle() {
        ThemeManager.toggle();
        updateThemeBtn();
        ToastUtil.info(getMainPane().getScene().getWindow(),
                ThemeManager.isDark() ? "Dark mode on" : "Light mode on");
    }

    protected void updateThemeBtn() {
        Button btn = getThemeBtn();
        if (btn != null) btn.setText(ThemeManager.isDark() ? "\u2600" : "\uD83C\uDF19");
    }
}
