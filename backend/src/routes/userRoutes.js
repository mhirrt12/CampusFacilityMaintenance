
const express = require("express");
const multer = require("multer");
const verifyAdmin = require("../middleware/verifyAdmin");

const {
    createUser,
    getUsers,
    updateUserStatus,
    resetUserPassword,
    importUsersFromExcel
} = require("../controllers/userController");

const router = express.Router();

const uploadExcel = multer({
    storage: multer.memoryStorage(),
    limits: {
        fileSize: 5 * 1024 * 1024
    },
    fileFilter: (req, file, callback) => {
        const isExcel =
            file.originalname.toLowerCase().endsWith(".xlsx") &&
            file.mimetype ===
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

        if (!isExcel) {
            return callback(
                new Error("Only .xlsx Excel files are allowed.")
            );
        }

        callback(null, true);
    }
});

router.get("/", verifyAdmin, getUsers);
router.post("/", verifyAdmin, createUser);
router.patch("/:uid/status", verifyAdmin, updateUserStatus);
router.post("/:uid/reset-password", verifyAdmin, resetUserPassword);

router.post(
    "/import-excel",
    verifyAdmin,
    uploadExcel.single("file"),
    importUsersFromExcel
);

module.exports = router;
