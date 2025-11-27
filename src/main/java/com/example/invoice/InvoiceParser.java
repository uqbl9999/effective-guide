package com.example.invoice;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

public class InvoiceParser {

    public InvoiceData parse(String xmlContent) throws Exception {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        dbFactory.setNamespaceAware(true);
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        Document doc = dBuilder.parse(new InputSource(new StringReader(xmlContent)));
        doc.getDocumentElement().normalize();

        // Namespaces are tricky with DOM unless using XPath with namespace context.
        // For simplicity, we can get elements by local name if we assume structure is unique enough,
        // or use GetElementsByTagNameNS.

        String invoiceId = getTagValue(doc, "ID", "urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2");
        String issueDate = getTagValue(doc, "IssueDate", "urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2");
        String invoiceTypeCode = getTagValue(doc, "InvoiceTypeCode", "urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2");

        // Supplier RUC
        // <cac:AccountingSupplierParty><cac:Party><cac:PartyIdentification><cbc:ID>
        String supplierRuc = getNestedValue(doc, "AccountingSupplierParty", "Party", "PartyIdentification", "ID");

        // Customer RUC
        // <cac:AccountingCustomerParty><cac:Party><cac:PartyIdentification><cbc:ID>
        String customerRuc = getNestedValue(doc, "AccountingCustomerParty", "Party", "PartyIdentification", "ID");

        // Total Amount
        // <cac:LegalMonetaryTotal><cbc:PayableAmount>
        String totalAmountStr = getNestedValue(doc, "LegalMonetaryTotal", "PayableAmount");
        double totalAmount = totalAmountStr != null ? Double.parseDouble(totalAmountStr) : 0.0;

        // Currency
        // Usually attribute of PayableAmount
        // We will skip attribute parsing for now unless needed, or parse it if accessible.
        String currency = "USD"; // Default or extract from attribute if needed.

        // Refine Invoice Type Code
        if (invoiceId != null && invoiceId.startsWith("F")) {
            invoiceTypeCode = "01"; // Factura
        } else if (invoiceId != null && invoiceId.startsWith("B")) {
            invoiceTypeCode = "03"; // Boleta
        }

        return InvoiceData.builder()
                .invoiceId(invoiceId)
                .issueDate(issueDate)
                .invoiceTypeCode(invoiceTypeCode)
                .supplierRuc(supplierRuc)
                .customerRuc(customerRuc)
                .totalAmount(totalAmount)
                .currency(currency)
                .build();
    }

    private String getTagValue(Document doc, String tagName, String namespaceURI) {
        NodeList nodeList = doc.getElementsByTagNameNS(namespaceURI, tagName);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent();
        }
        return null;
    }

    // Simplified helper to find nested elements by local name ignoring namespaces for simplicity in this specific structure
    private String getNestedValue(Document doc, String... tagNames) {
        Element current = doc.getDocumentElement();
        for (int i = 0; i < tagNames.length; i++) {
            String tagName = tagNames[i];
            NodeList children = current.getElementsByTagNameNS("*", tagName);
            if (children.getLength() == 0) {
                return null;
            }
            if (i == tagNames.length - 1) {
                return children.item(0).getTextContent();
            }
            current = (Element) children.item(0);
        }
        return null;
    }
}
