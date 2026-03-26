package com.eventmanagement.util;

import java.io.OutputStream;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfWriter;

public class CertificateUtil {

    public static void generateCertificate(String studentName,
                                           String eventName,
                                           String date,
                                           String venue,
                                           OutputStream out) {

        try {

            Document document = new Document();

            PdfWriter.getInstance(document, out);

            document.open();

            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD);
            Font textFont = new Font(Font.HELVETICA, 16);

            Paragraph title =
                    new Paragraph("Certificate of Participation", titleFont);

            title.setAlignment(Element.ALIGN_CENTER);

            document.add(title);

            document.add(new Paragraph("\n\n"));

            Paragraph body =
                    new Paragraph(
                            "This is to certify that\n\n"
                                    + studentName
                                    + "\n\nhas successfully registered for the event\n\n"
                                    + eventName
                                    + "\n\nDate: " + date
                                    + "\nVenue: " + venue,
                            textFont);

            body.setAlignment(Element.ALIGN_CENTER);

            document.add(body);

            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}