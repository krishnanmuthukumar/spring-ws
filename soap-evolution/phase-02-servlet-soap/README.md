# Phase 02: Servlet SOAP

Build a small SOAP-over-HTTP endpoint using a Jakarta Servlet and the JDK XML APIs. This phase makes the transport and message processing visible before a framework takes over binding and dispatch.

## Project

- Packaging: WAR for a Jakarta Servlet 6 container.
- Java: 17.
- Contract reference: [phase 1 customer WSDL](../phase-01-soap-fundamentals/contracts/customer.wsdl).
- Endpoint target: `/customer-service`.

## Implementation steps

1. Register a servlet at `/customer-service` and accept POST requests.
2. Parse the SOAP envelope with a namespace aware XML parser; inspect the body operation.
3. Validate the payload against the customer XSD and dispatch to a small in-memory service.
4. Write a SOAP response or SOAP Fault with the correct content type and status.
5. Add tests for each operation, malformed XML, unknown operations, and schema violations.

Use secure XML parser settings that disable external entities and external DTD/schema access. Keep business logic separate from servlet and XML handling. This starter contains the Maven WAR configuration; the exercises are intentionally the implementation work for this phase.

## Build

```powershell
mvn clean package
```

Deploy `target/phase-02-servlet-soap.war` to a Jakarta Servlet 6 compatible container, then POST a SOAP envelope to `/customer-service`.
