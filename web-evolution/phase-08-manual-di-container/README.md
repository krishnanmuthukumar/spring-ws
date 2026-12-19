# Phase 08: Manual Dependency Injection Container

## Purpose and outcomes

Build a deliberately small IoC/DI container to understand registration, dependency resolution, scopes, reflection, and lifecycle callbacks.

## Place and prerequisites

Precedes Spring Core and does not recreate Spring. Start from Phase 7 and study tight/loose coupling, Dependency Inversion, constructor/setter injection, registries, reflection, scopes, and circular dependencies.

```mermaid
flowchart LR
    Definitions[Bean definitions] --> Container[BeanContainer]
    Container --> Repo[Repository]
    Container --> Service[TransferService]
    Service --> Repo
    Container --> Lifecycle[Init / destroy]
```

## Exercises

### 1. Registry

- Objective: register/retrieve objects by type.
- Tasks: create `BeanContainer`; register instances; retrieve services/repositories; fail clearly for unknown types.
- Acceptance: [ ] application obtains managed objects instead of constructing the full graph.

### 2. Constructor resolution

- Objective: resolve dependencies through constructors.
- Tasks: inspect constructors; recursively resolve dependencies; detect missing dependencies.
- Acceptance: [x] constructor injection works; [x] errors identify unresolved types.

### 3. Components and scopes

- Objective: explore discovery and identity.
- Tasks: add `@MyComponent`; discover classes; implement singleton and prototype; add lifecycle callbacks.
- Acceptance: [ ] singleton identity is stable; [ ] prototype identity differs; [ ] limitations are recorded.

The current implementation accepts an explicit list of candidate classes through
`registerComponents(...)`; it does not scan the classpath. A component defaults to
singleton scope. Use `@MyComponent(scope = BeanScope.PROTOTYPE)` for a new instance
on each lookup. A no-argument method annotated with `@MyPostConstruct` runs after
construction, and one annotated with `@MyPreDestroy` runs when the container closes.
Only one callback of each kind per class is supported. Candidate classes must be
listed explicitly, each class must have exactly one constructor, and interface
dependencies must be registered with an implementation. Circular dependencies fail
with an error rather than being resolved.
Only one callback of each kind per class is supported.

### 4. Wire the banking graph

- Acceptance: [x] transfer service/repository graph is container-managed; [x] ambiguity, configuration, and circular dependency limits are documented.

`AccountTransferServlet` registers the service and repository component classes,
then requests `AccountTransferService`. The container constructs both and resolves
the service's `AccountTransferRepo` dependency to its one registered component.
When multiple registered components implement the same dependency interface, the
container reports ambiguity. Interface dependencies need a registered component;
constructor cycles fail with a circular-dependency error. Component candidates are
listed explicitly, and database configuration remains the repository's responsibility.

## Debugging, checklist, and transition

Trace registration, construction, lookup, and callbacks. Do not add field injection, proxies, broad scanning, or Spring-like feature parity.

- [x] Constructor injection implemented; [ ] constructor injection and scopes tested.
- [ ] Manual wiring versus DI note saved in `docs/comparison/`.
- [ ] Container diagram and limitations documented.

Spring now becomes useful because the manual container has exposed the problem. Phase 9 replaces it with Spring Core.

## Official references

- [Spring IoC container](https://docs.spring.io/spring-framework/reference/core/beans.html)
- [Dependency Inversion Principle](https://martinfowler.com/articles/dipInTheWild.html)
