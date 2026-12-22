package org.krish.learn.servlet;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LifecycleDemoEventListener {
    @EventListener
    public void onLifecycleDemoEvent(LifecycleDemoEvent event) {
        System.out.println("Event listener received: " + event.getMessage());
    }
}
