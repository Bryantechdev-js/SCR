package com.schoolsystem;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.util.DatabaseInitializer;
import com.schoolsystem.util.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Init theme preference
        ThemeManager.init();

        // Connect to DB (MySQL → SQLite)
        DatabaseConfig.initialize();
        DatabaseInitializer.createTables();
        DatabaseInitializer.createDefaultAdmin();

        // Load login screen
        Parent root = FXMLLoader.load(
            Objects.requireNonNull(getClass().getResource("/com/schoolsystem/fxml/Login.fxml")));

        Scene scene = new Scene(root, 920, 620);
        ThemeManager.register(scene);

        stage.setTitle("Primary School Academic System");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.centerOnScreen();
        stage.show();
    }

    @Override
    public void stop() {
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
