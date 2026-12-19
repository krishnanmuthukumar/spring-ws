package org.krish.learn.servlet;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** A small registry that can also create objects through their constructors. */
public class BeanContainer implements AutoCloseable {
    private final Map<Class<?>, Object> beans = new HashMap<>();
    private final Map<Class<?>, BeanScope> components = new HashMap<>();
    private final List<Object> createdBeans = new ArrayList<>();

    /** Registers component metadata for an explicit set of candidate classes. */
    public void registerComponents(Class<?>... candidateTypes) {
        Objects.requireNonNull(candidateTypes, "Candidate types must not be null.");
        for (Class<?> type : candidateTypes) {
            Objects.requireNonNull(type, "Candidate type must not be null.");
            MyComponent component = type.getAnnotation(MyComponent.class);
            if (component == null) {
                throw new IllegalArgumentException("Type is not annotated with @MyComponent: " + type.getName());
            }
            components.put(type, component.scope());
        }
    }

    /** Registers an object under the type used to look it up. */
    public <T> void register(Class<T> type, T bean) {
        Objects.requireNonNull(type, "Bean type must not be null.");
        Objects.requireNonNull(bean, "Bean must not be null.");
        if (!type.isInstance(bean)) {
            throw new IllegalArgumentException(
                    "Bean of type " + bean.getClass().getName() + " is not an instance of " + type.getName() + ".");
        }
        beans.put(type, bean);
    }

    /** Returns the object registered for the requested type. */
    public <T> T getBean(Class<T> type) {
        Objects.requireNonNull(type, "Bean type must not be null.");
        return type.cast(resolve(type, new ArrayDeque<>()));
    }

    private Object resolve(Class<?> type, Deque<Class<?>> constructionPath) {
        Object registered = beans.get(type);
        if (registered != null) {
            return registered;
        }

        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            List<Class<?>> candidates = components.keySet().stream()
                    .filter(type::isAssignableFrom)
                    .filter(candidate -> candidate != type)
                    .toList();
            if (candidates.size() == 1) {
                return resolve(candidates.get(0), constructionPath);
            }
            if (candidates.size() > 1) {
                String names = candidates.stream()
                        .map(Class::getName)
                        .collect(Collectors.joining(", "));
                throw new IllegalArgumentException("Ambiguous components for dependency type " + type.getName()
                        + ": " + names);
            }
            throw new IllegalArgumentException("No component registered for dependency type: " + type.getName());
        }

        if (constructionPath.contains(type)) {
            String cycle = constructionPath.stream()
                    .map(Class::getSimpleName)
                    .reduce((first, second) -> first + " -> " + second)
                    .orElse("");
            throw new IllegalArgumentException("Circular dependency detected: " + cycle + " -> "
                    + type.getSimpleName());
        }

        Constructor<?>[] constructors = type.getDeclaredConstructors();
        if (constructors.length != 1) {
            throw new IllegalArgumentException("Cannot construct " + type.getName()
                    + ": expected exactly one constructor, but found " + constructors.length);
        }

        Constructor<?> constructor = constructors[0];
        if (!constructor.trySetAccessible()) {
            throw new IllegalArgumentException("Cannot access constructor for type: " + type.getName());
        }

        constructionPath.addLast(type);
        try {
            Class<?>[] parameterTypes = constructor.getParameterTypes();
            Object[] dependencies = new Object[parameterTypes.length];
            for (int i = 0; i < parameterTypes.length; i++) {
                try {
                    dependencies[i] = resolve(parameterTypes[i], constructionPath);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("Cannot resolve constructor dependency "
                            + parameterTypes[i].getName() + " required by " + type.getName() + ": "
                            + e.getMessage(), e);
                }
            }

            Object bean = constructor.newInstance(dependencies);
            invokeLifecycle(bean, MyPostConstruct.class);
            createdBeans.add(bean);
            if (components.getOrDefault(type, BeanScope.SINGLETON) == BeanScope.SINGLETON) {
                beans.put(type, bean);
            }
            return bean;
        } catch (InvocationTargetException e) {
            throw new IllegalArgumentException("Constructor for type " + type.getName() + " failed.",
                    e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalArgumentException("Could not create bean of type: " + type.getName(), e);
        } finally {
            constructionPath.removeLast();
        }
    }

    /** Invokes destroy callbacks in reverse creation order. */
    @Override
    public void close() {
        RuntimeException failure = null;
        for (int i = createdBeans.size() - 1; i >= 0; i--) {
            try {
                invokeLifecycle(createdBeans.get(i), MyPreDestroy.class);
            } catch (RuntimeException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }
        createdBeans.clear();
        if (failure != null) {
            throw failure;
        }
    }

    private static void invokeLifecycle(Object bean, Class<? extends java.lang.annotation.Annotation> annotation) {
        Method callback = null;
        for (Method method : bean.getClass().getDeclaredMethods()) {
            if (method.isAnnotationPresent(annotation)) {
                if (method.getParameterCount() != 0) {
                    throw new IllegalArgumentException("Lifecycle method must have no parameters: "
                            + bean.getClass().getName() + "." + method.getName());
                }
                if (callback != null) {
                    throw new IllegalArgumentException("Only one lifecycle method annotated with @"
                            + annotation.getSimpleName() + " is supported on " + bean.getClass().getName());
                }
                callback = method;
            }
        }
        if (callback == null) {
            return;
        }
        if (!callback.trySetAccessible()) {
            throw new IllegalArgumentException("Cannot access lifecycle method: " + callback);
        }
        try {
            callback.invoke(bean);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException("Lifecycle callback failed: " + callback, e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not invoke lifecycle callback: " + callback, e);
        }
    }
}
