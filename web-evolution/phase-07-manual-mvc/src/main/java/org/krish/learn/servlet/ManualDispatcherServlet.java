package org.krish.learn.servlet;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Central entry point for customer and account feature routes. */
public class ManualDispatcherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final Map<String, RequestHandler> handlers = Map.of(
            "/customers", new CustomerServlet(),
            "/accounts", new AccountServlet());

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestHandler handler = handlers.get(request.getServletPath());
        if (handler == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, "No handler for this path.");
            return;
        }
        handler.handle(request, response);
    }
}
