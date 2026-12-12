package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StaffDashboardViewModel(
    private val repository: MaintenanceRequestRepository
) : ViewModel() {

    private val _requests =
        MutableStateFlow<List<MaintenanceRequest>>(emptyList())

    val requests: StateFlow<List<MaintenanceRequest>> =
        _requests.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun loadAssignedRequests(staffUid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            repository.observeAssignedRequests(staffUid)
                .collect { assignedRequests ->
                    _requests.value = assignedRequests
                    _isLoading.value = false
                }
        }
    }
}