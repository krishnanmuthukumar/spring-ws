# Phase 08: Manual Wiring vs. a DI Container

## Manual wiring in Phase 07

In Phase 07, `AccountTransferServlet` creates the concrete repository and passes it
to the service:

```java
accountTransferService =
        new AccountTransferService(new AccountTransferRepository());
```

The dependency is constructor-injected into `AccountTransferService`, which is
useful because the service receives what it needs instead of constructing the
repository itself. However, the servlet still chooses the implementation and builds
the object graph. Replacing the implementation or building a larger graph means
changing or repeating that wiring code.

## Container wiring in Phase 08

Phase 08 registers the component classes and asks the container for the service:

```java
container.registerComponents(
        AccountTransferService.class,
        AccountTransferRepository.class
);
AccountTransferService service =
        container.getBean(AccountTransferService.class);
```

The container inspects the service constructor, sees the `AccountTransferRepo`
interface, finds the registered component that implements it, creates the
repository, and passes it to the service. The servlet no longer creates either
object directly. `AccountTransferService` depends on the interface, so another
implementation can be selected without changing the service, provided the
container is given exactly one matching implementation.

## What the exercise demonstrates

- Constructor injection makes dependencies visible and supports substituting
  implementations.
- A container centralizes object creation and recursively assembles dependencies.
- Component registration controls which classes the container can discover; this
  implementation uses an explicit class list rather than package scanning.
- Singleton is the default scope; prototype components are constructed for each
  lookup. A prototype injected into a singleton is still created only when that
  singleton is first built.
- `@MyPostConstruct` and `@MyPreDestroy` callbacks show basic initialization and
  cleanup for container-created objects.
- The container supports one constructor per class, requires one implementation
  for each interface dependency, and reports ambiguity or circular dependencies
  instead of resolving them. Database configuration remains the repository's job.

The container is intentionally small. It demonstrates the work a DI framework
automates without trying to reproduce Spring's configuration, scanning, scopes, or
lifecycle features in full.
