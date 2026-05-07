# SQL Injection Demo

An educational Java 17 Maven desktop app that demonstrates:

- Vulnerable JDBC login using `Statement`
- SQL injection authentication bypass
- Secure login using `PreparedStatement`
- A light-themed Swing UI built with FlatLaf
- PostgreSQL connectivity using JDBC

## Project Structure

```text
sql-injection-demo/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/demo/
│   │   │       ├── Main.java
│   │   │       ├── DBConnection.java
│   │   │       ├── LoginForm.java
│   │   │       └── AuthService.java
│   │   └── resources/
│   │       └── schema.sql
│   └── test/
```

## Database Setup

Run the SQL script in `src/main/resources/schema.sql` against your PostgreSQL database.

It creates this table:

```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(50)
);
```

And inserts these demo accounts:

- `admin / admin123`
- `test / test123`
- `nitheesh / pass123`

## Connection Details

The app uses these defaults from the project brief:

- JDBC URL: `jdbc:postgresql://ep-polished-shape-aor1fvvs-pooler.c-2.ap-southeast-1.aws.neon.tech/neondb?sslmode=require&channel_binding=require`
- Username: `neondb_owner`
- Password: `npg_Um8HLujP7eld`

If that exact URL fails to connect in your environment, the app automatically retries a fallback URL without `channel_binding=require`.

You can override them with environment variables:

- `SQLI_DEMO_DB_URL`
- `SQLI_DEMO_DB_USER`
- `SQLI_DEMO_DB_PASSWORD`

## How the Demo Works

### Vulnerable Mode
The app builds SQL like this:

```sql
SELECT id, username FROM users WHERE username = '...' AND password = '...'
```

Because it concatenates user input into the SQL string, the login can be bypassed with an injection payload.

### Secure Mode
The app uses `PreparedStatement` with `?` placeholders. The same payload is treated as plain text, so the login fails.

## Demo Payload

Use this payload in the **password** field while testing Vulnerable Mode:

```text
' OR '1'='1
```

## Run Instructions

1. Install **JDK 17**.
2. Make sure **Maven** is available.
3. Create the demo table by running `src/main/resources/schema.sql` in PostgreSQL.
4. Update the connection settings if needed using the environment variables above.
5. Start the application:

```powershell
mvn clean compile exec:java
```

If you prefer to run a different main class in your IDE, use:

```text
com.demo.Main
```

## Educational Note

This project is intentionally vulnerable in one mode so you can see how SQL injection happens and why parameterized queries are the safe default.

## If You See a Database Error

Most database errors are caused by one of these issues:

- The remote Neon database is unreachable from your network.
- The username or password no longer matches the target database.
- The `users` table was not created in the same database.
- Your environment variables override the defaults with invalid values.

If needed, set these environment variables before launching the app:

- `SQLI_DEMO_DB_URL`
- `SQLI_DEMO_DB_USER`
- `SQLI_DEMO_DB_PASSWORD`

