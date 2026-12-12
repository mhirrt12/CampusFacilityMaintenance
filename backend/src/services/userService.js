
const crypto = require("crypto");
const { auth, db } = require("../config/firebase");

function generateUsername() {
    return `DBU${crypto.randomInt(0, 100_000_000)
        .toString()
        .padStart(8, "0")}`;
}

function generateTemporaryPassword() {
    return crypto.randomBytes(12).toString("base64url");
}

async function reserveUsername() {
    for (let attempt = 0; attempt < 10; attempt++) {
        const username = generateUsername();
        const reservationId = crypto.randomUUID();
        const usernameRef = db.collection("usernameRegistry").doc(username);

        const reserved = await db.runTransaction(async (transaction) => {
            const document = await transaction.get(usernameRef);

            if (document.exists) return false;

            transaction.create(usernameRef, {
                reservationId,
                createdAt: Date.now()
            });

            return true;
        });

        if (reserved) {
            return { username, reservationId, usernameRef };
        }
    }

    throw new Error("Could not generate a unique username. Try again.");
}

async function reserveStudentId(studentId) {
    const reservationId = crypto.randomUUID();
    const studentIdRef = db
        .collection("studentIdRegistry")
        .doc(studentId);

    const reserved = await db.runTransaction(async (transaction) => {
        const document = await transaction.get(studentIdRef);

        if (document.exists) return false;

        transaction.create(studentIdRef, {
            studentId,
            reservationId,
            createdAt: Date.now()
        });

        return true;
    });

    if (!reserved) {
        throw new Error("This student ID is already registered.");
    }

    return { reservationId, studentIdRef };
}

async function releaseStudentId(reservation) {
    if (!reservation) return;

    try {
        await db.runTransaction(async (transaction) => {
            const document = await transaction.get(
                reservation.studentIdRef
            );

            if (
                document.exists &&
                document.data().reservationId === reservation.reservationId
            ) {
                transaction.delete(reservation.studentIdRef);
            }
        });
    } catch (error) {
        console.error("Student ID cleanup failed:", error.message);
    }
}

async function createUserAccount(data) {
    const {
        fullName,
        department,
        role,
        studentId,
        year
    } = data;

    if (!fullName?.trim() || !department?.trim()) {
        throw new Error("Full name and department are required.");
    }

    if (!["STUDENT", "MAINTENANCE_STAFF"].includes(role)) {
        throw new Error("Invalid account role.");
    }

    let normalizedStudentId = null;

    if (role === "STUDENT") {
        normalizedStudentId = studentId?.trim().toUpperCase();

if (!normalizedStudentId) {
    throw new Error("Student ID is required.");
}

if (!/^DBU\d{6}$/.test(normalizedStudentId)) {
    throw new Error(
        "Invalid student ID. Use DBU followed by exactly 6 digits (e.g. DBU123456)."
    );
}
        if (!Number.isInteger(year) || year < 1) {
            throw new Error("A valid student year is required.");
        }

        // Check existing student profiles as well as the registry.
        const existingStudent = await db
            .collection("users")
            .where("studentId", "==", normalizedStudentId)
            .limit(1)
            .get();

        if (!existingStudent.empty) {
            throw new Error("This student ID is already registered.");
        }
    }

    let studentReservation = null;
    let usernameReservation = null;
    let createdAuthUser = null;

    try {
        // Reserve the student ID before creating the account.
        if (role === "STUDENT") {
            studentReservation = await reserveStudentId(
                normalizedStudentId
            );
        }

        usernameReservation = await reserveUsername();

        const {
            username,
            reservationId,
            usernameRef
        } = usernameReservation;

        const temporaryPassword = generateTemporaryPassword();
        const email = `${username.toLowerCase()}@campusmaintenance.local`;

        createdAuthUser = await auth.createUser({
            email,
            password: temporaryPassword,
            displayName: fullName.trim()
        });

        const profile = {
            uid: createdAuthUser.uid,
            username,
            fullName: fullName.trim(),
            department: department.trim(),
            role,
            studentId: normalizedStudentId,
            year: role === "STUDENT" ? year : null,
            accountStatus: "PENDING_ACTIVATION",
            mustChangePassword: true,
            createdAt: Date.now()
        };

        const batch = db.batch();

        batch.set(
            db.collection("users").doc(createdAuthUser.uid),
            profile
        );

        batch.update(usernameRef, {
            uid: createdAuthUser.uid,
            reservationId: null
        });

        if (studentReservation) {
            batch.update(studentReservation.studentIdRef, {
                uid: createdAuthUser.uid,
                reservationId: null
            });
        }

        await batch.commit();

        return {
            username,
            temporaryPassword,
            role,
            message: "Account created successfully."
        };

    } catch (error) {
        if (createdAuthUser) {
            try {
                await auth.deleteUser(createdAuthUser.uid);
            } catch (cleanupError) {
                console.error(
                    "Auth cleanup failed:",
                    cleanupError.message
                );
            }
        }

        if (usernameReservation) {
            try {
                await db.runTransaction(async (transaction) => {
                    const document = await transaction.get(
                        usernameReservation.usernameRef
                    );

                    if (
                        document.exists &&
                        document.data().reservationId ===
                            usernameReservation.reservationId
                    ) {
                        transaction.delete(
                            usernameReservation.usernameRef
                        );
                    }
                });
            } catch (cleanupError) {
                console.error(
                    "Username cleanup failed:",
                    cleanupError.message
                );
            }
        }

        await releaseStudentId(studentReservation);

        throw error;
    }
}

async function importStudentAccounts(rows) {
    if (!Array.isArray(rows) || rows.length === 0) {
        throw new Error("The Excel file contains no student records.");
    }

    const errors = [];
    const seenIds = new Set();

    // Validate every row before creating any accounts.
    for (let index = 0; index < rows.length; index++) {
        const row = rows[index];
        const rowNumber = index + 2;

        const fullName = String(row.fullName || "").trim();
        const studentId = String(row.studentId || "")
            .trim()
            .toUpperCase();
        const department = String(row.department || "").trim();
        const year = Number(row.year);

        if (!fullName || !department) {
            errors.push(`Row ${rowNumber}: Name and department are required.`);
            continue;
        }

        if (!/^DBU\d{6}$/.test(studentId)) {
            errors.push(`Row ${rowNumber}: Invalid student ID.`);
            continue;
        }

        if (!Number.isInteger(year) || year < 1) {
            errors.push(`Row ${rowNumber}: Invalid student year.`);
            continue;
        }

        if (seenIds.has(studentId)) {
            errors.push(`Row ${rowNumber}: Duplicate student ID in Excel file.`);
            continue;
        }

        seenIds.add(studentId);

        const registryDoc = await db
            .collection("studentIdRegistry")
            .doc(studentId)
            .get();

        const existingUser = await db
            .collection("users")
            .where("studentId", "==", studentId)
            .limit(1)
            .get();

        if (registryDoc.exists || !existingUser.empty) {
            errors.push(`Row ${rowNumber}: Student ID ${studentId} is already registered.`);
        }
    }

    if (errors.length > 0) {
        return {
            success: false,
            imported: [],
            errors
        };
    }

    // Create accounts only after all rows pass validation.
    const imported = [];
    const creationErrors = [];

    for (let index = 0; index < rows.length; index++) {
        const row = rows[index];

        try {
            const account = await createUserAccount({
                fullName: String(row.fullName).trim(),
                studentId: String(row.studentId).trim().toUpperCase(),
                department: String(row.department).trim(),
                year: Number(row.year),
                role: "STUDENT"
            });

            imported.push({
                row: index + 2,
                ...account
            });
        } catch (error) {
            creationErrors.push({
                row: index + 2,
                message: error.message
            });
        }
    }

    return {
        success: creationErrors.length === 0,
        imported,
        errors: creationErrors
    };
}

async function getManagedUsers() {
    const snapshot = await db.collection("users").get();

    return snapshot.docs
        .map((doc) => {
            const user = doc.data();

            return {
                uid: doc.id,
                username: user.username,
                fullName: user.fullName,
                department: user.department,
                role: user.role,
                studentId: user.studentId || null,
                year: user.year || null,
                accountStatus: user.accountStatus,
                createdAt: user.createdAt
            };
        })
        .filter((user) =>
            ["STUDENT", "MAINTENANCE_STAFF"].includes(user.role)
        );
}
async function updateManagedUserStatus(uid, status, adminUid) {
    if (!["ACTIVE", "DISABLED"].includes(status)) {
        throw new Error("Invalid account status.");
    }

    const userRef = db.collection("users").doc(uid);
    const userDoc = await userRef.get();

    if (!userDoc.exists) {
        throw new Error("Account not found.");
    }

    const user = userDoc.data();

    if (!["STUDENT", "MAINTENANCE_STAFF"].includes(user.role)) {
        throw new Error("This account cannot be managed here.");
    }

    const shouldDisable = status === "DISABLED";

    // Update Firebase Authentication.
    await auth.updateUser(uid, {
        disabled: shouldDisable
    });

    try {
        // Update the Firestore account profile.
        await userRef.update({
            accountStatus: status,
            statusUpdatedAt: Date.now(),
            statusUpdatedBy: adminUid
        });
    } catch (error) {
        // Restore the previous Authentication state if Firestore fails.
        try {
            await auth.updateUser(uid, {
                disabled: user.accountStatus === "DISABLED"
            });
        } catch (rollbackError) {
            console.error("Auth rollback failed:", rollbackError.message);
        }

        throw error;
    }

    return {
        uid,
        accountStatus: status,
        message: `Account ${status.toLowerCase()} successfully.`
    };
}

async function resetManagedUserPassword(uid, adminUid) {
    const userRef = db.collection("users").doc(uid);
    const userDoc = await userRef.get();

    if (!userDoc.exists) {
        throw new Error("Account not found.");
    }

    const user = userDoc.data();

    if (!["STUDENT", "MAINTENANCE_STAFF"].includes(user.role)) {
        throw new Error("This account cannot be managed here.");
    }

    if (user.accountStatus !== "ACTIVE") {
        throw new Error("Only active accounts can have their passwords reset.");
    }

    const temporaryPassword = generateTemporaryPassword();

    await auth.updateUser(uid, {
        password: temporaryPassword
    });

    try {
        await userRef.update({
            mustChangePassword: true,
            passwordResetAt: Date.now(),
            passwordResetBy: adminUid
        });
    } catch (error) {
        throw new Error(
            "Password was changed, but the profile update failed. Contact support."
        );
    }

    return {
        uid,
        username: user.username,
        temporaryPassword,
        message: "Temporary password generated successfully."
    };
}

module.exports = {
    createUserAccount,
    importStudentAccounts,
    getManagedUsers,
    updateManagedUserStatus,
    resetManagedUserPassword
};
