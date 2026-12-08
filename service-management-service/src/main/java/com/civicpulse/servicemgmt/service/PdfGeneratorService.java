package com.civicpulse.servicemgmt.service;

import com.civicpulse.servicemgmt.entity.ServiceApplication;
import com.civicpulse.servicemgmt.enums.ServiceType;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class PdfGeneratorService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final Map<ServiceType, String> TITLES = Map.of(
            ServiceType.BIRTH_CERTIFICATE, "CERTIFICATE OF BIRTH",
            ServiceType.DEATH_CERTIFICATE, "CERTIFICATE OF DEATH",
            ServiceType.INCOME_CERTIFICATE, "INCOME CERTIFICATE",
            ServiceType.RESIDENCE_CERTIFICATE, "RESIDENCE CERTIFICATE",
            ServiceType.TRADE_LICENSE, "TRADE LICENSE");

    public byte[] build(String number, ServiceApplication app, String signerName) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 50, 50, 60, 60);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font title = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font header = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
            Font body = FontFactory.getFont(FontFactory.HELVETICA, 11);

            addCentered(doc, "CivicPulse Municipal Corporation", header);
            addCentered(doc, TITLES.get(app.getServiceType()), title);
            doc.add(Chunk.NEWLINE);

            PdfPTable table = new PdfPTable(2);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{35, 65});
            row(table, "Certificate No.", number, body);
            row(table, "Application No.", app.getApplicationNumber(), body);
            row(table, "Applicant", app.getApplicantName(), body);
            app.getFormData().forEach((key, value) ->
                    row(table, toLabel(key), String.valueOf(value), body));
            row(table, "Date of Issue", LocalDate.now().format(DATE), body);
            doc.add(table);

            doc.add(Chunk.NEWLINE);
            doc.add(new Paragraph("Digitally signed by: " + signerName, body));
            doc.add(new Paragraph("Verify online: /api/v1/certificates/" + number + "/verify", body));
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("Could not build PDF for " + number, e);
        }
    }

    private void row(PdfPTable t, String label, String value, Font f) {
        t.addCell(new PdfPCell(new Phrase(label, f)));
        t.addCell(new PdfPCell(new Phrase(value, f)));
    }

    private void addCentered(Document d, String text, Font f) throws Exception {
        Paragraph p = new Paragraph(text, f);
        p.setAlignment(Element.ALIGN_CENTER);
        d.add(p);
    }

    /** childName -> Child Name */
    private String toLabel(String key) {
        String spaced = key.replaceAll("([A-Z])", " $1");
        return Character.toUpperCase(spaced.charAt(0)) + spaced.substring(1);
    }
}