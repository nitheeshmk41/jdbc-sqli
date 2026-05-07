-- Educational PostgreSQL setup for the SQL Injection demo.
-- This script creates a simple users table and inserts sample accounts.

CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(50),
    password VARCHAR(50)
);

INSERT INTO users (username, password)
SELECT 'admin', 'admin123'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password)
SELECT 'test', 'test123'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'test');

INSERT INTO users (username, password)
SELECT 'nitheesh', 'pass123'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'nitheesh');

