package org.krish.learn.servlet;

import java.util.Map;

/** Consistent response body for errors raised by Spring MVC endpoints. */
public record ApiError(
        String timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors,
        String correlationId) {
}
