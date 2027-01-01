package org.krish.learn.soap;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class SoapMessageProcessorTest {
    private static final String PREFIX = "<soap:Envelope xmlns:soap=\"" + SoapMessageProcessor.SOAP_NS
            + "\" xmlns:c=\"" + SoapMessageProcessor.CUSTOMER_NS + "\"><soap:Body>";
    private static final String SUFFIX = "</soap:Body></soap:Envelope>";

    @Test
    void supportsCreateGetUpdateAndDelete() {
        SoapMessageProcessor processor = new SoapMessageProcessor(new CustomerService());

        var created = send(processor, "<c:CreateCustomerRequest><c:firstname>Ada</c:firstname><c:lastname>Lovelace</c:lastname><c:email>ada@example.test</c:email></c:CreateCustomerRequest>");
        assertEquals(200, created.status());
        assertTrue(created.body().contains("<c:customerId>1</c:customerId>"));

        var found = send(processor, "<c:GetCustomerRequest><c:customerId>1</c:customerId></c:GetCustomerRequest>");
        assertEquals(200, found.status());
        assertTrue(found.body().contains("<c:firstname>Ada</c:firstname>"));

        var updated = send(processor, "<c:UpdateCustomerRequest><c:customer><c:customerId>1</c:customerId><c:firstname>Augusta</c:firstname><c:lastname>King</c:lastname><c:email>augusta@example.test</c:email></c:customer></c:UpdateCustomerRequest>");
        assertEquals(200, updated.status());
        assertTrue(updated.body().contains("<c:firstname>Augusta</c:firstname>"));

        var deleted = send(processor, "<c:DeleteCustomerRequest><c:customerId>1</c:customerId></c:DeleteCustomerRequest>");
        assertEquals(200, deleted.status());
        assertTrue(deleted.body().contains("<c:deleted>true</c:deleted>"));
    }

    @Test
    void returnsFaultForMalformedXml() {
        var result = process("<soap:Envelope");
        assertEquals(400, result.status());
        assertTrue(result.body().contains("soap:Fault"));
    }

    @Test
    void returnsFaultForUnknownOperation() {
        var result = send(new SoapMessageProcessor(new CustomerService()), "<c:UnknownRequest/>");
        assertTrue(result.body().contains("Unknown SOAP operation"));
    }

    @Test
    void returnsFaultForSchemaViolation() {
        var result = send(new SoapMessageProcessor(new CustomerService()), "<c:CreateCustomerRequest><c:firstname>Ada</c:firstname><c:email>ada@example.test</c:email></c:CreateCustomerRequest>");
        assertEquals(400, result.status());
        assertTrue(result.body().contains("does not match the customer schema"));
    }

    @Test
    void escapesCustomerTextInResponse() {
        var result = send(new SoapMessageProcessor(new CustomerService()), "<c:CreateCustomerRequest><c:firstname>A&amp;B</c:firstname><c:lastname>Smith</c:lastname><c:email>a&amp;b@example.test</c:email></c:CreateCustomerRequest>");
        assertTrue(result.body().contains("A&amp;B"));
    }

    private static SoapMessageProcessor.Result send(SoapMessageProcessor processor, String operation) {
        return process(processor, PREFIX + operation + SUFFIX);
    }

    private static SoapMessageProcessor.Result process(String xml) {
        return process(new SoapMessageProcessor(new CustomerService()), xml);
    }

    private static SoapMessageProcessor.Result process(SoapMessageProcessor processor, String xml) {
        return processor.process(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }
}
