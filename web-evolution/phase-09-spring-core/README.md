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
- Acceptance: [x] callback/event order is documented.

#### Step 1: init and destroy callbacks

`LifecycleDemoBean` is registered as a singleton in `SpringCoreConfig` with
`@Bean(initMethod = "initialize", destroyMethod = "cleanUp")`. Run this from
the phase directory:

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.LifecycleCallbacksDemo'
```

The relevant order is:

1. Spring constructs the bean.
2. Spring calls its init callback while refreshing the context.
3. The application uses the ready context.
4. Closing the context calls the destroy callback for this singleton.

Expected demo lines:

```text
Opening context
LifecycleDemoBean: constructor
BeanPostProcessor: before initialization of lifecycleDemoBean
LifecycleDemoBean: init callback
BeanPostProcessor: after initialization of lifecycleDemoBean
Context is ready
Publishing demo event
Event listener received: exercise event
LifecycleDemoBean: destroy callback
Context is closed
```

Spring also supports `jakarta.annotation.PostConstruct` and
`jakarta.annotation.PreDestroy` when the annotation API is present and its
annotation processing is registered. The existing `MyPostConstruct` and
`MyPreDestroy` annotations are project-defined and do not trigger Spring
callbacks by themselves.

#### Step 2: a simple BeanPostProcessor

`LifecycleLoggingBeanPostProcessor` logs before and after initialization for
`LifecycleDemoBean`. Its `@Bean` factory method is `static`, so Spring can
register the post-processor early enough to apply it to other beans. Run the
same `LifecycleCallbacksDemo` command above. 

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.LifecycleCallbacksDemo'
```

The relevant order is:

1. Constructor.
2. `BeanPostProcessor.postProcessBeforeInitialization`.
3. Init callback.
4. `BeanPostProcessor.postProcessAfterInitialization`.
5. Context is ready and the application uses the bean.
6. Destroy callback when the context closes.

The processor returns the original bean at both points. A real processor can
also return a wrapped object, which is one way Spring adds behavior such as
proxies.

#### Step 3: publish and listen for an event

`LifecycleDemoEventListener` has an `@EventListener` method. The demo publishes
a `LifecycleDemoEvent` through the application context after startup. Run the
same `LifecycleCallbacksDemo` command.

```powershell
mvn compile exec:java '-Dexec.mainClass=org.krish.learn.servlet.LifecycleCallbacksDemo'
```

The complete relevant order is:
1. Constructor.
2. Post-processor before initialization.
3. Init callback.
4. Post-processor after initialization.
5. Context ready.
6. Demo publishes the event.
7. Listener handles the event synchronously during `publishEvent`.
8. Context closes and invokes the destroy callback.

The listener output should appear immediately after `Publishing demo event`.
This documents the order within this demo; ordering among multiple listeners
requires explicit ordering when an application depends on it.

### 4. Servlet integration

- Objective: integrate Spring services into Tomcat-managed Servlets.
- Acceptance: [x] ownership of every object is documented; [x] both lifecycles are traceable.

`ApplicationLifecycleListener` bridges the Tomcat and Spring lifecycles. At
web application startup it creates an `ApplicationContext` from
`applicationContext.xml` and a `DefaultListableBeanFactory` from `beans.xml`,
then stores both in the `ServletContext`. `ManualDispatcherServlet` retrieves
the customer service from the application context and the account service from
the bean factory during its `init()` method. It constructs the request handler
objects `CustomerServlet` and `AccountServlet` with those services.

| Object | Created/owned by | Lifetime and cleanup |
|---|---|---|
| `ApplicationLifecycleListener` | Tomcat | Web application lifetime; Tomcat calls its context callbacks. |
| `ManualDispatcherServlet` | Tomcat | Servlet lifetime; Tomcat calls `init()`, request handling, and `destroy()`. |
| `ApplicationContext` | `ApplicationLifecycleListener` | Web application lifetime; listener closes it during `contextDestroyed()`. |
| `DefaultListableBeanFactory` | `ApplicationLifecycleListener` | Web application lifetime; listener calls `destroySingletons()` during `contextDestroyed()`. |
| Customer service and repository beans | Spring `ApplicationContext` | Spring singleton lifetime; destroyed when the context closes. |
| Account service and repository beans | Spring `BeanFactory` | Singleton lifetime; destroyed when the listener calls `destroySingletons()`. |
| `CustomerServlet` and `AccountServlet` handler objects | `ManualDispatcherServlet` | Dispatcher servlet lifetime; referenced by its route table. |
| Request and response objects | Tomcat | One request; passed through the dispatcher to the selected handler. |

The lifecycle order is:

1. Tomcat starts the web application and calls `contextInitialized()` on the listener.
2. The listener creates both Spring containers and publishes them as servlet context attributes.
3. Tomcat initializes `ManualDispatcherServlet`.
4. The dispatcher retrieves the Spring-managed services and creates the two handler objects.
5. For each request, Tomcat calls the dispatcher; it selects a handler, which calls its service, then the dispatcher writes or forwards the result.
6. During web application shutdown, Tomcat destroys the servlet and calls `contextDestroyed()` on the listener.
7. The listener closes the application context and destroys the bean factory singletons.

```mermaid
flowchart TD
    Tomcat[Tomcat] --> Listener[ApplicationLifecycleListener]
    Tomcat --> Dispatcher[ManualDispatcherServlet]
    Listener --> Context[Spring ApplicationContext]
    Listener --> Factory[Spring BeanFactory]
    Context --> CustomerService[CustomerService and repository]
    Factory --> AccountService[AccountService and repository]
    Dispatcher --> CustomerHandler[CustomerServlet handler]
    Dispatcher --> AccountHandler[AccountServlet handler]
    CustomerHandler --> CustomerService
    AccountHandler --> AccountService
```

Here, `CustomerServlet` and `AccountServlet` are application handler classes,
not Tomcat-registered HTTP servlets. `ManualDispatcherServlet` is the actual
Tomcat-managed HTTP servlet that routes requests to them.

## Build, debug, and mistakes

Inspect bean definitions and startup logs. Watch for duplicate beans, ambiguous constructors, assumed prototype destruction, and confusion between Servlet and Spring lifecycles.

## Deliverables and checklist

- [x] Three configuration styles compared.
- [x] Scope/lifecycle/event experiments.
- [x] Servlet/Spring ownership diagram.
- [x] Spring-managed service/repository mini-project.

## Transition

Phase 10 replaces manual routing with Spring MVC while retaining the concepts learned here.

## Official references

- [Spring Core container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Spring application events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events)
