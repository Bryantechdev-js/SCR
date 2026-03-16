package com.schoolsystem.controller;

import javafx.fxml.*; import javafx.fxml.Initializable;
import javafx.scene.control.*; import javafx.scene.layout.*;
import java.net.URL; import java.util.ResourceBundle;

public class LecturerDashboardController extends BaseController implements Initializable {
    @FXML private BorderPane mainPane; @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel; @FXML private Label dbStatusLabel;
    @FXML private Button themeBtn;
    @FXML private Button btnHome, btnClasses, btnMarks, btnReports, btnLogout;

    @Override protected BorderPane getMainPane()   { return mainPane; }
    @Override protected StackPane  getContentArea() { return contentArea; }
    @Override protected Label      getWelcomeLabel(){ return welcomeLabel; }
    @Override protected Label      getDbStatusLabel(){ return dbStatusLabel; }
    @Override protected Button     getThemeBtn()    { return themeBtn; }

    @Override public void initialize(URL u, ResourceBundle r) { initHeader(); loadView("LecturerHome", btnHome); }

    @FXML private void onHome()    { loadView("LecturerHome",    btnHome); }
    @FXML private void onClasses() { loadView("LecturerClasses", btnClasses); }
    @FXML private void onMarks()   { loadView("Marks",           btnMarks); }
    @FXML private void onReports() { loadView("Reports",         btnReports); }
    @FXML private void onTheme()   { doThemeToggle(); }
    @FXML private void onLogout()  { doLogout(); }
}
