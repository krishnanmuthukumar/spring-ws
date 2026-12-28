# Phase 05: Spring Boot SOAP

This phase applies Spring Boot auto-configuration to a contract-first SOAP service. Spring Boot starts the application and embedded server; Spring-WS provides endpoint dispatch, while JAXB maps XML elements to Java objects.

## Project goals

1. Copy the customer XSD into `src/main/resources/xsd` and configure JAXB class generation.
2. Add a Spring Boot application class and an `@Endpoint` for customer operations.
3. Publish the WSDL and verify the endpoint path and namespace.
4. Implement a repository/service layer and clear SOAP fault mapping.
5. Add endpoint tests for successful calls, invalid XML/schema payloads, and missing customers.

The project starts with a Maven setup and source layout. Add the application and endpoint code as the exercise. Reuse the phase 1 schema and keep generated classes out of hand-edited source.

## Build and run

```powershell
mvn clean test
mvn spring-boot:run
```

Once configured, inspect the published WSDL and POST a SOAP request to the endpoint. Add the exact URL to the README after endpoint configuration is implemented.

## Completion checklist

- The XSD drives request and response types.
- The WSDL contains all four customer operations.
- Invalid payloads produce SOAP faults and useful server logs without exposing internal details.
- Tests exercise the wire contract rather than only calling endpoint methods directly.
