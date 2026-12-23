package com.dbu.campusmaintenance.domain.model

data class StaffPerformanceReport(
    val staffUid: String = "",
    val staffName: String = "",
    val averageRating: Double = 0.0,
    val totalReviews: Int = 0,
    val feedback: List<MaintenanceFeedback> = emptyList()
)