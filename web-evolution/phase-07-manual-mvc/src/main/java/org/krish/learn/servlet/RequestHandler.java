package org.krish.learn.servlet;

/** Executes one mapped route and returns the result for the dispatcher to render. */
@FunctionalInterface
public interface RequestHandler {
    /** Handles one request; checked repository failures are passed to the dispatcher. */
    HandlerResult handle(HandlerContext context) throws Exception;
}
