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
- Acceptance: [x] URLs/status codes are documented; [x] entities are not exposed directly.

Customer endpoints:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/customers` | None | `200 OK`, list of customer response DTOs | `500 Internal Server Error` for data access failure |
| `GET` | `/api/customers/{id}` | Positive customer ID | `200 OK`, customer response DTO; `404 Not Found` when absent | `400 Bad Request` for a non-positive ID; `500 Internal Server Error` for data access failure |
| `POST` | `/api/customers` | JSON: `firstName`, `lastName`, `email` | `201 Created`, created customer response DTO, and a `Location` header for `/api/customers/{id}` | `400 Bad Request` for invalid fields; `500 Internal Server Error` for data access failure |

`CustomerResponse` fields: `id`, `firstName`, `lastName`, `email`.

Account endpoints:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `GET` | `/api/accounts` | None | `200 OK`, list of account response DTOs | `500 Internal Server Error` for data access failure |
| `GET` | `/api/accounts/{id}` | Positive account ID | `200 OK`, account response DTO; `404 Not Found` when absent | `400 Bad Request` for a non-positive ID; `500 Internal Server Error` for data access failure |
| `POST` | `/api/accounts` | JSON: `customerId`, `accountNumber`, `accountType`, `balance` | `201 Created`, created account response DTO, and a `Location` header for `/api/accounts/{id}` | `400 Bad Request` for invalid fields; `500 Internal Server Error` for data access failure |

`AccountResponse` fields: `accountId`, `customerId`, `accountNumber`, `accountType`, `balance`. `accountType` accepts `SAVINGS` or `CURRENT`.

Transfer and transaction history:

| Method | URL | Request | Success | Errors |
|---|---|---|---|---|
| `POST` | `/api/transfers` | JSON with `customerId`, `fromAccountId`, `toAccountId`, and positive integer `amount` in the account balance's current unit | `204 No Content` after both account balances commit | `400 Bad Request` for invalid input; `500 Internal Server Error` for data access failure |

| `GET` | `/api/accounts/{accountId}/transactions` | Positive account ID | `200 OK`, ordered account transaction history (empty list if there are no transactions) | `400 Bad Request` for a non-positive ID; `404 Not Found` when the account is absent |

Each successful transfer automatically records a `DEBIT` for the source account and a `CREDIT` for the destination account. Both history rows are committed in the same database transaction as the balance updates; a failed transfer leaves neither balance changes nor history records. History is read per account through the endpoint above.

### 2. Persistence and migrations

- Objective: establish a production-oriented persistence boundary.
- Tasks: integrate Spring Data JPA; add migrations; configure PostgreSQL; preserve atomic transfers.
- Acceptance: [x] clean database can be created from migrations; [x] transfer remains atomic.

The application uses Spring Data JPA for customer, account, and transaction history persistence. Flyway applies versioned migrations from `src/main/resources/db/migration`; Hibernate validates the resulting schema and does not create or alter tables. The development profile currently defaults to `jdbc:postgresql://localhost:5432/postgres` and user `postgres`; set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` to override them. The production profile requires those three environment variables. Compose uses a separate database named `spring_ws`.

The first migration creates the customer, account, and account transaction tables without dropping existing data. Start the app with `mvn spring-boot:run`; Flyway runs before Hibernate schema validation. For an existing manually-created database, use a separate migration/baseline plan rather than running destructive SQL.

Transfers lock source and destination account rows in ascending account ID order with `PESSIMISTIC_WRITE`. Both balance changes run in one database transaction; an error rolls back the whole transfer. Account balances and transfer amounts are integer units in this version.

### 3. Validation and errors

- Objective: make API failures predictable.
- Tasks: add Bean Validation; implement stable error fields/messages and a correlation ID; hide internal details.
- Acceptance: [x] invalid requests return documented errors.

All JSON request DTOs are validated with Jakarta Bean Validation before controller logic runs. Invalid fields return `400 Bad Request`; malformed JSON, invalid enum values, missing parameters, and invalid path IDs also return `400`.

Every handled API error uses this response shape:

```json
{
  "timestamp": "2026-12-29T10:15:30Z",
  "status": 400,
  "error": "Bad Request",
  "message": "One or more fields are invalid.",
  "path": "/api/customers",
  "fieldErrors": {
    "email": "Enter a valid email address."
  },
  "correlationId": "8c501c3c-603f-44c6-a2d7-b9da6180a1ee"
}
```

`fieldErrors` is always an object and is empty for request-level errors. The error name, message, path, and field names are stable; `timestamp` and `correlationId` vary per request. The server also returns the same ID in the `X-Correlation-ID` response header. Clients may provide an `X-Correlation-ID` made of 1–128 letters, digits, dots, underscores, or hyphens; other values are replaced with a generated UUID. Unexpected failures return a generic `500` message and do not expose exception text or stack traces. The full exception is logged with its correlation ID for server-side investigation.

### 4. Security

- Objective: protect resources.
- Tasks: configure Spring Security; use fictional authentication; apply role rules; study safe JWT handling.
- Acceptance: [x] protected endpoints reject anonymous users; [x] authorization rules are tested; [x] secrets remain external.

The API uses HTTP Basic for this local learning exercise. The fictional in-memory users are `demo-customer` (role `CUSTOMER`) and `demo-admin` (role `ADMIN`). Their passwords are read from `DEMO_CUSTOMER_PASSWORD` and `DEMO_ADMIN_PASSWORD`; there are no checked-in password values. Set both variables in the shell before starting the app. Passwords are encoded with BCrypt in memory.

| Request | Access |
|---|---|
| `GET /api/**` | `CUSTOMER` or `ADMIN` |
| `POST /api/**` | `ADMIN` |
| `GET /actuator/health` | Public; health details remain hidden |
| Everything else | Denied |

Unauthenticated API calls return `401`; authenticated users without the required role get `403`. Both responses use the documented `ApiError` structure and carry the correlation ID. Example PowerShell setup (use local-only fictional values):

```powershell
$env:DEMO_CUSTOMER_PASSWORD = 'local-customer-demo-password'
$env:DEMO_ADMIN_PASSWORD = 'local-admin-demo-password'
mvn spring-boot:run
```

Try the access rules with curl:

```sh
curl -i http://localhost:8080/api/customers
curl -i -u demo-customer:local-customer-demo-password http://localhost:8080/api/customers
curl -i -u demo-customer:local-customer-demo-password -H 'Content-Type: application/json' -d '{"firstName":"Fictional","lastName":"Customer","email":"customer@example.test"}' http://localhost:8080/api/customers
```

These examples use HTTP Basic because the service is a single local exercise. For a distributed production API, study OAuth 2.0 resource-server support and JWT validation instead of inventing a token format. Validate signature, allowed algorithm, issuer, audience, and expiry; keep signing keys or identity-provider secrets outside source control; never log bearer tokens. Do not treat merely decoding a JWT as authentication.

### 5. Tests and operations

- Objective: verify and operate the API.
- Tasks: write service unit tests, controller/repository slice tests, PostgreSQL integration tests, optional Testcontainers tests; generate OpenAPI; add structured logs/correlation IDs.
- Acceptance: [x] success/failure are covered; [x] API is documented; [x] logs support tracing.

The test suite includes service unit tests, a MockMvc controller/security slice, and a PostgreSQL repository/transfer slice. The PostgreSQL tests use Testcontainers with `postgres:16-alpine`; they run when Docker is available and are skipped when no Docker runtime is detected. They exercise Flyway migrations, persistence, committed transfers, and rollback after an injected post-debit failure. Run all tests from this directory with:

```sh
mvn test
```

Springdoc generates OpenAPI from the controllers at runtime. With the application running, inspect the JSON at `http://localhost:8080/v3/api-docs` or use Swagger UI at `http://localhost:8080/swagger-ui.html`. Both documentation routes are public; the interactive API operations still require the documented Basic credentials and role.

Console logs use Logstash-compatible JSON. API completion events include method, path, status, and `correlationId`; the correlation filter places the ID in SLF4J MDC and clears it after the request. Error logs keep server-side stack details and the correlation ID; request bodies, passwords, and authorization headers are not logged. `/actuator/health` is public and hides component details; Actuator exposes only `health` and `info`.

Use the returned `X-Correlation-ID` when asking an operator to locate a failure. If a client supplies a valid ID, it is preserved; otherwise a UUID is generated. Keep database and demo-user passwords in environment variables as described above.

### 6. Containerization

- Objective: package reproducibly.
- Tasks: create Dockerfile; create Compose for app/PostgreSQL; document configuration and secret management.
- Acceptance: [ ] clean environment starts app and database; [x] no secret is baked into the image.

The multi-stage `Dockerfile` builds the executable JAR with Maven and runs it on a Java 17 JRE as an unprivileged user. `compose.yaml` starts PostgreSQL 16 and the app, waits for PostgreSQL’s health check, and stores database files in the named `postgres_data` volume. The app uses the `prod` Spring profile inside Compose and connects to the `db` service by its Compose hostname. Image tags are pinned to explicit PostgreSQL, Maven, and Java patch releases.

From this directory, make a local environment file from the template, replace each placeholder with a local-only value, then build and start both services:

```powershell
Copy-Item .env.example .env
# Edit .env and replace all four placeholder values.
docker compose up --build
```

The app listens on `http://localhost:8080`. Check `http://localhost:8080/actuator/health`, open Swagger UI at `http://localhost:8080/swagger-ui.html`, or inspect service state with `docker compose ps`. Follow logs with `docker compose logs -f app db`. Stop the services with `docker compose down`; this keeps the database volume. `docker compose down -v` also deletes the local database volume.

`.env` is ignored by Git and excluded from the Docker build context. The image build copies only `pom.xml` and `src`, and receives no credentials. Compose injects the required values when containers start. This keeps credentials out of image layers, though environment variables can be inspected by users with Docker access; use a managed secret store or Docker secrets for shared/production deployments. Never commit the filled `.env` file.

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
