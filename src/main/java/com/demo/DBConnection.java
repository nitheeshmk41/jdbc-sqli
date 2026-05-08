package com.demo;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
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
                Connection conn = DriverManager.getConnection(jdbcUrl, getUsername(), getPassword());
                try {
                    // Initialize demo schema if needed. If initialization fails, close and try next URL.
                    ensureSchemaExists(conn);
                    return conn;
                } catch (SQLException initEx) {
                    lastFailure = initEx;
                    try {
                        conn.close();
                    } catch (Exception ignore) {
                    }
                }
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

    /**
     * Ensure the demo schema (users table and sample rows) exists.
     * If the users table is missing, this tries to load and execute /schema.sql from the classpath.
     */
    private void ensureSchemaExists(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            // Quick probe: if this query fails with SQLState 42P01 (undefined_table) the users table is missing.
            st.executeQuery("SELECT 1 FROM users LIMIT 1");
            return; // table exists
        } catch (SQLException probeEx) {
            String sqlState = probeEx.getSQLState();
            boolean undefinedTable = "42P01".equals(sqlState)
                    || (probeEx.getMessage() != null && probeEx.getMessage().toLowerCase().contains("does not exist"));

            if (!undefinedTable) {
                // Something else went wrong when probing the table; propagate the original exception.
                throw probeEx;
            }
        }

        // If we reach here, the users table is missing -> try to initialize using schema.sql from resources
        InputStream is = DBConnection.class.getResourceAsStream("/schema.sql");
        if (is == null) {
            throw new SQLException("Database appears uninitialized (missing users table) and schema.sql resource was not found on the classpath.");
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append('\n');
            }
        } catch (Exception ex) {
            throw new SQLException("Failed to read schema.sql resource: " + ex.getMessage(), ex);
        }

        String script = sb.toString();
        // Split statements on semicolon. The demo script uses simple statements so this is sufficient.
        String[] statements = script.split(";");
        try (Statement st = conn.createStatement()) {
            for (String raw : statements) {
                String stmt = raw.trim();
                if (stmt.isEmpty()) continue;
                st.execute(stmt);
            }
        } catch (SQLException ex) {
            throw new SQLException("Failed to initialize demo schema: " + ex.getMessage(), ex);
        }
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

