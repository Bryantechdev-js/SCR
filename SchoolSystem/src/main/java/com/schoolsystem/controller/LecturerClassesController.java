package com.schoolsystem.controller;
import com.schoolsystem.dao.*; import com.schoolsystem.model.*; import com.schoolsystem.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty; import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*; import javafx.fxml.*; import javafx.scene.control.*;
import java.net.URL; import java.util.*; import java.util.ResourceBundle;
public class LecturerClassesController implements Initializable {
    @FXML private TableView<Object[]> tbl;
    @FXML private TableColumn<Object[],String> colClass, colSubject;
    @FXML private TableColumn<Object[],Integer> colStudents;
    @Override public void initialize(URL u, ResourceBundle r) {
        colClass.setCellValueFactory(d->new SimpleStringProperty((String)d.getValue()[0]));
        colSubject.setCellValueFactory(d->new SimpleStringProperty((String)d.getValue()[1]));
        colStudents.setCellValueFactory(d->new SimpleIntegerProperty((int)d.getValue()[2]).asObject());
        tbl.setPlaceholder(new Label("No classes assigned. Contact the administrator."));
        int lid=SessionManager.getInstance().getCurrentUser().getId();
        ClassDAO cDao=new ClassDAO(); SubjectDAO sDao=new SubjectDAO(); StudentDAO stDao=new StudentDAO();
        ObservableList<Object[]> rows=FXCollections.observableArrayList();
        for (SchoolClass sc : cDao.getAll()) {
            if (!cDao.getClassIdsForLecturer(lid).contains(sc.getId())) continue;
            int studs=stDao.countByClass(sc.getId());
            for (Subject s : sDao.byClass(sc.getId())) rows.add(new Object[]{sc.getName(),s.toString(),studs});
            if (sDao.byClass(sc.getId()).isEmpty()) rows.add(new Object[]{sc.getName(),"(no subjects)",studs});
        }
        tbl.setItems(rows);
    }
}
