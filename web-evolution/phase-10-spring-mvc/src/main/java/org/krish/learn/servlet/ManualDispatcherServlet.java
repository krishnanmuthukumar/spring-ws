package org.krish.learn.servlet;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.BeanFactory;

/** Central URL/method router and logical view resolver for Customer and Account. */
public class ManualDispatcherServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger LOGGER = Logger.getLogger(ManualDispatcherServlet.class.getName());

    private Map<Route, RequestHandler> routes;
    private final Map<String, String> views = Map.of(
            "customer-list", "/customer-list.jsp",
            "account-list", "/account-list.jsp");

    /** Creates feature handlers and registers the supported path/method pairs. */
    public ManualDispatcherServlet() {
        
    }

    @Override
    public void init() throws ServletException {
        var context = (ApplicationContext) getServletContext().getAttribute("springContext");

        if(context == null) {
            throw new ServletException("Spring context was not initialized");
        }

        CustomerService customerService = context.getBean(CustomerService.class);
        CustomerServlet customers = new CustomerServlet(customerService);

        var factory = (BeanFactory) getServletContext().getAttribute("beanFactory");

        if(factory == null) {
            throw new ServletException("Spring beanFactory was not initialized");
        }

        AccountService accountService = factory.getBean(AccountService.class);

        
        AccountServlet accounts = new AccountServlet(accountService);

        routes = Map.ofEntries(
                Map.entry(new Route("/customers", "GET"), customers::handleGet),
                Map.entry(new Route("/customers", "POST"), customers::handlePost),
                Map.entry(new Route("/customers", "PUT"), customers::handlePut),
                Map.entry(new Route("/customers", "DELETE"), customers::handleDelete),
                Map.entry(new Route("/accounts", "GET"), accounts::handleGet),
                Map.entry(new Route("/accounts", "POST"), accounts::handlePost));
    }

    /** Finds the URL/method handler, centralizes failures, and sends its result. */
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        String method = request.getMethod().toUpperCase();
        RequestHandler handler = routes.get(new Route(path, method));
        if (handler == null) {
            Set<String> allowedMethods = allowedMethods(path);
            if (allowedMethods.isEmpty()) {
                sendError(HttpServletResponse.SC_NOT_FOUND, "No route for this path.", response);
            } else {
                response.setHeader("Allow", String.join(", ", allowedMethods));
                sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED,
                        "Method not supported for this path.", response);
            }
            return;
        }

        try {
            HandlerResult result = handler.handle(new HandlerContext(request, response));
            render(result, request, response);
        } catch (RequestFailure failure) {
            sendError(failure.status(), failure.getMessage(), response);
        } catch (IllegalArgumentException failure) {
            sendError(HttpServletResponse.SC_BAD_REQUEST, failure.getMessage(), response);
        } catch (SQLException | IllegalStateException failure) {
            LOGGER.log(Level.SEVERE, "Customer or account storage failed", failure);
            sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "The request could not be completed.", response);
        } catch (Exception failure) {
            LOGGER.log(Level.SEVERE, "Unexpected request failure", failure);
            sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "The request could not be completed.", response);
        }
    }

    /** Renders a view, sends a redirect, or writes a text result returned by a handler. */
    private void render(HandlerResult result, HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (result.redirect() != null) {
            response.sendRedirect(request.getContextPath() + result.redirect());
        } else if (result.viewName() != null) {
            String jspPath = views.get(result.viewName());
            if (jspPath == null) {
                throw new ServletException("No view configured for logical name: " + result.viewName());
            }
            result.model().forEach(request::setAttribute);
            request.getRequestDispatcher(jspPath).forward(request, response);
        } else {
            response.setStatus(result.status());
            response.setContentType("text/plain;charset=UTF-8");
            if (result.body() != null) {
                response.getWriter().println(result.body());
            }
        }
    }

    /** Sends one consistent plain-text response for expected and unexpected failures. */
    private void sendError(int status, String message, HttpServletResponse response) throws IOException {
        if (response.isCommitted()) {
            return;
        }
        response.resetBuffer();
        response.setStatus(status);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println(message);
    }

    /** Lists methods registered for a path so a 405 response can include Allow. */
    private Set<String> allowedMethods(String path) {
        Set<String> methods = new TreeSet<>();
        for (Route route : routes.keySet()) {
            if (route.path().equals(path)) {
                methods.add(route.method());
            }
        }
        return methods;
    }

    private record Route(String path, String method) { }
}
