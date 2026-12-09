
package com.dbu.campusmaintenance.domain.repository

import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus

/**
 * Defines the shared data access operations for maintenance requests.
 *
 * Student, Admin, and Maintenance Staff features use this interface
 * instead of depending directly on Firebase implementations.
 */
interface MaintenanceRequestRepository {

    /**
     * Creates a new maintenance request.
     *
     * @param request The maintenance request to create.
     * @return The generated request document ID.
     */
    suspend fun createRequest(request: MaintenanceRequest): String

    /**
     * Retrieves a maintenance request using its ID.
     *
     * @param requestId The unique request ID.
     * @return The request if found, otherwise null.
     */
    suspend fun getRequestById(requestId: String): MaintenanceRequest?

    /**
     * Retrieves all maintenance requests submitted by a student.
     *
     * @param studentUid The student's Firebase user ID.
     * @return A list of the student's requests.
     */
    suspend fun getRequestsByStudent(studentUid: String): List<MaintenanceRequest>

    /**
     * Retrieves all maintenance requests.
     *
     * @return A list of maintenance requests.
     */
    suspend fun getAllRequests(): List<MaintenanceRequest>

    /**
     * Updates the editable information of an existing request.
     *
     * @param request The request containing the updated information.
     */
    suspend fun updateRequest(request: MaintenanceRequest)

    /**
     * Assigns a maintenance request to a staff member.
     *
     * @param requestId The ID of the request.
     * @param staffUid The Firebase user ID of the assigned staff member.
     */
    suspend fun assignRequest(requestId: String, staffUid: String)

    /**
     * Changes the status of a maintenance request.
     *
     * @param requestId The ID of the request.
     * @param status The new request status.
     */
    suspend fun updateRequestStatus(
        requestId: String,
        status: RequestStatus
    )
}
