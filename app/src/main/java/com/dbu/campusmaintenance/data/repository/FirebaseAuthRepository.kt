
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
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

        val result = firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()

        return result.user?.uid
            ?: throw Exception("Login failed")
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
