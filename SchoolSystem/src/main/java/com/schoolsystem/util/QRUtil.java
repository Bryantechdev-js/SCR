package com.schoolsystem.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class QRUtil {

    private static BitMatrix matrix(String content, int size) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        return new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
    }

    public static Image toFXImage(String content, int size) {
        try {
            BufferedImage bi = MatrixToImageWriter.toBufferedImage(matrix(content, size));
            return SwingFXUtils.toFXImage(bi, null);
        } catch (Exception e) { return null; }
    }

    public static byte[] toBytes(String content, int size) throws Exception {
        BufferedImage bi = MatrixToImageWriter.toBufferedImage(matrix(content, size));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(bi, "PNG", out);
        return out.toByteArray();
    }

    public static String buildPayload(String name, String no, String cls, String sem,
                                       double avg, double gpa, int rank) {
        return String.format("STUDENT REPORT CARD\nName: %s\nNo: %s\nClass: %s\n" +
                "Semester: %s\nAverage: %.2f%%\nGPA: %.2f/4.0\nPosition: %d",
                name, no, cls, sem, avg, gpa, rank);
    }
}
