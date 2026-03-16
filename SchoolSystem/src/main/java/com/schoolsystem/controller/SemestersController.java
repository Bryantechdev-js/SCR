package com.schoolsystem.controller;
import com.schoolsystem.dao.SemesterDAO; import com.schoolsystem.model.Semester;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.HBox;
import java.net.URL; import java.util.ResourceBundle;
public class SemestersController implements Initializable {
    @FXML private TableView<Semester> tbl; @FXML private TableColumn<Semester,Integer> colId; @FXML private TableColumn<Semester,String> colName,colYear; @FXML private TableColumn<Semester,Void> colAct;
    @FXML private TextField nameFld,yearFld; @FXML private CheckBox currentChk; @FXML private Button saveBtn; @FXML private Label formTitle;
    private final SemesterDAO dao=new SemesterDAO(); private final ObservableList<Semester> list=FXCollections.observableArrayList(); private Semester editing=null;
    @Override public void initialize(URL u,ResourceBundle r){
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); colName.setCellValueFactory(new PropertyValueFactory<>("name")); colYear.setCellValueFactory(new PropertyValueFactory<>("academicYear"));
        colAct.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏"); final Button cur=new Button("⭐ Set Current");
            {e.getStyleClass().add("btn-info");cur.getStyleClass().add("btn-success");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             cur.setOnAction(ev->{dao.setCurrent(getTableView().getItems().get(getIndex()).getId());load();ToastUtil.success(tbl.getScene().getWindow(),"Current semester updated!");});}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(5,e,cur));}
        });
        tbl.setItems(list); load();
    }
    private void load(){ list.setAll(dao.getAll()); }
    @FXML private void doSave(){ if(nameFld.getText().isBlank()||yearFld.getText().isBlank()){AlertUtil.warning("Validation","Name and year required.");return;} Semester s=editing!=null?editing:new Semester(); s.setName(nameFld.getText().trim()); s.setAcademicYear(yearFld.getText().trim()); s.setCurrent(currentChk.isSelected()); boolean ok=editing!=null?dao.update(s):dao.create(s); if(ok){if(s.isCurrent())dao.setCurrent(s.getId());AuditService.log("SEM",s.getName());ToastUtil.success(tbl.getScene().getWindow(),"Saved!");doClear();load();}else AlertUtil.error("Error","Failed."); }
    private void fill(Semester s){ editing=s; formTitle.setText("Edit Semester"); nameFld.setText(s.getName()); yearFld.setText(s.getAcademicYear()); currentChk.setSelected(s.isCurrent()); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Add Semester"); nameFld.clear(); yearFld.clear(); currentChk.setSelected(false); saveBtn.setText("Save"); }
}
