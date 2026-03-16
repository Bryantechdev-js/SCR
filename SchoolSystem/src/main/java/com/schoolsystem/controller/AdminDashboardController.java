package com.schoolsystem.controller;
import javafx.fxml.*; import javafx.fxml.Initializable;
import javafx.scene.control.*; import javafx.scene.layout.*;
import java.net.URL; import java.util.ResourceBundle;
public class AdminDashboardController extends BaseController implements Initializable {
    @FXML private BorderPane mainPane; @FXML private StackPane contentArea;
    @FXML private Label welcomeLabel; @FXML private Label dbStatusLabel;
    @FXML private Button themeBtn;
    @FXML private Button btnHome, btnStudents, btnLecturers, btnClasses, btnSubjects;
    @FXML private Button btnMarks, btnReports, btnGrading, btnSemesters, btnBackup;

    @Override protected BorderPane getMainPane()   { return mainPane; }
    @Override protected StackPane  getContentArea() { return contentArea; }
    @Override protected Label      getWelcomeLabel(){ return welcomeLabel; }
    @Override protected Label      getDbStatusLabel(){ return dbStatusLabel; }
    @Override protected Button     getThemeBtn()    { return themeBtn; }

    @Override public void initialize(URL u, ResourceBundle r) { initHeader(); loadView("Home", btnHome); }

    @FXML private void onHome()      { loadView("Home",      btnHome); }
    @FXML private void onStudents()  { loadView("Students",  btnStudents); }
    @FXML private void onLecturers() { loadView("Lecturers", btnLecturers); }
    @FXML private void onClasses()   { loadView("Classes",   btnClasses); }
    @FXML private void onSubjects()  { loadView("Subjects",  btnSubjects); }
    @FXML private void onMarks()     { loadView("Marks",     btnMarks); }
    @FXML private void onReports()   { loadView("Reports",   btnReports); }
    @FXML private void onGrading()   { loadView("Grading",   btnGrading); }
    @FXML private void onSemesters() { loadView("Semesters", btnSemesters); }
    @FXML private void onBackup()    { loadView("Backup",    btnBackup); }
    @FXML private void onTemplate()  { loadView("Template",  null); }
    @FXML private void onTheme()     { doThemeToggle(); }
    @FXML private void onLogout()    { doLogout(); }
}
