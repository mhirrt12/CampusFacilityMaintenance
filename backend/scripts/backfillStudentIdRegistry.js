
const { db } = require("../src/config/firebase");

async function backfillStudentIdRegistry() {
    const applyChanges = process.argv.includes("--apply");

    console.log(
        applyChanges
            ? "APPLY MODE: Registry changes will be saved."
            : "DRY-RUN MODE: No changes will be saved."
    );

    const studentsSnapshot = await db
        .collection("users")
        .where("role", "==", "STUDENT")
        .get();

    const students = studentsSnapshot.docs
        .map((doc) => ({
            uid: doc.id,
            studentId: doc.data().studentId?.trim()
        }))
        .filter((student) => student.studentId);

    const seenIds = new Map();

    for (const student of students) {
        if (seenIds.has(student.studentId)) {
            throw new Error(
                "Duplicate student IDs found. Backfill stopped."
            );
        }

        seenIds.set(student.studentId, student.uid);
    }

    let added = 0;
    let alreadyRegistered = 0;

    for (const student of students) {
        const registryRef = db
            .collection("studentIdRegistry")
            .doc(student.studentId);

        const result = await db.runTransaction(async (transaction) => {
            const existing = await transaction.get(registryRef);

            if (existing.exists) {
                if (existing.data().uid !== student.uid) {
                    throw new Error(
                        "A student ID is registered to another account. Backfill stopped."
                    );
                }

                return "EXISTS";
            }

            if (applyChanges) {
                transaction.create(registryRef, {
                    studentId: student.studentId,
                    uid: student.uid,
                    reservationId: null,
                    createdAt: Date.now()
                });
            }

            return "ADDED";
        });

        if (result === "EXISTS") {
            alreadyRegistered++;
        } else {
            added++;
        }
    }

    console.log("Backfill check completed.");
    console.log(`Student accounts found: ${students.length}`);
    console.log(`New registry entries: ${added}`);
    console.log(`Already registered: ${alreadyRegistered}`);
    console.log(`Changes saved: ${applyChanges}`);
}

backfillStudentIdRegistry().catch((error) => {
    console.error("Backfill failed:", error.message);
    process.exitCode = 1;
});
