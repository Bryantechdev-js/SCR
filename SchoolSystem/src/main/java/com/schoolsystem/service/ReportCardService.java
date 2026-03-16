package com.schoolsystem.service;

import com.schoolsystem.model.Student;
import java.io.File;

/**
 * Facade that delegates PDF/Word/Excel generation to separate services.
 * Each service imports only ONE document library, eliminating all
 * "reference is ambiguous" compile errors.
 */
public class ReportCardService {

    private final PdfReportService   pdfService   = new PdfReportService();
    private final WordReportService  wordService  = new WordReportService();
    private final ExcelReportService excelService = new ExcelReportService();

    public File generatePDF(Student student, int semId, String outPath) throws Exception {
        return pdfService.generate(student, semId, outPath);
    }

    public File generateWord(Student student, int semId, String outPath) throws Exception {
        return wordService.generate(student, semId, outPath);
    }

    public File generateExcel(Student student, int semId, String outPath) throws Exception {
        return excelService.generate(student, semId, outPath);
    }
}
