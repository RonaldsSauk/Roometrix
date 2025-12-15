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
public class PdfInvoiceService implements PdfInvoiceServiceInterface {

    private static final Color PRIMARY_COLOR = new Color(26, 115, 232);
    private static final Color SUCCESS_COLOR = new Color(16, 185, 129);
    private static final Color GRAY_COLOR = new Color(107, 114, 128);
    private static final Color LIGHT_GRAY = new Color(243, 244, 246);
    private static final Color DARK_TEXT = new Color(31, 41, 55);

    /**
     * Generate a PDF invoice from invoice data
     * @param invoice The invoice data
     * @return byte array of the PDF content
     */
    @Override
    public byte[] generateInvoicePdf(InvoiceData invoice) {
        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 50, 50, 50, 50);
            PdfWriter.getInstance(document, baos);
            document.open();

            Font titleFont = new Font(Font.HELVETICA, 24, Font.BOLD, PRIMARY_COLOR);
            Font headerFont = new Font(Font.HELVETICA, 18, Font.BOLD, DARK_TEXT);
            Font boldFont = new Font(Font.HELVETICA, 10, Font.BOLD, DARK_TEXT);
            Font regularFont = new Font(Font.HELVETICA, 10, Font.NORMAL, DARK_TEXT);
            Font smallFont = new Font(Font.HELVETICA, 9, Font.NORMAL, GRAY_COLOR);
            Font priceFont = new Font(Font.HELVETICA, 12, Font.BOLD, PRIMARY_COLOR);

            // Header
            addHeader(document, invoice, titleFont, headerFont, smallFont);

            // Billing details
            addBillingDetails(document, invoice, boldFont, regularFont, smallFont);

            // Items table
            addItemsTable(document, invoice, boldFont, regularFont);

            // Totals
            addTotals(document, invoice, boldFont, regularFont, priceFont);

            // Footer
            addFooter(document, boldFont, smallFont);

            document.close();

            log.info("Generated PDF invoice for: {}", invoice.getInvoiceNumber());
            return baos.toByteArray();
        } catch (Exception e) {
            log.error("Failed to generate PDF invoice: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to generate PDF invoice", e);
        }
    }

    private void addHeader(Document document, InvoiceData invoice, Font titleFont, Font headerFont, Font smallFont) throws DocumentException {
        // Company name
        Paragraph company = new Paragraph("ROOMETRIX", titleFont);
        company.setAlignment(Element.ALIGN_LEFT);
        document.add(company);

        Paragraph tagline = new Paragraph("Smart Room Monitoring Solutions", smallFont);
        tagline.setSpacingAfter(10);
        document.add(tagline);

        // Invoice title and number
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);
        headerTable.setSpacingBefore(10);
        headerTable.setSpacingAfter(10);

        PdfPCell emptyCell = new PdfPCell();
        emptyCell.setBorder(Rectangle.NO_BORDER);
        headerTable.addCell(emptyCell);

        PdfPCell invoiceCell = new PdfPCell();
        invoiceCell.setBorder(Rectangle.NO_BORDER);
        invoiceCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph invoiceTitle = new Paragraph("INVOICE", headerFont);
        invoiceTitle.setAlignment(Element.ALIGN_RIGHT);
        invoiceCell.addElement(invoiceTitle);

        Paragraph invoiceNum = new Paragraph(invoice.getInvoiceNumber(), smallFont);
        invoiceNum.setAlignment(Element.ALIGN_RIGHT);
        invoiceCell.addElement(invoiceNum);

        headerTable.addCell(invoiceCell);
        document.add(headerTable);

        // Separator line
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorder(Rectangle.BOTTOM);
        lineCell.setBorderColor(PRIMARY_COLOR);
        lineCell.setBorderWidth(2);
        lineCell.setFixedHeight(5);
        separator.addCell(lineCell);
        separator.setSpacingAfter(20);
        document.add(separator);
    }

    private void addBillingDetails(Document document, InvoiceData invoice, Font boldFont, Font regularFont, Font smallFont) throws DocumentException {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        String formattedDate = invoice.getCreatedAt().format(formatter);

        PdfPTable detailsTable = new PdfPTable(2);
        detailsTable.setWidthPercentage(100);
        detailsTable.setSpacingAfter(20);

        // Bill To
        PdfPCell billToCell = new PdfPCell();
        billToCell.setBorder(Rectangle.NO_BORDER);

        Paragraph billToTitle = new Paragraph("BILL TO", new Font(Font.HELVETICA, 10, Font.BOLD, GRAY_COLOR));
        billToCell.addElement(billToTitle);
        billToCell.addElement(new Paragraph(invoice.getShippingFullName(), boldFont));
        billToCell.addElement(new Paragraph(nullSafe(invoice.getShippingAddressLine1()), regularFont));
        billToCell.addElement(new Paragraph(nullSafe(invoice.getShippingCity()) + " " + nullSafe(invoice.getShippingPostalCode()), regularFont));
        billToCell.addElement(new Paragraph(nullSafe(invoice.getShippingCountry()), regularFont));
        billToCell.addElement(new Paragraph(invoice.getShippingEmail(), new Font(Font.HELVETICA, 10, Font.NORMAL, PRIMARY_COLOR)));
        detailsTable.addCell(billToCell);

        // Invoice Details
        PdfPCell invoiceDetailsCell = new PdfPCell();
        invoiceDetailsCell.setBorder(Rectangle.NO_BORDER);
        invoiceDetailsCell.setHorizontalAlignment(Element.ALIGN_RIGHT);

        Paragraph detailsTitle = new Paragraph("INVOICE DETAILS", new Font(Font.HELVETICA, 10, Font.BOLD, GRAY_COLOR));
        detailsTitle.setAlignment(Element.ALIGN_RIGHT);
        invoiceDetailsCell.addElement(detailsTitle);

        Paragraph invNum = new Paragraph("Invoice: " + invoice.getInvoiceNumber(), regularFont);
        invNum.setAlignment(Element.ALIGN_RIGHT);
        invoiceDetailsCell.addElement(invNum);

        Paragraph date = new Paragraph("Date: " + formattedDate, regularFont);
        date.setAlignment(Element.ALIGN_RIGHT);
        invoiceDetailsCell.addElement(date);

        Paragraph status = new Paragraph("Status: PAID ✓", new Font(Font.HELVETICA, 10, Font.BOLD, SUCCESS_COLOR));
        status.setAlignment(Element.ALIGN_RIGHT);
        status.setSpacingBefore(10);
        invoiceDetailsCell.addElement(status);

        detailsTable.addCell(invoiceDetailsCell);
        document.add(detailsTable);
    }

    private void addItemsTable(Document document, InvoiceData invoice, Font boldFont, Font regularFont) throws DocumentException {
        PdfPTable itemsTable = new PdfPTable(4);
        itemsTable.setWidthPercentage(100);
        itemsTable.setWidths(new float[]{50, 15, 17, 18});
        itemsTable.setSpacingAfter(20);

        // Header row
        addTableHeader(itemsTable, "Product", boldFont);
        addTableHeader(itemsTable, "Qty", boldFont);
        addTableHeader(itemsTable, "Unit Price", boldFont);
        addTableHeader(itemsTable, "Total", boldFont);

        // Subscription row
        if (invoice.getSubscriptionName() != null) {
            addTableCell(itemsTable, "[SUB] " + invoice.getSubscriptionName(), regularFont, Element.ALIGN_LEFT);
            addTableCell(itemsTable, "1", regularFont, Element.ALIGN_CENTER);
            addTableCell(itemsTable, formatPrice(invoice.getSubscriptionPrice().doubleValue()), regularFont, Element.ALIGN_RIGHT);
            addTableCell(itemsTable, formatPrice(invoice.getSubscriptionPrice().doubleValue()), boldFont, Element.ALIGN_RIGHT);
        }

        // Product items
        for (InvoiceData.InvoiceItem item : invoice.getItems()) {
            addTableCell(itemsTable, item.getProductName(), regularFont, Element.ALIGN_LEFT);
            addTableCell(itemsTable, String.valueOf(item.getQuantity()), regularFont, Element.ALIGN_CENTER);
            addTableCell(itemsTable, formatPrice(item.getUnitPrice().doubleValue()), regularFont, Element.ALIGN_RIGHT);
            addTableCell(itemsTable, formatPrice(item.getTotalPrice().doubleValue()), boldFont, Element.ALIGN_RIGHT);
        }

        document.add(itemsTable);
    }

    private void addTableHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(LIGHT_GRAY);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(10);
        cell.setHorizontalAlignment(Element.ALIGN_LEFT);
        table.addCell(cell);
    }

    private void addTableCell(PdfPTable table, String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderColor(LIGHT_GRAY);
        cell.setPadding(10);
        cell.setHorizontalAlignment(alignment);
        table.addCell(cell);
    }

    private void addTotals(Document document, InvoiceData invoice, Font boldFont, Font regularFont, Font priceFont) throws DocumentException {
        PdfPTable totalsTable = new PdfPTable(2);
        totalsTable.setWidthPercentage(50);
        totalsTable.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalsTable.setSpacingAfter(30);

        // Subtotal
        addTotalRow(totalsTable, formatPrice(invoice.getTotalAmount().doubleValue()), regularFont);

        // Shipping
        PdfPCell shippingLabel = new PdfPCell(new Phrase("Shipping:", regularFont));
        shippingLabel.setBorder(Rectangle.NO_BORDER);
        shippingLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        shippingLabel.setPadding(5);
        totalsTable.addCell(shippingLabel);

        PdfPCell shippingValue = new PdfPCell(new Phrase("Free", new Font(Font.HELVETICA, 10, Font.NORMAL, SUCCESS_COLOR)));
        shippingValue.setBorder(Rectangle.NO_BORDER);
        shippingValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        shippingValue.setPadding(5);
        totalsTable.addCell(shippingValue);

        // Total
        PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL:", boldFont));
        totalLabel.setBorder(Rectangle.TOP);
        totalLabel.setBorderColor(GRAY_COLOR);
        totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalLabel.setPadding(8);
        totalsTable.addCell(totalLabel);

        PdfPCell totalValue = new PdfPCell(new Phrase(formatPrice(invoice.getTotalAmount().doubleValue()), priceFont));
        totalValue.setBorder(Rectangle.TOP);
        totalValue.setBorderColor(GRAY_COLOR);
        totalValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalValue.setPadding(8);
        totalsTable.addCell(totalValue);

        document.add(totalsTable);

        // Thank you message
        Paragraph thankYou = new Paragraph("Thank You for Your Purchase!", new Font(Font.HELVETICA, 14, Font.BOLD, PRIMARY_COLOR));
        thankYou.setAlignment(Element.ALIGN_CENTER);
        thankYou.setSpacingAfter(5);
        document.add(thankYou);

        Paragraph contact = new Paragraph("If you have any questions, please contact support@roometrix.com", new Font(Font.HELVETICA, 10, Font.NORMAL, GRAY_COLOR));
        contact.setAlignment(Element.ALIGN_CENTER);
        document.add(contact);
    }

    private void addTotalRow(PdfPTable table, String value, Font font) {
        PdfPCell labelCell = new PdfPCell(new Phrase("Subtotal:", font));
        labelCell.setBorder(Rectangle.NO_BORDER);
        labelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        labelCell.setPadding(5);
        table.addCell(labelCell);

        PdfPCell valueCell = new PdfPCell(new Phrase(value, font));
        valueCell.setBorder(Rectangle.NO_BORDER);
        valueCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        valueCell.setPadding(5);
        table.addCell(valueCell);
    }

    private void addFooter(Document document, Font boldFont, Font smallFont) throws DocumentException {
        // Separator
        PdfPTable separator = new PdfPTable(1);
        separator.setWidthPercentage(100);
        separator.setSpacingBefore(30);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorder(Rectangle.TOP);
        lineCell.setBorderColor(LIGHT_GRAY);
        lineCell.setFixedHeight(1);
        separator.addCell(lineCell);
        document.add(separator);

        // Footer content
        Paragraph company = new Paragraph("ROOMETRIX", new Font(Font.HELVETICA, 12, Font.BOLD, PRIMARY_COLOR));
        company.setAlignment(Element.ALIGN_CENTER);
        company.setSpacingBefore(10);
        document.add(company);

        Paragraph address = new Paragraph("Groenplaats 1, 2000 Antwerp, Belgium", smallFont);
        address.setAlignment(Element.ALIGN_CENTER);
        document.add(address);

        Paragraph info = new Paragraph("VAT: BE0123456789 | www.roometrix.com", smallFont);
        info.setAlignment(Element.ALIGN_CENTER);
        document.add(info);
    }

    private String formatPrice(double price) {
        return String.format("€%.2f", price);
    }

    private String nullSafe(String value) {
        return value != null ? value : "";
    }
}

