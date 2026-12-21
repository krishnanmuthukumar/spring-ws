package org.krish.learn.servlet;


import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * BeanScopeComparision
 */
public class BeanScopeComparision {

    public static void main(String[] args) {

        compare("Java @Bean", new AnnotationConfigApplicationContext(SpringCoreConfig.class));

    }

     private static void compare(String style, ConfigurableApplicationContext context) {
        try (context) {
            AccountTransferService service1 = context.getBean(AccountTransferService.class);
            AccountTransferService service2 = context.getBean(AccountTransferService.class);

            if(service1 == service2) {
                System.out.println("true");
            } else {
                System.out.println("false");
            }
            AccountTransferRepo repository1 = context.getBean(AccountTransferRepo.class);

            AccountTransferRepo repository2 = context.getBean(AccountTransferRepo.class);

              if(repository1 == repository2) {
                System.out.println("true");
            } else {
                System.out.println("false");
            }
           
        }
    }
}