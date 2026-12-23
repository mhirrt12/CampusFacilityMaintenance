
const express = require("express");
const verifyUser = require("../middleware/verifyUser");
const {
    registerToken,
    triggerMaintenanceNotification
} = require("../controllers/notificationController");


const router = express.Router();

router.post("/register-token", verifyUser, registerToken);
router.post("/send-event", verifyUser, triggerMaintenanceNotification);

module.exports = router;
