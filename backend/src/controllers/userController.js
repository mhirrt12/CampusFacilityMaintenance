
const ExcelJS = require("exceljs");

const {
    createUserAccount,
    importStudentAccounts,
    getManagedUsers,
    updateManagedUserStatus,
    resetManagedUserPassword
} = require("../services/userService");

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

async function updateUserStatus(req, res) {
    try {
        const { uid } = req.params;
        const { status } = req.body;

        const result = await updateManagedUserStatus(
            uid,
            status,
            req.admin.uid
        );

        return res.status(200).json({
            success: true,
            ...result
        });
    } catch (error) {
        console.error("Update account status error:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message || "Failed to update account status."
        });
    }
}

async function getUsers(req, res) {
    try {
        const users = await getManagedUsers();

        return res.status(200).json({
            success: true,
            users
        });
    } catch (error) {
        console.error("Get users error:", error.message);

        return res.status(500).json({
            success: false,
            message: "Failed to retrieve accounts."
        });
    }
}

async function resetUserPassword(req, res) {
    try {
        const { uid } = req.params;

        const result = await resetManagedUserPassword(
            uid,
            req.admin.uid
        );

        return res.status(200).json({
            success: true,
            ...result
        });
    } catch (error) {
        console.error("Reset password error:", error.message);

        return res.status(400).json({
            success: false,
            message: error.message || "Failed to reset password."
        });
    }
}

async function importUsersFromExcel(req, res) {
    try {
        if (!req.file) {
            return res.status(400).json({
                success: false,
                message: "Please upload an Excel file."
            });
        }

        const workbook = new ExcelJS.Workbook();

        await workbook.xlsx.load(req.file.buffer);

        const worksheet = workbook.worksheets[0];

        if (!worksheet || worksheet.rowCount < 2) {
            return res.status(400).json({
                success: false,
                message: "The Excel file has no student records."
            });
        }

        const headers = worksheet.getRow(1).values
            .slice(1)
            .map((header) =>
                String(header || "").trim().toLowerCase()
            );

        const requiredHeaders = [
            "fullname",
            "studentid",
            "department",
            "year"
        ];

        const missingHeaders = requiredHeaders.filter(
            (header) => !headers.includes(header)
        );

        if (missingHeaders.length > 0) {
            return res.status(400).json({
                success: false,
                message: `Missing Excel columns: ${missingHeaders.join(", ")}`
            });
        }

        const rows = [];

        for (let rowNumber = 2; rowNumber <= worksheet.rowCount; rowNumber++) {
            const row = worksheet.getRow(rowNumber);

            if (!row.hasValues) continue;

            const record = {};

            requiredHeaders.forEach((header) => {
                const columnIndex = headers.indexOf(header) + 1;
                const cellValue = row.getCell(columnIndex).value;

                record[
                    header === "fullname" ? "fullName" :
                    header === "studentid" ? "studentId" :
                    header
                ] = cellValue?.text ?? cellValue ?? "";
            });

            rows.push(record);
        }

        const result = await importStudentAccounts(rows);

        return res.status(result.success ? 201 : 400).json({
            success: result.success,
            importedCount: result.imported.length,
            imported: result.imported,
            errors: result.errors
        });

    } catch (error) {
        console.error("Excel import error:", error.message);

        return res.status(400).json({
            success: false,
            message: "Could not process the Excel file."
        });
    }
}

module.exports = {
    createUser,
    getUsers,
    updateUserStatus,
    resetUserPassword,
    importUsersFromExcel
};
