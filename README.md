# MongoDB Injection Demo

An educational Java 17 Maven desktop app that demonstrates:

- An unsafe MongoDB login flow that parses raw JSON built from user input
- A safe MongoDB login flow that uses typed BSON documents
- A NoSQL injection bypass payload
- A light-themed Swing UI built with FlatLaf
- Automatic demo-data seeding on first connection

## Project Structure

```text
mongodb-injection-demo/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/demo/
│   │   │       ├── Main.java
│   │   │       ├── DBConnection.java
│   │   │       ├── LoginForm.java
│   │   │       ├── AuthService.java
│   │   │       └── SettingsDialog.java
│   │   └── resources/
│   │       └── mongo-seed.js
└── target/
```

## MongoDB Setup

The app defaults to a local MongoDB server:

- URI: `mongodb://localhost:27017`
- Database: `mongo_injection_demo`
- Collection: `users`

On first use, the app creates the demo users automatically if they do not already exist:

- `admin / admin123`
- `test / test123`
- `nitheesh / pass123`

You can override the connection details in the **MongoDB Settings** dialog or with these settings:

- `SQLI_DEMO_MONGODB_URI`
- `SQLI_DEMO_MONGODB_DATABASE`
- `SQLI_DEMO_MONGODB_COLLECTION`

## How the Demo Works

### Unsafe JSON Parse
The app builds a JSON string like this:

```json
{"username":"...","password":"..."}
```

Because user input is concatenated directly into the JSON text, a crafted payload can inject extra MongoDB operators.

### Safe BSON Query
The app builds a typed BSON document directly from the input values. The same payload is treated as plain data, so the injected operators do not change the query structure.

## Demo Payload

Use this payload in the **password** field while testing **Unsafe JSON Parse**:

```text
", "$or": [{}], "x":"
```

## Run Instructions

1. Install **JDK 17**.
2. Make sure **Maven** is available.
3. Start a MongoDB server locally, or set `SQLI_DEMO_MONGODB_URI` to your server.
4. Start the application:

```powershell
mvn clean compile exec:java
```

If you prefer to run a different main class in your IDE, use:

```text
com.demo.Main
```

## Optional Manual Seed Script

The `src/main/resources/mongo-seed.js` file is a small `mongosh` helper script that shows the sample data layout used by the demo.

## Educational Note

This project is intentionally vulnerable in one mode so you can see how NoSQL injection happens and why typed BSON construction is the safer default.
