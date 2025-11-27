package com.example.invoice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.jsoup.Connection;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IntegrationTest {

    @Mock
    private ConnectionProvider connectionProvider;
    @Mock
    private Connection connection;
    @Mock
    private Connection.Response response;

    @Test
    public void testFullFlowWithMockedSunat() throws Exception {
        // XML Data
        String xml = "<?xml version=\"1.0\" encoding=\"iso-8859-1\"?><Invoice xmlns=\"urn:oasis:names:specification:ubl:schema:xsd:Invoice-2\" xmlns:cac=\"urn:oasis:names:specification:ubl:schema:xsd:CommonAggregateComponents-2\" xmlns:cbc=\"urn:oasis:names:specification:ubl:schema:xsd:CommonBasicComponents-2\" xmlns:ds=\"http://www.w3.org/2000/09/xmldsig#\" xmlns:ext=\"urn:oasis:names:specification:ubl:schema:xsd:CommonExtensionComponents-2\" xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xmlns:udt=\"urn:un:unece:uncefact:data:specification:UnqualifiedDataTypesSchemaModule:2\" xmlns:qdt=\"urn:oasis:names:specification:ubl:schema:xsd:QualifiedDatatypes-2\"> \n" +
                "  <cbc:UBLVersionID>2.1</cbc:UBLVersionID> \n" +
                "  <cbc:ID>F004-01767227</cbc:ID> \n" +
                "  <cbc:IssueDate>2025-10-31</cbc:IssueDate> \n" +
                "  <cbc:InvoiceTypeCode listID=\"02\">42</cbc:InvoiceTypeCode> \n" +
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

        // Mock Response JSON (Successful Validation)
        String jsonResponse = "{ \"rpta\": \"1\", \"data\": { \"estadoCp\": \"1\", \"estadoRuc\": \"00\", \"condDomiRuc\": \"00\" } }";

        // Setup Mocks
        when(connectionProvider.connect(anyString())).thenReturn(connection);
        when(connection.data(anyMap())).thenReturn(connection);
        when(connection.method(Connection.Method.POST)).thenReturn(connection);
        when(connection.ignoreContentType(true)).thenReturn(connection);
        when(connection.execute()).thenReturn(response);
        when(response.body()).thenReturn(jsonResponse);

        // 1. Parse
        InvoiceParser parser = new InvoiceParser();
        InvoiceData data = parser.parse(xml);

        // 2. Validate
        InvoiceValidator validator = new SunatScraperValidator("https://ww1.sunat.gob.pe/ol-ti-itconsultaunificadalibre/consultaUnificadaLibre/consulta", connectionProvider);
        boolean isValid = validator.validate(data);

        // Assert
        assertThat(isValid).isTrue();

        // Verify that the parser extracted correctly
        assertThat(data.getSupplierRuc()).isEqualTo("20100118760");
        assertThat(data.getFormattedIssueDate()).isEqualTo("31/10/2025");

        // Verify interaction
        verify(connectionProvider).connect(contains("consultaIndividual"));
    }
}
