package com.schoolsystem.controller;
import com.schoolsystem.config.DatabaseConfig; import com.schoolsystem.service.AuditService; import com.schoolsystem.util.*;
import javafx.application.Platform; import javafx.fxml.*;
import javafx.scene.control.*; import javafx.stage.*;
import java.io.*; import java.net.URL; import java.time.*; import java.time.format.*; import java.util.ResourceBundle;
public class BackupController implements Initializable {
    @FXML private TextArea logArea; @FXML private Label statusLbl; @FXML private ProgressIndicator spinner;
    @FXML private Button exportBtn,restoreBtn;
    @Override public void initialize(URL u,ResourceBundle r){ spinner.setVisible(false); log("Backup ready. Default folder: "+DatabaseConfig.DATA_DIR+"/backups"); }
    @FXML private void doExport(){ FileChooser fc=new FileChooser(); fc.setTitle("Save Backup"); fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL","*.sql")); fc.setInitialFileName("school_backup_"+LocalDate.now()+".sql"); File f=fc.showSaveDialog(exportBtn.getScene().getWindow()); if(f==null) return; setLoading(true,"Exporting..."); new Thread(()->{try{exportSQL(f);AuditService.log("BACKUP_EXPORT",f.getName());Platform.runLater(()->{setLoading(false,"");log("✔ Exported: "+f.getAbsolutePath());ToastUtil.success(exportBtn.getScene().getWindow(),"Backup exported!");});}catch(Exception e){Platform.runLater(()->{setLoading(false,"");log("✘ Error: "+e.getMessage());ToastUtil.error(exportBtn.getScene().getWindow(),"Export failed: "+e.getMessage());});}}).start(); }
    @FXML private void doAutoBackup(){ new File(DatabaseConfig.DATA_DIR+"/backups").mkdirs(); File f=new File(DatabaseConfig.DATA_DIR+"/backups/auto_"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"))+".sql"); setLoading(true,"Auto-backup..."); new Thread(()->{try{exportSQL(f);AuditService.log("AUTO_BACKUP",f.getName());Platform.runLater(()->{setLoading(false,"");log("✔ Auto-backup: "+f.getName());ToastUtil.success(exportBtn.getScene().getWindow(),"Auto-backup done!");});}catch(Exception e){Platform.runLater(()->{setLoading(false,"");log("✘ "+e.getMessage());});}}).start(); }
    @FXML private void doRestore(){ if(!AlertUtil.confirm("Restore","WARNING: This overwrites all current data!\nAre you sure?")) return; FileChooser fc=new FileChooser(); fc.setTitle("Select Backup"); fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL","*.sql")); File f=fc.showOpenDialog(restoreBtn.getScene().getWindow()); if(f==null) return; setLoading(true,"Restoring..."); new Thread(()->{try{restoreSQL(f);AuditService.log("RESTORE",f.getName());Platform.runLater(()->{setLoading(false,"");log("✔ Restored from: "+f.getName());ToastUtil.success(restoreBtn.getScene().getWindow(),"Restore complete!");});}catch(Exception e){Platform.runLater(()->{setLoading(false,"");log("✘ "+e.getMessage());ToastUtil.error(restoreBtn.getScene().getWindow(),"Restore failed: "+e.getMessage());});}}).start(); }
    private void exportSQL(File out) throws Exception {
        String[] tables={"users","classes","subjects","class_subjects","students","grading_rules","semesters","marks","audit_log"};
        try(PrintWriter pw=new PrintWriter(out)){
            pw.println("-- School System Backup "+LocalDateTime.now()); pw.println("-- DB: "+(DatabaseConfig.isMySQL()?"MySQL":"SQLite")); pw.println();
            for(String t:tables){ pw.println("-- TABLE: "+t); pw.println("DELETE FROM "+t+";");
                try(var rs=DatabaseConfig.getConnection().createStatement().executeQuery("SELECT * FROM "+t)){
                    var meta=rs.getMetaData(); int cols=meta.getColumnCount();
                    StringBuilder cn=new StringBuilder(); for(int i=1;i<=cols;i++){if(i>1)cn.append(",");cn.append(meta.getColumnName(i));}
                    while(rs.next()){ StringBuilder v=new StringBuilder(); for(int i=1;i<=cols;i++){if(i>1)v.append(",");Object o=rs.getObject(i);if(o==null)v.append("NULL");else v.append("'").append(o.toString().replace("'","''")).append("'");} pw.printf("INSERT INTO %s (%s) VALUES (%s);%n",t,cn,v); }
                } pw.println();
            }
        }
    }
    private void restoreSQL(File src) throws Exception {
        try(BufferedReader br=new BufferedReader(new FileReader(src))){ StringBuilder sb=new StringBuilder(); String line;
            while((line=br.readLine())!=null){ line=line.trim(); if(line.startsWith("--")||line.isEmpty()) continue; sb.append(line); if(line.endsWith(";")){ try{DatabaseConfig.getConnection().createStatement().execute(sb.toString().replace(";",""));}catch(Exception ignored){} sb.setLength(0); } }
        }
    }
    private void setLoading(boolean on,String msg){ spinner.setVisible(on); statusLbl.setText(msg); exportBtn.setDisable(on); restoreBtn.setDisable(on); }
    private void log(String m){ logArea.appendText(LocalDateTime.now()+" "+m+"\n"); }
}
