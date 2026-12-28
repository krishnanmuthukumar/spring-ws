# JAX-RPC and Apache Axis: Historical Notes

JAX-RPC (JSR 101) was an early Java API for SOAP RPC-style services. Apache Axis 1 was a widely used implementation, with tools for generating Java bindings from WSDL and deploying services in a servlet container. These systems predate today's Jakarta packages and are commonly encountered during maintenance and migration.

## Concepts to recognize

- RPC/encoded and document/literal service styles
- WSDL-to-Java and Java-to-WSDL generation
- Axis deployment descriptors and servlet-based runtime setup
- Generated stubs, serializers, and the coupling they create to a contract

## Migration exercise

Inspect a legacy Axis service or its documentation and map each operation to the phase 1 customer contract. Record its WSDL style, binding, and generated classes. Then outline a migration to JAX-WS or Spring Web Services, preserving externally visible payloads where compatibility is required.

Axis 1 and JAX-RPC are obsolete for new services. This directory is a reading and comparison module rather than a build target; avoid introducing their old dependencies into the workspace's modern Maven builds.
