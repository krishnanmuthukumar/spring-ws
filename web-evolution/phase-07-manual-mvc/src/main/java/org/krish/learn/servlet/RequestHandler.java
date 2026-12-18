package org.krish.learn.servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Handles a request selected by the manual front controller. */
public interface RequestHandler {
    void handle(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException;
}
