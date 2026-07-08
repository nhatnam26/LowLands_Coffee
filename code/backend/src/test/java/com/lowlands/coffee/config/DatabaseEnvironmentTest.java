package com.lowlands.coffee.config;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class DatabaseEnvironmentTest {

    @Test
    void convertsRailwayDatabaseUrlToJdbcProperties() {
        Properties properties = new Properties();

        DatabaseEnvironment.applyDatasourceSystemProperties(Map.of(
                "DATABASE_URL", "postgresql://user%40mail:p%40ss@railway.internal:5432/railway?sslmode=require"
        ), properties);

        assertThat(properties.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://railway.internal:5432/railway?sslmode=require");
        assertThat(properties.getProperty("spring.datasource.username")).isEqualTo("user@mail");
        assertThat(properties.getProperty("spring.datasource.password")).isEqualTo("p@ss");
    }

    @Test
    void keepsExplicitDbUrlAndCredentialVariables() {
        Properties properties = new Properties();

        DatabaseEnvironment.applyDatasourceSystemProperties(Map.of(
                "DB_URL", "jdbc:postgresql://db.example.com:5432/lowlands?sslmode=require",
                "DB_USERNAME", "lowlands_user",
                "DB_PASSWORD", "lowlands_password"
        ), properties);

        assertThat(properties.getProperty("spring.datasource.url"))
                .isEqualTo("jdbc:postgresql://db.example.com:5432/lowlands?sslmode=require");
        assertThat(properties.getProperty("spring.datasource.username")).isEqualTo("lowlands_user");
        assertThat(properties.getProperty("spring.datasource.password")).isEqualTo("lowlands_password");
    }

    @Test
    void doesNotOverrideExistingSpringDatasourceProperties() {
        Properties properties = new Properties();
        properties.setProperty("spring.datasource.url", "jdbc:postgresql://manual/db");

        DatabaseEnvironment.applyDatasourceSystemProperties(Map.of(
                "DATABASE_URL", "postgresql://railway_user:railway_password@railway.internal:5432/railway"
        ), properties);

        assertThat(properties.getProperty("spring.datasource.url")).isEqualTo("jdbc:postgresql://manual/db");
    }
}
