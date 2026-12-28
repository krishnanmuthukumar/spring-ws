# Java SOAP Web Service Evolution

A five phase learning track that follows one Customer Management Service from SOAP and XML contracts through Servlet handling, Java SOAP frameworks, Spring Web Services, and Spring Boot.

## Roadmap

| Phase | Focus | Guide |
| --- | --- | --- |
| 01 | SOAP envelopes, XML Schema, and WSDL contracts | [SOAP fundamentals](phase-01-soap-fundamentals/README.md) |
| 02 | SOAP over HTTP using a Servlet and XML APIs | [Servlet SOAP](phase-02-servlet-soap/README.md) |
| 03 | JAX-RPC/Axis history and JAX-WS service development | [Java SOAP frameworks](phase-03-java-soap-frameworks/README.md) |
| 04 | Contract-first services with Spring Web Services | [Spring WS](phase-04-spring-ws/README.md) |
| 05 | Spring Boot SOAP endpoint and generated schema classes | [Spring Boot SOAP](phase-05-spring-boot-soap/README.md) |

## Shared domain and contract

Every phase uses a Customer Management Service with create, get, update, and delete operations. Phase 1 defines the shared XML vocabulary and document/literal WSDL. Later phases can reuse or adapt those contracts while documenting any framework-specific binding choices.

## Prerequisites

- Java 17 and Maven for the runnable project phases
- HTTP, XML, namespaces, and basic Java knowledge
- A SOAP client such as `curl`, SoapUI, or an IDE HTTP client for exercising endpoints

Build each Maven project from its own directory. Phase 1 is a contract and documentation module; phase 3's Axis section is historical reference material because JAX-RPC and Axis 1 are legacy technologies.

## Suggested sequence

1. Read the message, XSD, and WSDL notes and validate the contract examples.
2. Implement SOAP parsing and response writing manually in phase 2.
3. Compare framework-managed bindings with manual handling in phase 3.
4. Use the contract-first Spring Web Services approach in phase 4.
5. Complete the modern Boot version in phase 5 and compare endpoint registration, validation, and tests.
