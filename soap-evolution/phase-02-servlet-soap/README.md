# Phase 02: Servlet SOAP

Build a SOAP-over-HTTP endpoint using a Jakarta Servlet and the JDK XML APIs. This phase makes transport and message processing visible before a framework takes over binding and dispatch.

## Project

- Packaging: WAR for a Jakarta Servlet 6 container.
- Java: 17.
- Contract reference: [Phase 1 customer WSDL](../phase-01-soap-fundamentals/contracts/customer.wsdl).
- Endpoint target: `/customer-service`.

## Implementation

The endpoint is registered with `@WebServlet` at `/customer-service`. The servlet
passes requests to `SoapMessageProcessor`, which securely parses the SOAP 1.1
envelope, validates the body element against the Phase 1 schema, dispatches the
operation to `CustomerService`, and writes a SOAP response or fault. The service
stores customers in memory, so its data resets when the application restarts.

The schema is copied to `src/main/resources/customer.xsd` so it is available in
the WAR. Keep that copy aligned with the Phase 1 contract when the XSD changes.

## Run and try it

Run tests and build the WAR:

```powershell
mvn clean package
```

Deploy `target/phase-02-servlet-soap.war` to a Jakarta Servlet 6 compatible
container. Then POST this XML to
`http://localhost:8080/phase-02-servlet-soap/customer-service` with
`Content-Type: text/xml`:

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:c="https://example.com/customer/v1">
  <soap:Body>
    <c:CreateCustomerRequest>
      <c:firstname>Ada</c:firstname>
      <c:lastname>Lovelace</c:lastname>
      <c:email>ada@example.test</c:email>
    </c:CreateCustomerRequest>
  </soap:Body>
</soap:Envelope>
```

The response contains the assigned `customerId`. Use it in `GetCustomerRequest`,
`UpdateCustomerRequest`, and `DeleteCustomerRequest`. Malformed XML and schema
violations return a SOAP Fault.

## Covered cases

The JUnit tests cover create, get, update, delete, malformed XML, unknown
operations, schema violations, and XML escaping in customer text.
