
package com.dbu.campusmaintenance.domain.model

data class MaintenanceFeedback(
    val requestId: String = "",
    val studentUid: String = "",
    val staffUid: String = "",
    val rating: Int = 0,
    val comment: String = "",
    val createdAt: Long = 0L
)
