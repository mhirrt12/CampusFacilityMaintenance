
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.data.model.UserProfile

interface UserRepository {
    suspend fun getUserProfile(uid: String): UserProfile?
    suspend fun completeFirstLogin(uid: String)
    suspend fun getActiveMaintenanceStaff(): List<UserProfile>
}
