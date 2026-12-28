# Phase 04: Spring Web Services

Spring Web Services (Spring-WS) is a contract-first framework for building document-driven SOAP services. It dispatches messages by payload and integrates with Spring's dependency injection, validation, and exception handling.

## Project goals

1. Import the phase 1 XSD and publish a WSDL from it.
2. Configure a `MessageDispatcherServlet` and endpoint mapping.
3. Implement the customer operations with `@Endpoint` and payload-root mappings.
4. Validate incoming payloads against the schema and return meaningful SOAP faults.
5. Test the endpoint with `MockWebServiceClient` and representative SOAP messages.

The Maven file provides the framework dependencies and Java 17 compiler setup. Add endpoint and configuration classes under `src/main/java` as the exercise. Keep the XSD as the source of truth and compare the published WSDL with phase 1.

## Build

```powershell
mvn clean test
```

## Key comparison

Unlike a code-first endpoint, Spring-WS starts with XML payloads and maps them to endpoint methods. Review how schema validation and payload-root dispatch affect compatibility and error handling.
