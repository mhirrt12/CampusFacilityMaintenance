
package com.dbu.campusmaintenance.domain.repository

interface AuthRepository {
    suspend fun login(username: String, password: String): String
    suspend fun changePassword(newPassword: String)
    fun logout()
    fun getCurrentUserId(): String?
}
