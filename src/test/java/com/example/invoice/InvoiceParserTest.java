package com.example.invoice;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

public class InvoiceParserTest {

    @Test
    public void testParseInvoice() throws Exception {
        String xml = "<?xml version=\"1.0\" encoding=\"iso-8859-1\"?><Invoice xmlns=\"urn:oasis:names:specification:ubl:schema:xsd:Invoice-2\" xmlns:cac=\"urn:oasis:names:specification:ubl:schema:xsd:CommonAggregateComponents-2\" xmlns:cbc=\"urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2\" xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:ext=\"urn:oasis:names:specification:ubl:schema:xsd:CommonExtensionComponents-2\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:udt=\"urn:un:unece:uncefact:data:specification:UnqualifiedDataTypesSchemaModule:2\" xmlns:qdt=\"urn:oasis:names:specification:ubl:schema:xsd:QualifiedDatatypes-2\"> \n" +
                "  <cbc:UBLVersionID>2.1</cbc:UBLVersionID> \n" +
                "  <cbc:CustomizationID schemeAgencyName=\"PE:SUNAT\">2.0</cbc:CustomizationID> \n" +
                "  <cbc:ID>F004-01767227</cbc:ID> \n" +
                "  <cbc:IssueDate>2025-10-31</cbc:IssueDate> \n" +
                "  <cbc:InvoiceTypeCode listID=\"02\">42</cbc:InvoiceTypeCode> \n" +
                "  <cac:Signature> \n" +
                "    <cbc:ID>IDSignSP</cbc:ID> \n" +
                "  </cac:Signature> \n" +
                "  <cac:AccountingSupplierParty> \n" +
                "    <cac:Party> \n" +
                "      <cac:PartyIdentification> \n" +
                "        <cbc:ID schemeID=\"6\">20100118760</cbc:ID> \n" +
                "      </cac:PartyIdentification> \n" +
                "    </cac:Party> \n" +
                "  </cac:AccountingSupplierParty> \n" +
                "  <cac:AccountingCustomerParty> \n" +
                "    <cac:Party> \n" +
                "      <cac:PartyIdentification> \n" +
                "        <cbc:ID schemeID=\"6\">20126339632</cbc:ID> \n" +
                "      </cac:PartyIdentification> \n" +
                "    </cac:Party> \n" +
                "  </cac:AccountingCustomerParty> \n" +
                "  <cac:LegalMonetaryTotal> \n" +
                "    <cbc:PayableAmount currencyID=\"USD\">63.52</cbc:PayableAmount> \n" +
                "  </cac:LegalMonetaryTotal> \n" +
                "</Invoice>";

        InvoiceParser parser = new InvoiceParser();
        InvoiceData data = parser.parse(xml);

        assertThat(data).isNotNull();
        assertThat(data.getInvoiceId()).isEqualTo("F004-01767227");
        assertThat(data.getSeries()).isEqualTo("F004");
        assertThat(data.getNumber()).isEqualTo("01767227");
        assertThat(data.getIssueDate()).isEqualTo("2025-10-31");
        assertThat(data.getSupplierRuc()).isEqualTo("20100118760");
        assertThat(data.getCustomerRuc()).isEqualTo("20126339632");
        assertThat(data.getTotalAmount()).isEqualTo(63.52);
        assertThat(data.getInvoiceTypeCode()).isEqualTo("01"); // Inferred from F series
    }
}
