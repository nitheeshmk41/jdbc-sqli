package com.demo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Executes the two login styles used by the demo.
 * Vulnerable mode:
 * - Uses Statement
 * - Concatenates user input directly into SQL
 * Secure mode:
 * - Uses PreparedStatement
 * - Keeps SQL structure separate from user input
 */
public final class AuthService {

    private final DBConnection dbConnection;

    public AuthService(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public LoginResult vulnerableLogin(String username, String password) {
        String sql = buildVulnerableQuery(username, password);

        try (Connection connection = dbConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            if (resultSet.next()) {
                return LoginResult.success(
                        "Login succeeded in vulnerable mode.",
                        sql,
                        "The SQL statement was built by string concatenation. Your input became part of the query text, so the database evaluated it as SQL instead of data."
                );
            }

            return LoginResult.failure(
                    "Login failed in vulnerable mode.",
                    sql,
                    "No row matched the generated query. Vulnerable code still uses string concatenation, even when the specific input does not bypass authentication."
            );
        } catch (SQLException ex) {
            return LoginResult.error(
                    buildErrorMessage("vulnerable", ex),
                    sql,
                    "The query was still constructed unsafely, but execution failed because the database could not complete the request. Check the JDBC URL, username, password, network access, and whether the users table exists."
            );
        }
    }

    public LoginResult secureLogin(String username, String password) {
        String sql = "SELECT id, username FROM users WHERE username = ? AND password = ?";

        try (Connection connection = dbConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);
            statement.setString(2, password);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return LoginResult.success(
                            "Login succeeded in secure mode.",
                            buildSecurePreview(sql, username, password),
                            "PreparedStatement keeps the SQL template separate from user input. The payload is treated as data, so it cannot change the WHERE clause."
                    );
                }

                return LoginResult.failure(
                        "Login failed in secure mode.",
                        buildSecurePreview(sql, username, password),
                        "The same payload fails here because the database receives placeholders and bound values instead of a concatenated SQL string."
                );
            }
        } catch (SQLException ex) {
            return LoginResult.error(
                    buildErrorMessage("secure", ex),
                    buildSecurePreview(sql, username, password),
                    "Even when an error occurs, the login logic remains safe because the SQL syntax is never built from user input. Check the JDBC URL, username, password, network access, and whether the users table exists."
            );
        }
    }

    public String buildVulnerableQuery(String username, String password) {
        return "SELECT id, username FROM users WHERE username = '"
                + sanitizeForDisplay(username)
                + "' AND password = '"
                + sanitizeForDisplay(password)
                + "'";
    }

    public String buildSecurePreview(String sqlTemplate, String username, String password) {
        return "SQL template:\n"
                + sqlTemplate
                + "\n\nBound values:\n"
                + "1 = '" + sanitizeForDisplay(username) + "'\n"
                + "2 = '" + sanitizeForDisplay(password) + "'\n\n"
                + "PreparedStatement does not merge the values into the SQL text.";
    }

    private String sanitizeForDisplay(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\r", "\\r").replace("\n", "\\n");
    }

    private String buildErrorMessage(String mode, SQLException ex) {
        StringBuilder message = new StringBuilder("Database error while using ")
                .append(mode)
                .append(" mode: ")
                .append(ex.getMessage());

        if (ex.getSQLState() != null) {
            message.append(" [SQLState=").append(ex.getSQLState()).append(']');
        }

        if (ex.getErrorCode() != 0) {
            message.append(" [ErrorCode=").append(ex.getErrorCode()).append(']');
        }

        return message.toString();
    }

    public record LoginResult(boolean success, String statusMessage, String queryPreview, String explanation) {
        public static LoginResult success(String statusMessage, String queryPreview, String explanation) {
            return new LoginResult(true, statusMessage, queryPreview, explanation);
        }

        public static LoginResult failure(String statusMessage, String queryPreview, String explanation) {
            return new LoginResult(false, statusMessage, queryPreview, explanation);
        }

        public static LoginResult error(String statusMessage, String queryPreview, String explanation) {
            return new LoginResult(false, statusMessage, queryPreview, explanation);
        }
    }
}

