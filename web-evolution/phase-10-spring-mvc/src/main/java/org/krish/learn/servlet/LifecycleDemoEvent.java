package org.krish.learn.servlet;

import org.springframework.context.ApplicationEvent;

public class LifecycleDemoEvent extends ApplicationEvent {
    private final String message;

    public LifecycleDemoEvent(Object source, String message) {
        super(source);
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
