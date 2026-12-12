package org.krish.learn.servlet;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Blocks account routes unless the session contains a demo identity. */
public class AuthenticationFilter implements Filter {
    static final String SESSION_USER_ATTRIBUTE = "authenticatedUser";
    static final String SAVED_REQUEST_ATTRIBUTE = "savedRequestUri";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);
        Object user = session == null ? null : session.getAttribute(SESSION_USER_ATTRIBUTE);

        if (user instanceof String) {
            chain.doFilter(request, response);
            return;
        }

        String contextPath = httpRequest.getContextPath();
        String requestUri = httpRequest.getRequestURI();
        if (requestUri.startsWith(contextPath + "/")) {
            String savedRequest = requestUri.substring(contextPath.length());
            String queryString = httpRequest.getQueryString();
            if (queryString != null && !queryString.isBlank()) {
                savedRequest += "?" + queryString;
            }
            httpRequest.getSession(true).setAttribute(SAVED_REQUEST_ATTRIBUTE, savedRequest);
        }
        httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
    }
}
