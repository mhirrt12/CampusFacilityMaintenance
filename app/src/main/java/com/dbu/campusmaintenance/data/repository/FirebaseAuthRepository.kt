
package com.dbu.campusmaintenance.data.repository

import android.util.Log
import com.dbu.campusmaintenance.data.remote.BackendNotificationService
import com.dbu.campusmaintenance.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepository(
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {

    override suspend fun login(
        username: String,
        password: String
    ): String {
        val normalizedUsername = username.trim().uppercase()

        require(normalizedUsername.matches(Regex("^DBU[0-9]{8}$"))) {
            "Invalid username format"
        }

        require(password.isNotBlank()) {
            "Password cannot be empty"
        }

        val email = "${normalizedUsername.lowercase()}@campusmaintenance.local"

        // Authenticate the user first.
        val result = firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()

        val uid = result.user?.uid
            ?: throw Exception("Login failed")

        // Register the FCM token separately.
        // A notification registration failure must not block login.
        try {
            val fcmToken = FirebaseMessaging.getInstance()
                .token
                .await()

            BackendNotificationService()
                .registerDeviceToken(fcmToken)

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "FirebaseAuthRepository",
                "FCM token registration failed",
                e
            )
        }

        return uid
    }

    override fun logout() {
        firebaseAuth.signOut()
    }

    override suspend fun changePassword(newPassword: String) {
        require(newPassword.length >= 8) {
            "Password must contain at least 8 characters"
        }

        val user = firebaseAuth.currentUser
            ?: throw Exception("Please log in first")

        user.updatePassword(newPassword).await()
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }
}
