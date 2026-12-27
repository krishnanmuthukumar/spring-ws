# Phase 11: Spring Boot

## Purpose and outcomes

Understand how Spring Boot simplifies setup through auto-configuration, starters, embedded Tomcat, externalized configuration, profiles, Actuator, and executable JARs.

## Place and prerequisites

Requires Phase 10. Use a pinned Spring Boot 3.x release compatible with Java 21. Boot builds on Spring; it does not replace Spring.

## Topics and startup flow

`@SpringBootApplication`; conditional auto-configuration; starters; ApplicationContext bootstrap; properties/profiles; executable JAR; command-line configuration; Actuator; diagnostics; JAR versus WAR.

```mermaid
flowchart LR
    Main[main()] --> Boot[SpringApplication.run]
    Boot --> Context[ApplicationContext]
    Boot --> Auto[Conditional auto-configuration]
    Context --> Tomcat[Embedded Tomcat]
    Context --> MVC[Spring MVC beans]
    Context --> Actuator[Actuator]
```

## Exercises

### 1. Create and migrate

- Objective: run Spring MVC as Boot.
- Tasks: create Boot Maven project; move controllers/services; start embedded Tomcat; inspect composed annotations.
- Acceptance: [x] `mvn spring-boot:run` starts; [x] endpoint behavior is preserved for the routes verified below.

#### Review notes

- The Boot Maven parent, `spring-boot-starter-web`, and Spring Boot Maven plugin are configured in `pom.xml`.
- `SpringBootDemoApplication` uses `@SpringBootApplication`. That composed annotation includes Boot configuration, auto-configuration, and component scanning. Controllers and services are under the application package, so they are discovered as Spring beans.
- `mvn spring-boot:run` was run successfully. Startup logs confirmed embedded Tomcat listening on port 8080 and the application starting.
- `GET /` returned 200 and served the project index page. `GET /customers/api/0` returned 400 with the expected JSON error for a non-positive customer ID.
- The customer and account MVC controllers, services, and JSP views are present. Database-backed routes were not exercised because database configuration and availability were not established; full endpoint preservation for those routes remains unverified.
- The Maven project is packaged as an executable JAR. The web starter supplies embedded Tomcat, and `spring-boot:run` starts it for local development. The application class retains `SpringBootServletInitializer` so it can be adapted to WAR packaging for external-container deployment.

### 2. Inspect auto-configuration

- Objective: learn what Boot contributes.
- Tasks: inspect starters, dependency management, condition evaluation, and matched/missing conditions.
- Acceptance: [x] explain at least three auto-configurations.

#### Review notes

- `spring-boot-starter-web` brings in Spring MVC, Jackson, the servlet stack, embedded Tomcat, and Boot's logging starter. `spring-boot-starter-validation` brings in Jakarta Validation and Hibernate Validator. `tomcat-embed-jasper` supplies JSP compilation. PostgreSQL and JSTL are direct dependencies for this app.

- The `spring-boot-starter-parent` is pinned to Boot `3.5.0`. It supplies dependency management and plugin defaults, so most dependencies above omit versions. PostgreSQL (`42.7.7`) and the two JSTL artifacts (`3.0.0` and `3.0.1`) specify versions directly, overriding or bypassing managed versions. `mvn dependency:tree` showed managed Spring Framework `6.2.7`, embedded Tomcat `10.1.41`, Jackson `2.19.0`, and Hibernate Validator `8.0.2.Final`.

- Set `debug=true` or pass `--debug` to print Boot's condition evaluation report at startup. Conditions are evaluated against the classpath, application type, properties, and beans already present. Positive matches show why configuration applied; negative matches show which required condition failed. The report is diagnostic, not a list of every bean in the application.

- `DispatcherServletAutoConfiguration` matched because Spring MVC's `DispatcherServlet` is on the classpath and the app is a servlet web application. No application-provided dispatcher servlet existed, so Boot created and registered one; startup logs showed it mapped to `/`.

- `WebMvcAutoConfiguration` matched for the servlet application with Spring MVC available. Boot supplied MVC infrastructure including request mapping, message conversion, and static resource handling. Its `hiddenHttpMethodFilter` did not match because `spring.mvc.hiddenmethod.filter.enabled` was not set; its Problem Details configuration did not match because `spring.mvc.problemdetails.enabled` was not set.

- `JacksonAutoConfiguration` matched because Jackson's `ObjectMapper` is present through the web starter. Boot configured the JSON mapper and HTTP message conversion used for JSON request/response bodies. This is why controller responses can be serialized without manually declaring an `ObjectMapper`.

- `ErrorMvcAutoConfiguration` matched in the servlet app and supplied the default error attributes/controller and fallback error handling. Its whitelabel error view matched because no custom error template was found and `server.error.whitelabel.enabled` defaults to true.

- A useful missing example is `SecurityAutoConfiguration`: it did not match because Spring Security's authentication classes are absent. `WebFluxAutoConfiguration` also did not match because this is a servlet MVC app and the WebFlux classes are absent. The project includes raw JDBC repository code and a PostgreSQL driver, but it has no Spring JDBC starter, auto-configured `DataSource`, or datasource URL; the repositories read `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the process environment.

- To reproduce: from this directory run `mvn dependency:tree`, then `mvn spring-boot:run -- --debug`. The successful startup report included positive and negative matches and showed embedded Tomcat listening on port 8080. The app now defaults to `debug=false` to avoid verbose condition diagnostics on every startup.

### 3. Profiles and packaging

- Objective: make startup environment-aware.
- Tasks: add properties; create development/production profiles; build executable JAR; pass a command-line override; compare WAR/JAR deployment.
- Acceptance: [x] `java -jar` starts; [x] profile choice is observable; [x] comparison is documented.

#### Review notes

- Shared settings live in `application.properties`. `spring.profiles.default=dev` selects the development profile when no profile is supplied. `application-dev.properties` and `application-prod.properties` set an environment marker and environment-specific settings. The startup runner logs that marker, so the selected profile is visible even before making a request.
- Build the executable JAR from this directory with `mvn clean package`, then run the default development profile with `java -jar target/phase-11-spring-boot-1.0.0.jar`. Choose production explicitly with `java -jar target/phase-11-spring-boot-1.0.0.jar --spring.profiles.active=prod`. Command-line properties override file settings; for example `--server.port=9090` starts on port 9090. Confirm the startup output says `Application environment: development` or `production` and prints the selected profile. Verified with `java -jar ... --spring.profiles.active=prod --server.port=0`: Boot selected `prod`, bound an ephemeral port, and logged `Application environment: production`.
- A JAR runs with its bundled dependencies and embedded Tomcat, so `java -jar` is the normal deployment path and the process owns its HTTP port. A WAR is deployed to an externally managed Servlet container, which owns the port, lifecycle, and container configuration. This project is configured for executable JAR packaging. To produce a traditional external-container WAR, change Maven packaging to `war`, mark `spring-boot-starter-tomcat` as `provided`, and retain `SpringBootServletInitializer` (already implemented by the application class); then build and deploy the WAR to a compatible Jakarta Servlet container. The trade-off is a separately managed app server versus a self-contained app process.
- `mvn clean package` produces the executable artifact; the explicit profile and port options above are the runtime overrides. Keep environment-specific credentials outside the checked-in profile files and supply secrets through environment variables or another deployment secret store.

### 4. Actuator

- Objective: expose basic operational information.
- Tasks: add Actuator; inspect health/info; document endpoint exposure and sensitive settings.
- Acceptance: [x] health endpoint works; [x] secrets are external.

#### Review notes

- Added `spring-boot-starter-actuator`. The HTTP endpoints are under `/actuator`; only `health` and `info` are exposed over HTTP. This keeps diagnostic endpoints such as `env`, `configprops`, `beans`, and `heapdump` unavailable over the web.
- `GET /actuator/health` returns the service health status. `management.endpoint.health.show-details=never` prevents component details from being returned to unauthenticated callers. `GET /actuator/info` returns the non-sensitive `info.app.*` values from shared configuration.
- Actuator endpoint exposure and authorization are separate controls. This app exposes only health and info, and health details are hidden. In a public deployment, restrict access to the management endpoints at the network or security layer; do not expose `env` or `configprops` casually because they can reveal configuration values.
- There are no database credentials or other secrets in the checked-in properties. When a database is configured, use environment variables or a secret manager, for example `SPRING_DATASOURCE_PASSWORD`, instead of committing a password. Spring's relaxed binding maps that environment variable to `spring.datasource.password`.
- Verify from this directory with `mvn clean package`, then start `java -jar target/phase-11-spring-boot-1.0.0.jar --server.port=18080`. Request `http://localhost:18080/actuator/health` and `http://localhost:18080/actuator/info`. `GET /actuator/env` should return 404 because it is not exposed.

## Debugging, mistakes, and checklist

Use condition reports and startup logs. Avoid floating versions, exposing all Actuator endpoints, and confusing embedded with external Tomcat.

- [x] Standalone Boot app.
- [x] Auto-configuration notes.
- [x] Profiles and executable JAR.
- [x] WAR/JAR comparison and Actuator check.

## Transition

Phase 12 evolves the web app into a documented, validated, secured, tested, and containerized REST backend.

## Official references

- [Spring Boot reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
