package org.krish.learn.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Creates or reuses a session and exposes its lifecycle details for learning. */
public class LifecycleServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        request.setAttribute("sessionId", session.getId());
        request.setAttribute("sessionCreated", session.getCreationTime());
        request.setAttribute("lastAccessed", session.getLastAccessedTime());
        request.setAttribute("timeoutMinutes", session.getMaxInactiveInterval() / 60);

        String sessionCookie = "Not sent on this request";
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("JSESSIONID".equals(cookie.getName())) {
                    sessionCookie = cookie.getValue();
                    break;
                }
            }
        }
        request.setAttribute("sessionCookie", sessionCookie);
        request.getRequestDispatcher("/lifecycle.jsp").forward(request, response);
    }
}
