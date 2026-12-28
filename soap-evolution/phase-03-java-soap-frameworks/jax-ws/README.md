# JAX-WS

JAX-WS standardizes SOAP web service endpoints and clients in Java. The API is no longer bundled with modern JDKs, so this project declares the API and a compatible runtime explicitly.

## Study goals

- Implement the customer contract as an annotated endpoint.
- Publish it through the runtime and inspect the generated WSDL.
- Compare generated WSDL with the phase 1 contract and identify differences.
- Add client and endpoint tests, including SOAP fault behavior.

Run `mvn package` from this directory. The project is a dependency and source scaffold; add the endpoint implementation as the exercise.
