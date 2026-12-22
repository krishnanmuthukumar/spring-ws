package org.krish.learn.servlet;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/** Opens and closes a context so bean lifecycle and post-processor order is visible. */
public final class LifecycleCallbacksDemo {
    private LifecycleCallbacksDemo() {
    }

    public static void main(String[] args) {
        System.out.println("Opening context");
        try (var context = new AnnotationConfigApplicationContext(SpringCoreConfig.class)) {
            context.getBean(LifecycleDemoBean.class);
            System.out.println("Context is ready");
            System.out.println("Publishing demo event");
            context.publishEvent(new LifecycleDemoEvent(context, "exercise event"));
        }
        System.out.println("Context is closed");
    }
}
