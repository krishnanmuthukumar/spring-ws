package org.krish.learn.servlet;

import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.beans.factory.xml.XmlBeanDefinitionReader;
import org.springframework.context.support.ClassPathXmlApplicationContext;
import org.springframework.core.io.ClassPathResource;

/** Compares singleton creation timing using the same XML bean definitions. */
public final class BeanFactoryApplicationContextComparison {
    private static final String SERVICE_BEAN = "accountService";

    private BeanFactoryApplicationContextComparison() {
    }

    public static void main(String[] args) {
        compareBeanFactory();
        compareApplicationContext();
    }

    private static void compareBeanFactory() {
        DefaultListableBeanFactory factory = new DefaultListableBeanFactory();
        XmlBeanDefinitionReader reader = new XmlBeanDefinitionReader(factory);
        reader.loadBeanDefinitions(new ClassPathResource("beans.xml"));

        System.out.println("BeanFactory:");
        System.out.println("  singleton created after definitions load: "
                + factory.containsSingleton(SERVICE_BEAN));
        AccountService service = factory.getBean(SERVICE_BEAN, AccountService.class);
        System.out.println("  bean after getBean: " + service.getClass().getSimpleName());
        System.out.println("  singleton created after getBean: "
                + factory.containsSingleton(SERVICE_BEAN));

        factory.destroySingletons();
    }

    private static void compareApplicationContext() {
        try (ClassPathXmlApplicationContext context =
                     new ClassPathXmlApplicationContext("beans.xml")) {
            System.out.println("ApplicationContext:");
            System.out.println("  singleton created during context startup: "
                    + context.getBeanFactory().containsSingleton(SERVICE_BEAN));
            AccountService service = context.getBean(SERVICE_BEAN, AccountService.class);
            System.out.println("  bean from context: " + service.getClass().getSimpleName());
        }
    }
}
