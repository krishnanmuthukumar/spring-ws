package org.krish.learn.servlet;

import java.util.logging.Logger;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

/**
 * Logs session creation and destruction, including expiration and invalidation.
 */
@WebListener
public class SessionLifecycleListener implements HttpSessionListener {
    private static final Logger LOGGER = Logger.getLogger(SessionLifecycleListener.class.getName());

    @Override
    public void sessionCreated(HttpSessionEvent event) {
        LOGGER.info(() -> "Session created: " + event.getSession().getId());
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        LOGGER.info(() -> "Session destroyed: " + event.getSession().getId());
    }
}
