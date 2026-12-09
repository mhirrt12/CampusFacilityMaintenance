
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.remote.FirestoreCollections
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestCategory
import com.dbu.campusmaintenance.domain.model.RequestPriority
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseMaintenanceRequestRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MaintenanceRequestRepository {

    private val requestsCollection =
        firestore.collection(FirestoreCollections.MAINTENANCE_REQUESTS)

    override suspend fun createRequest(request: MaintenanceRequest): String {
        val document = requestsCollection.document()
        val currentTime = System.currentTimeMillis()

        val newRequest = request.copy(
            id = document.id,
            status = RequestStatus.SUBMITTED,
            assignedStaffUid = null,
            createdAt = currentTime,
            updatedAt = currentTime
        )

        document.set(newRequest.toMap()).await()
        return document.id
    }

    override suspend fun getRequestById(
        requestId: String
    ): MaintenanceRequest? {
        val snapshot = requestsCollection.document(requestId).get().await()
        return snapshot.toMaintenanceRequest()
    }

    override suspend fun getRequestsByStudent(
        studentUid: String
    ): List<MaintenanceRequest> {
        val snapshot = requestsCollection
            .whereEqualTo("submittedByUid", studentUid)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            it.toMaintenanceRequest()
        }
    }

    override suspend fun getAllRequests(): List<MaintenanceRequest> {
        val snapshot = requestsCollection.get().await()

        return snapshot.documents.mapNotNull {
            it.toMaintenanceRequest()
        }
    }

    override suspend fun updateRequest(request: MaintenanceRequest) {
        require(request.id.isNotBlank()) {
            "Request ID cannot be empty."
        }

        requestsCollection.document(request.id)
            .update(
                mapOf(
                    "title" to request.title,
                    "description" to request.description,
                    "category" to request.category.name,
                    "location" to request.location,
                    "priority" to request.priority.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    override suspend fun assignRequest(
        requestId: String,
        staffUid: String
    ) {
        requestsCollection.document(requestId)
            .update(
                mapOf(
                    "assignedStaffUid" to staffUid,
                    "status" to RequestStatus.ASSIGNED.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    override suspend fun getStudentRequestsPage(
        studentUid: String,
        pageSize: Int,
        lastRequestId: String?
    ): List<MaintenanceRequest> {
        var query = requestsCollection
            .whereEqualTo("submittedByUid", studentUid)
            .orderBy("createdAt")
            .limit(pageSize.toLong())

        if (lastRequestId != null) {
            val lastDocument = requestsCollection
                .document(lastRequestId)
                .get()
                .await()

            if (lastDocument.exists()) {
                query = query.startAfter(lastDocument)
            }
        }

        return query.get().await().documents.mapNotNull {
            it.toMaintenanceRequest()
        }
    }

    override suspend fun getRequestsPage(
        pageSize: Int,
        lastRequestId: String?
    ): List<MaintenanceRequest> {
        var query = requestsCollection
            .orderBy("createdAt")
            .limit(pageSize.toLong())

        if (lastRequestId != null) {
            val lastDocument = requestsCollection
                .document(lastRequestId)
                .get()
                .await()

            if (lastDocument.exists()) {
                query = query.startAfter(lastDocument)
            }
        }

        return query.get().await().documents.mapNotNull {
            it.toMaintenanceRequest()
        }
    }

    override suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus
    ) {
        requestsCollection.document(requestId)
            .update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .await()
    }

    private fun MaintenanceRequest.toMap(): Map<String, Any?> {
        return mapOf(
            "id" to id,
            "submittedByUid" to submittedByUid,
            "title" to title,
            "description" to description,
            "category" to category.name,
            "location" to location,
            "status" to status.name,
            "priority" to priority.name,
            "assignedStaffUid" to assignedStaffUid,
            "imageUrls" to imageUrls,
            "createdAt" to createdAt,
            "updatedAt" to updatedAt
        )
    }

    private fun DocumentSnapshot.toMaintenanceRequest(): MaintenanceRequest? {
        if (!exists()) return null

        return MaintenanceRequest(
            id = getString("id") ?: id,
            submittedByUid = getString("submittedByUid") ?: "",
            title = getString("title") ?: "",
            description = getString("description") ?: "",

            category = getString("category")?.let { value ->
                RequestCategory.values().firstOrNull { it.name == value }
            } ?: RequestCategory.OTHER,

            location = getString("location") ?: "",

            status = getString("status")?.let { value ->
                RequestStatus.values().firstOrNull { it.name == value }
            } ?: RequestStatus.SUBMITTED,

            priority = getString("priority")?.let { value ->
                RequestPriority.values().firstOrNull { it.name == value }
            } ?: RequestPriority.MEDIUM,

            assignedStaffUid = getString("assignedStaffUid"),

            imageUrls = (get("imageUrls") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList(),

            createdAt = getLong("createdAt") ?: 0L,
            updatedAt = getLong("updatedAt") ?: 0L
        )
    }
}
