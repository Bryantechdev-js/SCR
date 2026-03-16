package com.schoolsystem.controller;
import com.schoolsystem.dao.GradingRuleDAO; import com.schoolsystem.model.GradingRule;
import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.collections.*; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.scene.control.cell.PropertyValueFactory; import javafx.scene.layout.HBox;
import java.net.URL; import java.util.ResourceBundle;
public class GradingController implements Initializable {
    @FXML private TableView<GradingRule> tbl; @FXML private TableColumn<GradingRule,String> colGrade,colRemark; @FXML private TableColumn<GradingRule,Double> colMin,colMax,colGPA; @FXML private TableColumn<GradingRule,Void> colAct;
    @FXML private TextField gradeFld,minFld,maxFld,remarkFld,gpaFld; @FXML private Button saveBtn; @FXML private Label formTitle;
    private final GradingRuleDAO dao=new GradingRuleDAO(); private final ObservableList<GradingRule> list=FXCollections.observableArrayList(); private GradingRule editing=null;
    @Override public void initialize(URL u,ResourceBundle r){
        colGrade.setCellValueFactory(new PropertyValueFactory<>("grade")); colMin.setCellValueFactory(new PropertyValueFactory<>("minScore")); colMax.setCellValueFactory(new PropertyValueFactory<>("maxScore")); colRemark.setCellValueFactory(new PropertyValueFactory<>("remark")); colGPA.setCellValueFactory(new PropertyValueFactory<>("gpaPoints"));
        colAct.setCellFactory(c->new TableCell<>(){
            final Button e=new Button("✏"); final Button d=new Button("🗑");
            {e.getStyleClass().add("btn-info");d.getStyleClass().add("btn-danger");
             e.setOnAction(ev->fill(getTableView().getItems().get(getIndex())));
             d.setOnAction(ev->{if(AlertUtil.confirm("Delete","Delete rule?"))if(dao.delete(getTableView().getItems().get(getIndex()).getId()))load();});}
            protected void updateItem(Void v,boolean empty){super.updateItem(v,empty);setGraphic(empty?null:new HBox(5,e,d));}
        });
        tbl.setItems(list); load();
    }
    private void load(){ list.setAll(dao.getAll()); }
    @FXML private void doSave(){ try{ GradingRule r=editing!=null?editing:new GradingRule(); r.setGrade(gradeFld.getText().trim().toUpperCase()); r.setMinScore(Double.parseDouble(minFld.getText())); r.setMaxScore(Double.parseDouble(maxFld.getText())); r.setRemark(remarkFld.getText().trim()); r.setGpaPoints(Double.parseDouble(gpaFld.getText())); boolean ok=editing!=null?dao.update(r):dao.create(r); if(ok){AuditService.log("GRADING",r.getGrade());ToastUtil.success(tbl.getScene().getWindow(),"Saved!");doClear();load();}else AlertUtil.error("Error","Failed."); }catch(NumberFormatException e){AlertUtil.warning("Validation","Enter valid numbers.");} }
    private void fill(GradingRule r){ editing=r; formTitle.setText("Edit Rule"); gradeFld.setText(r.getGrade()); minFld.setText(String.valueOf(r.getMinScore())); maxFld.setText(String.valueOf(r.getMaxScore())); remarkFld.setText(r.getRemark()); gpaFld.setText(String.valueOf(r.getGpaPoints())); saveBtn.setText("Update"); }
    @FXML private void doClear(){ editing=null; formTitle.setText("Add Rule"); gradeFld.clear(); minFld.clear(); maxFld.clear(); remarkFld.clear(); gpaFld.clear(); saveBtn.setText("Save"); }
}
