package org.krish.learn.servlet;

import java.io.IOException;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Central URL/method router and logical view resolver for Customer and Account. */
public class ManualDispatcherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    static final String VIEW_NAME_ATTRIBUTE = ManualDispatcherServlet.class.getName() + ".viewName";

    private final Map<Route, RequestHandler> routes;
    private final Map<String, String> views = Map.of(
            "customer-list", "/customer-list.jsp",
            "account-list", "/account-list.jsp");

    /** Creates feature handlers and registers the supported path/method pairs. */
    public ManualDispatcherServlet() {
        CustomerServlet customers = new CustomerServlet();
        AccountServlet accounts = new AccountServlet();
        routes = Map.ofEntries(
                Map.entry(new Route("/customers", "GET"), customers::handleGet),
                Map.entry(new Route("/customers", "POST"), customers::handlePost),
                Map.entry(new Route("/customers", "PUT"), customers::handlePut),
                Map.entry(new Route("/customers", "DELETE"), customers::handleDelete),
                Map.entry(new Route("/accounts", "GET"), accounts::handleGet),
                Map.entry(new Route("/accounts", "POST"), accounts::handlePost));
    }

    /** Finds and invokes a handler, then forwards its logical view when one is returned. */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String method = request.getMethod().toUpperCase();
        RequestHandler handler = routes.get(new Route(path, method));
        if (handler == null) {
            Set<String> allowedMethods = allowedMethods(path);
            if (allowedMethods.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "No route for this path.");
            } else {
                response.setHeader("Allow", String.join(", ", allowedMethods));
                response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method not supported for this path.");
            }
            return;
        }

        String logicalView = handler.handle(new HandlerContext(request, response));
        if (logicalView != null && !response.isCommitted()) {
            String jspPath = views.get(logicalView);
            if (jspPath == null) {
                throw new ServletException("No view configured for logical name: " + logicalView);
            }
            request.getRequestDispatcher(jspPath).forward(request, response);
        }
    }

    /** Lists the methods registered for a path, for a useful HTTP 405 response. */
    private Set<String> allowedMethods(String path) {
        Set<String> methods = new LinkedHashSet<>();
        for (Route route : routes.keySet()) {
            if (route.path().equals(path)) {
                methods.add(route.method());
            }
        }
        return methods;
    }

    private record Route(String path, String method) { }
}
