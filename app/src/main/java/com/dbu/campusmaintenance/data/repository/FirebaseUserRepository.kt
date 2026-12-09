
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.model.UserRole
import com.dbu.campusmaintenance.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseUserRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) : UserRepository {

    override suspend fun getUserProfile(uid: String): UserProfile? {
        val document = firestore
            .collection("users")
            .document(uid)
            .get()
            .await()

        if (!document.exists()) return null

        return UserProfile(
            uid = uid,
            studentId = document.getString("studentId"),
            username = document.getString("username") ?: "",
            fullName = document.getString("fullName") ?: "",
            department = document.getString("department") ?: "",
            year = document.getLong("year")?.toInt(),
            role = UserRole.valueOf(
                document.getString("role") ?: "STUDENT"
            ),
            accountStatus = AccountStatus.valueOf(
                document.getString("accountStatus")
                    ?: "PENDING_ACTIVATION"
            ),
            mustChangePassword =
                document.getBoolean("mustChangePassword") ?: true,
            createdAt = document.getLong("createdAt") ?: 0L
        )
    }

    override suspend fun completeFirstLogin(uid: String) {
        firestore.collection("users")
            .document(uid)
            .update(
                mapOf(
                    "mustChangePassword" to false,
                    "accountStatus" to "ACTIVE"
                )
            )
            .await()
    }

}
