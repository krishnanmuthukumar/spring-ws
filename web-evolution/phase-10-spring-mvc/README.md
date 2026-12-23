# Phase 10: Spring MVC

## Purpose and outcomes

Replace the manual dispatcher with framework-managed mapping, binding, view resolution, JSON conversion, validation, and centralized errors.

## Place and prerequisites

Requires Spring Core and Servlet/JSP foundations. Use Spring Framework 6.x; do not use Spring Boot yet.

## Topics and request flow

DispatcherServlet; HandlerMapping/HandlerAdapter; controllers and mappings; request parameters/path variables/forms/bodies; Model/ModelAndView; JSP ViewResolver; Jackson converters; validation; `@ControllerAdvice`; interceptors versus filters.

```mermaid
sequenceDiagram
    Client->>DispatcherServlet: HTTP request
    DispatcherServlet->>HandlerMapping: find handler
    HandlerMapping-->>DispatcherServlet: HandlerMethod
    DispatcherServlet->>HandlerAdapter: bind and invoke
    HandlerAdapter-->>DispatcherServlet: view or body
    DispatcherServlet-->>Client: JSP or JSON
```

## Exercises

### 1. Controllers and mappings

- Objective: map customer/account operations.
- Tasks: configure DispatcherServlet; create controllers; implement GET/POST; bind query/path values.
- Acceptance: [x] requests reach correct methods; [ ] conflicts are resolved intentionally.

The Spring MVC examples run under `/spring/*`, separately from the manual servlet
routes. `GET /spring/customers?id=1` binds a query parameter, while
`GET /spring/customers/1` binds a path variable. Accounts use the same pattern.
`POST /spring/customers` accepts `firstName`, `lastName`, and `email`; POST
`/spring/accounts` accepts `customerId`, `accountNumber`, `accountType`, and
`balance`. The collection GET and the `/{id}` GET have distinct URI patterns, so
their handler mappings do not conflict.

### 2. Views and JSON

- Objective: compare server-rendered and message-body responses.
- Tasks: bind forms; return JSP views; return JSON; inspect HttpMessageConverter/Jackson selection.
- Acceptance: [ ] JSP and JSON endpoints are correct.

For this exercise, `InternalResourceViewResolver` maps a view name such as
`customer/list` to `/WEB-INF/views/customer/list.jsp`. The collection routes
`GET /spring/customers` and `GET /spring/accounts` put data in the `Model` and
return view names. The `/new` routes render form JSPs; their POST forms bind
request parameters and redirect back to the collection page.

JSON routes are separate: `GET /spring/customers/api` and
`GET /spring/customers/api/{id}` (with equivalent account routes) return domain
objects/lists and declare `produces = application/json`. `@ResponseBody` asks
Spring MVC to write the return value to the response. With `jackson-databind` on
the classpath, `MappingJackson2HttpMessageConverter` serializes these values as
JSON; the view resolver is not involved on these routes.

Try these after deploying the WAR with its database environment configured:

1. Open `/phase-10-spring-mvc/spring/customers` for the JSP list and form link.
2. Submit the form to see POST form binding followed by a redirect.
3. Open `/phase-10-spring-mvc/spring/customers/api` for JSON. Use `Accept:
   application/json` in a client and inspect the `Content-Type` response header.
4. Repeat with `/spring/accounts` and `/spring/accounts/api`.

### 3. Validation and errors

- Objective: standardize invalid input and failures.
- Tasks: add validation; add `@ControllerAdvice`; compare an interceptor with a Servlet filter.
- Acceptance: [ ] invalid requests return useful errors; [ ] global handler is exercised.

### 4. Banking rebuild

- Acceptance: [ ] routing, binding, invocation, view resolution, and conversion are traceable in the working application and diagram.

## Build, debug, and checklist

Deploy the WAR, enable framework logs, and step through DispatcherServlet → HandlerMapping → HandlerAdapter → controller. Do not assume Spring MVC is Spring Boot.

- [ ] Customer/account controllers.
- [ ] JSP and JSON responses.
- [ ] Validation and global errors.
- [ ] Filter/interceptor comparison.

## Transition

Phase 11 simplifies configuration and deployment with Spring Boot, embedded Tomcat, profiles, and executable JARs.

## Official references

- [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html)
