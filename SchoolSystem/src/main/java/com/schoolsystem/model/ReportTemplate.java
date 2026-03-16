package com.schoolsystem.model;

/**
 * Stores user-defined report card customizations (colors, fonts, layout, logo).
 * Persisted as JSON in ~/SchoolSystem/report_template.json
 */
public class ReportTemplate {
    private String schoolName   = "PRIMARY SCHOOL ACADEMIC SYSTEM";
    private String schoolMotto  = "Excellence \u2013 Discipline \u2013 Hard Work";
    private String schoolAddress = "MINDOUROU";
    private String logoPath     = "";           // path to logo image file

    // Colors stored as hex strings e.g. "#2563EB"
    private String headerBgColor   = "#1e3a5f";
    private String headerTextColor = "#FFFFFF";
    private String tableBgColor    = "#f0f4ff";
    private String accentColor     = "#2563EB";
    private String textColor       = "#1e293b";

    // Font sizes
    private float schoolNameSize  = 12f;
    private float titleSize       = 11f;
    private float bodySize        = 9f;
    private float smallSize       = 7.5f;

    // Font family (Helvetica, Times-Roman, Courier)
    private String fontFamily = "Helvetica";

    // Layout options
    private boolean showQRCode     = true;
    private boolean showDiscipline = true;
    private boolean showSignatures = true;
    private boolean bilingualHeader = true;
    private String  termLabel      = "THIRD TERM";
    private String  principalTitle = "PRINCIPAL";
    private String  ministryText   = "MINISTRY OF BASIC EDUCATION";

    // Getters & setters
    public String getSchoolName() { return schoolName; } public void setSchoolName(String v) { schoolName=v; }
    public String getSchoolMotto() { return schoolMotto; } public void setSchoolMotto(String v) { schoolMotto=v; }
    public String getSchoolAddress() { return schoolAddress; } public void setSchoolAddress(String v) { schoolAddress=v; }
    public String getLogoPath() { return logoPath; } public void setLogoPath(String v) { logoPath=v; }
    public String getHeaderBgColor() { return headerBgColor; } public void setHeaderBgColor(String v) { headerBgColor=v; }
    public String getHeaderTextColor() { return headerTextColor; } public void setHeaderTextColor(String v) { headerTextColor=v; }
    public String getTableBgColor() { return tableBgColor; } public void setTableBgColor(String v) { tableBgColor=v; }
    public String getAccentColor() { return accentColor; } public void setAccentColor(String v) { accentColor=v; }
    public String getTextColor() { return textColor; } public void setTextColor(String v) { textColor=v; }
    public float getSchoolNameSize() { return schoolNameSize; } public void setSchoolNameSize(float v) { schoolNameSize=v; }
    public float getTitleSize() { return titleSize; } public void setTitleSize(float v) { titleSize=v; }
    public float getBodySize() { return bodySize; } public void setBodySize(float v) { bodySize=v; }
    public float getSmallSize() { return smallSize; } public void setSmallSize(float v) { smallSize=v; }
    public String getFontFamily() { return fontFamily; } public void setFontFamily(String v) { fontFamily=v; }
    public boolean isShowQRCode() { return showQRCode; } public void setShowQRCode(boolean v) { showQRCode=v; }
    public boolean isShowDiscipline() { return showDiscipline; } public void setShowDiscipline(boolean v) { showDiscipline=v; }
    public boolean isShowSignatures() { return showSignatures; } public void setShowSignatures(boolean v) { showSignatures=v; }
    public boolean isBilingualHeader() { return bilingualHeader; } public void setBilingualHeader(boolean v) { bilingualHeader=v; }
    public String getTermLabel() { return termLabel; } public void setTermLabel(String v) { termLabel=v; }
    public String getPrincipalTitle() { return principalTitle; } public void setPrincipalTitle(String v) { principalTitle=v; }
    public String getMinistryText() { return ministryText; } public void setMinistryText(String v) { ministryText=v; }
}
