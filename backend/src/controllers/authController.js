
const {
    completeFirstLogin
} = require("../services/authService");

async function activateAccount(req, res) {
    try {
        const { newPassword } = req.body;

        const result = await completeFirstLogin(
            req.user.uid,
            newPassword
        );

        return res.status(200).json({
            success: true,
            message: result.message
        });

    } catch (error) {
        console.error("Account activation failed:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message
        });
    }
}

module.exports = {
    activateAccount
};
