package com.schoolsystem.controller;
import com.schoolsystem.dao.*;
import com.schoolsystem.model.Semester;
import javafx.application.Platform;
import javafx.fxml.*; import javafx.scene.control.Label;
import java.net.URL; import java.time.LocalDate; import java.util.ResourceBundle;
public class HomeController implements Initializable {
    @FXML private Label totalStudents, totalClasses, totalSubjects, totalLecturers;
    @FXML private Label currentSemLabel, dateLabel, dbLabel;
    @Override public void initialize(URL u, ResourceBundle r) {
        dateLabel.setText("Today: "+LocalDate.now());
        dbLabel.setText(com.schoolsystem.config.DatabaseConfig.isMySQL()?"Database: MySQL (XAMPP)":"Database: SQLite (offline)");
        new Thread(() -> {
            int st=new StudentDAO().count(), cl=new ClassDAO().count(), su=new SubjectDAO().count(), le=new UserDAO().getLecturers().size();
            Semester sem=new SemesterDAO().getCurrent();
            Platform.runLater(() -> {
                totalStudents.setText(String.valueOf(st)); totalClasses.setText(String.valueOf(cl));
                totalSubjects.setText(String.valueOf(su)); totalLecturers.setText(String.valueOf(le));
                currentSemLabel.setText(sem!=null?sem.toString():"Not set");
            });
        }).start();
    }
}
