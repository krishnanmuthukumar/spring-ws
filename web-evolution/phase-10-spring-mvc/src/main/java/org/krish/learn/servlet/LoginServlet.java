package org.krish.learn.servlet;

import java.io.IOException;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Demonstration-only login using fictional users and non-production credentials. */
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final String LOGIN_JSP = "/login.jsp";
    private static final Logger LOGGER = Logger.getLogger(LoginServlet.class.getName());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LOGGER.info(() -> "LoginServlet.doGet called for " + request.getRequestURI());
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute(AuthenticationFilter.SESSION_USER_ATTRIBUTE) instanceof String) {
            LOGGER.info("LoginServlet.doGet found an authenticated session; redirecting to /accounts");
            response.sendRedirect(request.getContextPath() + "/accounts");
            return;
        }
        LOGGER.info("LoginServlet.doGet forwarding to the login form");
        request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LOGGER.info(() -> "LoginServlet.doPost called for " + request.getRequestURI());
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        if (!isDemoUser(username, password)) {
            LOGGER.warning("LoginServlet.doPost rejected login credentials");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            request.setAttribute("loginError", "Demo login failed. Check the sample credentials and try again.");
            request.getRequestDispatcher(LOGIN_JSP).forward(request, response);
            return;
        }

        // Rotate the session ID after authentication to reduce session-fixation risk.
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session.setAttribute(AuthenticationFilter.SESSION_USER_ATTRIBUTE, username);
        Object savedRequest = session.getAttribute(AuthenticationFilter.SAVED_REQUEST_ATTRIBUTE);
        session.removeAttribute(AuthenticationFilter.SAVED_REQUEST_ATTRIBUTE);
        String destination = savedRequest instanceof String path && isSafeLocalPath(path)
                ? path
                : "/accounts";
        LOGGER.info(() -> "LoginServlet.doPost authenticated user; redirecting to " + destination);
        response.sendRedirect(request.getContextPath() + destination);
    }

    private boolean isSafeLocalPath(String path) {
        return path.startsWith("/") && !path.startsWith("//")
                && path.indexOf('\r') < 0 && path.indexOf('\n') < 0;
    }

    private boolean isDemoUser(String username, String password) {
        return ("alice".equals(username) && "demo123".equals(password))
                || ("bob".equals(username) && "demo123".equals(password));
    }
}
