
const {
    registerDeviceToken,
    sendMaintenanceNotification
} = require("../services/notificationService");

async function registerToken(req, res) {
    try {
        const { token } = req.body;

        const result = await registerDeviceToken(
            req.user.uid,
            token
        );

        return res.status(200).json({
            success: true,
            ...result
        });
    } catch (error) {
        console.error("FCM token registration error:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message
        });
    }
}
async function triggerMaintenanceNotification(req, res) {
    try {
        console.log("SEND EVENT RECEIVED:", req.body);
        const { requestId, eventType } = req.body;

        if (!requestId || !eventType) {
            return res.status(400).json({
                success: false,
                message: "Request ID and event type are required."
            });
        }

        const result = await sendMaintenanceNotification(
            req.user.uid,
            requestId,
            eventType
        );

        return res.status(200).json({
            success: true,
            ...result
        });
    } catch (error) {
        console.error("Notification error:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message
        });
    }
}

module.exports = {
    registerToken,
    triggerMaintenanceNotification
};