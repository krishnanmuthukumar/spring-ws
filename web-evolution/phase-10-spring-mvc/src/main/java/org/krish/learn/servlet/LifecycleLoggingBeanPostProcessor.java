package org.krish.learn.servlet;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;

/** Logs the two points where Spring allows a bean to be inspected or wrapped. */
public class LifecycleLoggingBeanPostProcessor implements BeanPostProcessor {
    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof LifecycleDemoBean) {
            System.out.println("BeanPostProcessor: before initialization of " + beanName);
        }
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof LifecycleDemoBean) {
            System.out.println("BeanPostProcessor: after initialization of " + beanName);
        }
        return bean;
    }
}
