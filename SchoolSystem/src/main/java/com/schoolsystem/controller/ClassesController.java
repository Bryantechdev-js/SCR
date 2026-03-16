package com.schoolsystem.controller;
import com.schoolsystem.dao.*; import com.schoolsystem.model.*;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.HBox;
import java.net.URL; import java.util.List; import java.util.ResourceBundle;
public class ClassesController implements Initializable {
    @FXML private TableView<SchoolClass> tbl;
    @FXML private TableColumn<SchoolClass,Integer> colId;
    @FXML private TableColumn<SchoolClass,String> colName,colDesc;
    @FXML private TableColumn<SchoolClass,Void> colAct;
    @FXML private TextField nameFld,descFld; @FXML private Button saveBtn; @FXML private Label formTitle;
    @FXML private ComboBox<SchoolClass> assignClsCmb; @FXML private ComboBox<Subject> assignSubCmb; @FXML private ComboBox<User> assignLecCmb;
    @FXML private ListView<String> assignedList;
    private final ClassDAO dao=new ClassDAO(); private final SubjectDAO sDao=new SubjectDAO(); private final UserDAO uDao=new UserDAO();
    private final ObservableList<SchoolClass> list=FXCollections.observableArrayList(); private SchoolClass editing=null;
    @Override public void initialize(URL u,ResourceBundle r){ setupTable(); setupAssign(); load(); }
    private void setupTable(){
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); colName.setCellValueFactory(new PropertyValueFactory<>("name")); colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colAct.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏"); final Button d=new Button("🗑");
            {e.getStyleClass().add("btn-info");d.getStyleClass().add("btn-danger");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             d.setOnAction(ev->del(getTableView().getItems().get(getIndex())));}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(5,e,d));}
        });
        tbl.setItems(list); tbl.setPlaceholder(new Label("No classes yet."));
    }
    private void setupAssign(){
        assignSubCmb.setItems(FXCollections.observableArrayList(sDao.getAll()));
        assignLecCmb.setItems(FXCollections.observableArrayList(uDao.getLecturers()));
        assignClsCmb.setItems(list);
        assignClsCmb.setOnAction(e->refreshAssigned());
    }
    private void refreshAssigned(){ SchoolClass sc=assignClsCmb.getValue(); if(sc==null) return; List<Integer> ids=dao.getSubjectIds(sc.getId()); ObservableList<String> items=FXCollections.observableArrayList(); sDao.getAll().stream().filter(s->ids.contains(s.getId())).forEach(s->items.add(s.toString())); assignedList.setItems(items); }
    private void load(){ list.setAll(dao.getAll()); assignClsCmb.setItems(FXCollections.observableArrayList(list)); }
    @FXML private void doSave(){ if(nameFld.getText().isBlank()){AlertUtil.warning("Validation","Name required.");return;} SchoolClass sc=editing!=null?editing:new SchoolClass(); sc.setName(nameFld.getText().trim()); sc.setDescription(descFld.getText().trim()); boolean ok=editing!=null?dao.update(sc):dao.create(sc); if(ok){AuditService.log(editing!=null?"UPD_CLASS":"NEW_CLASS",sc.getName());ToastUtil.success(tbl.getScene().getWindow(),editing!=null?"Updated!":"Class created!");doClear();load();}else AlertUtil.error("Error","Failed."); }
    @FXML private void doAssign(){ SchoolClass sc=assignClsCmb.getValue(); Subject sub=assignSubCmb.getValue(); if(sc==null||sub==null){AlertUtil.warning("Validation","Select class and subject.");return;} User lec=assignLecCmb.getValue(); if(dao.assignSubject(sc.getId(),sub.getId(),lec!=null?lec.getId():null)){refreshAssigned();ToastUtil.success(tbl.getScene().getWindow(),"Assigned!");}else AlertUtil.error("Error","Already assigned or error."); }
    @FXML private void doRemove(){ SchoolClass sc=assignClsCmb.getValue(); Subject sub=assignSubCmb.getValue(); if(sc==null||sub==null){AlertUtil.warning("Validation","Select class and subject.");return;} dao.removeSubject(sc.getId(),sub.getId()); refreshAssigned(); ToastUtil.success(tbl.getScene().getWindow(),"Removed."); }
    private void del(SchoolClass sc){ if(!AlertUtil.confirm("Delete","Delete "+sc.getName()+"?")) return; if(dao.delete(sc.getId())){load();ToastUtil.success(tbl.getScene().getWindow(),"Deleted.");}else AlertUtil.error("Error","Cannot delete (students assigned?)."); }
    private void fill(SchoolClass sc){ editing=sc; formTitle.setText("Edit Class"); nameFld.setText(sc.getName()); descFld.setText(sc.getDescription()!=null?sc.getDescription():""); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Add Class"); nameFld.clear(); descFld.clear(); saveBtn.setText("Save Class"); }
}
