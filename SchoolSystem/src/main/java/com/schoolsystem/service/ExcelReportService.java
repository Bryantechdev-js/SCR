package com.schoolsystem.service;

import com.schoolsystem.dao.MarkDAO;
import com.schoolsystem.dao.SemesterDAO;
import com.schoolsystem.model.Mark;
import com.schoolsystem.model.ReportTemplate;
import com.schoolsystem.model.Semester;
import com.schoolsystem.model.Student;
import com.schoolsystem.util.TemplateManager;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/**
 * Generates Excel (.xlsx) report cards using Apache POI XSSF.
 * Zero iText imports — avoids Cell/Table/HorizontalAlignment ambiguity.
 */
public class ExcelReportService {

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

        try (XSSFWorkbook wb  = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(outPath)) {

            Sheet sheet = wb.createSheet("Report Card");
            sheet.setColumnWidth(0, 6000);
            for (int i = 1; i <= 7; i++) sheet.setColumnWidth(i, 2800);

            // Styles
            CellStyle titleSt = wb.createCellStyle();
            Font titleFont = wb.createFont(); titleFont.setBold(true); titleFont.setFontHeightInPoints((short) 14);
            titleSt.setFont(titleFont); titleSt.setAlignment(HorizontalAlignment.CENTER);

            CellStyle hdrSt = wb.createCellStyle();
            Font hdrFont = wb.createFont(); hdrFont.setBold(true); hdrFont.setFontHeightInPoints((short) 10);
            hdrSt.setFont(hdrFont);
            hdrSt.setFillForegroundColor(IndexedColors.CORNFLOWER_BLUE.getIndex());
            hdrSt.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            hdrSt.setAlignment(HorizontalAlignment.CENTER);
            hdrSt.setBorderBottom(BorderStyle.THIN);

            CellStyle dataSt = wb.createCellStyle();
            Font dataFont = wb.createFont(); dataFont.setFontHeightInPoints((short) 10);
            dataSt.setFont(dataFont);
            dataSt.setBorderBottom(BorderStyle.THIN);
            dataSt.setBorderLeft(BorderStyle.THIN);
            dataSt.setBorderRight(BorderStyle.THIN);

            CellStyle boldSt = wb.createCellStyle();
            Font boldFont = wb.createFont(); boldFont.setBold(true); boldFont.setFontHeightInPoints((short) 10);
            boldSt.setFont(boldFont); boldSt.setAlignment(HorizontalAlignment.CENTER);

            int rowNum = 0;

            // Title rows
            Row r0 = sheet.createRow(rowNum++);
            Cell c0 = r0.createCell(0); c0.setCellValue(t.getSchoolName()); c0.setCellStyle(titleSt);
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 7));

            Row r1 = sheet.createRow(rowNum++);
            Cell c1 = r1.createCell(0);
            c1.setCellValue(t.getTermLabel() + " REPORT CARD \u2014 " + (sem != null ? sem.getAcademicYear() : ""));
            c1.setCellStyle(titleSt);
            sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, 7));
            rowNum++;

            // Student info
            String[][] infoRows = {
                {"Student:", student.getFullName(), "", "", "Student No:", student.getStudentNumber()},
                {"Class:", student.getClassName(), "", "", "Position:", rank + " / " + tot},
                {"Date of Birth:", dob(student), "", "", "GPA:", String.format("%.2f / 4.0", gpa)}
            };
            for (String[] row : infoRows) {
                Row exRow = sheet.createRow(rowNum++);
                for (int i = 0; i < row.length; i++) {
                    Cell cell = exRow.createCell(i);
                    cell.setCellValue(row[i]);
                    cell.setCellStyle(i % 2 == 0 ? hdrSt : dataSt);
                }
            }
            rowNum++;

            // Marks header
            Row hRow = sheet.createRow(rowNum++);
            String[] hdrs = {"Subject", "Test /40", "Exam /60", "Total /100", "Grade", "Remark", "GPA Pts"};
            for (int i = 0; i < hdrs.length; i++) {
                Cell cell = hRow.createCell(i); cell.setCellValue(hdrs[i]); cell.setCellStyle(hdrSt);
            }

            // Marks data
            for (Mark m : marks) {
                Row mRow = sheet.createRow(rowNum++);
                Object[] vals = {
                    m.getSubjectName(), m.getTestScore(), m.getExamScore(),
                    m.getTotalScore(), m.getGrade() != null ? m.getGrade() : "F",
                    m.getRemark() != null ? m.getRemark() : "Fail", m.getGpaPoints()
                };
                for (int i = 0; i < vals.length; i++) {
                    Cell cell = mRow.createCell(i); cell.setCellStyle(dataSt);
                    if (vals[i] instanceof Double) cell.setCellValue((Double) vals[i]);
                    else cell.setCellValue(vals[i].toString());
                }
            }
            rowNum++;

            // Summary
            String[] sLabels = {"Average Score", "GPA", "Position", "Overall Remark"};
            String[] sVals   = {
                String.format("%.2f%%", avg),
                String.format("%.2f / 4.0", gpa),
                rank + " / " + tot,
                GradingEngine.overallRemark(gpa)
            };
            for (int i = 0; i < sLabels.length; i++) {
                Row sRow = sheet.createRow(rowNum++);
                Cell la = sRow.createCell(0); la.setCellValue(sLabels[i]); la.setCellStyle(hdrSt);
                Cell va = sRow.createCell(1); va.setCellValue(sVals[i]);   va.setCellStyle(boldSt);
            }

            wb.write(fos);
        }
        return new File(outPath);
    }

    private static String dob(Student s) {
        return s.getDateOfBirth() != null ? s.getDateOfBirth().toString() : "";
    }
}
