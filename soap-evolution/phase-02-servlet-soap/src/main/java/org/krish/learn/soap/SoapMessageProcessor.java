package org.krish.learn.soap;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.InputSource;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import java.io.InputStream;
import java.util.Objects;

/** Parses, validates, dispatches, and serializes SOAP 1.1 messages. */
public final class SoapMessageProcessor {
    public static final String SOAP_NS = "http://schemas.xmlsoap.org/soap/envelope/";
    public static final String CUSTOMER_NS = "https://example.com/customer/v1";

    private final CustomerService customers;
    private final Schema customerSchema;

    public SoapMessageProcessor(CustomerService customers) {
        this.customers = Objects.requireNonNull(customers);
        this.customerSchema = loadSchema();
    }

    public Result process(InputStream input) {
        try {
            Document document = parse(input);
            Element envelope = document.getDocumentElement();
            if (!SOAP_NS.equals(envelope.getNamespaceURI()) || !"Envelope".equals(envelope.getLocalName())) {
                return fault("Client", "Expected a SOAP 1.1 Envelope", 400);
            }
            Element body = directChild(envelope, SOAP_NS, "Body");
            Element operation = body == null ? null : firstElement(body);
            if (operation == null || countElements(body) != 1) {
                return fault("Client", "SOAP Body must contain exactly one operation", 400);
            }
            if (!CUSTOMER_NS.equals(operation.getNamespaceURI())) {
                return fault("Client", "Operation uses an unsupported namespace", 400);
            }
            if (!operation.getLocalName().matches("CreateCustomerRequest|GetCustomerRequest|UpdateCustomerRequest|DeleteCustomerRequest")) {
                return fault("Client", "Unknown SOAP operation", 500);
            }

            customerSchema.newValidator().validate(new DOMSource(operation));
            String response = dispatch(operation);
            return new Result(200, envelope(response));
        } catch (org.xml.sax.SAXException e) {
            return fault("Client", "SOAP payload does not match the customer schema", 400);
        } catch (CustomerNotFoundException e) {
            return fault("Client", e.getMessage(), 404);
        } catch (UnknownOperationException e) {
            return fault("Client", e.getMessage(), 500);
        } catch (Exception e) {
            return fault("Client", "Malformed SOAP XML", 400);
        }
    }

    private String dispatch(Element operation) throws CustomerNotFoundException {
        return switch (operation.getLocalName()) {
            case "CreateCustomerRequest" -> {
                Customer customer = customers.create(text(operation, "firstname"), text(operation, "lastname"), text(operation, "email"));
                yield customerResponse("CreateCustomerResponse", customer);
            }
            case "GetCustomerRequest" -> {
                int id = integer(operation, "customerId");
                Customer customer = customers.get(id).orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + id));
                yield customerResponse("GetCustomerResponse", customer);
            }
            case "UpdateCustomerRequest" -> {
                Element value = child(operation, "customer");
                Customer customer = new Customer(integer(value, "customerId"), text(value, "firstname"), text(value, "lastname"), text(value, "email"));
                Customer updated = customers.update(customer).orElseThrow(() -> new CustomerNotFoundException("Customer not found: " + customer.customerId()));
                yield customerResponse("UpdateCustomerResponse", updated);
            }
            case "DeleteCustomerRequest" -> {
                boolean deleted = customers.delete(integer(operation, "customerId"));
                yield "<c:DeleteCustomerResponse><c:deleted>" + deleted + "</c:deleted></c:DeleteCustomerResponse>";
            }
            default -> throw new UnknownOperationException();
        };
    }

    private static Document parse(InputStream input) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setXIncludeAware(false);
        factory.setExpandEntityReferences(false);
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler() {
            @Override public void error(SAXParseException e) throws SAXParseException { throw e; }
            @Override public void fatalError(SAXParseException e) throws SAXParseException { throw e; }
        });
        return builder.parse(new InputSource(input));
    }

    private static Schema loadSchema() {
        try (InputStream schema = SoapMessageProcessor.class.getResourceAsStream("/customer.xsd")) {
            if (schema == null) throw new IllegalStateException("customer.xsd is missing from the application resources");
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            return factory.newSchema(new javax.xml.transform.stream.StreamSource(schema));
        } catch (Exception e) {
            throw new IllegalStateException("Could not load customer.xsd", e);
        }
    }

    private static Element directChild(Element parent, String namespace, String name) {
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (node instanceof Element element && namespace.equals(element.getNamespaceURI()) && name.equals(element.getLocalName())) return element;
        }
        return null;
    }

    private static Element firstElement(Element parent) {
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) if (node instanceof Element element) return element;
        return null;
    }

    private static int countElements(Element parent) {
        int count = 0;
        for (Node node = parent.getFirstChild(); node != null; node = node.getNextSibling()) if (node instanceof Element) count++;
        return count;
    }

    private static Element child(Element parent, String name) {
        Element result = directChild(parent, CUSTOMER_NS, name);
        if (result == null) throw new IllegalArgumentException("Missing " + name);
        return result;
    }

    private static String text(Element parent, String name) {
        return child(parent, name).getTextContent();
    }

    private static int integer(Element parent, String name) {
        return Integer.parseInt(text(parent, name));
    }

    private static String customerResponse(String responseName, Customer customer) {
        return "<c:" + responseName + "><c:customer><c:customerId>" + customer.customerId()
                + "</c:customerId><c:firstname>" + escape(customer.firstname()) + "</c:firstname><c:lastname>"
                + escape(customer.lastname()) + "</c:lastname><c:email>" + escape(customer.email())
                + "</c:email></c:customer></c:" + responseName + ">";
    }

    private static String envelope(String body) {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?><soap:Envelope xmlns:soap=\"" + SOAP_NS
                + "\" xmlns:c=\"" + CUSTOMER_NS + "\"><soap:Body>" + body + "</soap:Body></soap:Envelope>";
    }

    private static Result fault(String code, String message, int status) {
        String body = "<soap:Fault><faultcode>soap:" + code + "</faultcode><faultstring>" + escape(message)
                + "</faultstring></soap:Fault>";
        return new Result(status, envelope(body));
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    public record Result(int status, String body) { }

    private static final class CustomerNotFoundException extends Exception {
        private CustomerNotFoundException(String message) { super(message); }
    }

    private static final class UnknownOperationException extends RuntimeException {
        private UnknownOperationException() { super("Unknown SOAP operation"); }
    }
}
