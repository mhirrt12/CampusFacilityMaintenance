
const { db, messaging } = require("../config/firebase");
const { FieldValue } = require("firebase-admin/firestore");

async function registerDeviceToken(uid, token) {
    if (!token || typeof token !== "string" || token.length > 4096) {
        throw new Error("A valid FCM device token is required.");
    }

    const userRef = db.collection("users").doc(uid);
    const userSnapshot = await userRef.get();

    if (!userSnapshot.exists) {
        throw new Error("User account not found.");
    }

    const user = userSnapshot.data();

    if (user.accountStatus !== "ACTIVE") {
        throw new Error("Your account is not active.");
    }

    await userRef.update({
        fcmTokens: FieldValue.arrayUnion(token)
    });

    return { message: "Device registered successfully." };
}
async function sendMaintenanceNotification(adminUid, requestId, eventType) {
    const adminSnapshot = await db.collection("users").doc(adminUid).get();

    if (
        !adminSnapshot.exists ||
        adminSnapshot.data().role !== "ADMIN" ||
        adminSnapshot.data().accountStatus !== "ACTIVE"
    ) {
        throw new Error("Only active administrators can trigger notifications.");
    }

    const events = {
        APPROVED: {
            status: "APPROVED",
            title: "Request approved",
            message: "Your maintenance request has been approved."
        },
        REJECTED: {
            status: "REJECTED",
            title: "Request rejected",
            message: "Your maintenance request has been rejected."
        },
        ASSIGNED: {
            status: "ASSIGNED",
            title: "New maintenance assignment",
            message: "A maintenance request has been assigned to you."
        },
        COMPLETED: {
            status: "COMPLETED",
            title: "Maintenance completed",
            message: "Your maintenance request has been completed."
        }
    };

    const event = events[eventType];

    if (!event) {
        throw new Error("Invalid notification event.");
    }

    const requestSnapshot = await db
        .collection("maintenanceRequests")
        .doc(requestId)
        .get();

    if (!requestSnapshot.exists) {
        throw new Error("Maintenance request not found.");
    }

    const request = requestSnapshot.data();

    if (request.status !== event.status) {
        throw new Error("The request status does not match this event.");
    }

    const recipientUid =
        eventType === "ASSIGNED"
            ? request.assignedStaffUid
            : request.submittedByUid;

    if (!recipientUid) {
        throw new Error("Notification recipient not found.");
    }

    const notificationId = `${requestId}_${eventType}`;
    const notificationRef = db
        .collection("notifications")
        .doc(notificationId);

    const notification = {
        id: notificationId,
        recipientUid,
        title: event.title,
        message: event.message,
        relatedRequestId: requestId,
        isRead: false,
        createdAt: Date.now()
    };

    const created = await db.runTransaction(async (transaction) => {
        const existing = await transaction.get(notificationRef);

        if (existing.exists) return false;

        transaction.set(notificationRef, notification);
        return true;
    });

    if (!created) {
        return { message: "Notification already exists." };
    }

    const recipientSnapshot = await db
        .collection("users")
        .doc(recipientUid)
        .get();

    const tokens = recipientSnapshot.exists
        ? recipientSnapshot.data().fcmTokens || []
        : [];

    if (tokens.length > 0) {
       const response = await messaging.sendEachForMulticast({
    tokens,
    notification: {
        title: event.title,
        body: event.message
    },
    data: {
        requestId,
        notificationId,
        eventType
    }
});

console.log("FCM RESULT:", {
    successCount: response.successCount,
    failureCount: response.failureCount,
    errors: response.responses
        .filter(result => !result.success)
        .map(result => result.error?.message)
});
    }

    return { message: "Notification saved and push delivery attempted." };
}
module.exports = {
    registerDeviceToken,
    sendMaintenanceNotification
};
