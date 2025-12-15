package be.kdg.programming3.int3t15.service;

import be.kdg.programming3.int3t15.dto.InvoiceData;

/**
 * Service interface for generating PDF invoices
 */
public interface PdfInvoiceServiceInterface {

    /**
     * Generate a PDF invoice from invoice data
     * @param invoice The invoice data
     * @return byte array of the PDF content
     */
    byte[] generateInvoicePdf(InvoiceData invoice);
}

