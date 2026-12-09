
const express = require("express");
const verifyAdmin = require("../middleware/verifyAdmin");
const { createUser } = require("../controllers/userController");

const router = express.Router();

router.post("/", verifyAdmin, createUser);

module.exports = router;
