package org.krish.learn.servlet;

import java.util.logging.Logger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/** Logs web application startup and shutdown for the lifecycle exercise. */
@WebListener
public class ApplicationLifecycleListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(ApplicationLifecycleListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {
        LOGGER.info(() -> "Web application started: " + event.getServletContext().getContextPath());
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        LOGGER.info(() -> "Web application stopped: " + event.getServletContext().getContextPath());
    }
}
