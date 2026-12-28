# Spring Learning Workspace

A collection of Java projects and guided exercises for learning web development with
Servlets and Spring, transaction management, and application observability. The
projects are independent learning tracks; they are not a single multi-module build.

## Learning tracks

| Track | What it covers | Start here |
| --- | --- | --- |
| Web application evolution | A banking example progresses from HTTP forms and Servlets through JDBC, JSP, layered design, manual MVC/DI, Spring Core, Spring MVC, and Spring Boot. | [Track overview](web-evolution/README.md) |
| Observability | Logging foundations, SLF4J, Logback, Spring Boot logging, production logging practices, and correlation IDs across services. | [Track overview](observablity/README.md) |
| Transactions | A Spring Boot banking API demonstrates atomic transfers, rollback rules, propagation, and JDBC savepoints. | [Transaction demo](transaction-demo/README.md) |
| SOAP service evolution | A five phase track from SOAP/XML contracts through Servlets, JAX-WS, Spring-WS, and Spring Boot SOAP. | [SOAP evolution](soap-evolution/README.md) |

## Web application evolution

Each phase has its own guide. The sequence builds concepts progressively; phases
without a Maven `pom.xml` are exercise guides rather than standalone applications.

| Phase | Focus | Guide |
| --- | --- | --- |
| 01 | HTTP, forms, request/response basics | [Web fundamentals](web-evolution/phase-01-web-fundamentals/README.md) |
| 02 | Servlet lifecycle, mappings, WAR deployment | [Java Servlets](web-evolution/phase-02-servlets/README.md) |
| 03 | JDBC, customer CRUD, account transfers, connection management | [JDBC](web-evolution/phase-03-jdbc/README.md) |
| 04 | JSP, EL/JSTL, forwards and redirects | [JSP](web-evolution/phase-04-jsp/README.md) |
| 05 | Domain, repository, and service layers | [Layered architecture](web-evolution/phase-05-layered-architecture/README.md) |
| 06 | Filters, login/logout, sessions, lifecycle, concurrency, security limitations | [Servlet infrastructure](web-evolution/phase-06-servlet-infrastructure/README.md) |
| 07 | Build a front controller and manual MVC flow | [Manual MVC](web-evolution/phase-07-manual-mvc/README.md) |
| 08 | Build a small dependency injection container | [Manual DI container](web-evolution/phase-08-manual-di-container/README.md) |
| 09 | Spring context, injection, scopes, lifecycle, events | [Spring Core](web-evolution/phase-09-spring-core/README.md) |
| 10 | Spring MVC controllers, views, validation, and errors | [Spring MVC](web-evolution/phase-10-spring-mvc/README.md) |
| 11 | Spring Boot startup, auto-configuration, profiles, Actuator | [Spring Boot](web-evolution/phase-11-spring-boot/README.md) |
| 12 | Modern REST API, persistence, validation, security, tests, containers | [Modern Spring Boot](web-evolution/phase-12-modern-spring-boot/README.md) |

Reference notes and diagrams are collected under [`web-evolution/docs`](web-evolution/docs/learning-notes/phase-01-http-request-lifecycle.md), including notes for [HTTP lifecycle](web-evolution/docs/learning-notes/phase-01-http-request-lifecycle.md), [Servlets](web-evolution/docs/learning-notes/phase-02-servlets-notes.md), [JDBC](web-evolution/docs/learning-notes/phase-03-jdbc.md), and [JSP](web-evolution/docs/learning-notes/phase-04-jsp.md).

## Observability

The directory is named `observablity` in the repository. Its guides move from basic
Java logging toward service-level correlation:

| Level | Focus | Guide |
| --- | --- | --- |
| 1 | `java.util.logging` fundamentals | [Core Java logging](observablity/level-1-core-java/README.md) |
| 2 | SLF4J API, providers, and levels | [SLF4J](observablity/level-2-slf4j/README.md) |
| 3 | Logback appenders, encoders, filters, and rolling files | [Logback](observablity/level-3-logback/README.md) |
| 4 | Spring Boot logging configuration | [Spring Boot logging](observablity/level-4-spring-boot/README.md) |
| 5 | Correlation IDs, exception context, sensitive data, environments, retention | [Production logging](observablity/level-5-production-logging/README.md) |
| 6 | Correlation IDs across order, payment, and notification services | [Centralized logging](observablity/level-6-observability/README.md) |

Level 6 contains three separate services and a Docker Compose setup. Start with its
guide for ports, startup order, and workflow examples.

## Transaction demo

The [transaction demo guide](transaction-demo/README.md) covers the API, database
setup, sample transfer request, and scenarios demonstrating default rollback rules,
`rollbackFor`/`noRollbackFor`, `REQUIRED`, `REQUIRES_NEW`, and JDBC nested savepoints.
It is a separate Spring Boot application with its own Maven build and Docker Compose
database configuration.

## Working with the projects

Run Maven commands from the individual project directory that contains a `pom.xml`.
For example:

```powershell
cd transaction-demo
./mvnw.cmd spring-boot:run
```

The Servlet projects package as WARs and require a compatible Servlet container;
Spring Boot projects run as applications. Check each project guide for its Java
version, database configuration, prerequisites, and exact run/test commands. Do not
assume that every later web-evolution phase is already a runnable Maven project.
