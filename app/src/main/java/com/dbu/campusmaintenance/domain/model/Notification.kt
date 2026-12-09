
package com.dbu.campusmaintenance.domain.model

data class Notification(
    val id: String = "",
    val recipientUid: String = "",
    val title: String = "",
    val message: String = "",
    val relatedRequestId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = 0L
)
