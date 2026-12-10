
const cloudinary = require("../config/cloudinary");

function uploadToCloudinary(file, userId) {
    return new Promise((resolve, reject) => {
        const uploadStream = cloudinary.uploader.upload_stream(
            {
                folder: `campus_maintenance/${userId}`,
                resource_type: "image"
            },
            (error, result) => {
                if (error) {
                    return reject(error);
                }

                resolve(result);
            }
        );

        uploadStream.end(file.buffer);
    });
}

async function uploadImages(req, res) {
    try {
        if (!req.files || req.files.length === 0) {
            return res.status(400).json({
                success: false,
                message: "Please select at least one image."
            });
        }

        const userId = req.user.uid;

        const results = await Promise.all(
            req.files.map(file => uploadToCloudinary(file, userId))
        );

        const imageUrls = results.map(result => result.secure_url);

        return res.status(200).json({
            success: true,
            message: "Images uploaded successfully.",
            imageUrls
        });

    } catch (error) {
        console.error("Image upload error:", error.message);

        return res.status(500).json({
            success: false,
            message: "Image upload failed."
        });
    }
}

module.exports = {
    uploadImages
};
