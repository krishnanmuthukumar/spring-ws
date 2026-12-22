package org.krish.learn.servlet;

/** An expected application failure with a safe message and HTTP status. */
public class RequestFailure extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final int status;

    /** Creates an expected failure that the dispatcher can turn into an HTTP response. */
    public RequestFailure(int status, String message) {
        super(message);
        this.status = status;
    }

    /** Returns the HTTP status for this failure. */
    public int status() {
        return status;
    }
}
