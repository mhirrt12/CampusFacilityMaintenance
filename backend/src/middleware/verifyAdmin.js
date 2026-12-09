
const { auth, db } = require("../config/firebase");

async function verifyAdmin(req, res, next) {
    try {
        // Get the Firebase ID token from the request header.
        const authHeader = req.headers.authorization;

        if (!authHeader || !authHeader.startsWith("Bearer ")) {
            return res.status(401).json({
                success: false,
                message: "Authentication token is required."
            });
        }

        const idToken = authHeader.split(" ")[1];

        // Verify the token with Firebase Authentication.
        const decodedToken = await auth.verifyIdToken(idToken);

        // Retrieve the administrator's Firestore profile.
        const userDocument = await db
            .collection("users")
            .doc(decodedToken.uid)
            .get();

        if (!userDocument.exists) {
            return res.status(403).json({
                success: false,
                message: "User profile not found."
            });
        }

        const user = userDocument.data();

        // Check administrator role and account status.
        if (
            user.role !== "ADMIN" ||
            user.accountStatus !== "ACTIVE"
        ) {
            return res.status(403).json({
                success: false,
                message: "Access denied. Administrator privileges required."
            });
        }

        // Make the verified administrator available to later handlers.
        req.admin = {
            uid: decodedToken.uid,
            username: user.username,
            role: user.role
        };

        next();

    } catch (error) {
        console.error("Admin verification failed:", error.message);

        return res.status(401).json({
            success: false,
            message: "Invalid or expired authentication token."
        });
    }
}

module.exports = verifyAdmin;
