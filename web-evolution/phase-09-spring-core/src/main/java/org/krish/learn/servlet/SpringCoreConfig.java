package org.krish.learn.servlet;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.Configuration;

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


}
