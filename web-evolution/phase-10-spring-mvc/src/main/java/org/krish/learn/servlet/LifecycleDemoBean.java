package org.krish.learn.servlet;

/** A small singleton bean used to observe Spring's init and destroy callbacks. */
public class LifecycleDemoBean {
    public LifecycleDemoBean() {
        System.out.println("LifecycleDemoBean: constructor");
    }

    public void initialize() {
        System.out.println("LifecycleDemoBean: init callback");
    }

    public void cleanUp() {
        System.out.println("LifecycleDemoBean: destroy callback");
    }
}
