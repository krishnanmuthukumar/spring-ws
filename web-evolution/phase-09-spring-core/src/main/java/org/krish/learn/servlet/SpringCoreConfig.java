package org.krish.learn.servlet;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.config.BeanPostProcessor;

@Configuration
public class SpringCoreConfig {
    @Bean
    @Scope("prototype")
    public AccountTransferRepository accountTransferRepository() {
        return new AccountTransferRepository();
    }

    @Bean
    @Scope("singleton")
    public AccountTransferService accountTransferService(AccountTransferRepo repository) {
        return new AccountTransferService(repository);
    }

    @Bean(initMethod = "initialize", destroyMethod = "cleanUp")
    public LifecycleDemoBean lifecycleDemoBean() {
        return new LifecycleDemoBean();
    }

    @Bean
    public static BeanPostProcessor lifecycleLoggingBeanPostProcessor() {
        return new LifecycleLoggingBeanPostProcessor();
    }

    @Bean
    public LifecycleDemoEventListener lifecycleDemoEventListener() {
        return new LifecycleDemoEventListener();
    }

}
