package com.schoolsystem.service;

import com.schoolsystem.dao.MarkDAO;
import com.schoolsystem.dao.SemesterDAO;
import com.schoolsystem.model.Mark;
import com.schoolsystem.model.ReportTemplate;
import com.schoolsystem.model.Semester;
import com.schoolsystem.model.Student;
import com.schoolsystem.util.TemplateManager;
import org.apache.poi.xwpf.usermodel.*;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * Generates Word (.docx) report cards using Apache POI XWPF.
 * Zero iText imports — avoids Document/Cell/Table ambiguity.
 */
public class WordReportService {

    private final MarkDAO     markDAO = new MarkDAO();
    private final SemesterDAO semDAO  = new SemesterDAO();

    public File generate(Student student, int semId, String outPath) throws Exception {
        List<Mark>     marks  = markDAO.forStudentSemester(student.getId(), semId);
        Semester       sem    = semDAO.getAll().stream().filter(s -> s.getId() == semId).findFirst().orElse(null);
        double         avg    = GradingEngine.computeAverage(marks);
        double         gpa    = GradingEngine.computeGPA(marks);
        int            rank   = markDAO.getRank(student.getId(), student.getClassId(), semId);
        int            tot    = markDAO.countInClass(student.getClassId());
        ReportTemplate t      = TemplateManager.load();

        new File(outPath).getParentFile().mkdirs();

        try (XWPFDocument doc = new XWPFDocument();
             FileOutputStream fos = new FileOutputStream(outPath)) {

            // Title
            XWPFParagraph title = doc.createParagraph();
            title.setAlignment(ParagraphAlignment.CENTER);
            run(title, t.getSchoolName(), true, 14);
            run(title, "\n" + t.getTermLabel() + " REPORT CARD", true, 12);
            run(title, "\nACADEMIC YEAR " + (sem != null ? sem.getAcademicYear() : ""), false, 10);
            doc.createParagraph();

            // Student info table
            XWPFTable infoTbl = doc.createTable(3, 4);
            infoTbl.setWidth("100%");
            String[][] info = {
                {"Class:", student.getClassName(), "Number on Roll:", String.valueOf(tot)},
                {"Name:", student.getFullName(), "Position:", rank + " / " + tot},
                {"Date of Birth:", dob(student), "GPA:", String.format("%.2f / 4.0", gpa)}
            };
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 4; c++) {
                    XWPFRun rn = infoTbl.getRow(r).getCell(c).getParagraphs().get(0).createRun();
                    rn.setBold(c % 2 == 0);
                    rn.setFontSize(10);
                    rn.setText(info[r][c]);
                }
            }
            doc.createParagraph();

            // Marks table
            XWPFTable mt = doc.createTable(marks.size() + 1, 6);
            mt.setWidth("100%");
            String[] hdrs = {"Subject", "Test /40", "Exam /60", "Total /100", "Grade", "Remark"};
            XWPFTableRow hr = mt.getRow(0);
            for (int i = 0; i < hdrs.length; i++) {
                hr.getCell(i).setColor("CCDDFF");
                XWPFRun rn = hr.getCell(i).getParagraphs().get(0).createRun();
                rn.setBold(true); rn.setFontSize(9); rn.setText(hdrs[i]);
            }
            for (int i = 0; i < marks.size(); i++) {
                Mark m = marks.get(i);
                String[] vals = {
                    m.getSubjectName(),
                    fmt(m.getTestScore()),
                    fmt(m.getExamScore()),
                    fmt(m.getTotalScore()),
                    m.getGrade() != null ? m.getGrade() : "F",
                    m.getRemark() != null ? m.getRemark() : "Fail"
                };
                for (int c = 0; c < vals.length; c++) {
                    XWPFRun rn = mt.getRow(i + 1).getCell(c).getParagraphs().get(0).createRun();
                    rn.setFontSize(9); rn.setBold(c == 4); rn.setText(vals[c]);
                }
            }
            doc.createParagraph();

            // Summary
            XWPFParagraph sp = doc.createParagraph();
            XWPFRun sr = sp.createRun(); sr.setBold(true); sr.setFontSize(10);
            sr.setText(String.format("Average: %.2f%%  |  GPA: %.2f/4.0  |  Position: %d/%d  |  %s",
                    avg, gpa, rank, tot, GradingEngine.overallRemark(gpa)));
            doc.createParagraph();

            // Signatures
            XWPFTable sig = doc.createTable(1, 2);
            sig.setWidth("100%");
            sig.getRow(0).getCell(0).getParagraphs().get(0).createRun()
                    .setText("PARENTS' SIGNATURE: _______________________");
            sig.getRow(0).getCell(1).getParagraphs().get(0).createRun()
                    .setText(t.getPrincipalTitle() + ": _______________________");

            doc.write(fos);
        }
        return new File(outPath);
    }

    private static void run(XWPFParagraph p, String text, boolean bold, int size) {
        XWPFRun r = p.createRun(); r.setBold(bold); r.setFontSize(size); r.setText(text);
    }

    private static String fmt(double v) { return v == 0 ? "\u2013" : String.format("%.1f", v); }
    private static String dob(Student s) {
        return s.getDateOfBirth() != null ? s.getDateOfBirth().toString() : "";
    }
}
