package org.krish.learn.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;

/** Runs one mapped route; return a view name to render a JSP, or null if already handled. */
@FunctionalInterface
public interface RequestHandler {
    String handle(HandlerContext context) throws ServletException, IOException;
}
