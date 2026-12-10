
const express = require("express");
const verifyUser = require("../middleware/verifyUser");
const uploadImage = require("../middleware/uploadImage");
const { uploadImages } = require("../controllers/imageController");

const router = express.Router();

router.post(
    "/upload",
    verifyUser,
    uploadImage.array("images", 5),
    uploadImages
);

module.exports = router;
