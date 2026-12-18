
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.remote.FirestoreCollections
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseMaintenanceFeedbackRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth =
        FirebaseAuth.getInstance()
) {

    private val feedbackCollection =
        firestore.collection(FirestoreCollections.MAINTENANCE_FEEDBACK)

    private val requestsCollection =
        firestore.collection(FirestoreCollections.MAINTENANCE_REQUESTS)

    /**
     * Submit feedback for a completed maintenance request.
     * One feedback document is allowed per request.
     */
    suspend fun submitFeedback(
        requestId: String,
        rating: Int,
        comment: String
    ): Result<Unit> {

        return try {
            require(requestId.isNotBlank()) {
                "Request ID is required."
            }

            require(rating in 1..5) {
                "Rating must be between 1 and 5 stars."
            }

            val studentUid = auth.currentUser?.uid
                ?: throw IllegalStateException(
                    "Please sign in before submitting feedback."
                )

            val requestRef =
                requestsCollection.document(requestId)

            // The request ID is also the feedback document ID.
            val feedbackRef =
                feedbackCollection.document(requestId)

            val currentTime = System.currentTimeMillis()

            firestore.runTransaction { transaction ->

                // Read both documents before writing.
                val requestSnapshot =
                    transaction.get(requestRef)

                val existingFeedback =
                    transaction.get(feedbackRef)

                check(requestSnapshot.exists()) {
                    "Maintenance request was not found."
                }

                check(
                    requestSnapshot.getString("submittedByUid") ==
                            studentUid
                ) {
                    "You are not authorized to rate this request."
                }

                check(
                    requestSnapshot.getString("status") ==
                            RequestStatus.COMPLETED.name
                ) {
                    "You can only rate completed maintenance work."
                }

                val staffUid =
                    requestSnapshot.getString("assignedStaffUid")

                check(!staffUid.isNullOrBlank()) {
                    "No maintenance staff is assigned to this request."
                }

                check(!existingFeedback.exists()) {
                    "You have already submitted feedback for this request."
                }

                val feedback = mapOf(
                    "requestId" to requestId,
                    "studentUid" to studentUid,
                    "staffUid" to staffUid,
                    "rating" to rating,
                    "comment" to comment.trim(),
                    "createdAt" to currentTime
                )

                transaction.set(feedbackRef, feedback)

            }.await()

            Result.success(Unit)

        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }

    /**
     * Check whether the signed-in student has already submitted feedback.
     */
    suspend fun getFeedbackForRequest(
        requestId: String
    ): MaintenanceFeedback? {

        require(requestId.isNotBlank()) {
            "Request ID is required."
        }

        val studentUid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in.")

        val snapshot = feedbackCollection
            .document(requestId)
            .get()
            .await()

        if (!snapshot.exists()) return null

        // Only return feedback belonging to the signed-in student.
        if (snapshot.getString("studentUid") != studentUid) {
            throw SecurityException("Unauthorized feedback access.")
        }

        return MaintenanceFeedback(
            requestId = snapshot.getString("requestId") ?: requestId,
            studentUid = studentUid,
            staffUid = snapshot.getString("staffUid") ?: "",
            rating = (snapshot.getLong("rating") ?: 0L).toInt(),
            comment = snapshot.getString("comment") ?: "",
            createdAt = snapshot.getLong("createdAt") ?: 0L
        )
    }

    /**
     * Retrieve feedback belonging only to the signed-in maintenance staff member.
     */
    suspend fun getFeedbackForStaff(): List<MaintenanceFeedback> {

        val staffUid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in.")

        val snapshot = feedbackCollection
            .whereEqualTo("staffUid", staffUid)
            .get()
            .await()

        return snapshot.documents.mapNotNull { document ->

            val documentStaffUid =
                document.getString("staffUid") ?: return@mapNotNull null

            // Extra ownership check before returning feedback.
            if (documentStaffUid != staffUid) {
                return@mapNotNull null
            }

            MaintenanceFeedback(
                requestId = document.getString("requestId") ?: document.id,
                studentUid = document.getString("studentUid") ?: "",
                staffUid = documentStaffUid,
                rating = (document.getLong("rating") ?: 0L).toInt(),
                comment = document.getString("comment") ?: "",
                createdAt = document.getLong("createdAt") ?: 0L
            )
        }.sortedByDescending { it.createdAt }
    }

}
