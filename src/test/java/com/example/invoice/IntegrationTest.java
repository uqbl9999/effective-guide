package com.example.invoice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.jsoup.Connection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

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
        // XML Data loaded from file
        String xmlPath = "src/test/resources/invoice.xml";
        String xml = new String(Files.readAllBytes(Paths.get(xmlPath)), StandardCharsets.ISO_8859_1);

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

        // Verify that the parser extracted correctly from the full XML
        assertThat(data.getSupplierRuc()).isEqualTo("20100118760");
        assertThat(data.getCustomerRuc()).isEqualTo("20126339632");
        assertThat(data.getFormattedIssueDate()).isEqualTo("31/10/2025");
        assertThat(data.getTotalAmount()).isEqualTo(63.52);

        // Verify interaction
        verify(connectionProvider).connect(contains("consultaIndividual"));
    }
}
