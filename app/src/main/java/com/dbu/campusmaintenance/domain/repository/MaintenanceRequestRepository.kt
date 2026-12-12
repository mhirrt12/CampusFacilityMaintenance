
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus
import kotlinx.coroutines.flow.Flow

interface MaintenanceRequestRepository {

    suspend fun createRequest(request: MaintenanceRequest): String

    suspend fun getRequestById(requestId: String): MaintenanceRequest?
    suspend fun startAssignedWork(requestId: String)

    suspend fun getRequestsByStudent(
        studentUid: String
    ): List<MaintenanceRequest>
    suspend fun submitWorkForVerification(
        requestId: String,
        notes: String,
        completionPhotoUrls: List<String>
    )
    suspend fun getAllRequests(): List<MaintenanceRequest>
    suspend fun reviewRequest(
        requestId: String,
        status: RequestStatus,
        reason: String
    )
    suspend fun verifyCompletedWork(
        requestId: String,
        approved: Boolean,
        reason: String
    )
    fun observeAssignedRequests(
        staffUid: String
    ): Flow<List<MaintenanceRequest>>
    // Real-time student request tracking
    fun observeStudentRequests(
        studentUid: String
    ): Flow<List<MaintenanceRequest>>

    suspend fun getStudentRequestsPage(
        studentUid: String,
        pageSize: Int = 20,
        lastRequestId: String? = null
    ): List<MaintenanceRequest>

    suspend fun getRequestsPage(
        pageSize: Int = 20,
        lastRequestId: String? = null
    ): List<MaintenanceRequest>

    suspend fun updateRequest(request: MaintenanceRequest)

    suspend fun assignRequest(
        requestId: String,
        staffUid: String
    )

    suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus
    )
}
