package org.krish.learn.servlet;

import java.util.Map;

/** Describes what the dispatcher should send after a handler finishes. */
public record HandlerResult(String viewName, Map<String, Object> model,
        String redirect, int status, String body) {
    /** Creates a result that renders a named JSP view with model data. */
    public static HandlerResult view(String name, Map<String, Object> model) {
        return new HandlerResult(name, Map.copyOf(model), null, 200, null);
    }

    /** Creates a plain text response with an HTTP status. */
    public static HandlerResult text(int status, String body) {
        return new HandlerResult(null, Map.of(), null, status, body);
    }

    /** Creates a redirect to a path within this web application. */
    public static HandlerResult redirect(String path) {
        return new HandlerResult(null, Map.of(), path, 302, null);
    }
}
