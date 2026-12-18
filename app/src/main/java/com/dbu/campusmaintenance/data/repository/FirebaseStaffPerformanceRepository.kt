
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.model.UserRole
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
import com.dbu.campusmaintenance.domain.model.StaffPerformanceReport
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseStaffPerformanceRepository(
    private val firestore: FirebaseFirestore =
        FirebaseFirestore.getInstance()
) {

    suspend fun getStaffPerformanceReports():
            List<StaffPerformanceReport> {

        // 1. Retrieve all maintenance staff, including disabled accounts.
        val staffSnapshot = firestore.collection("users")
            .whereEqualTo("role", UserRole.MAINTENANCE_STAFF.name)
            .get()
            .await()

        val staffMembers = staffSnapshot.documents.map { document ->
            UserProfile(
                uid = document.id,
                username = document.getString("username") ?: "",
                fullName = document.getString("fullName") ?: "",
                department = document.getString("department") ?: "",
                role = UserRole.MAINTENANCE_STAFF
            )
        }

        // 2. Retrieve all submitted student feedback.
        val feedbackSnapshot = firestore
            .collection("maintenanceFeedback")
            .get()
            .await()

        val allFeedback = feedbackSnapshot.documents.map { document ->
            MaintenanceFeedback(
                requestId = document.getString("requestId") ?: document.id,
                studentUid = document.getString("studentUid") ?: "",
                staffUid = document.getString("staffUid") ?: "",
                rating = (document.getLong("rating") ?: 0L).toInt(),
                comment = document.getString("comment") ?: "",
                createdAt = document.getLong("createdAt") ?: 0L
            )
        }

        // 3. Create a performance report for every staff member.
        return staffMembers.map { staff ->

            val staffFeedback = allFeedback.filter {
                it.staffUid == staff.uid
            }

            val averageRating = if (staffFeedback.isNotEmpty()) {
                staffFeedback.map { it.rating }.average()
            } else {
                0.0
            }

            StaffPerformanceReport(
                staffUid = staff.uid,
                staffName = staff.fullName,
                averageRating = averageRating,
                totalReviews = staffFeedback.size,
                feedback = staffFeedback.sortedByDescending {
                    it.createdAt
                }
            )
        }.sortedByDescending { it.averageRating }
    }
}
