
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.remote.FirestoreCollections
import com.dbu.campusmaintenance.domain.model.Notification
import com.dbu.campusmaintenance.domain.repository.NotificationRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseNotificationRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) : NotificationRepository {

    private val collection
        get() = firestore.collection(
            FirestoreCollections.NOTIFICATIONS
        )

    override suspend fun createNotification(
        notification: Notification
    ): String {
        val document = collection.document()

        document.set(
            mapOf(
                "id" to document.id,
                "recipientUid" to notification.recipientUid,
                "title" to notification.title,
                "message" to notification.message,
                "relatedRequestId" to notification.relatedRequestId,
                "isRead" to false,
                "createdAt" to System.currentTimeMillis()
            )
        ).await()

        return document.id
    }

    override suspend fun getNotificationsByUser(
        userUid: String
    ): List<Notification> {
        val snapshot = collection
            .whereEqualTo("recipientUid", userUid)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->
            Notification(
                id = document.id,
                recipientUid = document.getString("recipientUid") ?: "",
                title = document.getString("title") ?: "",
                message = document.getString("message") ?: "",
                relatedRequestId = document.getString("relatedRequestId"),
                isRead = document.getBoolean("isRead") ?: false,
                createdAt = document.getLong("createdAt") ?: 0L
            )
        }
    }

    override suspend fun markAsRead(notificationId: String) {
        collection.document(notificationId)
            .update("isRead", true)
            .await()
    }

    override suspend fun markAllAsRead(userUid: String) {
        val snapshot = collection
            .whereEqualTo("recipientUid", userUid)
            .whereEqualTo("isRead", false)
            .get()
            .await()

        val batch = firestore.batch()

        snapshot.documents.forEach { document ->
            batch.update(document.reference, "isRead", true)
        }

        batch.commit().await()
    }
}
