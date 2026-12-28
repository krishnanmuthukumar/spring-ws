# SOAP Message Structure

SOAP 1.1 messages are XML documents rooted at `soap:Envelope`. The envelope declares the SOAP namespace and contains an optional `soap:Header` followed by the required `soap:Body`.

```xml
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/"
               xmlns:c="https://example.com/customer/v1">
  <soap:Header/>
  <soap:Body>
    <c:GetCustomerRequest><c:customerId>42</c:customerId></c:GetCustomerRequest>
  </soap:Body>
</soap:Envelope>
```

The header carries message metadata such as authentication or routing instructions. The body carries the operation payload. A processing error is represented by a `soap:Fault` in the body; SOAP 1.1 defines fields such as `faultcode`, `faultstring`, and optional `detail`.

The SOAP envelope namespace identifies the protocol version. The `c` namespace identifies application elements and is defined by the service contract. Prefix spelling is arbitrary; the namespace URI is what matters.

For HTTP SOAP 1.1, clients commonly send `Content-Type: text/xml` and a `SOAPAction` header. The exact action and binding come from the WSDL.
