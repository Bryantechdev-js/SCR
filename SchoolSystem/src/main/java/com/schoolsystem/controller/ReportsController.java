package com.schoolsystem.controller;

import com.schoolsystem.dao.ClassDAO;
import com.schoolsystem.dao.MarkDAO;
import com.schoolsystem.dao.SemesterDAO;
import com.schoolsystem.dao.StudentDAO;
import com.schoolsystem.model.Mark;
import com.schoolsystem.model.SchoolClass;
import com.schoolsystem.model.Semester;
import com.schoolsystem.model.Student;
import com.schoolsystem.service.AuditService;
import com.schoolsystem.service.GradingEngine;
import com.schoolsystem.service.ReportCardService;
import com.schoolsystem.util.QRUtil;
import com.schoolsystem.util.SessionManager;
import com.schoolsystem.util.ToastUtil;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import java.awt.Desktop;
import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class ReportsController implements Initializable {

    @FXML private ComboBox<SchoolClass> classCmb;
    @FXML private ComboBox<Student>     stuCmb;
    @FXML private ComboBox<Semester>    semCmb;
    @FXML private Button btnPDF;
    @FXML private Button btnWord;
    @FXML private Button btnExcel;
    @FXML private Button btnAllPDF;
    @FXML private Label  statusLbl;
    @FXML private ProgressIndicator spinner;

    @FXML private TableView<Mark>           tbl;
    @FXML private TableColumn<Mark, String> colSubj;
    @FXML private TableColumn<Mark, String> colTest;
    @FXML private TableColumn<Mark, String> colExam;
    @FXML private TableColumn<Mark, String> colTotal;
    @FXML private TableColumn<Mark, String> colGrade;
    @FXML private TableColumn<Mark, String> colRemark;

    @FXML private Label    avgLbl;
    @FXML private Label    gpaLbl;
    @FXML private Label    posLbl;
    @FXML private Label    remarkLbl;
    @FXML private ImageView qrView;
    @FXML private Label     qrLabel;

    private final ClassDAO          classDAO   = new ClassDAO();
    private final StudentDAO        studentDAO = new StudentDAO();
    private final SemesterDAO       semDAO     = new SemesterDAO();
    private final MarkDAO           markDAO    = new MarkDAO();
    private final ReportCardService service    = new ReportCardService();

    private final ObservableList<Mark> markList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupCombos();
        setupTable();
        spinner.setVisible(false);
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
            if (sc != null) stuCmb.setItems(FXCollections.observableArrayList(studentDAO.byClass(sc.getId())));
        });
        semCmb.setItems(FXCollections.observableArrayList(semDAO.getAll()));
        Semester cur = semDAO.getCurrent();
        if (cur != null) semCmb.setValue(cur);
        stuCmb.setOnAction(e -> loadPreview());
        semCmb.setOnAction(e -> loadPreview());
    }

    private void setupTable() {
        colSubj.setCellValueFactory(d  -> new SimpleStringProperty(d.getValue().getSubjectName()));
        colTest.setCellValueFactory(d  -> new SimpleStringProperty(String.format("%.1f", d.getValue().getTestScore())));
        colExam.setCellValueFactory(d  -> new SimpleStringProperty(String.format("%.1f", d.getValue().getExamScore())));
        colTotal.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f", d.getValue().getTotalScore())));
        colGrade.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getGrade() != null ? d.getValue().getGrade() : "\u2013"));
        colGrade.setCellFactory(col -> new TableCell<Mark, String>() {
            @Override protected void updateItem(String grade, boolean empty) {
                super.updateItem(grade, empty);
                if (empty || grade == null) { setText(null); setStyle(""); return; }
                setText(grade);
                setStyle(gradeStyle(grade));
            }
        });
        colRemark.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getRemark() != null ? d.getValue().getRemark() : "\u2013"));
        tbl.setItems(markList);
        tbl.setPlaceholder(new Label("Select a student and semester to preview."));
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

    private void loadPreview() {
        Student  stu = stuCmb.getValue();
        Semester sem = semCmb.getValue();
        if (stu == null || sem == null) return;

        List<Mark> marks = markDAO.forStudentSemester(stu.getId(), sem.getId());
        markList.setAll(marks);

        double avg  = GradingEngine.computeAverage(marks);
        double gpa  = GradingEngine.computeGPA(marks);
        int    rank = markDAO.getRank(stu.getId(), stu.getClassId(), sem.getId());
        int    tot  = markDAO.countInClass(stu.getClassId());

        avgLbl.setText(String.format("%.2f%%", avg));
        gpaLbl.setText(String.format("%.2f / 4.0", gpa));
        posLbl.setText(rank + " / " + tot);
        remarkLbl.setText(GradingEngine.overallRemark(gpa));
        remarkLbl.setStyle(gpa >= 2.0
                ? "-fx-text-fill: #16a34a; -fx-font-weight: bold;"
                : "-fx-text-fill: #dc2626; -fx-font-weight: bold;");

        // Generate QR asynchronously
        if (qrView != null) {
            String payload = QRUtil.buildPayload(
                    stu.getFullName(), stu.getStudentNumber(), stu.getClassName(),
                    sem.toString(), avg, gpa, rank);
            new Thread(() -> {
                Image img = QRUtil.toFXImage(payload, 150);
                Platform.runLater(() -> {
                    if (img != null) qrView.setImage(img);
                    if (qrLabel != null) qrLabel.setText("Scan to verify report");
                });
            }).start();
        }
    }

    @FXML private void doPDF()   { exportReport("PDF"); }
    @FXML private void doWord()  { exportReport("WORD"); }
    @FXML private void doExcel() { exportReport("EXCEL"); }

    private void exportReport(String format) {
        Student  stu = stuCmb.getValue();
        Semester sem = semCmb.getValue();
        if (stu == null || sem == null) {
            ToastUtil.warning(btnPDF.getScene().getWindow(), "Select a student and semester first.");
            return;
        }

        String extension;
        String filterLabel;
        switch (format) {
            case "WORD":  extension = "*.docx"; filterLabel = "Word Document"; break;
            case "EXCEL": extension = "*.xlsx"; filterLabel = "Excel Workbook"; break;
            default:      extension = "*.pdf";  filterLabel = "PDF File"; break;
        }

        FileChooser fc = new FileChooser();
        fc.setTitle("Save " + format + " Report Card");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter(filterLabel, extension));
        fc.setInitialFileName(stu.getStudentNumber() + "_report_" +
                sem.getName().replace(" ", "_") + extension.replace("*", ""));
        File file = fc.showSaveDialog(btnPDF.getScene().getWindow());
        if (file == null) return;

        setLoading(true, "Generating " + format + "...");
        new Thread(() -> {
            try {
                File result;
                switch (format) {
                    case "WORD":  result = service.generateWord(stu, sem.getId(), file.getAbsolutePath());  break;
                    case "EXCEL": result = service.generateExcel(stu, sem.getId(), file.getAbsolutePath()); break;
                    default:      result = service.generatePDF(stu, sem.getId(), file.getAbsolutePath());   break;
                }
                File finalResult = result;
                Platform.runLater(() -> {
                    setLoading(false, "");
                    AuditService.log("EXPORT_" + format, stu.getFullName());
                    ToastUtil.success(btnPDF.getScene().getWindow(), format + " report saved successfully!");
                    openFile(finalResult);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    setLoading(false, "");
                    ToastUtil.error(btnPDF.getScene().getWindow(), "Export failed: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML private void doAllPDF() {
        SchoolClass sc  = classCmb.getValue();
        Semester    sem = semCmb.getValue();
        if (sc == null || sem == null) {
            ToastUtil.warning(btnAllPDF.getScene().getWindow(), "Select a class and semester first.");
            return;
        }
        DirectoryChooser dc = new DirectoryChooser();
        dc.setTitle("Select output folder for all report cards");
        File dir = dc.showDialog(btnAllPDF.getScene().getWindow());
        if (dir == null) return;

        List<Student> students = studentDAO.byClass(sc.getId());
        if (students.isEmpty()) {
            ToastUtil.warning(btnAllPDF.getScene().getWindow(), "No students found in this class.");
            return;
        }

        setLoading(true, "Generating " + students.size() + " reports...");
        new Thread(() -> {
            int ok = 0, fail = 0;
            for (Student s : students) {
                try {
                    String path = dir.getAbsolutePath() + "/" + s.getStudentNumber() + "_report.pdf";
                    service.generatePDF(s, sem.getId(), path);
                    ok++;
                } catch (Exception e) {
                    fail++;
                }
            }
            int finalOk = ok, finalFail = fail;
            Platform.runLater(() -> {
                setLoading(false, "");
                AuditService.log("BATCH_PDF", sc.getName() + " — " + finalOk + " reports");
                ToastUtil.success(btnAllPDF.getScene().getWindow(),
                        "Generated " + finalOk + " PDFs!  Failed: " + finalFail);
            });
        }).start();
    }

    private void setLoading(boolean on, String message) {
        spinner.setVisible(on);
        statusLbl.setText(message);
        btnPDF.setDisable(on);
        btnWord.setDisable(on);
        btnExcel.setDisable(on);
        btnAllPDF.setDisable(on);
    }

    private void openFile(File file) {
        try {
            if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(file);
        } catch (Exception ignored) {}
    }
}
