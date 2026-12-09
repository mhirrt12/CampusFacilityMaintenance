package com.dbu.campusmaintenance.data.model


enum class UserRole {
    ADMIN,
    STUDENT,
    MAINTENANCE_STAFF
}

enum class AccountStatus {
    PENDING_ACTIVATION,
    ACTIVE,
    DISABLED
}

data class UserProfile(
    val uid: String = "",
    val studentId: String? = null,
    val username: String = "",
    val fullName: String = "",
    val department: String = "",
    val year: Int? = null,
    val role: UserRole = UserRole.STUDENT,
    val accountStatus: AccountStatus = AccountStatus.PENDING_ACTIVATION,
    val mustChangePassword: Boolean = true,
    val createdAt: Long = 0L
)
