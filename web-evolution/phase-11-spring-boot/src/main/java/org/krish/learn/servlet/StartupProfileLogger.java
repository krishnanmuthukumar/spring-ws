package org.krish.learn.servlet;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StartupProfileLogger {

    private static final Logger logger = LoggerFactory.getLogger(StartupProfileLogger.class);

    @Bean
    ApplicationRunner logEnvironment(@Value("${app.environment}") String environment) {
        return args -> logger.info("Application environment: {}", environment);
    }
}
