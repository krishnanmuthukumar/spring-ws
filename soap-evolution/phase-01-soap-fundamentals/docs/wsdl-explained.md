# WSDL Explained

WSDL 1.1 describes a service in layers:

- `types` embeds or imports XSD declarations.
- `message` names the input and output payloads.
- `portType` lists abstract operations and their messages.
- `binding` chooses SOAP details such as document style, literal use, and transport.
- `service` and `port` provide an address for a concrete binding.

In [the customer WSDL](../contracts/customer.wsdl), the `CustomerPortType` describes four operations. `CustomerSoapBinding` binds those operations to SOAP 1.1 over HTTP, and `CustomerService` gives the example endpoint URL.

The WSDL is contract metadata; it does not implement business behavior. A client can use it to generate bindings, while a server implementation must still validate input, apply business rules, and return responses or faults.

When changing a contract, check that each operation has a request and response message, that every message part references a declared XSD element, and that SOAP actions and endpoint addresses agree with the binding.
