package com.demo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.Set;

/** Central place for opening PostgreSQL connections.
 * The defaults use the demo connection supplied with the project brief,
 * but every value can be overridden with environment variables:
 * - SQLI_DEMO_DB_URL
 * - SQLI_DEMO_DB_USER
 * - SQLI_DEMO_DB_PASSWORD
 */
public final class DBConnection {

    private static final String DEFAULT_JDBC_URL = "jdbc:postgresql://ep-polished-shape-aor1fvvs-pooler.c-2.ap-southeast-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require";
    private static final String FALLBACK_JDBC_URL = "jdbc:postgresql://ep-polished-shape-aor1fvvs-pooler.c-2.ap-southeast-1.aws.neon.tech/neondb?sslmode=require";
    private static final String DEFAULT_USERNAME = "neondb_owner";
    private static final String DEFAULT_PASSWORD = "npg_Um8HLujP7eld";

    public Connection getConnection() throws SQLException {
        DriverManager.setLoginTimeout(10);

        SQLException lastFailure = null;
        for (String jdbcUrl : candidateJdbcUrls()) {
            try {
                return DriverManager.getConnection(jdbcUrl, getUsername(), getPassword());
            } catch (SQLException ex) {
                lastFailure = ex;
            }
        }

        if (lastFailure != null) {
            throw lastFailure;
        }

        throw new SQLException("Unable to open a PostgreSQL connection.");
    }

    public String getJdbcUrl() {
        return readSetting("SQLI_DEMO_DB_URL", DEFAULT_JDBC_URL);
    }

    public String getUsername() {
        return readSetting("SQLI_DEMO_DB_USER", DEFAULT_USERNAME);
    }

    public String getPassword() {
        return readSetting("SQLI_DEMO_DB_PASSWORD", DEFAULT_PASSWORD);
    }

    private String readSetting(String envName, String defaultValue) {
        String systemProperty = System.getProperty(envName);
        if (systemProperty != null && !systemProperty.isBlank()) {
            return systemProperty.trim();
        }

        String environmentValue = System.getenv(envName);
        if (environmentValue != null && !environmentValue.isBlank()) {
            return environmentValue.trim();
        }

        return defaultValue;
    }

    private Set<String> candidateJdbcUrls() {
        Set<String> urls = new LinkedHashSet<>();
        String configuredUrl = getJdbcUrl();
        urls.add(configuredUrl);

        if (configuredUrl.contains("channel_binding=require")) {
            urls.add(configuredUrl.replace("&channel_binding=require", ""));
            urls.add(configuredUrl.replace("?sslmode=require&channel_binding=require", "?sslmode=require"));
        }

        if (DEFAULT_JDBC_URL.equals(configuredUrl)) {
            urls.add(FALLBACK_JDBC_URL);
        }

        return urls;
    }
}

