package com.schoolsystem.controller;
import com.schoolsystem.dao.*; import com.schoolsystem.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.*; import javafx.scene.control.Label;
import java.net.URL; import java.time.LocalDate; import java.util.List; import java.util.ResourceBundle;
public class LecturerHomeController implements Initializable {
    @FXML private Label welcomeLbl, myClasses, myStudents, dateLbl, dbLbl;
    @Override public void initialize(URL u, ResourceBundle r) {
        var user=SessionManager.getInstance().getCurrentUser();
        welcomeLbl.setText("Hello, "+user.getFullName()+"!"); dateLbl.setText("Today: "+LocalDate.now());
        dbLbl.setText(com.schoolsystem.config.DatabaseConfig.isMySQL()?"DB: MySQL":"DB: SQLite (offline)");
        new Thread(() -> {
            ClassDAO cDao=new ClassDAO(); StudentDAO sDao=new StudentDAO();
            List<Integer> ids=cDao.getClassIdsForLecturer(user.getId());
            int studs=ids.stream().mapToInt(sDao::countByClass).sum();
            Platform.runLater(()->{myClasses.setText(String.valueOf(ids.size()));myStudents.setText(String.valueOf(studs));});
        }).start();
    }
}
