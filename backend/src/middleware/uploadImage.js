
const multer = require("multer");

const storage = multer.memoryStorage();

const uploadImage = multer({
    storage,
    limits: {
        fileSize: 5 * 1024 * 1024, // Maximum 5 MB
        files: 5
    },
    fileFilter: (req, file, callback) => {
        const allowedTypes = [
            "image/jpeg",
            "image/png",
            "image/webp"
        ];

        if (!allowedTypes.includes(file.mimetype)) {
            return callback(
                new Error("Only JPG, PNG, and WebP images are allowed.")
            );
        }

        callback(null, true);
    }
});

module.exports = uploadImage;
