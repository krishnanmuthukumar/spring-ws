package org.krish.learn.servlet;

import java.io.IOException;
import java.util.logging.Logger;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Measures the time spent in the remaining chain, including the target servlet. */
public class RequestTimingFilter implements Filter {
    private static final Logger LOGGER = Logger.getLogger(RequestTimingFilter.class.getName());

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        long startedAt = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
            int status = response instanceof HttpServletResponse httpResponse
                    ? httpResponse.getStatus() : HttpServletResponse.SC_OK;
            LOGGER.info(() -> "Request completed: method=" + httpRequest.getMethod()
                    + " path=" + httpRequest.getRequestURI()
                    + " status=" + status + " durationMs=" + durationMs);
        }
    }
}
