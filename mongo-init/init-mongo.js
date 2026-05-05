// MongoDB initialization script
// Creates indexes for the URL shortener collection

db = db.getSiblingDB('urlshortener');

// Create the urls collection if it doesn't exist
db.createCollection('urls');

// Create indexes
db.urls.createIndex(
    { "expiry": 1 },
    { 
        expireAfterSeconds: 0,
        name: "expiry_ttl_index",
        background: true
    }
);

print('MongoDB initialization complete. TTL index created on expiry field.');
