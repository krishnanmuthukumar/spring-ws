package org.krish.learn.servlet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Emits structured request completion logs without request-body or credential data. */
@Component
public class RequestAuditInterceptor implements HandlerInterceptor {
    private static final Logger LOGGER = LoggerFactory.getLogger(RequestAuditInterceptor.class);

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception exception) {
        var event = LOGGER.atInfo()
                .addKeyValue("event", "http_request_completed")
                .addKeyValue("correlationId", MDC.get("correlationId"))
                .addKeyValue("method", request.getMethod())
                .addKeyValue("path", request.getRequestURI())
                .addKeyValue("status", response.getStatus());
        if (exception != null) {
            event.addKeyValue("exceptionType", exception.getClass().getSimpleName());
        }
        event.log("HTTP request completed");
    }
}
