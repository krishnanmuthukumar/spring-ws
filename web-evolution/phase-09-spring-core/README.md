# Phase 09: Spring Core

## Purpose and outcomes

Replace the manual container with Spring IoC and understand registration, configuration styles, scopes, lifecycle, events, and container boundaries.

## Place and prerequisites

Requires Phase 8. Use Spring Framework 6.x and Java 21. Keep the Servlet web layer; do not introduce Spring Boot or Spring MVC yet.

## Topics and architecture

BeanFactory/ApplicationContext; XML, Java config, component scanning; `@Component`, `@Service`, `@Repository`, `@Configuration`, `@Bean`; constructor injection; scopes; callbacks; BeanPostProcessor; events; externalized configuration.

```mermaid
flowchart TB
    Tomcat[Tomcat] --> Servlet[Servlet lifecycle]
    Context[Spring ApplicationContext] --> Service[Spring service]
    Context --> Repo[Spring repository]
    Servlet --> Service
    Service --> Repo
```

## Exercises

### 1. Bootstrap and configuration

- Objective: create an ApplicationContext.
- Tasks: register a service/repository using XML, Java configuration, and component scanning; compare definitions.
- Acceptance: [x] each style produces working beans.

Run this command from this phase's directory in PowerShell:

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.ApplicationContextComparison'
```

It opens and closes three independent contexts and resolves
`AccountTransferService` plus `AccountTransferRepo` from each one:


| Style | Definition location | How dependencies are wired |
|---|---|---|
| XML | `src/main/resources/applicationContext.xml` | `<constructor-arg ref="..."/>` |
| Java configuration | `SpringCoreConfig` | `@Bean` methods and a method parameter |
| Component scan | `ComponentScanConfig` | `@Service`, `@Repository`, and constructor injection |

The service/repository graph is the same in each context. Bean names and
definitions differ: XML names are explicit, `@Bean` names come from method
names, and scanned component names default to decapitalized class names. Each
context is created separately so the three registration styles do not collide.

### 2. Injection and scopes

- Objective: observe resolution and identity.
- Tasks: use constructor injection; compare singleton/prototype; inspect BeanFactory versus ApplicationContext.
- Acceptance: [x] dependencies are explicit; [x] scope identity is demonstrated; [x] BeanFactory and ApplicationContext startup behavior is compared.

The customer service uses constructor injection: `CustomerService` receives a
`CustomerRepository`, and `applicationContext.xml` wires it to
`CustomerDBRepository`. `ManualDispatcherServlet` gets the Spring-managed
`CustomerService` from the application context and passes it to
`CustomerServlet`.

Run the scope identity comparison from this phase's directory:

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.BeanScopeComparision'
```

`SpringCoreConfig` defines `AccountTransferRepository` as prototype and
`AccountTransferService` as singleton. The comparison retrieves each bean twice:
the service lookups return the same object, while direct repository lookups
return different objects. The singleton service retains the prototype repository
that was injected when the service was created; later direct lookups do not
replace that dependency.

Compare `BeanFactory` and `ApplicationContext` with:

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.BeanFactoryApplicationContextComparison'
```

Both containers load the same `beans.xml` definitions. The plain
`DefaultListableBeanFactory` creates the singleton when `getBean()` is called;
the `ClassPathXmlApplicationContext` creates its non-lazy singleton during
context startup. The web application also uses these container types: its
listener creates the application context for customer beans and the bean
factory for account beans, and the dispatcher retrieves each service from its
own container.

### 3. Lifecycle, post-processing, and events

- Objective: understand extension points.
- Tasks: add init/destroy callbacks; implement a simple BeanPostProcessor; publish/listen for an event.
- Acceptance: [ ] callback/event order is documented.

### 4. Servlet integration

- Objective: integrate Spring services into Tomcat-managed Servlets.
- Acceptance: [ ] ownership of every object is documented; [ ] both lifecycles are traceable.

## Build, debug, and mistakes

Inspect bean definitions and startup logs. Watch for duplicate beans, ambiguous constructors, assumed prototype destruction, and confusion between Servlet and Spring lifecycles.

## Deliverables and checklist

- [ ] Three configuration styles compared.
- [ ] Scope/lifecycle/event experiments.
- [ ] Servlet/Spring ownership diagram.
- [ ] Spring-managed service/repository mini-project.

## Transition

Phase 10 replaces manual routing with Spring MVC while retaining the concepts learned here.

## Official references

- [Spring Core container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring application events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events)
