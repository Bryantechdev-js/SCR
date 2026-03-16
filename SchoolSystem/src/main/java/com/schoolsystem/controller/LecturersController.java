package com.schoolsystem.controller;
import com.schoolsystem.dao.UserDAO; import com.schoolsystem.model.User;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.HBox;
import java.net.URL; import java.util.ResourceBundle;
public class LecturersController implements Initializable {
    @FXML private TableView<User> tbl;
    @FXML private TableColumn<User,String> colUser,colName,colEmail,colPhone,colRole;
    @FXML private TableColumn<User,Void> colActions;
    @FXML private TextField userFld,nameFld,emailFld,phoneFld; @FXML private PasswordField passFld,confFld;
    @FXML private Button saveBtn; @FXML private Label formTitle,totalLbl;
    private final UserDAO dao=new UserDAO(); private final ObservableList<User> list=FXCollections.observableArrayList(); private User editing=null;
    @Override public void initialize(URL u,ResourceBundle r){ setupTable(); load(); }
    private void setupTable(){
        colUser.setCellValueFactory(new PropertyValueFactory<>("username")); colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email")); colPhone.setCellValueFactory(new PropertyValueFactory<>("phone")); colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colActions.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏"); final Button pw=new Button("🔑"); final Button d=new Button("🗑");
            {e.getStyleClass().add("btn-info"); pw.getStyleClass().add("btn-warning"); d.getStyleClass().add("btn-danger");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             pw.setOnAction(ev->resetPw(getTableView().getItems().get(getIndex())));
             d.setOnAction(ev->del(getTableView().getItems().get(getIndex())));}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(4,e,pw,d));}
        });
        tbl.setItems(list); tbl.setPlaceholder(new Label("No lecturers registered yet."));
    }
    private void load(){ list.setAll(dao.getLecturers()); totalLbl.setText("Total: "+list.size()+" lecturers"); }
    @FXML private void doSave(){
        if(nameFld.getText().isBlank()){AlertUtil.warning("Validation","Full name required.");return;}
        if(userFld.getText().isBlank()){AlertUtil.warning("Validation","Username required.");return;}
        if(editing==null){
            if(passFld.getText().length()<6){AlertUtil.warning("Validation","Password must be 6+ chars.");return;}
            if(!passFld.getText().equals(confFld.getText())){AlertUtil.warning("Validation","Passwords don't match.");return;}
            if(dao.usernameExists(userFld.getText().trim())){AlertUtil.warning("Validation","Username taken.");return;}
            User u=new User(); u.setUsername(userFld.getText().trim()); u.setFullName(nameFld.getText().trim()); u.setEmail(emailFld.getText().trim()); u.setPhone(phoneFld.getText().trim()); u.setPassword(passFld.getText()); u.setRole("LECTURER"); u.setActive(true);
            if(dao.create(u)){ AuditService.log("CREATE_LEC",u.getFullName()); ToastUtil.success(tbl.getScene().getWindow(),"Lecturer registered!"); doClear(); load(); }
            else AlertUtil.error("Error","Failed to register.");
        } else {
            editing.setFullName(nameFld.getText().trim()); editing.setEmail(emailFld.getText().trim()); editing.setPhone(phoneFld.getText().trim());
            if(dao.update(editing)){ AuditService.log("UPDATE_LEC",editing.getFullName()); ToastUtil.success(tbl.getScene().getWindow(),"Updated!"); doClear(); load(); }
            else AlertUtil.error("Error","Update failed.");
        }
    }
    private void resetPw(User u){ TextInputDialog d=new TextInputDialog(); d.setTitle("Reset Password"); d.setHeaderText("Reset for: "+u.getFullName()); d.setContentText("New password:"); d.showAndWait().ifPresent(p->{ if(p.length()<6){AlertUtil.warning("Validation","Min 6 chars.");return;} if(dao.resetPassword(u.getId(),p)){AuditService.log("RESET_PW",u.getUsername());ToastUtil.success(tbl.getScene().getWindow(),"Password reset.");}else AlertUtil.error("Error","Failed."); }); }
    private void del(User u){ if(!AlertUtil.confirm("Remove","Deactivate "+u.getFullName()+"?")) return; if(dao.deactivate(u.getId())){AuditService.log("DEL_LEC",u.getUsername());load();ToastUtil.success(tbl.getScene().getWindow(),"Lecturer deactivated.");} else AlertUtil.error("Error","Failed."); }
    private void fill(User u){ editing=u; formTitle.setText("Edit Lecturer"); userFld.setText(u.getUsername()); userFld.setEditable(false); nameFld.setText(u.getFullName()); emailFld.setText(u.getEmail()!=null?u.getEmail():""); phoneFld.setText(u.getPhone()!=null?u.getPhone():""); passFld.clear(); confFld.clear(); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Register Lecturer"); userFld.clear(); userFld.setEditable(true); nameFld.clear(); emailFld.clear(); phoneFld.clear(); passFld.clear(); confFld.clear(); saveBtn.setText("Save Lecturer"); }
}
