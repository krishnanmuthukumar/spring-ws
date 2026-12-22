package org.krish.learn.servlet;

import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

/** Starts the same service/repository graph from three Spring definition styles. */
public final class ApplicationContextComparison {
    private ApplicationContextComparison() {
    }

    public static void main(String[] args) {
        compare("XML", new ClassPathXmlApplicationContext("applicationContext.xml"));
        compare("Java @Bean", new AnnotationConfigApplicationContext(SpringCoreConfig.class));
        compare("Component scan", new AnnotationConfigApplicationContext(ComponentScanConfig.class));
    }

    private static void compare(String style, ConfigurableApplicationContext context) {
        try (context) {
            AccountTransferService service = context.getBean(AccountTransferService.class);
            AccountTransferRepo repository = context.getBean(AccountTransferRepo.class);
            System.out.printf("%s: service=%s, repository=%s, definitions=%s%n",
                    style,
                    service.getClass().getSimpleName(),
                    repository.getClass().getSimpleName(),
                    String.join(", ", context.getBeanDefinitionNames()));
        }
    }
}
