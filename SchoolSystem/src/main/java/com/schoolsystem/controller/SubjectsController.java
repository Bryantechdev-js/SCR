package com.schoolsystem.controller;
import com.schoolsystem.dao.SubjectDAO; import com.schoolsystem.model.Subject;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.HBox;
import java.net.URL; import java.util.ResourceBundle;
public class SubjectsController implements Initializable {
    @FXML private TableView<Subject> tbl; @FXML private TableColumn<Subject,Integer> colId; @FXML private TableColumn<Subject,String> colName,colCode,colDesc; @FXML private TableColumn<Subject,Void> colAct;
    @FXML private TextField nameFld,codeFld; @FXML private TextArea descFld; @FXML private Button saveBtn; @FXML private Label formTitle,totalLbl;
    private final SubjectDAO dao=new SubjectDAO(); private final ObservableList<Subject> list=FXCollections.observableArrayList(); private Subject editing=null;
    @Override public void initialize(URL u,ResourceBundle r){
        colId.setCellValueFactory(new PropertyValueFactory<>("id")); colName.setCellValueFactory(new PropertyValueFactory<>("name")); colCode.setCellValueFactory(new PropertyValueFactory<>("code")); colDesc.setCellValueFactory(new PropertyValueFactory<>("description"));
        colAct.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏"); final Button d=new Button("🗑");
            {e.getStyleClass().add("btn-info");d.getStyleClass().add("btn-danger");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             d.setOnAction(ev->del(getTableView().getItems().get(getIndex())));}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(5,e,d));}
        });
        tbl.setItems(list); tbl.setPlaceholder(new Label("No subjects yet.")); load();
    }
    private void load(){ list.setAll(dao.getAll()); totalLbl.setText("Total: "+list.size()); }
    @FXML private void doSave(){ if(nameFld.getText().isBlank()||codeFld.getText().isBlank()){AlertUtil.warning("Validation","Name and code required.");return;} if(editing==null&&dao.codeExists(codeFld.getText().trim().toUpperCase())){AlertUtil.warning("Validation","Code exists.");return;} Subject s=editing!=null?editing:new Subject(); s.setName(nameFld.getText().trim()); s.setCode(codeFld.getText().trim().toUpperCase()); s.setDescription(descFld.getText().trim()); boolean ok=editing!=null?dao.update(s):dao.create(s); if(ok){AuditService.log("SUBJ",s.getName());ToastUtil.success(tbl.getScene().getWindow(),"Saved!");doClear();load();}else AlertUtil.error("Error","Failed."); }
    private void del(Subject s){ if(!AlertUtil.confirm("Delete","Delete "+s.getName()+"?")) return; if(dao.delete(s.getId())){load();ToastUtil.success(tbl.getScene().getWindow(),"Deleted.");}else AlertUtil.error("Error","Failed."); }
    private void fill(Subject s){ editing=s; formTitle.setText("Edit Subject"); nameFld.setText(s.getName()); codeFld.setText(s.getCode()); descFld.setText(s.getDescription()!=null?s.getDescription():""); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Add Subject"); nameFld.clear(); codeFld.clear(); descFld.clear(); saveBtn.setText("Save"); }
}
