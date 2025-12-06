package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.dto.InvoiceData;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

/**
 * Service for generating PDF invoices using OpenPDF
 */
@Service
@Slf4j
public class PdfInvoiceService {

    private static final Color PRIMARY_COLOR = new Color(26, 115, 232);
    private static final Color HEADER_BG = new Color(249, 250, 251);
    private static final Color BORDER_COLOR = new Color(229, 231, 235);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color TEXT_COLOR = new Color(31, 41, 55);
    private static final Color TEXT_MUTED = new Color(107, 114, 128);

    public byte[] generateInvoicePdf(InvoiceData invoice) {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, baos);
            document.open();

            // Fonts
            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD, PRIMARY_COLOR);
            Font headerFont = new Font(Font.HELVETICA, 12, Font.BOLD, TEXT_COLOR);
            Font normalFont = new Font(Font.HELVETICA, 10, Font.NORMAL, TEXT_COLOR);
            Font smallFont = new Font(Font.HELVETICA, 9, Font.NORMAL, TEXT_MUTED);
            Font boldFont = new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_COLOR);

            // Logo
            Paragraph logo = new Paragraph("ROOMETRIX", titleFont);
            logo.setAlignment(Element.ALIGN_LEFT);
            document.add(logo);

            Paragraph tagline = new Paragraph("Smart Room Monitoring Solutions", smallFont);
            tagline.setSpacingAfter(20);
            document.add(tagline);

            // Invoice title on right
            Paragraph invoiceTitle = new Paragraph("INVOICE", new Font(Font.HELVETICA, 18, Font.BOLD, TEXT_COLOR));
            invoiceTitle.setAlignment(Element.ALIGN_RIGHT);
            invoiceTitle.setSpacingAfter(5);
            document.add(invoiceTitle);

            Paragraph invoiceNum = new Paragraph(invoice.getInvoiceNumber(), smallFont);
            invoiceNum.setAlignment(Element.ALIGN_RIGHT);
            invoiceNum.setSpacingAfter(20);
            document.add(invoiceNum);

            // Details table (Bill To + Invoice Info)
            PdfPTable detailsTable = new PdfPTable(2);
            detailsTable.setWidthPercentage(100);
            detailsTable.setSpacingAfter(25);

            // Bill To
            PdfPCell billToCell = new PdfPCell();
            billToCell.setBorder(Rectangle.NO_BORDER);
            billToCell.addElement(new Paragraph("Bill To:", headerFont));
            billToCell.addElement(new Paragraph(invoice.getShippingFullName(), normalFont));
            if (invoice.getShippingAddressLine1() != null) {
                billToCell.addElement(new Paragraph(invoice.getShippingAddressLine1(), normalFont));
            }
            String cityPostal = (invoice.getShippingCity() != null ? invoice.getShippingCity() : "") + " " +
                    (invoice.getShippingPostalCode() != null ? invoice.getShippingPostalCode() : "");
            billToCell.addElement(new Paragraph(cityPostal.trim(), normalFont));
            if (invoice.getShippingCountry() != null) {
                billToCell.addElement(new Paragraph(invoice.getShippingCountry(), normalFont));
            }
            billToCell.addElement(new Paragraph(invoice.getShippingEmail(), normalFont));
            detailsTable.addCell(billToCell);

            // Invoice Info
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
            PdfPCell infoCell = new PdfPCell();
            infoCell.setBorder(Rectangle.NO_BORDER);
            infoCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

            Paragraph invLabel = new Paragraph("Invoice Number:", new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_MUTED));
            invLabel.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(invLabel);
            Paragraph invVal = new Paragraph(invoice.getInvoiceNumber(), normalFont);
            invVal.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(invVal);

            infoCell.addElement(new Paragraph(" ", smallFont));

            Paragraph dateLabel = new Paragraph("Date:", new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_MUTED));
            dateLabel.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(dateLabel);
            Paragraph dateVal = new Paragraph(invoice.getCreatedAt().format(formatter), normalFont);
            dateVal.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(dateVal);

            infoCell.addElement(new Paragraph(" ", smallFont));

            Paragraph statusLabel = new Paragraph("Status:", new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_MUTED));
            statusLabel.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(statusLabel);
            Paragraph statusVal = new Paragraph("PAID", new Font(Font.HELVETICA, 10, Font.BOLD, SUCCESS_COLOR));
            statusVal.setAlignment(Element.ALIGN_RIGHT);
            infoCell.addElement(statusVal);

            detailsTable.addCell(infoCell);
            document.add(detailsTable);

            // Items Table
            PdfPTable itemsTable = new PdfPTable(4);
            itemsTable.setWidthPercentage(100);
            itemsTable.setWidths(new float[]{50, 15, 17, 18});
            itemsTable.setSpacingBefore(10);

            // Header row
            addTableHeader(itemsTable, "Product");
            addTableHeader(itemsTable, "Qty");
            addTableHeader(itemsTable, "Price");
            addTableHeader(itemsTable, "Total");

            // Subscription row
            if (invoice.getSubscriptionName() != null) {
                addTableCell(itemsTable, "[SUB] " + invoice.getSubscriptionName(), normalFont, Element.ALIGN_LEFT);
                addTableCell(itemsTable, "1", normalFont, Element.ALIGN_CENTER);
                addTableCell(itemsTable, String.format("€%.2f/mo", invoice.getSubscriptionPrice()), normalFont, Element.ALIGN_RIGHT);
                addTableCell(itemsTable, String.format("€%.2f", invoice.getSubscriptionPrice()), boldFont, Element.ALIGN_RIGHT);
            }

            // Product items
            for (InvoiceData.InvoiceItem item : invoice.getItems()) {
                addTableCell(itemsTable, item.getProductName(), normalFont, Element.ALIGN_LEFT);
                addTableCell(itemsTable, String.valueOf(item.getQuantity()), normalFont, Element.ALIGN_CENTER);
                addTableCell(itemsTable, String.format("€%.2f", item.getUnitPrice()), normalFont, Element.ALIGN_RIGHT);
                addTableCell(itemsTable, String.format("€%.2f", item.getTotalPrice()), boldFont, Element.ALIGN_RIGHT);
            }

            document.add(itemsTable);

            // Totals
            PdfPTable totalTable = new PdfPTable(2);
            totalTable.setWidthPercentage(40);
            totalTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalTable.setSpacingBefore(20);

            addTotalRow(totalTable, "Subtotal:", String.format("€%.2f", invoice.getTotalAmount()), normalFont);
            addTotalRow(totalTable, "Shipping:", "Free", new Font(Font.HELVETICA, 10, Font.NORMAL, SUCCESS_COLOR));

            // Total row with border
            PdfPCell totalLabelCell = new PdfPCell(new Phrase("Total:", new Font(Font.HELVETICA, 12, Font.BOLD, TEXT_COLOR)));
            totalLabelCell.setBorder(Rectangle.TOP);
            totalLabelCell.setBorderColor(BORDER_COLOR);
            totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalLabelCell.setPaddingTop(10);
            totalLabelCell.setPaddingBottom(5);
            totalTable.addCell(totalLabelCell);

            PdfPCell totalValueCell = new PdfPCell(new Phrase(String.format("€%.2f", invoice.getTotalAmount()),
                    new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY_COLOR)));
            totalValueCell.setBorder(Rectangle.TOP);
            totalValueCell.setBorderColor(BORDER_COLOR);
            totalValueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalValueCell.setPaddingTop(10);
            totalValueCell.setPaddingBottom(5);
            totalTable.addCell(totalValueCell);

            document.add(totalTable);

            // Footer
            Paragraph thankYou = new Paragraph("\n\nThank you for your business!", headerFont);
            thankYou.setSpacingBefore(40);
            document.add(thankYou);

            document.add(new Paragraph("Roometrix NV", normalFont));
            document.add(new Paragraph("Groenplaats 1, 2000 Antwerp, Belgium", smallFont));
            document.add(new Paragraph("VAT: BE0123456789 | Email: support@roometrix.com", smallFont));
            document.add(new Paragraph("www.roometrix.com", smallFont));

            document.close();

            log.info("Generated PDF invoice for: {}", invoice.getInvoiceNumber());
            return baos.toByteArray();

        } catch (Exception e) {
            log.error("Failed to generate PDF invoice: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF invoice", e);
        }
    }

    private void addTableHeader(PdfPTable table, String text) {
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD, TEXT_MUTED);
        PdfPCell cell = new PdfPCell(new Phrase(text, headerFont));
        cell.setBackgroundColor(HEADER_BG);
        cell.setBorderColor(BORDER_COLOR);
        cell.setPadding(10);
        cell.setHorizontalAlignment(text.equals("Product") ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorderColor(BORDER_COLOR);
        cell.setPadding(10);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    private void addTotalRow(PdfPTable table, String label, String value, Font valueFont) {
        Font labelFont = new Font(Font.HELVETICA, 10, Font.NORMAL, TEXT_MUTED);

        PdfPCell labelCell = new PdfPCell(new Phrase(label, labelFont));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        labelCell.setPadding(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, valueFont));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }
}

