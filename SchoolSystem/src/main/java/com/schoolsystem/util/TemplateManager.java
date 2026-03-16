package com.schoolsystem.util;

import com.schoolsystem.config.DatabaseConfig;
import com.schoolsystem.model.ReportTemplate;

import java.io.*;
import java.util.Properties;

/**
 * Saves/loads ReportTemplate to ~/SchoolSystem/template.properties
 * Uses plain Properties (no JSON library needed).
 */
public class TemplateManager {
    private static final String FILE = DatabaseConfig.DATA_DIR + "/template.properties";
    private static ReportTemplate cached = null;

    public static ReportTemplate load() {
        if (cached != null) return cached;
        cached = new ReportTemplate();
        File f = new File(FILE);
        if (!f.exists()) return cached;
        try (InputStream is = new FileInputStream(f)) {
            Properties p = new Properties();
            p.load(is);
            cached.setSchoolName(p.getProperty("schoolName", cached.getSchoolName()));
            cached.setSchoolMotto(p.getProperty("schoolMotto", cached.getSchoolMotto()));
            cached.setSchoolAddress(p.getProperty("schoolAddress", cached.getSchoolAddress()));
            cached.setLogoPath(p.getProperty("logoPath", ""));
            cached.setHeaderBgColor(p.getProperty("headerBgColor", cached.getHeaderBgColor()));
            cached.setHeaderTextColor(p.getProperty("headerTextColor", cached.getHeaderTextColor()));
            cached.setTableBgColor(p.getProperty("tableBgColor", cached.getTableBgColor()));
            cached.setAccentColor(p.getProperty("accentColor", cached.getAccentColor()));
            cached.setTextColor(p.getProperty("textColor", cached.getTextColor()));
            cached.setFontFamily(p.getProperty("fontFamily", cached.getFontFamily()));
            cached.setTermLabel(p.getProperty("termLabel", cached.getTermLabel()));
            cached.setPrincipalTitle(p.getProperty("principalTitle", cached.getPrincipalTitle()));
            cached.setMinistryText(p.getProperty("ministryText", cached.getMinistryText()));
            cached.setShowQRCode(Boolean.parseBoolean(p.getProperty("showQRCode", "true")));
            cached.setShowDiscipline(Boolean.parseBoolean(p.getProperty("showDiscipline", "true")));
            cached.setShowSignatures(Boolean.parseBoolean(p.getProperty("showSignatures", "true")));
            cached.setBilingualHeader(Boolean.parseBoolean(p.getProperty("bilingualHeader", "true")));
            try { cached.setSchoolNameSize(Float.parseFloat(p.getProperty("schoolNameSize","12"))); } catch(Exception ignored){}
            try { cached.setBodySize(Float.parseFloat(p.getProperty("bodySize","9"))); } catch(Exception ignored){}
        } catch (Exception e) {
            System.err.println("Template load error: " + e.getMessage());
        }
        return cached;
    }

    public static void save(ReportTemplate t) {
        cached = t;
        new File(DatabaseConfig.DATA_DIR).mkdirs();
        Properties p = new Properties();
        p.setProperty("schoolName",     t.getSchoolName());
        p.setProperty("schoolMotto",    t.getSchoolMotto());
        p.setProperty("schoolAddress",  t.getSchoolAddress());
        p.setProperty("logoPath",       t.getLogoPath());
        p.setProperty("headerBgColor",  t.getHeaderBgColor());
        p.setProperty("headerTextColor",t.getHeaderTextColor());
        p.setProperty("tableBgColor",   t.getTableBgColor());
        p.setProperty("accentColor",    t.getAccentColor());
        p.setProperty("textColor",      t.getTextColor());
        p.setProperty("fontFamily",     t.getFontFamily());
        p.setProperty("termLabel",      t.getTermLabel());
        p.setProperty("principalTitle", t.getPrincipalTitle());
        p.setProperty("ministryText",   t.getMinistryText());
        p.setProperty("showQRCode",     String.valueOf(t.isShowQRCode()));
        p.setProperty("showDiscipline", String.valueOf(t.isShowDiscipline()));
        p.setProperty("showSignatures", String.valueOf(t.isShowSignatures()));
        p.setProperty("bilingualHeader",String.valueOf(t.isBilingualHeader()));
        p.setProperty("schoolNameSize", String.valueOf(t.getSchoolNameSize()));
        p.setProperty("bodySize",       String.valueOf(t.getBodySize()));
        try (OutputStream os = new FileOutputStream(FILE)) {
            p.store(os, "School Report Template");
        } catch (Exception e) {
            System.err.println("Template save error: " + e.getMessage());
        }
    }

    public static void invalidateCache() { cached = null; }
}
