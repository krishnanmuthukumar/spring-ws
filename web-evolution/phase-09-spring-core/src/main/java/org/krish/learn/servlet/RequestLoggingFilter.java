package org.krish.learn.servlet;

import java.io.IOException;
import java.util.logging.Logger;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

/** Logs request identity before passing control to the next filter. */
public class RequestLoggingFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(RequestLoggingFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        LOGGER.info(() -> "Request started: method=" + httpRequest.getMethod()
                + " path=" + httpRequest.getRequestURI());
        chain.doFilter(request, response);
    }
}
