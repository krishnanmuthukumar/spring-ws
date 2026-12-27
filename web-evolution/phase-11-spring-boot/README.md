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
- The Maven project is packaged as a WAR and declares Tomcat with `provided` scope. The required `spring-boot:run` command still starts embedded Tomcat; this project also supports WAR deployment.

### 2. Inspect auto-configuration

- Objective: learn what Boot contributes.
- Tasks: inspect starters, dependency management, condition evaluation, and matched/missing conditions.
- Acceptance: [x] explain at least three auto-configurations.

#### Review notes

- `spring-boot-starter-web` brings in Spring MVC, Jackson, the servlet stack, and Boot's logging starter. `spring-boot-starter-validation` brings in Jakarta Validation and Hibernate Validator. Tomcat is declared with `provided` scope because this project is packaged as a WAR; `tomcat-embed-jasper` supplies JSP compilation. PostgreSQL and JSTL are direct dependencies for this app.

- The `spring-boot-starter-parent` is pinned to Boot `3.5.0`. It supplies dependency management and plugin defaults, so most dependencies above omit versions. PostgreSQL (`42.7.7`) and the two JSTL artifacts (`3.0.0` and `3.0.1`) specify versions directly, overriding or bypassing managed versions. `mvn dependency:tree` showed managed Spring Framework `6.2.7`, embedded Tomcat `10.1.41`, Jackson `2.19.0`, and Hibernate Validator `8.0.2.Final`.

- `debug=true` in `application.properties` prints Boot's condition evaluation report at startup. Conditions are evaluated against the classpath, application type, properties, and beans already present. Positive matches show why configuration applied; negative matches show which required condition failed. The report is diagnostic, not a list of every bean in the application.

- `DispatcherServletAutoConfiguration` matched because Spring MVC's `DispatcherServlet` is on the classpath and the app is a servlet web application. No application-provided dispatcher servlet existed, so Boot created and registered one; startup logs showed it mapped to `/`.

- `WebMvcAutoConfiguration` matched for the servlet application with Spring MVC available. Boot supplied MVC infrastructure including request mapping, message conversion, and static resource handling. Its `hiddenHttpMethodFilter` did not match because `spring.mvc.hiddenmethod.filter.enabled` was not set; its Problem Details configuration did not match because `spring.mvc.problemdetails.enabled` was not set.

- `JacksonAutoConfiguration` matched because Jackson's `ObjectMapper` is present through the web starter. Boot configured the JSON mapper and HTTP message conversion used for JSON request/response bodies. This is why controller responses can be serialized without manually declaring an `ObjectMapper`.

- `ErrorMvcAutoConfiguration` matched in the servlet app and supplied the default error attributes/controller and fallback error handling. Its whitelabel error view matched because no custom error template was found and `server.error.whitelabel.enabled` defaults to true.

- A useful missing example is `SecurityAutoConfiguration`: it did not match because Spring Security's authentication classes are absent. `WebFluxAutoConfiguration` also did not match because this is a servlet MVC app and the WebFlux classes are absent. Having a PostgreSQL JDBC driver alone does not configure a `DataSource`; this project has no JDBC starter/JDBC classes or datasource URL in the current setup.

- To reproduce: from this directory run `mvn dependency:tree`, then `mvn spring-boot:run`. The successful startup report included positive and negative matches and showed embedded Tomcat listening on port 8080. Remove or set `debug=false` after the exercise to avoid verbose condition diagnostics on every startup.

### 3. Profiles and packaging

- Objective: make startup environment-aware.
- Tasks: add properties; create development/production profiles; build executable JAR; pass a command-line override; compare WAR/JAR deployment.
- Acceptance: [ ] `java -jar` starts; [ ] profile choice is observable; [ ] comparison is documented.

### 4. Actuator

- Objective: expose basic operational information.
- Tasks: add Actuator; inspect health/info; document endpoint exposure and sensitive settings.
- Acceptance: [ ] health endpoint works; [ ] secrets are external.

## Debugging, mistakes, and checklist

Use condition reports and startup logs. Avoid floating versions, exposing all Actuator endpoints, and confusing embedded with external Tomcat.

- [ ] Standalone Boot app.
- [ ] Auto-configuration notes.
- [ ] Profiles and executable JAR.
- [ ] WAR/JAR comparison and Actuator check.

## Transition

Phase 12 evolves the web app into a documented, validated, secured, tested, and containerized REST backend.

## Official references

- [Spring Boot reference](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Spring Boot Actuator](https://docs.spring.io/spring-boot/docs/current/reference/html/actuator.html)
