package com.demo;

import org.bson.Document;

/** Executes the two login styles used by the demo.
 * Vulnerable mode:
 * - Builds a raw JSON string with unescaped user input
 * - Parses that string into a MongoDB query document
 * Secure mode:
 * - Builds a typed BSON document directly from values
 * - Keeps the query shape separate from user input
 */
public final class AuthService {

    private final DBConnection dbConnection;

    public AuthService(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    public LoginResult vulnerableLogin(String username, String password) {
        String queryJson = buildVulnerableQuery(username, password);

        try {
            Document query = Document.parse(queryJson);
            try (var cursor = dbConnection.getUsersCollection().find(query).limit(1).iterator()) {
                if (cursor.hasNext()) {
                    return LoginResult.success(
                            "Login succeeded in vulnerable mode.",
                            queryJson,
                            "The query was assembled as raw JSON before being parsed into BSON. That means attacker-controlled text can break out of the intended fields and inject MongoDB operators."
                    );
                }
            }

            return LoginResult.failure(
                    "Login failed in vulnerable mode.",
                    queryJson,
                    "No matching document was found for the generated query. The code is still unsafe because the query structure comes from string concatenation."
            );
        } catch (Exception ex) {
            return LoginResult.error(
                    buildErrorMessage("vulnerable", ex),
                    queryJson,
                    "The query was still built unsafely, but execution failed before the database could evaluate it. Check the MongoDB URI, database name, collection name, network access, and whether the demo data exists."
            );
        }
    }

    public LoginResult secureLogin(String username, String password) {
        Document query = buildSecureQuery(username, password);

        try (var cursor = dbConnection.getUsersCollection().find(query).limit(1).iterator()) {
            if (cursor.hasNext()) {
                return LoginResult.success(
                        "Login succeeded in secure mode.",
                        buildSecurePreview(query, username, password),
                        "The query is built as typed BSON values, so user input is treated as data instead of query syntax."
                );
            }

            return LoginResult.failure(
                    "Login failed in secure mode.",
                    buildSecurePreview(query, username, password),
                    "The same payload fails here because the database receives a fixed query structure with bound values, not a concatenated JSON string."
            );
        } catch (Exception ex) {
            return LoginResult.error(
                    buildErrorMessage("secure", ex),
                    buildSecurePreview(query, username, password),
                    "Even when an error occurs, the login logic remains safe because the query is never parsed from raw user input. Check the MongoDB URI, database name, collection name, network access, and whether the demo data exists."
            );
        }
    }

    public String buildVulnerableQuery(String username, String password) {
        return "{\"username\":\""
                + sanitizeForDisplay(username)
                + "\",\"password\":"
                + sanitizeForDisplay(password)
                + "}";
    }

    public Document buildSecureQuery(String username, String password) {
        return new Document("username", username).append("password", password);
    }

    public String buildSecurePreview(Document query, String username, String password) {
        return "MongoDB query:\n"
                + query.toJson()
                + "\n\nBound values:\n"
                + "username = '" + sanitizeForDisplay(username) + "'\n"
                + "password = '" + sanitizeForDisplay(password) + "'\n\n"
                + "The BSON document keeps the field names fixed, so the values cannot inject operators.";
    }

    private String sanitizeForDisplay(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\r", "\\r").replace("\n", "\\n");
    }

    private String buildErrorMessage(String mode, Exception ex) {
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            message = ex.getClass().getSimpleName();
        }

        return "Database error while using " + mode + " mode: " + message;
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

