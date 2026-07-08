package com.lowlands.coffee.config;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

public final class DatabaseEnvironment {

    private static final String SPRING_DATASOURCE_URL = "spring.datasource.url";
    private static final String SPRING_DATASOURCE_USERNAME = "spring.datasource.username";
    private static final String SPRING_DATASOURCE_PASSWORD = "spring.datasource.password";

    private DatabaseEnvironment() {
    }

    public static void applyDatasourceSystemProperties(Map<String, String> environment, Properties properties) {
        Objects.requireNonNull(environment, "environment");
        Objects.requireNonNull(properties, "properties");

        ParsedDatabaseUrl parsedUrl = parseDatabaseUrl(firstNonBlank(
                environment,
                "DB_URL",
                "JDBC_DATABASE_URL",
                "DATABASE_URL"
        ));

        setIfMissing(properties, SPRING_DATASOURCE_URL, parsedUrl.jdbcUrl());
        setIfMissing(properties, SPRING_DATASOURCE_USERNAME, firstNonBlankOrFallback(
                environment,
                parsedUrl.username(),
                "DB_USERNAME",
                "JDBC_DATABASE_USERNAME",
                "DATABASE_USERNAME",
                "PGUSER"
        ));
        setIfMissing(properties, SPRING_DATASOURCE_PASSWORD, firstNonBlankOrFallback(
                environment,
                parsedUrl.password(),
                "DB_PASSWORD",
                "JDBC_DATABASE_PASSWORD",
                "DATABASE_PASSWORD",
                "PGPASSWORD"
        ));
    }

    private static ParsedDatabaseUrl parseDatabaseUrl(String rawUrl) {
        if (!hasText(rawUrl)) {
            return new ParsedDatabaseUrl("", "", "");
        }

        if (rawUrl.startsWith("jdbc:postgresql://")) {
            return new ParsedDatabaseUrl(rawUrl, "", "");
        }

        if (!rawUrl.startsWith("postgres://") && !rawUrl.startsWith("postgresql://")) {
            return new ParsedDatabaseUrl(rawUrl, "", "");
        }

        URI uri = URI.create(rawUrl);
        String host = uri.getHost();
        int port = uri.getPort();
        String path = uri.getRawPath() == null ? "" : uri.getRawPath();
        String query = uri.getRawQuery();
        String jdbcUrl = "jdbc:postgresql://" + host + (port > 0 ? ":" + port : "") + path
                + (hasText(query) ? "?" + query : "");

        String username = "";
        String password = "";
        String userInfo = uri.getRawUserInfo();
        if (hasText(userInfo)) {
            String[] parts = userInfo.split(":", 2);
            username = decode(parts[0]);
            if (parts.length > 1) {
                password = decode(parts[1]);
            }
        }

        return new ParsedDatabaseUrl(jdbcUrl, username, password);
    }

    private static void setIfMissing(Properties properties, String key, String value) {
        if (!hasText(value) || hasText(properties.getProperty(key))) {
            return;
        }
        properties.setProperty(key, value);
    }

    private static String firstNonBlank(Map<String, String> environment, String... keys) {
        for (String key : keys) {
            String value = environment.get(key);
            if (hasText(value)) {
                return value.trim();
            }
        }
        return "";
    }

    private static String firstNonBlankOrFallback(Map<String, String> environment, String fallback, String... keys) {
        String value = firstNonBlank(environment, keys);
        return hasText(value) ? value : fallback;
    }

    private static String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private record ParsedDatabaseUrl(String jdbcUrl, String username, String password) {
    }
}
