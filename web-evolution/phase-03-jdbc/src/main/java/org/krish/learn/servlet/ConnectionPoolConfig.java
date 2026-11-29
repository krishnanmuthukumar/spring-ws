package org.krish.learn.servlet;

import javax.sql.DataSource;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class ConnectionPoolConfig {
    private static final HikariDataSource dataSource = createDataSource();

    private ConnectionPoolConfig() {
    }

    private static HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(requiredEnvironmentValue("DB_URL"));
        config.setUsername(requiredEnvironmentValue("DB_USERNAME"));
        config.setPassword(requiredEnvironmentValue("DB_PASSWORD"));
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        return new HikariDataSource(config);
    }

    public static DataSource getDataSource() {
        return dataSource;
    }

    public static void shutdown() {
        dataSource.close();
    }

    private static String requiredEnvironmentValue(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Database configuration is missing: " + name);
        }
        return value;
    }
}
