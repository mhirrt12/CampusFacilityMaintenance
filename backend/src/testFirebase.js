const { db } = require("./config/firebase");

async function testConnection() {
    try {
        const result = await db.collection("users").limit(1).get();

        console.log("Firebase connected successfully!");
        console.log("Firestore users collection is accessible.");
        console.log("Documents found:", result.size);
    } catch (error) {
        console.error("Firebase connection failed:", error.message);
    }
}

testConnection();