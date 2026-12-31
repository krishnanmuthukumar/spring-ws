# XSD Explained

XML Schema (XSD) constrains XML element names, namespaces, order, cardinality, and value types. The customer contract uses a target namespace and qualified local elements so request payloads are unambiguous.

`complexType` groups fields; `sequence` makes their order significant; `minOccurs` and `maxOccurs` control cardinality. Built-in types such as `xs:string` and `xs:int` provide basic value checks. A pattern or restriction can add tighter rules, but schema validation is not a substitute for business validation.

The `Customer` type and operation request/response elements are declared in [customer.xsd](../contracts/customer.xsd). Try these checks:

- `customerId` must be a positive integer.
- `firstname`, `lastname` and `email` are required.
- `UpdateCustomerRequest` requires both an ID and a customer value.
- Element order follows the schema sequence.

WSDL imports or embeds XSD types to give messages precise payload definitions. Keep namespace URIs consistent across XSD, WSDL, and example SOAP messages.
