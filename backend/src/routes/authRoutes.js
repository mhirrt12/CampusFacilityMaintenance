
const express = require("express");
const verifyUser = require("../middleware/verifyUser");
const { activateAccount } = require("../controllers/authController");

const router = express.Router();

router.post("/complete-first-login", verifyUser, activateAccount);

module.exports = router;
