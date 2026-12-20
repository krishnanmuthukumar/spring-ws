package org.krish.learn.servlet;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringCoreConfig {
    @Bean
    public AccountTransferRepository accountTransferRepository() {
        return new AccountTransferRepository();
    }

    @Bean
    public AccountTransferService accountTransferService(AccountTransferRepo repository) {
        return new AccountTransferService(repository);
    }
}
