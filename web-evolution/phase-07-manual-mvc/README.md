# Phase 07: Manual MVC and Front Controller

## Purpose and outcomes

Implement the central routing, handler invocation, view resolution, and error handling that Spring MVC later provides.

## Place and prerequisites

Use the Phase 6 Servlet application and no Spring. Study MVC, Front Controller, URL/method routing, handler abstractions, logical views, and centralized errors.

```mermaid
sequenceDiagram
    Browser->>ManualDispatcherServlet: request
    ManualDispatcherServlet->>Router: URL + method
    Router-->>ManualDispatcherServlet: handler
    ManualDispatcherServlet->>Controller: invoke
    Controller-->>ManualDispatcherServlet: logical view
    ManualDispatcherServlet->>ViewResolver: resolve JSP
    ViewResolver-->>Browser: response
```

## Exercises

### 1. Central entry point

- Objective: route all application URLs through one Servlet.
- Tasks: create `ManualDispatcherServlet`; define handler interfaces; route Customer and Account paths.
- Acceptance: [x] `/customers` and `/accounts` enter `ManualDispatcherServlet`; [x] unknown paths receive HTTP 404.

`ManualDispatcherServlet` selects a `RequestHandler` by servlet path and delegates
to the customer or account handler. Those handlers dispatch supported HTTP methods
to the existing feature logic; unsupported methods return HTTP 405 with an `Allow`
header. Login, logout, lifecycle, and transfer retain their Phase 6 servlet mappings
while this exercise centralizes the Customer and Account feature routes.

### 2. Mapping and invocation

- Objective: separate mapping from invocation.
- Tasks: map URL + method; pass request/response context; return logical view names; handle unsupported methods.
- Acceptance: [x] route table selects a handler by URL and method; [x] unknown paths return 404 and unsupported methods return 405 with `Allow`.

`ManualDispatcherServlet` maps each `(path, method)` pair to a `RequestHandler`.
The handler receives a per-request `HandlerContext` containing the servlet request
and response, then returns a logical view name when rendering is needed. The
dispatcher owns method mismatch handling, including the `Allow` header.

### 3. View resolution and errors

- Objective: centralize presentation and failures.
- Tasks: forward logical views to JSP; add exception handling; compare the flow with Spring MVC.
- Acceptance: [x] Customer and Account GET handlers select logical view names; the dispatcher resolves them to JSP paths. [ ] application exceptions and feature errors use a consistent centralized response.

### 4. Banking mini-project

- Acceptance: [ ] Customer and Account flows use the manual dispatcher without one Servlet per feature.

## Build, debug, and mistakes

Deploy the WAR and trace mapping, handler selection, invocation, and forwarding. Keep business rules out of the dispatcher and prevent silent route fall-through.

## Reflection, deliverables, and checklist

1. Which responsibilities belong to infrastructure?
2. What could later become configuration or annotation metadata?

- [ ] Dispatcher, router, handlers, and view resolver.
- [ ] Centralized errors.
- [ ] Spring MVC comparison note and lifecycle diagram.

## Transition

Phase 8 removes repetitive object construction with a deliberately small DI container.

## Official references

- [Spring MVC DispatcherServlet](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-servlet.html)
- [Jakarta Servlet API](https://jakarta.ee/specifications/servlet/6.0/)
