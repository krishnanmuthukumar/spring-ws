package org.krish.learn.servlet;

import java.util.logging.Logger;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

/** Observes requests only after DispatcherServlet has selected a handler. */
public class RequestAuditInterceptor implements HandlerInterceptor {
    private static final Logger LOGGER = Logger.getLogger(RequestAuditInterceptor.class.getName());

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        LOGGER.info(() -> "MVC handler selected: method=" + request.getMethod()
                + " path=" + request.getRequestURI() + " handler=" + handler);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception exception) {
        LOGGER.info(() -> "MVC handler completed: method=" + request.getMethod()
                + " path=" + request.getRequestURI() + " status=" + response.getStatus());
    }
}
