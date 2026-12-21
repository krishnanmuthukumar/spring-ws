package org.krish.learn.servlet;

import java.util.logging.Logger;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.core.io.ClassPathResource;

/** Logs web application startup and shutdown for the lifecycle exercise. */
@WebListener
public class ApplicationLifecycleListener implements ServletContextListener {
    private static final Logger LOGGER = Logger.getLogger(ApplicationLifecycleListener.class.getName());

      private ConfigurableApplicationContext springContext;

      private DefaultListableBeanFactory factory;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        LOGGER.info(() -> "Web application started: " + event.getServletContext().getContextPath());
        springContext = new ClassPathXmlApplicationContext("applicationContext.xml");
        event.getServletContext().setAttribute("springContext", springContext);

        factory = new DefaultListableBeanFactory();
        XmlBeanDefinitionReader reader = new XmlBeanDefinitionReader(factory);
        reader.loadBeanDefinitions(new ClassPathResource("beans.xml"));

        event.getServletContext().setAttribute("beanFactory", factory);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if(springContext != null) {
            springContext.close();
        }

        if(factory != null) {
            factory.destroySingletons();
        }
        
        LOGGER.info(() -> "Web application stopped: " + event.getServletContext().getContextPath());
    }
}
