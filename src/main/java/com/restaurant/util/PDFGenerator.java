package com.restaurant.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.restaurant.model.Invoice;
import com.restaurant.model.OrderItem;
import com.restaurant.model.Payment;

import java.io.FileOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Génération des factures PDF (OpenPDF). [ABDELHADI] */
public final class PDFGenerator {

    private PDFGenerator() { }

    public static void generateInvoice(Invoice invoice, List<OrderItem> items, Payment payment, String outputPath) throws Exception {
        Document doc = new Document();
        PdfWriter.getInstance(doc, new FileOutputStream(outputPath));
        doc.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

        Paragraph title = new Paragraph("Smart Restaurant Management", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        doc.add(title);

        Paragraph sub = new Paragraph("Facture " + invoice.getDisplayNumber() + "\n\n", boldFont);
        sub.setAlignment(Element.ALIGN_CENTER);
        doc.add(sub);

        String dateStr = invoice.getDateFacture() != null
                ? invoice.getDateFacture().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
                : "";
        doc.add(new Paragraph("Commande : CMD-" + String.format("%03d", invoice.getCommandeId()), normalFont));
        doc.add(new Paragraph("Caissier : " + (invoice.getCaissierNom() != null ? invoice.getCaissierNom() : ""), normalFont));
        doc.add(new Paragraph("Date     : " + dateStr + "\n\n", normalFont));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{4f, 1.5f, 2f, 2f});

        String[] headers = {"Plat", "Qté", "Prix unitaire", "Total"};
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, boldFont));
            cell.setPadding(6);
            table.addCell(cell);
        }

        if (items != null) {
            for (OrderItem item : items) {
                table.addCell(new Phrase(item.getPlatNom() != null ? item.getPlatNom() : "", normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantite()), normalFont));
                table.addCell(new Phrase(UiHelper.money(item.getPrixUnitaire()), normalFont));
                table.addCell(new Phrase(UiHelper.money(item.getLineTotal()), normalFont));
            }
        }
        doc.add(table);

        Paragraph totals = new Paragraph(
                "\nSous-total : " + UiHelper.money(invoice.getSousTotal())
                        + "\nRemise     : " + UiHelper.money(invoice.getRemise())
                        + "\nTVA (" + invoice.getTauxTva() + "%) : " + UiHelper.money(invoice.getMontantTva())
                        + "\nTOTAL TTC  : " + UiHelper.money(invoice.getTotal()),
                boldFont
        );
        totals.setAlignment(Element.ALIGN_RIGHT);
        doc.add(totals);

        if (payment != null) {
            String modeLabel = payment.getMode() == com.restaurant.model.enums.PaymentMode.CARTE
                    ? "Carte bancaire" : "Espèces";
            String payInfo = "\nMode de paiement : " + modeLabel
                    + "\nMontant payé     : " + UiHelper.money(payment.getMontantPaye());
            if (payment.getMode() == com.restaurant.model.enums.PaymentMode.ESPECES) {
                payInfo += "\nMonnaie rendue   : " + UiHelper.money(payment.getMonnaieRendue());
            }
            Paragraph p = new Paragraph(payInfo, normalFont);
            p.setAlignment(Element.ALIGN_RIGHT);
            doc.add(p);
        }
        doc.close();
    }
}