package com.schoolsystem.controller;

import com.schoolsystem.dao.ClassDAO;
import com.schoolsystem.dao.MarkDAO;
import com.schoolsystem.dao.SemesterDAO;
import com.schoolsystem.dao.SubjectDAO;
import com.schoolsystem.model.Mark;
import com.schoolsystem.model.SchoolClass;
import com.schoolsystem.model.Semester;
import com.schoolsystem.model.Subject;
import com.schoolsystem.service.AuditService;
import com.schoolsystem.service.GradingEngine;
import com.schoolsystem.util.SessionManager;
import com.schoolsystem.util.ToastUtil;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MarksController implements Initializable {

    @FXML private ComboBox<SchoolClass> classCmb;
    @FXML private ComboBox<Subject>     subCmb;
    @FXML private ComboBox<Semester>    semCmb;
    @FXML private TableView<Mark>        tbl;
    @FXML private TableColumn<Mark, String> colNo;
    @FXML private TableColumn<Mark, String> colNo2;
    @FXML private TableColumn<Mark, String> colName;
    @FXML private TableColumn<Mark, String> colTest;
    @FXML private TableColumn<Mark, String> colExam;
    @FXML private TableColumn<Mark, String> colTotal;
    @FXML private TableColumn<Mark, String> colGrade;
    @FXML private TableColumn<Mark, String> colRemark;
    @FXML private Label statusLbl;
    @FXML private Label avgLbl;

    private final MarkDAO      markDAO      = new MarkDAO();
    private final ClassDAO     classDAO     = new ClassDAO();
    private final SubjectDAO   subjectDAO   = new SubjectDAO();
    private final SemesterDAO semesterDAO = new SemesterDAO();
    private final ObservableList<Mark> markList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupCombos();
        setupTable();
    }

    private void setupCombos() {
        boolean isAdmin = SessionManager.getInstance().isAdmin();
        List<SchoolClass> classes;
        if (isAdmin) {
            classes = classDAO.getAll();
        } else {
            int lid = SessionManager.getInstance().getCurrentUser().getId();
            List<Integer> myIds = classDAO.getClassIdsForLecturer(lid);
            classes = classDAO.getAll().stream().filter(c -> myIds.contains(c.getId())).toList();
        }
        classCmb.setItems(FXCollections.observableArrayList(classes));
        classCmb.setOnAction(e -> {
            SchoolClass sc = classCmb.getValue();
            if (sc != null) subCmb.setItems(FXCollections.observableArrayList(subjectDAO.byClass(sc.getId())));
        });
        semCmb.setItems(FXCollections.observableArrayList(semesterDAO.getAll()));
        Semester cur = semesterDAO.getCurrent();
        if (cur != null) semCmb.setValue(cur);
    }

    private void setupTable() {
        tbl.setEditable(true);
        tbl.setItems(markList);
        tbl.setPlaceholder(new Label("Select class, subject and semester — then click Load Students."));

        colNo.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        colNo2.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().getStudentNumber()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStudentName()));

        // --- TEST SCORE COLUMN ---
        colTest.setCellValueFactory(d -> d.getValue().testScoreProperty().asString("%.1f"));
        colTest.setCellFactory(TextFieldTableCell.forTableColumn());
        colTest.setOnEditCommit(ev -> {
            try {
                double val = Double.parseDouble(ev.getNewValue().replace(",", ".").trim());
                if (val < 0 || val > 40) {
                    showStatus("Test score must be 0–40.", false);
                } else {
                    ev.getRowValue().setTestScore(val);
                    GradingEngine.applyGrade(ev.getRowValue());
                    updateAvg();
                }
            } catch (NumberFormatException ex) {
                showStatus("Invalid number.", false);
            }
            tbl.refresh();
        });

        // --- EXAM SCORE COLUMN ---
        colExam.setCellValueFactory(d -> d.getValue().examScoreProperty().asString("%.1f"));
        colExam.setCellFactory(TextFieldTableCell.forTableColumn());
        colExam.setOnEditCommit(ev -> {
            try {
                double val = Double.parseDouble(ev.getNewValue().replace(",", ".").trim());
                if (val < 0 || val > 60) {
                    showStatus("Exam score must be 0–60.", false);
                } else {
                    ev.getRowValue().setExamScore(val);
                    GradingEngine.applyGrade(ev.getRowValue());
                    updateAvg();
                }
            } catch (NumberFormatException ex) {
                showStatus("Invalid number.", false);
            }
            tbl.refresh();
        });

        // --- TOTAL SCORE COLUMN ---
        colTotal.setCellValueFactory(d -> 
            Bindings.createStringBinding(
                () -> String.format("%.1f", d.getValue().getTotalScore()),
                d.getValue().testScoreProperty(), 
                d.getValue().examScoreProperty()
            )
        );

        colGrade.setCellValueFactory(d -> d.getValue().gradeProperty());
        colGrade.setCellFactory(col -> new TableCell<Mark, String>() {
            @Override protected void updateItem(String grade, boolean empty) {
                super.updateItem(grade, empty);
                if (empty || grade == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(grade);
                    setStyle(gradeStyle(grade));
                }
            }
        });

        colRemark.setCellValueFactory(d -> d.getValue().remarkProperty());
    }

    private static String gradeStyle(String grade) {
        switch (grade) {
            case "A": return "-fx-text-fill: #16a34a; -fx-font-weight: bold;";
            case "B": return "-fx-text-fill: #2563eb; -fx-font-weight: bold;";
            case "C": return "-fx-text-fill: #d97706; -fx-font-weight: bold;";
            case "D": return "-fx-text-fill: #ea580c; -fx-font-weight: bold;";
            case "F": return "-fx-text-fill: #dc2626; -fx-font-weight: bold;";
            default:  return "";
        }
    }

    @FXML private void doLoad() {
        SchoolClass sc  = classCmb.getValue();
        Subject     sub = subCmb.getValue();
        Semester    sem = semCmb.getValue();
        if (sc == null || sub == null || sem == null) {
            ToastUtil.warning(tbl.getScene().getWindow(), "Select class, subject and semester first.");
            return;
        }
        List<Mark> loaded = markDAO.forClassSubjectSemester(sc.getId(), sub.getId(), sem.getId());
        markList.setAll(loaded);
        showStatus("Loaded " + loaded.size() + " students.", true);
        updateAvg();
    }

    @FXML private void doSaveAll() {
        if (markList.isEmpty()) { 
            ToastUtil.warning(tbl.getScene().getWindow(), "No marks loaded."); 
            return; 
        }

        SchoolClass sc  = classCmb.getValue();
        Subject     sub = subCmb.getValue();
        Semester    sem = semCmb.getValue();
        
        int saved = 0, failed = 0;

        for (Mark m : markList) {
            // 1. Sync metadata
            m.setClassId(sc.getId()); 
            m.setSubjectId(sub.getId()); 
            m.setSemesterId(sem.getId());

            // 2. CRITICAL: Calculate and sync the double totalScore field for the DAO
            // This ensures the database gets the sum of Test + Exam
            double calculatedTotal = m.getTotalScore();
            m.setTotalScore(calculatedTotal); 

            // 3. Save to DB
            if (markDAO.saveOrUpdate(m)) {
                saved++;
            } else {
                failed++;
            }
        }

        AuditService.log("SAVE_MARKS", sub.getName() + " / " + sc.getName());
        showStatus("Saved: " + saved + "  Failed: " + failed, failed == 0);
        
        if (failed == 0) {
            ToastUtil.success(tbl.getScene().getWindow(), "All " + saved + " marks saved successfully!");
        } else {
            ToastUtil.warning(tbl.getScene().getWindow(), saved + " saved, " + failed + " failed. Check database connection.");
        }
    }

    private void updateAvg() {
        if (markList.isEmpty()) { avgLbl.setText("Average: –"); return; }
        double avg = markList.stream().mapToDouble(Mark::getTotalScore).average().orElse(0);
        avgLbl.setText(String.format("Class Average: %.2f%%", avg));
    }

    private void showStatus(String msg, boolean ok) {
        statusLbl.setText(msg);
        statusLbl.setStyle(ok
                ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;"
                : "-fx-text-fill: #dc2626; -fx-font-weight: bold;");
    }
}