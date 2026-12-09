
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.domain.model.Notification

interface NotificationRepository {

    suspend fun createNotification(notification: Notification): String

    suspend fun getNotificationsByUser(userUid: String): List<Notification>

    suspend fun markAsRead(notificationId: String)

    suspend fun markAllAsRead(userUid: String)
}
