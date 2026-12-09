
const crypto = require("crypto");
const { auth, db } = require("../config/firebase");



function generateUsername() {
    return `DBU${crypto.randomInt(0, 100_000_000)
        .toString()
        .padStart(8, "0")}`;
}

function generateTemporaryPassword() {
    return crypto.randomBytes(12).toString("base64url");
}

async function reserveUsername() {
    for (let attempt = 0; attempt < 10; attempt++) {
        const username = generateUsername();
        const reservationId = crypto.randomUUID();
        const usernameRef = db.collection("usernameRegistry").doc(username);

        const reserved = await db.runTransaction(async (transaction) => {
            const document = await transaction.get(usernameRef);

            if (document.exists) return false;

            transaction.create(usernameRef, {
                reservationId,
                createdAt: Date.now()
            });

            return true;
        });

        if (reserved) {
            return { username, reservationId, usernameRef };
        }
    }

    throw new Error("Could not generate a unique username. Try again.");
}

async function createUserAccount(data) {
    const {
        fullName,
        department,
        role,
        studentId,
        year
    } = data;

    if (!fullName?.trim() || !department?.trim()) {
        throw new Error("Full name and department are required.");
    }

    if (!["STUDENT", "MAINTENANCE_STAFF"].includes(role)) {
        throw new Error("Invalid account role.");
    }

    if (role === "STUDENT") {
        if (!studentId?.trim()) {
            throw new Error("Student ID is required.");
        }

        if (!Number.isInteger(year) || year < 1) {
            throw new Error("A valid student year is required.");
        }
    }

    const reservation = await reserveUsername();

    const { username, reservationId, usernameRef } = reservation;

    const temporaryPassword = generateTemporaryPassword();
    const email = `${username.toLowerCase()}@campusmaintenance.local`;

    let createdAuthUser = null;

    try {
        // Create the Firebase Authentication account.
        createdAuthUser = await auth.createUser({
            email,
            password: temporaryPassword,
            displayName: fullName.trim()
        });

        const profile = {
            uid: createdAuthUser.uid,
            username,
            fullName: fullName.trim(),
            department: department.trim(),
            role,
            studentId: role === "STUDENT" ? studentId.trim() : null,
            year: role === "STUDENT" ? year : null,
            accountStatus: "PENDING_ACTIVATION",
            mustChangePassword: true,
            createdAt: Date.now()
        };

        // Save the user profile and link the username reservation.
        const batch = db.batch();

        batch.set(
            db.collection("users").doc(createdAuthUser.uid),
            profile
        );

        batch.update(usernameRef, {
            uid: createdAuthUser.uid,
            reservationId: null
        });

        await batch.commit();

        return {
            username,
            temporaryPassword,
            role,
            message: "Account created successfully."
        };

    } catch (error) {
        // Roll back the Auth account if profile creation failed.
        if (createdAuthUser) {
            try {
                await auth.deleteUser(createdAuthUser.uid);
            } catch (cleanupError) {
                console.error("Auth cleanup failed:", cleanupError.message);
            }
        }

        // Release only this request's username reservation.
        try {
            await db.runTransaction(async (transaction) => {
                const document = await transaction.get(usernameRef);

                if (
                    document.exists &&
                    document.data().reservationId === reservationId
                ) {
                    transaction.delete(usernameRef);
                }
            });
        } catch (cleanupError) {
            console.error("Username cleanup failed:", cleanupError.message);
        }

        throw error;
    }
}

module.exports = {
    createUserAccount
};
