package org.krish.learn.servlet;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** A small registry for already-created application objects. */
public class BeanContainer {
    private final Map<Class<?>, Object> beans = new HashMap<>();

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
        Object bean = beans.get(type);
        if (bean == null) {
            throw new IllegalArgumentException("No bean registered for type: " + type.getName());
        }
        return type.cast(bean);
    }
}
