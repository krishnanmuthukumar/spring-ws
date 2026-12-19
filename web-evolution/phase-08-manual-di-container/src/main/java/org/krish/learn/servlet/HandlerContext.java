package org.krish.learn.servlet;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Holds the current request and response so the dispatcher can pass them together. */
public record HandlerContext(HttpServletRequest request, HttpServletResponse response) { }
