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
routes. Customer and account ID path variables are currently handled by
`GET /spring/customers/api/{id}` and `GET /spring/accounts/api/{id}`. Collection
GETs use `/spring/customers` and `/spring/accounts` for JSPs, or `/api` below
those paths for JSON. Form POSTs bind `CustomerForm` and `AccountForm` fields
from request parameters: `firstName`, `lastName`, `email`, `customerId`,
`accountNumber`, `accountType`, and `balance`. The current controllers do not
provide a GET lookup such as `/spring/customers?id=1`; use the JSON path-variable
route for an individual lookup. Collection, form, and JSON routes use distinct
paths or HTTP methods, so their handler mappings do not conflict.

### 2. Views and JSON

- Objective: compare server-rendered and message-body responses.
- Tasks: bind forms; return JSP views; return JSON; inspect HttpMessageConverter/Jackson selection.
- Acceptance: [x] JSP and JSON endpoints are correct.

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
- Acceptance: [x] invalid requests return useful errors; [ ] global handler is exercised.

Customer and account form objects use Jakarta Bean Validation constraints. A bad
form POST returns its JSP with field messages; a bad JSON POST is handled by
`GlobalExceptionHandler` and returns a structured JSON error with status, message,
request path, and field errors. Missing/type-invalid parameters and data-access
failures also have centralized responses. Hibernate Validator 8 provides the
Jakarta Bean Validation 3.0 implementation used by this Spring 6 project.

Use this request to exercise the global validation handler (PowerShell):

```powershell
Invoke-RestMethod -Method Post `
  -Uri 'http://localhost:8080/phase-10-spring-mvc/spring/customers/api' `
  -ContentType 'application/json' `
  -Body '{"firstName":"","lastName":"","email":"not-an-email"}'
```

It should return HTTP 400 with `fieldErrors` for `firstName`, `lastName`, and
`email`. A valid request uses nonblank names and a valid email, and returns HTTP
201 with the created customer JSON. Database environment variables must be set
for valid create requests.

`RequestLoggingFilter` and `RequestTimingFilter` are Servlet filters mapped to
both the manual routes and `/spring/*`; they run around the servlet chain before
Spring selects a controller. `RequestAuditInterceptor` is registered through
`<mvc:interceptors>` and logs the selected MVC handler and completion status.
It only runs for requests handled by Spring MVC, after handler mapping. Compare
their log entries for one Spring customer request and one manual `/customers`
request.

### 4. Banking rebuild

- Acceptance: [ ] routing, binding, invocation, view resolution, and conversion are traceable in the working application and diagram.

The home page links to the Spring MVC banking routes. The WAR context path is
`/phase-10-spring-mvc`; the DispatcherServlet path is `/spring/*`; controller
class mappings add `/customers` or `/accounts`.

```mermaid
sequenceDiagram
    actor Client
    participant Filter as Servlet filters
    participant DS as DispatcherServlet
    participant HM as HandlerMapping
    participant Int as RequestAuditInterceptor
    participant HA as HandlerAdapter
    participant C as CustomerController
    participant S as CustomerService
    participant R as CustomerDBRepository
    participant DB as PostgreSQL
    participant VR as InternalResourceViewResolver
    participant JSP as customer/list.jsp
    participant Jackson as MappingJackson2HttpMessageConverter

    Client->>Filter: GET /spring/customers
    Filter->>DS: Continue filter chain
    DS->>HM: Match /customers using servlet mapping
    HM-->>DS: customerList(Model)
    DS->>Int: preHandle(selected handler)
    DS->>HA: Bind Model and invoke handler
    HA->>C: customerList(model)
    C->>S: getAllCustomers()
    S->>R: getAllCustomers()
    R->>DB: SELECT * FROM customer
    DB-->>R: customer rows
    R-->>S: List<Customer>
    S-->>C: List<Customer>
    C-->>HA: view name customer/list + Model
    HA->>VR: Resolve customer/list
    VR-->>DS: /WEB-INF/views/customer/list.jsp
    DS->>JSP: Render Model
    JSP-->>Client: HTML
    DS->>Int: afterCompletion(status)

    Client->>Filter: GET /spring/customers/api
    Filter->>DS: Continue filter chain
    DS->>HM: Match /customers/api
    HM-->>DS: customersJson()
    DS->>Int: preHandle(selected handler)
    DS->>HA: Invoke handler
    HA->>C: customersJson()
    C->>S: getAllCustomers()
    S->>R: getAllCustomers()
    R->>DB: SELECT * FROM customer
    DB-->>R: customer rows
    R-->>S: List<Customer>
    S-->>C: List<Customer>
    C-->>HA: List<Customer> with JSON media type
    HA->>Jackson: Select converter from return type and produces
    Jackson-->>Client: JSON response
    DS->>Int: afterCompletion(status)
```

To trace this in a debugger, put breakpoints at:

1. `RequestLoggingFilter.doFilter` and `RequestAuditInterceptor.preHandle` to see
   the outer filter chain and the selected MVC handler.
2. `CustomerController.customerList` or `customersJson` to see handler dispatch
   and the bound `Model` / return value.
3. `CustomerService.getAllCustomers` and `CustomerDBRepository.getAllCustomers`
   to follow service invocation to JDBC.
4. `InternalResourceViewResolver` (or the JSP forward) for the HTML branch;
   `AbstractMessageConverterMethodProcessor` and
   `MappingJackson2HttpMessageConverter` for the JSON branch.

The same paths apply to accounts through `AccountController`, `AccountService`,
and `AccountDBRepository`. Form submissions add a binding/validation step before
the controller method; successful forms redirect to the JSP list. JSON POSTs
bind `@RequestBody` with Jackson and validate it before invocation. The JSON
routes advertise `application/json`, which is why MVC chooses the Jackson
converter instead of the view resolver.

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
