# Invoice Scraper for SUNAT

This project provides a Java 8 library to:
1. Parse UBL 2.1 XML Invoices (Comprobantes de Pago Electrónico).
2. Validate the invoice status by scraping the SUNAT "Consulta Unificada" portal.

## Prerequisites

- Java 8 (JDK 1.8)
- Maven 3.6+

## Building the Project

```bash
mvn clean install
```

## Running Tests

The project includes unit tests for the parser and integration tests for the validator flow.
Note: The integration test mocks the SUNAT server response to avoid CAPTCHA blocks and ensure reliability.

```bash
mvn test
```

## Usage

```java
// 1. Parse XML
String xmlContent = ...;
InvoiceParser parser = new InvoiceParser();
InvoiceData data = parser.parse(xmlContent);

// 2. Validate
// Note: Validation against the real SUNAT URL requires handling CAPTCHA.
// This example assumes a scenario where CAPTCHA is handled or mocked.
InvoiceValidator validator = new SunatScraperValidator("https://ww1.sunat.gob.pe/ol-ti-itconsultaunificadalibre/consultaUnificadaLibre/consulta");
boolean isValid = validator.validate(data);
```
