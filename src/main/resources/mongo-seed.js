// Optional mongosh helper for the MongoDB injection demo.
// Run with:
//   mongosh "mongodb://localhost:27017" --file src/main/resources/mongo-seed.js

const demoDb = db.getSiblingDB("mongo_injection_demo");
const users = demoDb.getCollection("users");

users.createIndex({ username: 1 }, { unique: true });

[
  { username: "admin", password: "admin123" },
  { username: "test", password: "test123" },
  { username: "nitheesh", password: "pass123" }
].forEach(user => {
  users.updateOne(
    { username: user.username },
    { $setOnInsert: user },
    { upsert: true }
  );
});

print("MongoDB demo users are ready.");


