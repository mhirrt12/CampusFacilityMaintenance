
const { auth, db } = require("../config/firebase");


async function completeFirstLogin(uid, newPassword) {
    if (!newPassword || newPassword.length < 8) {
        throw new Error("Password must contain at least 8 characters.");
    }

    const userRef = db.collection("users").doc(uid);
    const snapshot = await userRef.get();

    if (!snapshot.exists) {
        throw new Error("User profile not found.");
    }

    const profile = snapshot.data();

    if (
        !["PENDING_ACTIVATION", "ACTIVE"].includes(profile.accountStatus) ||
        profile.mustChangePassword !== true
    ) {
        throw new Error("This account does not require a password change.");
    }

    await auth.updateUser(uid, {
        password: newPassword
    });

    await userRef.update({
        mustChangePassword: false,
        accountStatus: "ACTIVE",
        passwordChangedAt: Date.now()
    });

    return {
        message: "Password changed successfully."
    };
}
module.exports = {
    completeFirstLogin
};
