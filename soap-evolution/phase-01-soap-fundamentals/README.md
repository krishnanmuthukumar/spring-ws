# Phase 01: SOAP Fundamentals

This phase establishes the wire format used by every later project. SOAP is an XML messaging protocol; HTTP commonly transports the messages, while WSDL describes the service contract and XSD defines the XML data shapes.

## Read and inspect

- [SOAP message structure](docs/soap-message-structure.md): envelope, header, body, and fault.
- [WSDL explained](docs/wsdl-explained.md): service, binding, port, and operation.
- [XSD explained](docs/xsd-explained.md): namespaces, simple and complex types, and validation.
- [Customer schema](contracts/customer.xsd)
- [Customer service WSDL](contracts/customer.wsdl)

## Contract scope

The contract defines `CreateCustomer`, `GetCustomer`, `UpdateCustomer`, and `DeleteCustomer`. Customer IDs are positive integers; names and email addresses are required. The examples use document/literal SOAP 1.1 and the namespace `https://example.com/customer/v1`.

## Exercises

1. Identify the SOAP envelope namespace and the application namespace in a sample request.
2. Explain which WSDL elements describe the abstract operation and which select SOAP/HTTP transport.
3. Validate a request body against the XSD and try an invalid email or missing required element.
4. Add a customer field to the XSD and update the corresponding request/response types in the WSDL.

## Acceptance criteria

- You can distinguish an XML well-formedness error from an XSD validation error.
- You can locate each operation's request and response message in the WSDL.
- You can explain why SOAP Faults belong in the SOAP body and how their structure differs from an application response.
