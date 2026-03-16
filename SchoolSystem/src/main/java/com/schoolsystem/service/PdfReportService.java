package com.schoolsystem.service;

import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.element.Text;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.schoolsystem.dao.MarkDAO;
import com.schoolsystem.dao.SemesterDAO;
import com.schoolsystem.model.Mark;
import com.schoolsystem.model.ReportTemplate;
import com.schoolsystem.model.Semester;
import com.schoolsystem.model.Student;
import com.schoolsystem.util.QRUtil;
import com.schoolsystem.util.TemplateManager;
import java.io.File;
import java.util.List;

/**
 * Generates PDF report cards using iText 7.
 * Kept in its own file — zero Apache POI imports — to avoid class-name ambiguity.
 */
public class PdfReportService {

    private final MarkDAO     markDAO = new MarkDAO();
    private final SemesterDAO semDAO  = new SemesterDAO();

    public File generate(Student student, int semId, String outPath) throws Exception {
        List<Mark> marks = markDAO.forStudentSemester(student.getId(), semId);
        Semester   sem   = semDAO.getAll().stream()
                .filter(s -> s.getId() == semId).findFirst().orElse(null);

        double avg  = GradingEngine.computeAverage(marks);
        double gpa  = GradingEngine.computeGPA(marks);
        int    rank = markDAO.getRank(student.getId(), student.getClassId(), semId);
        int    tot  = markDAO.countInClass(student.getClassId());

        ReportTemplate t = TemplateManager.load();
        new File(outPath).getParentFile().mkdirs();

        // Font selection
        String fBold = "Helvetica-Bold";
        String fReg  = "Helvetica";
        if ("Times-Roman".equals(t.getFontFamily())) { fBold = "Times-Bold";   fReg = "Times-Roman"; }
        if ("Courier".equals(t.getFontFamily()))     { fBold = "Courier-Bold"; fReg = "Courier"; }

        DeviceRgb hBg    = hex(t.getHeaderBgColor());
        DeviceRgb hFg    = hex(t.getHeaderTextColor());
        DeviceRgb accent = hex(t.getAccentColor());
        DeviceRgb rowAlt = hex(t.getTableBgColor());
        DeviceRgb WHITE  = new DeviceRgb(255, 255, 255);
        DeviceRgb LGRAY  = new DeviceRgb(240, 240, 240);
        DeviceRgb DARK   = hex(t.getTextColor());

        try (PdfWriter   pw  = new PdfWriter(outPath);
             PdfDocument pdf = new PdfDocument(pw);
             Document    doc = new Document(pdf, PageSize.A4)) {

            doc.setMargins(18, 18, 18, 18);
            PdfFont bold = PdfFontFactory.createFont(fBold);
            PdfFont reg  = PdfFontFactory.createFont(fReg);

            // ── HEADER ────────────────────────────────────────────────────
            float[] hw = t.isBilingualHeader() ? new float[]{3, 2, 3} : new float[]{1, 2, 1};
            Table header = new Table(UnitValue.createPercentArray(hw))
                    .useAllAvailableWidth().setMarginBottom(4);

            Cell left = new Cell().setBackgroundColor(hBg)
                    .setBorder(new SolidBorder(DARK, 0.8f)).setPadding(6);
            left.add(p("REPUBLIC OF CAMEROON", bold, t.getSmallSize(), hFg, TextAlignment.CENTER));
            left.add(p("Peace \u2013 Work \u2013 Fatherland", reg, t.getSmallSize() - 1, hFg, TextAlignment.CENTER));
            left.add(p("----------", reg, 6, hFg, TextAlignment.CENTER));
            left.add(p(t.getSchoolName(), bold, t.getSmallSize() + 0.5f, hFg, TextAlignment.CENTER));
            left.add(p(t.getSchoolAddress(), reg, t.getSmallSize() - 1, hFg, TextAlignment.CENTER));
            left.add(p("Motor: " + t.getSchoolMotto(), reg, 6, hFg, TextAlignment.CENTER));
            header.addCell(left);

            Cell centre = new Cell().setBorder(Border.NO_BORDER)
                    .setVerticalAlignment(VerticalAlignment.MIDDLE).setPadding(4);
            if (!t.getLogoPath().isEmpty()) {
                try {
                    Image logo = new Image(ImageDataFactory.create(t.getLogoPath()))
                            .setWidth(58).setHeight(58).setHorizontalAlignment(HorizontalAlignment.CENTER);
                    centre.add(logo);
                } catch (Exception ignored) {}
            } else {
                centre.add(new Paragraph("\uD83C\uDF93").setFontSize(26)
                        .setTextAlignment(TextAlignment.CENTER));
            }
            centre.add(p(t.getTermLabel() + " REPORT CARD", bold, t.getTitleSize(), DARK, TextAlignment.CENTER));
            centre.add(p("ACADEMIC YEAR " + (sem != null ? sem.getAcademicYear() : ""), bold,
                    t.getSmallSize() + 0.5f, DARK, TextAlignment.CENTER));
            header.addCell(centre);

            if (t.isBilingualHeader()) {
                Cell right = new Cell().setBackgroundColor(hBg)
                        .setBorder(new SolidBorder(DARK, 0.8f)).setPadding(6);
                right.add(p("REPUBLIQUE DU CAMEROUN", bold, t.getSmallSize(), hFg, TextAlignment.CENTER));
                right.add(p("Paix \u2013 Travail \u2013 Patrie", reg, t.getSmallSize() - 1, hFg, TextAlignment.CENTER));
                right.add(p("----------", reg, 6, hFg, TextAlignment.CENTER));
                right.add(p(t.getMinistryText(), bold, t.getSmallSize(), hFg, TextAlignment.CENTER));
                right.add(p("REGIONAL DELEGATION FOR EAST", bold, t.getSmallSize() - 0.5f, hFg, TextAlignment.CENTER));
                right.add(p("SUB-INSPECTORATE FOR DJA", bold, t.getSmallSize() - 0.5f, hFg, TextAlignment.CENTER));
                header.addCell(right);
            } else {
                header.addCell(new Cell().setBorder(Border.NO_BORDER));
            }
            doc.add(header);

            // ── STUDENT INFO ──────────────────────────────────────────────
            Table info = new Table(UnitValue.createPercentArray(new float[]{2, 3, 2, 3, 2, 3}))
                    .useAllAvailableWidth().setMarginBottom(4);
            String[][] infoRows = {
                {"Class:", student.getClassName(), "Number on roll:", String.valueOf(tot), "Class Master:", ""},
                {"Name:", student.getFullName(), "Repeater:", "", "Tel:", orEmpty(student.getGuardianPhone())},
                {"Date of birth:", student.getDateOfBirth() != null ? student.getDateOfBirth().toString() : "",
                        "Place of birth:", "", "Position:", rank + " / " + tot}
            };
            for (String[] row : infoRows) {
                for (int i = 0; i < row.length; i++) {
                    Cell c2 = new Cell().setBorder(new SolidBorder(LGRAY, 0.5f)).setPadding(3);
                    c2.add(p(row[i], i % 2 == 0 ? bold : reg, t.getBodySize() - 0.5f, DARK, TextAlignment.LEFT));
                    info.addCell(c2);
                }
            }
            doc.add(info);

            // ── MARKS TABLE ───────────────────────────────────────────────
            Table tbl = new Table(UnitValue.createPercentArray(
                    new float[]{3.5f, 0.8f, 1.1f, 1.1f, 1.1f, 1.1f, 1.1f, 1.1f, 0.9f, 1.1f, 1.8f}))
                    .useAllAvailableWidth().setMarginBottom(4);

            String[] h1 = {"Subjects", "Coef.", "1st Test", "", "2nd Test", "", "3rd Term", "", "", "Grade", "Teacher"};
            String[] h2 = {"", "", "Ave.", "Total", "Ave.", "Total", "Ave.", "Total", "Pos.", "", ""};
            for (String h : h1) tbl.addHeaderCell(dCell(bold, h, accent, hFg, t.getBodySize() - 0.5f, TextAlignment.CENTER));
            for (String h : h2) tbl.addHeaderCell(dCell(bold, h, LGRAY, DARK, t.getBodySize() - 1f, TextAlignment.CENTER));

            boolean alt = false;
            for (Mark m : marks) {
                DeviceRgb rowBg = alt ? rowAlt : WHITE;
                tbl.addCell(dCell(reg, m.getSubjectName(),                   rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.LEFT));
                tbl.addCell(dCell(reg, "1",                                  rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(reg, fmt(m.getTestScore()),                 rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(reg, fmt(m.getTestScore()),                 rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(reg, fmt(m.getExamScore()),                 rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(reg, fmt(m.getExamScore()),                 rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(bold, fmt(m.getTotalScore()),               rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(bold, fmt(m.getTotalScore()),               rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(reg, "\u2013",                             rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                tbl.addCell(dCell(bold, orDash(m.getGrade()),                rowBg, gradeColor(m.getGrade()), t.getBodySize(), TextAlignment.CENTER));
                tbl.addCell(dCell(reg, "",                                   rowBg, DARK, t.getBodySize() - 0.5f, TextAlignment.CENTER));
                alt = !alt;
            }
            doc.add(tbl);

            // ── SUMMARY ───────────────────────────────────────────────────
            Table sum = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1, 1, 1}))
                    .useAllAvailableWidth().setMarginBottom(4);
            String[][] sumRows = {
                {"1st Term Ave.:", fmt(avg), "2nd Term Ave.:", fmt(avg), "3rd Term Ave.:", fmt(avg)},
                {"Class Ave.:",    fmt(avg), "Best Ave.:",    fmt(avg), "Position:",      rank + " / " + tot},
                {"Annual Ave.:",   fmt(avg), "Ave.:",         fmt(avg), "GPA:",           String.format("%.2f/4.0", gpa)}
            };
            for (String[] row : sumRows) {
                for (int i = 0; i < row.length; i++) {
                    Cell c2 = new Cell().setBorder(new SolidBorder(LGRAY, 0.5f)).setPadding(2);
                    if (i % 2 == 0) c2.setBackgroundColor(LGRAY);
                    c2.add(p(row[i], i % 2 == 0 ? bold : reg, t.getSmallSize(), DARK, TextAlignment.LEFT));
                    sum.addCell(c2);
                }
            }
            doc.add(sum);

            // ── DISCIPLINE ────────────────────────────────────────────────
            if (t.isShowDiscipline()) {
                Table disc = new Table(UnitValue.createPercentArray(new float[]{1, 1, 1, 1, 1}))
                        .useAllAvailableWidth().setMarginBottom(4);
                disc.addCell(new Cell(1, 5).setBackgroundColor(accent)
                        .setBorder(new SolidBorder(DARK, 0.5f))
                        .add(p("DISCIPLINE", bold, t.getBodySize(), hFg, TextAlignment.CENTER)).setPadding(3));
                String[] dlabels = {"Total Abs :", "Suspensions :", "Punishments :", "Warning :", "Remark :"};
                for (String l : dlabels)
                    disc.addCell(new Cell().setBorder(new SolidBorder(LGRAY, 0.5f))
                            .add(p(l, bold, t.getSmallSize(), DARK, TextAlignment.LEFT)).setPadding(2));
                String remark = GradingEngine.overallRemark(gpa);
                String[] dvals = {"", "", "", "", remark};
                for (String v : dvals)
                    disc.addCell(new Cell().setBorder(new SolidBorder(LGRAY, 0.5f))
                            .add(p(v, reg, t.getSmallSize(), DARK, TextAlignment.LEFT)).setPadding(2));
                doc.add(disc);
            }

            // ── SIGNATURES + QR ───────────────────────────────────────────
            if (t.isShowSignatures()) {
                Table sig = new Table(UnitValue.createPercentArray(new float[]{3, 3, 1.2f}))
                        .useAllAvailableWidth();
                sig.addCell(sigCell(bold, reg, "PARENTS' SIGNATURE", t.getBodySize()));
                sig.addCell(sigCell(bold, reg, t.getPrincipalTitle(), t.getBodySize()));

                if (t.isShowQRCode()) {
                    Cell qrCell = new Cell().setBorder(new SolidBorder(LGRAY, 0.8f))
                            .setPadding(4).setHorizontalAlignment(HorizontalAlignment.CENTER)
                            .setVerticalAlignment(VerticalAlignment.MIDDLE);
                    try {
                        String semName = sem != null ? sem.toString() : "N/A";
                        String payload = QRUtil.buildPayload(
                                student.getFullName(), student.getStudentNumber(),
                                student.getClassName(), semName, avg, gpa, rank);
                        byte[] qrBytes = QRUtil.toBytes(payload, 120);
                        Image  qrImg   = new Image(ImageDataFactory.create(qrBytes))
                                .setWidth(70).setHeight(70);
                        qrCell.add(qrImg);
                        qrCell.add(p("Scan to verify", reg, 6, new DeviceRgb(148, 163, 184), TextAlignment.CENTER));
                    } catch (Exception ignored) {}
                    sig.addCell(qrCell);
                } else {
                    sig.addCell(new Cell().setBorder(Border.NO_BORDER));
                }
                doc.add(sig);
            }

            // ── FOOTER ────────────────────────────────────────────────────
            doc.add(new Paragraph("Generated by Primary School Academic System  \u2022  "
                    + java.time.LocalDate.now() + "  \u2022  " + student.getStudentNumber())
                    .setFont(reg).setFontSize(6.5f)
                    .setFontColor(new DeviceRgb(150, 150, 150))
                    .setTextAlignment(TextAlignment.CENTER).setMarginTop(4));
        }
        return new File(outPath);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static Paragraph p(String text, PdfFont font, float size, DeviceRgb color, TextAlignment align) {
        return new Paragraph(text)
                .setFont(font).setFontSize(size).setFontColor(color)
                .setTextAlignment(align).setMargin(0);
    }

    private static Cell dCell(PdfFont font, String text, DeviceRgb bg, DeviceRgb fg, float size, TextAlignment align) {
        return new Cell()
                .setBackgroundColor(bg)
                .setBorder(new SolidBorder(new DeviceRgb(200, 200, 200), 0.5f))
                .add(p(text != null ? text : "\u2013", font, size, fg, align))
                .setPadding(2);
    }

    private static Cell sigCell(PdfFont bold, PdfFont reg, String label, float size) {
        return new Cell().setBorder(Border.NO_BORDER).setPadding(8)
                .add(p(label, bold, size, new DeviceRgb(30, 41, 59), TextAlignment.LEFT))
                .add(p("\n\n_____________________________", reg, size,
                        new DeviceRgb(30, 41, 59), TextAlignment.LEFT));
    }

    private static DeviceRgb hex(String h) {
        try {
            String s = h.replace("#", "");
            return new DeviceRgb(
                    Integer.parseInt(s.substring(0, 2), 16),
                    Integer.parseInt(s.substring(2, 4), 16),
                    Integer.parseInt(s.substring(4, 6), 16));
        } catch (Exception e) { return new DeviceRgb(30, 58, 95); }
    }

    private static DeviceRgb gradeColor(String grade) {
        if (grade == null) return new DeviceRgb(220, 38, 38);
        switch (grade) {
            case "A": return new DeviceRgb(22, 163, 74);
            case "B": return new DeviceRgb(37, 99, 235);
            case "C": return new DeviceRgb(217, 119, 6);
            case "D": return new DeviceRgb(234, 88, 12);
            default:  return new DeviceRgb(220, 38, 38);
        }
    }

    private static String fmt(double v) { return v == 0 ? "\u2013" : String.format("%.1f", v); }
    private static String orEmpty(String s) { return s != null ? s : ""; }
    private static String orDash(String s)  { return s != null ? s  : "F"; }
}
