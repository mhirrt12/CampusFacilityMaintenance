package com.dbu.campusmaintenance.domain.model

data class MaintenanceRequest(
    val id: String = "",
    val submittedByUid: String = "",
    val title: String = "",
    val description: String = "",
    val category: RequestCategory = RequestCategory.OTHER,
    val location: String = "",
    val status: RequestStatus = RequestStatus.SUBMITTED,
    val priority: RequestPriority = RequestPriority.MEDIUM,
    val assignedStaffUid: String? = null,
    val imageUrls: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,

    // Tracking information
    val statusHistory: List<RequestStatusHistory> = emptyList(),
    val resolutionNotes: String? = null,
    val completionPhotoUrls: List<String> = emptyList()
)