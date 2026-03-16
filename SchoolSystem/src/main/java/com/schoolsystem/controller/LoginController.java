package com.schoolsystem.controller;

import com.schoolsystem.dao.UserDAO;
import com.schoolsystem.model.User;
import com.schoolsystem.service.AuditService;
import com.schoolsystem.util.*;
import javafx.animation.*;
import javafx.application.Platform;
import javafx.fxml.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField         usernameField;
    @FXML private PasswordField     passwordField;
    @FXML private Button            loginBtn;
    @FXML private Label             errorLabel;
    @FXML private Label             versionLabel;
    @FXML private ProgressIndicator spinner;
    @FXML private VBox              formCard;
    @FXML private Button            themeBtn;

    private final UserDAO userDAO = new UserDAO();
    private int failCount = 0;
    private static final int MAX_FAILS = 5;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        versionLabel.setText("v4.0.0");
        errorLabel.setVisible(false);
        spinner.setVisible(false);
        updateThemeBtn();

        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) doLogin();
        });
        usernameField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) passwordField.requestFocus();
        });

        Platform.runLater(() -> {
            usernameField.requestFocus();
            slideIn();
        });
    }

    private void slideIn() {
        if (formCard == null) return;
        formCard.setOpacity(0);
        formCard.setTranslateY(30);

        FadeTransition fade = new FadeTransition(Duration.millis(450), formCard);
        fade.setFromValue(0);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(450), formCard);
        slide.setFromY(30);
        slide.setToY(0);

        ParallelTransition pt = new ParallelTransition(fade, slide);
        pt.play();
    }

    @FXML
    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }
        if (failCount >= MAX_FAILS) {
            showError("Account locked after " + MAX_FAILS + " failed attempts. Contact the administrator.");
            loginBtn.setDisable(true);
            return;
        }

        spinner.setVisible(true);
        loginBtn.setDisable(true);
        loginBtn.setText("Signing in\u2026");
        errorLabel.setVisible(false);

        new Thread(() -> {
            User found = userDAO.authenticate(username, password);
            Platform.runLater(() -> {
                spinner.setVisible(false);
                loginBtn.setDisable(false);
                loginBtn.setText("Sign In");
                if (found != null) {
                    failCount = 0;
                    SessionManager.getInstance().setCurrentUser(found);
                    AuditService.log("LOGIN", "User: " + username);
                    navigateToDashboard(found);
                } else {
                    failCount++;
                    int remaining = MAX_FAILS - failCount;
                    showError("Invalid credentials. " + remaining + " attempt(s) remaining.");
                    shake(loginBtn);
                    passwordField.clear();
                    passwordField.requestFocus();
                }
            });
        }).start();
    }

    private void navigateToDashboard(User user) {
        try {
            String fxml = user.isAdmin()
                    ? "/com/schoolsystem/fxml/AdminDashboard.fxml"
                    : "/com/schoolsystem/fxml/LecturerDashboard.fxml";
            Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(fxml)));
            Stage stage = (Stage) loginBtn.getScene().getWindow();
            Scene scene = new Scene(root, 1300, 780);
            ThemeManager.register(scene);

            FadeTransition ft = new FadeTransition(Duration.millis(350), root);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();

            stage.setScene(scene);
            stage.setResizable(true);
            stage.setMaximized(true);
            stage.setTitle("School System \u2014 " + user.getFullName() + " [" + user.getRole() + "]");
        } catch (IOException e) {
            AlertUtil.error("Navigation Error", "Cannot load dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void handleTheme() {
        ThemeManager.toggle();
        updateThemeBtn();
    }

    @FXML
    private void handleExit() {
        Platform.exit();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(200), errorLabel);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    private void shake(javafx.scene.Node node) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(55), node);
        tt.setCycleCount(6);
        tt.setAutoReverse(true);
        tt.setFromX(0);
        tt.setToX(8);
        tt.play();
    }

    private void updateThemeBtn() {
        if (themeBtn != null) {
            themeBtn.setText(ThemeManager.isDark() ? "\u2600 Light" : "\uD83C\uDF19 Dark");
        }
    }
}
