
const { createUserAccount } = require("../services/userService");

async function createUser(req, res) {
    try {
        const result = await createUserAccount(req.body);

        return res.status(201).json({
            success: true,
            message: result.message,
            account: result
        });

    } catch (error) {
        console.error("Account creation error:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message || "Account creation failed."
        });
    }
}

module.exports = {
    createUser
};
