package com.example.invoice;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.jsoup.Connection;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class SunatScraperValidator implements InvoiceValidator {

    private final String url;
    private final ConnectionProvider connectionProvider;

    public SunatScraperValidator(String url) {
        this(url, new JsoupConnectionProvider());
    }

    public SunatScraperValidator(String url, ConnectionProvider connectionProvider) {
        this.url = url;
        this.connectionProvider = connectionProvider;
    }

    @Override
    public boolean validate(InvoiceData invoice) {
        try {
            // Map fields
            Map<String, String> data = new HashMap<>();
            data.put("numRuc", invoice.getSupplierRuc());
            data.put("codComp", invoice.getInvoiceTypeCode());
            data.put("numeroSerie", invoice.getSeries());
            data.put("numero", invoice.getNumber());
            data.put("codDocRecep", invoice.getReceiverDocType());
            data.put("numDocRecep", invoice.getCustomerRuc());
            data.put("fechaEmision", invoice.getFormattedIssueDate());
            data.put("monto", String.format("%.2f", invoice.getTotalAmount()));
            data.put("token", "MOCK_TOKEN"); // In real scenario, this comes from CAPTCHA

            // Execute Request
            // Note: The form uses "consultaIndividual" as action in JS, which is relative to the page.
            // The full URL provided is .../consultaUnificadaLibre/consulta
            // The AJAX url is 'consultaIndividual'.
            // So we should post to .../consultaUnificadaLibre/consultaIndividual

            String postUrl = url.replace("/consulta", "/consultaIndividual");
            if (!postUrl.endsWith("consultaIndividual")) {
                 // Fallback if URL structure is different, but for now assuming standard
            }

            Connection.Response response = connectionProvider.connect(postUrl)
                    .data(data)
                    .method(Connection.Method.POST)
                    .ignoreContentType(true) // Expecting JSON
                    .execute();

            String jsonBody = response.body();

            // Parse Response
            Gson gson = new Gson();
            JsonObject result = gson.fromJson(jsonBody, JsonObject.class);

            if (result.has("rpta") && result.get("rpta").getAsString().equals("1")) {
                JsonObject resultData = result.getAsJsonObject("data");
                String estadoCp = resultData.has("estadoCp") ? resultData.get("estadoCp").getAsString() : "";
                String estadoRuc = resultData.has("estadoRuc") ? resultData.get("estadoRuc").getAsString() : "";

                // 1 = ACEPTADO, 00 = ACTIVO
                boolean validCp = "1".equals(estadoCp);
                boolean validRuc = "00".equals(estadoRuc);

                return validCp && validRuc;
            }

            return false;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}
