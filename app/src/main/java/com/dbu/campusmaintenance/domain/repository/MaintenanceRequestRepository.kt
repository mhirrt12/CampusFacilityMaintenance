
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.domain.model.MaintenanceRequest

interface MaintenanceRequestRepository {

    suspend fun createRequest(request: MaintenanceRequest): String

    suspend fun getRequestById(requestId: String): MaintenanceRequest?

    suspend fun getRequestsByStudent(studentUid: String): List<MaintenanceRequest>

    suspend fun getAllRequests(): List<MaintenanceRequest>

    suspend fun updateRequest(request: MaintenanceRequest)

    suspend fun assignRequest(requestId: String, staffUid: String)

    suspend fun updateRequestStatus(
        requestId: String,
        status: com.dbu.campusmaintenance.domain.model.RequestStatus
    )
}
