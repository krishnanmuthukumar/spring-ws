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
- Acceptance: [ ] explain at least three auto-configurations.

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
