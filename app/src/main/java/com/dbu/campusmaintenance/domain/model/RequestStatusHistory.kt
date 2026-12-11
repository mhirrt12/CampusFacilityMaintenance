package com.dbu.campusmaintenance.domain.model

data class RequestStatusHistory(
    val status: RequestStatus = RequestStatus.SUBMITTED,
    val changedAt: Long = 0L,
    val changedByUid: String = "",
    val note: String = ""
)