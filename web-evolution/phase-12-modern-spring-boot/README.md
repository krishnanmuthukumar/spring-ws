# Phase 12: Modern Spring Boot REST Application

## Purpose and outcomes

Build the capstone REST backend with DTOs, persistence, migrations, validation, security, tests, observability, OpenAPI, and Docker. Use fictional data only.

## Place and prerequisites

Requires Phase 11 and the full earlier progression. Never store real credentials, payment information, or secrets in source control.

## Topics and architecture

REST semantics; DTO/entity separation; Spring Data JPA/Hibernate; Flyway/Liquibase; Bean Validation; error responses; Spring Security; authentication/authorization; JWT concepts; structured logs/correlation IDs; unit/slice/integration tests; Testcontainers; OpenAPI; Docker Compose; secrets.

```mermaid
flowchart TB
    Client --> API[REST controllers]
    Security[Spring Security] --> API
    API --> Validation[Validation and errors]
    API --> Service[Domain services]
    Service --> Repository[Spring Data repositories]
    Repository --> DB[(PostgreSQL)]
    API --> Docs[OpenAPI]
    App[Spring Boot] --> Container[Docker]
    Container --> DB
```

## Exercises

### 1. REST design and DTOs

- Objective: define stable resources and HTTP semantics.
- Tasks: design customer/account/transaction endpoints; create request/response DTOs; replace JSP calls with REST calls; map explicitly.
- Acceptance: [ ] URLs/status codes are documented; [ ] entities are not exposed directly.

Customer endpoints:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/customers` | None | `200 OK`, list of customer response DTOs | `500 Internal Server Error` for data access failure |
| `GET` | `/api/customers/{id}` | Positive customer ID | `200 OK`, customer response DTO; `404 Not Found` when absent | `400 Bad Request` for a non-positive ID; `500 Internal Server Error` for data access failure |
| `POST` | `/api/customers` | JSON: `firstName`, `lastName`, `email` | `201 Created`, created customer response DTO | `400 Bad Request` for invalid fields; `500 Internal Server Error` for data access failure |

`CustomerResponse` fields: `id`, `firstName`, `lastName`, `email`.

Account endpoints:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/accounts` | None | `200 OK`, list of account response DTOs | `500 Internal Server Error` for data access failure |
| `GET` | `/api/accounts/{id}` | Positive account ID | `200 OK`, account response DTO; `404 Not Found` when absent | `400 Bad Request` for a non-positive ID; `500 Internal Server Error` for data access failure |
| `POST` | `/api/accounts` | JSON: `customerId`, `accountNumber`, `accountType`, `balance` | `201 Created`, created account response DTO | `400 Bad Request` for invalid fields; `500 Internal Server Error` for data access failure |

`AccountResponse` fields: `accountId`, `customerId`, `accountNumber`, `account_type`, `balance`. `accountType` accepts `SAVINGS` or `CURRENT`.

Current transfer operation:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `POST` | `/api/transfers` | JSON with `customerId`, `fromAccountId`, `toAccountId`, and positive integer `amount` in the account balance's current unit | `204 No Content` after both account balances commit | `400 Bad Request` for invalid input; `500 Internal Server Error` for data access failure |

The current transfer implementation changes account balances but does not persist a transaction record. Define and implement transaction history with the persistence exercise.

### 2. Persistence and migrations

- Objective: establish a production-oriented persistence boundary.
- Tasks: integrate Spring Data JPA; add migrations; configure PostgreSQL; preserve atomic transfers.
- Acceptance: [ ] clean database can be created from migrations; [ ] transfer remains atomic.

### 3. Validation and errors

- Objective: make API failures predictable.
- Tasks: add Bean Validation; implement stable error fields/messages and a correlation ID; hide internal details.
- Acceptance: [ ] invalid requests return documented errors.

### 4. Security

- Objective: protect resources.
- Tasks: configure Spring Security; use fictional authentication; apply role rules; study safe JWT handling.
- Acceptance: [ ] protected endpoints reject anonymous users; [ ] authorization rules are tested; [ ] secrets remain external.

### 5. Tests and operations

- Objective: verify and operate the API.
- Tasks: write service unit tests, controller/repository slice tests, PostgreSQL integration tests, optional Testcontainers tests; generate OpenAPI; add structured logs/correlation IDs.
- Acceptance: [ ] success/failure are covered; [ ] API is documented; [ ] logs support tracing.

### 6. Containerization

- Objective: package reproducibly.
- Tasks: create Dockerfile; create Compose for app/PostgreSQL; document configuration and secret management.
- Acceptance: [ ] clean environment starts app and database; [ ] no secret is baked into the image.

## Build, debug, and common mistakes

Run unit tests before integration tests, inspect migrations and SQL, reproduce calls from OpenAPI, and test multiple fictional roles. Avoid exposing entities, skipping migrations, logging tokens, or treating JWT as authorization itself.

## Deliverables and completion checklist

- [ ] Documented REST API for customers, accounts, transactions.
- [ ] PostgreSQL persistence with migrations.
- [ ] Validation, consistent errors, authentication, authorization.
- [ ] Unit, slice, and integration tests.
- [ ] OpenAPI, structured logs, Dockerfile, Compose, and configuration guide.

## Final reflection and success criteria

Explain how the final controller, security, repository, and transaction behavior relate to Servlet, JDBC, MVC, and DI mechanisms from earlier phases. Completion means the API runs in Docker, persists safely, is tested, documented, and its abstractions can be traced backward.

## Official references

- [Spring Boot](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Flyway](https://documentation.red-gate.com/flyway)
- [Docker](https://docs.docker.com/)
