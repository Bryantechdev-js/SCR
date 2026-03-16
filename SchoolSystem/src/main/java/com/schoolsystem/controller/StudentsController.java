package com.schoolsystem.controller;
import com.schoolsystem.dao.*; import com.schoolsystem.model.*;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import java.net.URL; import java.util.List; import java.util.ResourceBundle;
public class StudentsController implements Initializable {
    @FXML private TableView<Student> tbl;
    @FXML private TableColumn<Student,String> colNo,colFirst,colLast,colClass,colGender,colGuardian;
    @FXML private TableColumn<Student,Void> colActions;
    @FXML private TextField stuNoFld,firstFld,lastFld,guardianFld,guardianPhFld,searchFld;
    @FXML private TextArea addressFld; @FXML private DatePicker dobPicker;
    @FXML private ComboBox<String> genderCmb; @FXML private ComboBox<SchoolClass> classCmb;
    @FXML private Button saveBtn,clearBtn; @FXML private Label formTitle,totalLbl;
    private final StudentDAO sDao=new StudentDAO(); private final ClassDAO cDao=new ClassDAO();
    private final ObservableList<Student> list=FXCollections.observableArrayList();
    private Student editing=null;
    @Override public void initialize(URL u,ResourceBundle r){ setupTable(); setupForm(); load(); setupSearch(); }
    private void setupTable(){
        colNo.setCellValueFactory(new PropertyValueFactory<>("studentNumber"));
        colFirst.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLast.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colClass.setCellValueFactory(new PropertyValueFactory<>("className"));
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colGuardian.setCellValueFactory(new PropertyValueFactory<>("guardianName"));
        colActions.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏ Edit"); final Button d=new Button("🗑");
            {e.getStyleClass().add("btn-info");d.getStyleClass().add("btn-danger");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             d.setOnAction(ev->del(getTableView().getItems().get(getIndex())));}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(6,e,d));}
        });
        tbl.setItems(list); tbl.setPlaceholder(new Label("No students found."));
    }
    private void setupForm(){
        genderCmb.setItems(FXCollections.observableArrayList("Male","Female"));
        classCmb.setItems(FXCollections.observableArrayList(cDao.getAll()));
        stuNoFld.setText(sDao.nextNumber()); stuNoFld.setEditable(false);
    }
    private void load(){ list.setAll(sDao.getAll()); totalLbl.setText("Total: "+list.size()+" students"); }
    private void setupSearch(){ searchFld.textProperty().addListener((o,ov,nv)->{if(nv==null||nv.isBlank())load();else{list.setAll(sDao.search(nv.trim()));totalLbl.setText("Found: "+list.size());}}); }
    @FXML private void doSave(){
        if(firstFld.getText().isBlank()){AlertUtil.warning("Validation","First name required.");return;}
        if(lastFld.getText().isBlank()){AlertUtil.warning("Validation","Last name required.");return;}
        if(classCmb.getValue()==null){AlertUtil.warning("Validation","Select a class.");return;}
        Student s=editing!=null?editing:new Student();
        s.setStudentNumber(stuNoFld.getText()); s.setFirstName(firstFld.getText().trim()); s.setLastName(lastFld.getText().trim());
        s.setDateOfBirth(dobPicker.getValue()); s.setGender(genderCmb.getValue());
        s.setClassId(classCmb.getValue().getId()); s.setGuardianName(guardianFld.getText().trim());
        s.setGuardianPhone(guardianPhFld.getText().trim()); s.setAddress(addressFld.getText().trim()); s.setActive(true);
        boolean ok=editing!=null?sDao.update(s):sDao.create(s);
        if(ok){ AuditService.log(editing!=null?"UPDATE_STU":"CREATE_STU",s.getFullName());
                ToastUtil.success(tbl.getScene().getWindow(),editing!=null?"Student updated!":"Student registered!"); doClear(); load(); }
        else AlertUtil.error("Error","Failed to save student.");
    }
    private void del(Student s){ if(!AlertUtil.confirm("Delete","Delete "+s.getFullName()+"?")) return;
        if(sDao.delete(s.getId())){ AuditService.log("DELETE_STU",s.getFullName()); load(); ToastUtil.success(tbl.getScene().getWindow(),"Student removed."); }
        else AlertUtil.error("Error","Could not delete."); }
    private void fill(Student s){ editing=s; formTitle.setText("Edit Student"); stuNoFld.setText(s.getStudentNumber()); firstFld.setText(s.getFirstName()); lastFld.setText(s.getLastName()); dobPicker.setValue(s.getDateOfBirth()); genderCmb.setValue(s.getGender()); guardianFld.setText(s.getGuardianName()!=null?s.getGuardianName():""); guardianPhFld.setText(s.getGuardianPhone()!=null?s.getGuardianPhone():""); addressFld.setText(s.getAddress()!=null?s.getAddress():""); cDao.getAll().stream().filter(c->c.getId()==s.getClassId()).findFirst().ifPresent(classCmb::setValue); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Add Student"); stuNoFld.setText(sDao.nextNumber()); firstFld.clear(); lastFld.clear(); dobPicker.setValue(null); genderCmb.setValue(null); classCmb.setValue(null); guardianFld.clear(); guardianPhFld.clear(); addressFld.clear(); saveBtn.setText("Save Student"); }
}
