
package com.dbu.campusmaintenance.domain.model

/**
 * Categories of maintenance problems students can report.
 */
enum class RequestCategory {
    ELECTRICAL,
    PLUMBING,
    FURNITURE,
    CLEANING,
    INTERNET,
    OTHER
}

/**
 * Current stage of a maintenance request.
 */
enum class RequestStatus {
    SUBMITTED,
    APPROVED,
    ASSIGNED,
    IN_PROGRESS,
    PENDING_VERIFICATION,
    COMPLETED,
    REJECTED,
    CANCELLED
}

/**
 * Urgency level of a maintenance request.
 */
enum class RequestPriority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}
