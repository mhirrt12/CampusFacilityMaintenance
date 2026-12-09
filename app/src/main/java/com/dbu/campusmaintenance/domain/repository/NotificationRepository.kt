
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.domain.model.Notification

/**
 * Defines the shared data access operations for user notifications.
 *
 * Different application features use this interface to create,
 * retrieve, and manage notifications without depending directly
 * on Firebase implementations.
 */
interface NotificationRepository {

    /**
     * Creates a notification for a user.
     *
     * @param notification The notification to create.
     * @return The generated notification document ID.
     */
    suspend fun createNotification(notification: Notification): String

    /**
     * Retrieves notifications belonging to a specific user.
     *
     * @param userUid The recipient's Firebase user ID.
     * @return A list of the user's notifications.
     */
    suspend fun getNotificationsByUser(userUid: String): List<Notification>

    /**
     * Marks a notification as read.
     *
     * @param notificationId The notification document ID.
     */
    suspend fun markAsRead(notificationId: String)

    /**
     * Marks all unread notifications belonging to a user as read.
     *
     * @param userUid The recipient's Firebase user ID.
     */
    suspend fun markAllAsRead(userUid: String)
}
