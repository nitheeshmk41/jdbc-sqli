package com.demo;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.UpdateOptions;
import org.bson.Document;
import com.mongodb.client.model.Filters;

import java.util.List;

/** Central place for opening MongoDB connections and seeding the demo data.
 * The defaults can be overridden with environment variables or system properties:
 * - SQLI_DEMO_MONGODB_URI
 * - SQLI_DEMO_MONGODB_DATABASE
 * - SQLI_DEMO_MONGODB_COLLECTION
 */
public final class DBConnection implements AutoCloseable {

    private static final String DEFAULT_MONGODB_URI = "mongodb://localhost:27017";
    private static final String DEFAULT_DATABASE_NAME = "mongo_injection_demo";
    private static final String DEFAULT_COLLECTION_NAME = "users";

    private static final List<Document> DEFAULT_USERS = List.of(
            new Document("username", "admin").append("password", "admin123"),
            new Document("username", "test").append("password", "test123"),
            new Document("username", "nitheesh").append("password", "pass123")
    );

    private MongoClient client;
    private MongoDatabase database;
    private MongoCollection<Document> usersCollection;

    public MongoCollection<Document> getUsersCollection() {
        ensureInitialized();
        return usersCollection;
    }

    public MongoDatabase getDatabase() {
        ensureInitialized();
        return database;
    }

    public String getMongoUri() {
        return readSetting("SQLI_DEMO_MONGODB_URI", DEFAULT_MONGODB_URI);
    }

    public String getDatabaseName() {
        return readSetting("SQLI_DEMO_MONGODB_DATABASE", DEFAULT_DATABASE_NAME);
    }

    public String getCollectionName() {
        return readSetting("SQLI_DEMO_MONGODB_COLLECTION", DEFAULT_COLLECTION_NAME);
    }

    public void testConnection() {
        ensureInitialized();
        database.runCommand(new Document("ping", 1));
    }

    @Override
    public synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
            database = null;
            usersCollection = null;
        }
    }

    private synchronized void ensureInitialized() {
        if (client != null) {
            return;
        }

        client = MongoClients.create(getMongoUri());
        database = client.getDatabase(getDatabaseName());
        usersCollection = database.getCollection(getCollectionName());

        ensureDemoUsers();
    }

    private void ensureDemoUsers() {
        usersCollection.createIndex(new Document("username", 1));

        for (Document user : DEFAULT_USERS) {
            usersCollection.updateOne(
                    Filters.eq("username", user.getString("username")),
                    new Document("$setOnInsert", user),
                    new UpdateOptions().upsert(true)
            );
        }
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
}

