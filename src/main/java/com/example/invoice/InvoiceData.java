package com.example.invoice;

import lombok.Builder;
import lombok.Data;

import java.text.SimpleDateFormat;
import java.util.Date;

@Data
@Builder
public class InvoiceData {
    private String supplierRuc;
    private String customerRuc;
    private String issueDate; // YYYY-MM-DD
    private String currency;
    private double totalAmount;
    private String invoiceId; // e.g. F004-01767227
    private String invoiceTypeCode; // e.g. 01 for Factura

    public String getSeries() {
        if (invoiceId != null && invoiceId.contains("-")) {
            return invoiceId.split("-")[0];
        }
        return null;
    }

    public String getNumber() {
        if (invoiceId != null && invoiceId.contains("-")) {
            return invoiceId.split("-")[1];
        }
        return null;
    }

    public String getFormattedIssueDate() {
        if (issueDate == null) return "";
        try {
            // Assume input is YYYY-MM-DD
            SimpleDateFormat sdfInput = new SimpleDateFormat("yyyy-MM-dd");
            Date date = sdfInput.parse(issueDate);
            SimpleDateFormat sdfOutput = new SimpleDateFormat("dd/MM/yyyy");
            return sdfOutput.format(date);
        } catch (Exception e) {
            return issueDate; // Return as is if parsing fails
        }
    }

    public String getReceiverDocType() {
        if (customerRuc == null) return "";
        if (customerRuc.length() == 11) return "6"; // RUC
        if (customerRuc.length() == 8) return "1"; // DNI
        return ""; // Other
    }
}
