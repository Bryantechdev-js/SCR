package com.schoolsystem.controller;
import com.schoolsystem.model.ReportTemplate; import com.schoolsystem.util.*;
import javafx.fxml.*; import javafx.scene.control.*; import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import java.io.File; import java.net.URL; import java.util.ResourceBundle;
public class TemplateController implements Initializable {
    @FXML private TextField schoolNameFld,mottoFld,addressFld,ministryFld,principalFld,termLabelFld;
    @FXML private ColorPicker headerBgPicker,headerFgPicker,accentPicker,tableBgPicker,textPicker;
    @FXML private Slider schoolNameSizeSlider,bodySizeSlider;
    @FXML private ComboBox<String> fontCmb;
    @FXML private CheckBox showQRChk,showDisciplineChk,showSigChk,bilingualChk;
    @FXML private Label logoPathLbl; @FXML private Button saveBtn;
    private ReportTemplate tpl;
    @Override public void initialize(URL u,ResourceBundle r){
        fontCmb.setItems(javafx.collections.FXCollections.observableArrayList("Helvetica","Times-Roman","Courier"));
        tpl=TemplateManager.load();
        schoolNameFld.setText(tpl.getSchoolName()); mottoFld.setText(tpl.getSchoolMotto());
        addressFld.setText(tpl.getSchoolAddress()); ministryFld.setText(tpl.getMinistryText());
        principalFld.setText(tpl.getPrincipalTitle()); termLabelFld.setText(tpl.getTermLabel());
        headerBgPicker.setValue(Color.web(tpl.getHeaderBgColor())); headerFgPicker.setValue(Color.web(tpl.getHeaderTextColor()));
        accentPicker.setValue(Color.web(tpl.getAccentColor())); tableBgPicker.setValue(Color.web(tpl.getTableBgColor()));
        textPicker.setValue(Color.web(tpl.getTextColor()));
        schoolNameSizeSlider.setValue(tpl.getSchoolNameSize()); bodySizeSlider.setValue(tpl.getBodySize());
        fontCmb.setValue(tpl.getFontFamily());
        showQRChk.setSelected(tpl.isShowQRCode()); showDisciplineChk.setSelected(tpl.isShowDiscipline());
        showSigChk.setSelected(tpl.isShowSignatures()); bilingualChk.setSelected(tpl.isBilingualHeader());
        logoPathLbl.setText(tpl.getLogoPath().isEmpty()?"(no logo)":tpl.getLogoPath());
    }
    @FXML private void pickLogo(){
        FileChooser fc=new FileChooser(); fc.setTitle("Select School Logo");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images","*.png","*.jpg","*.jpeg","*.gif"));
        File f=fc.showOpenDialog(saveBtn.getScene().getWindow());
        if(f!=null){tpl.setLogoPath(f.getAbsolutePath());logoPathLbl.setText(f.getName());}
    }
    @FXML private void doSave(){
        tpl.setSchoolName(schoolNameFld.getText()); tpl.setSchoolMotto(mottoFld.getText());
        tpl.setSchoolAddress(addressFld.getText()); tpl.setMinistryText(ministryFld.getText());
        tpl.setPrincipalTitle(principalFld.getText()); tpl.setTermLabel(termLabelFld.getText());
        tpl.setHeaderBgColor(toHex(headerBgPicker.getValue())); tpl.setHeaderTextColor(toHex(headerFgPicker.getValue()));
        tpl.setAccentColor(toHex(accentPicker.getValue())); tpl.setTableBgColor(toHex(tableBgPicker.getValue()));
        tpl.setTextColor(toHex(textPicker.getValue()));
        tpl.setSchoolNameSize((float)schoolNameSizeSlider.getValue()); tpl.setBodySize((float)bodySizeSlider.getValue());
        tpl.setFontFamily(fontCmb.getValue());
        tpl.setShowQRCode(showQRChk.isSelected()); tpl.setShowDiscipline(showDisciplineChk.isSelected());
        tpl.setShowSignatures(showSigChk.isSelected()); tpl.setBilingualHeader(bilingualChk.isSelected());
        TemplateManager.save(tpl); ToastUtil.success(saveBtn.getScene().getWindow(),"Template saved! New PDFs will use these settings.");
    }
    @FXML private void doReset(){ TemplateManager.invalidateCache(); tpl=new ReportTemplate(); TemplateManager.save(tpl); initialize(null,null); ToastUtil.info(saveBtn.getScene().getWindow(),"Reset to defaults."); }
    private String toHex(Color c){ return String.format("#%02X%02X%02X",(int)(c.getRed()*255),(int)(c.getGreen()*255),(int)(c.getBlue()*255)); }
}
