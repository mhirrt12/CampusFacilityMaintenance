
package com.dbu.campusmaintenance.data.repository

import com.dbu.campusmaintenance.data.remote.FirestoreCollections
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestCategory
import com.dbu.campusmaintenance.domain.model.RequestPriority
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.domain.model.RequestStatusHistory
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserRole
import com.dbu.campusmaintenance.data.remote.BackendNotificationService



class FirebaseMaintenanceRequestRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MaintenanceRequestRepository {

    private val requestsCollection =
        firestore.collection(FirestoreCollections.MAINTENANCE_REQUESTS)

    // CREATE REQUEST
    override suspend fun createRequest(request: MaintenanceRequest): String {
        val document = requestsCollection.document()
        val currentTime = System.currentTimeMillis()

        val newRequest = request.copy(
            id = document.id,
            status = RequestStatus.SUBMITTED,
            assignedStaffUid = null,
            createdAt = currentTime,
            updatedAt = currentTime,
            statusHistory = listOf(
                RequestStatusHistory(
                    status = RequestStatus.SUBMITTED,
                    changedAt = currentTime,
                    changedByUid =
                        FirebaseAuth.getInstance().currentUser?.uid ?: "",
                    note = "Request submitted"
                )
            )
        )

        document.set(newRequest.toMap()).await()

        return document.id
    }

    // REAL-TIME STUDENT REQUEST TRACKING
    override fun observeStudentRequests(
        studentUid: String
    ): Flow<List<MaintenanceRequest>> = callbackFlow {

        if (studentUid.isBlank()) {
            close(IllegalArgumentException("Student UID cannot be empty."))
            return@callbackFlow
        }

        val registration = requestsCollection
            .whereEqualTo("submittedByUid", studentUid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val requests = snapshot.documents.mapNotNull {
                        it.toMaintenanceRequest()
                    }

                    trySend(requests)
                }
            }

        awaitClose {
            registration.remove()
        }
    }

    // GET REQUEST BY ID
    override suspend fun getRequestById(
        requestId: String
    ): MaintenanceRequest? {
        val snapshot = requestsCollection
            .document(requestId)
            .get()
            .await()

        return snapshot.toMaintenanceRequest()
    }

    // GET STUDENT REQUESTS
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

    // GET ALL REQUESTS
    override suspend fun getAllRequests(): List<MaintenanceRequest> {
        val snapshot = requestsCollection.get().await()

        return snapshot.documents.mapNotNull {
            it.toMaintenanceRequest()
        }
    }

    // UPDATE REQUEST DETAILS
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

    // ASSIGN REQUEST TO MAINTENANCE STAFF
    override suspend fun assignRequest(
        requestId: String,
        staffUid: String
    ) {
        require(requestId.isNotBlank()) {
            "Request ID cannot be empty."
        }

        require(staffUid.isNotBlank()) {
            "Staff UID cannot be empty."
        }

        val adminUid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Admin must be signed in.")

        val requestRef = requestsCollection.document(requestId)
        val adminRef = firestore.collection("users").document(adminUid)
        val staffRef = firestore.collection("users").document(staffUid)

        firestore.runTransaction { transaction ->

            // Read all documents before making any writes.
            val requestSnapshot = transaction.get(requestRef)
            val adminSnapshot = transaction.get(adminRef)
            val staffSnapshot = transaction.get(staffRef)

            // Validate administrator.
            check(
                adminSnapshot.exists() &&
                        adminSnapshot.getString("role") == UserRole.ADMIN.name &&
                        adminSnapshot.getString("accountStatus") == AccountStatus.ACTIVE.name
            ) {
                "Only active administrators can assign requests."
            }

            // Validate maintenance staff.
            check(
                staffSnapshot.exists() &&
                        staffSnapshot.getString("role") == UserRole.MAINTENANCE_STAFF.name &&
                        staffSnapshot.getString("accountStatus") == AccountStatus.ACTIVE.name
            ) {
                "Selected user is not an active maintenance staff member."
            }

            // Validate request.
            check(requestSnapshot.exists()) {
                "Maintenance request does not exist."
            }

            check(
                requestSnapshot.getString("status") == RequestStatus.APPROVED.name
            ) {
                "Only approved requests can be assigned."
            }

            check(requestSnapshot.getString("assignedStaffUid").isNullOrBlank()) {
                "This request has already been assigned."
            }

            val currentTime = System.currentTimeMillis()

            // Record assignment and update request status.
            transaction.update(
                requestRef,
                mapOf(
                    "assignedStaffUid" to staffUid,
                    "status" to RequestStatus.ASSIGNED.name,
                    "updatedAt" to currentTime,
                    "statusHistory" to FieldValue.arrayUnion(
                        mapOf(
                            "status" to RequestStatus.ASSIGNED.name,
                            "changedAt" to currentTime,
                            "changedByUid" to adminUid,
                            "note" to "Request assigned to ${staffSnapshot.getString("fullName") ?: staffUid}"
                        )
                    )
                )
            )
        }.await()
        BackendNotificationService().sendMaintenanceEvent(
            requestId,
            "ASSIGNED"
        )
    }
    override fun observeAssignedRequests(
        staffUid: String
    ): Flow<List<MaintenanceRequest>> = callbackFlow {
        val currentUid = FirebaseAuth.getInstance().currentUser?.uid

        if (currentUid == null || currentUid != staffUid) {
            close(IllegalStateException("Unauthorized staff access."))
            return@callbackFlow
        }

        val listener = requestsCollection
            .whereEqualTo("assignedStaffUid", staffUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val requests = snapshot?.documents?.mapNotNull {
                    it.toMaintenanceRequest()
                } ?: emptyList()

                trySend(requests)
            }

        awaitClose { listener.remove() }
    }

    // GET STUDENT REQUESTS PAGE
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

    // GET ALL REQUESTS PAGE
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
    override suspend fun reviewRequest(
        requestId: String,
        status: RequestStatus,
        reason: String
    ) {
        require(requestId.isNotBlank()) { "Request ID is required." }
        require(status == RequestStatus.APPROVED || status == RequestStatus.REJECTED) {
            "Only APPROVED or REJECTED status is allowed."
        }
        require(reason.isNotBlank()) { "A review reason is required." }

        val adminUid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Admin must be signed in.")

        val currentTime = System.currentTimeMillis()

        requestsCollection.document(requestId).update(
            mapOf(
                "status" to status.name,
                "updatedAt" to currentTime,
                "statusHistory" to FieldValue.arrayUnion(
                    mapOf(
                        "status" to status.name,
                        "changedAt" to currentTime,
                        "changedByUid" to adminUid,
                        "note" to reason.trim()
                    )
                )
            )
        ).await()
        BackendNotificationService().sendMaintenanceEvent(
            requestId,
            status.name
        )
    }

    override suspend fun verifyCompletedWork(
        requestId: String,
        approved: Boolean,
        reason: String
    ) {
        require(requestId.isNotBlank()) {
            "Request ID cannot be empty."
        }

        require(reason.isNotBlank()) {
            "Verification reason is required."
        }
        val adminUid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Admin must be logged in.")

        val requestRef = requestsCollection.document(requestId)
        val adminRef = firestore.collection("users").document(adminUid)

        firestore.runTransaction { transaction ->
            val requestSnapshot = transaction.get(requestRef)
            val adminSnapshot = transaction.get(adminRef)

            check(adminSnapshot.exists()) {
                "Admin account not found."
            }

            check(adminSnapshot.getString("role") == "ADMIN") {
                "Only admins can verify completed work."
            }

            check(adminSnapshot.getString("accountStatus") == "ACTIVE") {
                "Admin account is not active."
            }

            check(requestSnapshot.exists()) {
                "Maintenance request not found."
            }

            check(
                requestSnapshot.getString("status") ==
                        RequestStatus.PENDING_VERIFICATION.name
            ) {
                "This request is not awaiting verification."
            }

            val newStatus = if (approved) {
                RequestStatus.COMPLETED
            } else {
                RequestStatus.IN_PROGRESS
            }

            val currentTime = System.currentTimeMillis()

            val historyEntry = mapOf(
                "status" to newStatus.name,
                "changedAt" to currentTime,
                "changedByUid" to adminUid,
                "note" to reason.trim()
            )

            transaction.update(
                requestRef,
                mapOf(
                    "status" to newStatus.name,
                    "updatedAt" to currentTime,
                    "statusHistory" to FieldValue.arrayUnion(historyEntry)
                )
            )
        }.await()
        if (approved) {
            BackendNotificationService().sendMaintenanceEvent(
                requestId,
                "COMPLETED"
            )
        }
    }
    // UPDATE REQUEST STATUS AND RECORD HISTORY
    override suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus
    ) {
        val currentTime = System.currentTimeMillis()

        requestsCollection.document(requestId)
            .update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to currentTime,
                    "statusHistory" to FieldValue.arrayUnion(
                        mapOf(
                            "status" to status.name,
                            "changedAt" to currentTime,
                            "changedByUid" to
                                    (FirebaseAuth.getInstance().currentUser?.uid ?: ""),
                            "note" to "Status updated to ${status.name}"
                        )
                    )
                )
            )
            .await()
    }
    // START ASSIGNED MAINTENANCE WORK
    override suspend fun startAssignedWork(requestId: String) {
        require(requestId.isNotBlank()) {
            "Request ID cannot be empty."
        }

        val staffUid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Staff must be signed in.")

        val requestRef = requestsCollection.document(requestId)
        val staffRef = firestore.collection("users").document(staffUid)

        firestore.runTransaction { transaction ->

            val requestSnapshot = transaction.get(requestRef)
            val staffSnapshot = transaction.get(staffRef)

            check(
                staffSnapshot.exists() &&
                        staffSnapshot.getString("role") == UserRole.MAINTENANCE_STAFF.name &&
                        staffSnapshot.getString("accountStatus") == AccountStatus.ACTIVE.name
            ) {
                "Only active maintenance staff can start work."
            }

            check(requestSnapshot.exists()) {
                "Maintenance request does not exist."
            }

            check(
                requestSnapshot.getString("assignedStaffUid") == staffUid
            ) {
                "You are not assigned to this request."
            }

            check(
                requestSnapshot.getString("status") == RequestStatus.ASSIGNED.name
            ) {
                "Only assigned requests can be started."
            }

            val currentTime = System.currentTimeMillis()

            transaction.update(
                requestRef,
                mapOf(
                    "status" to RequestStatus.IN_PROGRESS.name,
                    "updatedAt" to currentTime,
                    "statusHistory" to FieldValue.arrayUnion(
                        mapOf(
                            "status" to RequestStatus.IN_PROGRESS.name,
                            "changedAt" to currentTime,
                            "changedByUid" to staffUid,
                            "note" to "Maintenance work started."
                        )
                    )
                )
            )
        }.await()
    }

    // SUBMIT COMPLETED WORK FOR ADMIN VERIFICATION
    override suspend fun submitWorkForVerification(
        requestId: String,
        notes: String,
        completionPhotoUrls: List<String>
    ) {
        require(requestId.isNotBlank()) {
            "Request ID cannot be empty."
        }

        require(notes.isNotBlank()) {
            "Please provide maintenance notes."
        }

        require(completionPhotoUrls.isNotEmpty()) {
            "Please upload at least one completion photo."
        }

        require(completionPhotoUrls.size <= 5) {
            "You can upload a maximum of 5 completion photos."
        }

        val staffUid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Staff must be signed in.")

        val requestRef = requestsCollection.document(requestId)
        val staffRef = firestore.collection("users").document(staffUid)

        firestore.runTransaction { transaction ->

            val requestSnapshot = transaction.get(requestRef)
            val staffSnapshot = transaction.get(staffRef)

            check(
                staffSnapshot.exists() &&
                        staffSnapshot.getString("role") == UserRole.MAINTENANCE_STAFF.name &&
                        staffSnapshot.getString("accountStatus") == AccountStatus.ACTIVE.name
            ) {
                "Only active maintenance staff can submit completed work."
            }

            check(requestSnapshot.exists()) {
                "Maintenance request does not exist."
            }

            check(requestSnapshot.getString("assignedStaffUid") == staffUid) {
                "You are not assigned to this request."
            }

            check(
                requestSnapshot.getString("status") == RequestStatus.IN_PROGRESS.name
            ) {
                "Only work in progress can be submitted for verification."
            }

            val currentTime = System.currentTimeMillis()

            transaction.update(
                requestRef,
                mapOf(
                    "status" to RequestStatus.PENDING_VERIFICATION.name,
                    "resolutionNotes" to notes.trim(),
                    "completionPhotoUrls" to completionPhotoUrls,
                    "updatedAt" to currentTime,
                    "statusHistory" to FieldValue.arrayUnion(
                        mapOf(
                            "status" to RequestStatus.PENDING_VERIFICATION.name,
                            "changedAt" to currentTime,
                            "changedByUid" to staffUid,
                            "note" to "Work submitted for admin verification."
                        )
                    )
                )
            )
        }.await()
    }


    // CONVERT REQUEST TO FIRESTORE MAP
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
            "updatedAt" to updatedAt,

            "statusHistory" to statusHistory.map {
                mapOf(
                    "status" to it.status.name,
                    "changedAt" to it.changedAt,
                    "changedByUid" to it.changedByUid,
                    "note" to it.note
                )
            },

            "resolutionNotes" to resolutionNotes,
            "completionPhotoUrls" to completionPhotoUrls
        )
    }

    // CONVERT FIRESTORE DOCUMENT TO REQUEST
    private fun DocumentSnapshot.toMaintenanceRequest(): MaintenanceRequest? {
        if (!exists()) return null

        return MaintenanceRequest(
            id = getString("id") ?: id,
            submittedByUid = getString("submittedByUid") ?: "",
            title = getString("title") ?: "",
            description = getString("description") ?: "",

            category = getString("category")?.let { value ->
                RequestCategory.values().firstOrNull {
                    it.name == value
                }
            } ?: RequestCategory.OTHER,

            location = getString("location") ?: "",

            status = getString("status")?.let { value ->
                RequestStatus.values().firstOrNull {
                    it.name == value
                }
            } ?: RequestStatus.SUBMITTED,

            priority = getString("priority")?.let { value ->
                RequestPriority.values().firstOrNull {
                    it.name == value
                }
            } ?: RequestPriority.MEDIUM,

            assignedStaffUid = getString("assignedStaffUid"),

            imageUrls = (get("imageUrls") as? List<*>)
                ?.filterIsInstance<String>()
                ?: emptyList(),

            createdAt = getLong("createdAt") ?: 0L,
            updatedAt = getLong("updatedAt") ?: 0L,

            statusHistory = (get("statusHistory") as? List<*>)
                ?.mapNotNull { item ->
                    val data = item as? Map<*, *>
                        ?: return@mapNotNull null

                    val statusName = data["status"] as? String
                        ?: return@mapNotNull null

                    val historyStatus =
                        RequestStatus.values().firstOrNull {
                            it.name == statusName
                        } ?: return@mapNotNull null

                    RequestStatusHistory(
                        status = historyStatus,
                        changedAt =
                            (data["changedAt"] as? Number)?.toLong() ?: 0L,
                        changedByUid =
                            data["changedByUid"] as? String ?: "",
                        note = data["note"] as? String ?: ""
                    )
                } ?: emptyList(),

            resolutionNotes = getString("resolutionNotes"),

            completionPhotoUrls =
                (get("completionPhotoUrls") as? List<*>)
                    ?.filterIsInstance<String>()
                    ?: emptyList()
        )
    }
}
