
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminDashboardUiState(
    val total: Int = 0,
    val pending: Int = 0,
    val approved: Int = 0,
    val assigned: Int = 0,
    val inProgress: Int = 0,
    val resolved: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class AdminDashboardViewModel(
    private val repository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminDashboardUiState())
    val uiState: StateFlow<AdminDashboardUiState> = _uiState.asStateFlow()

    fun loadDashboard() {
        viewModelScope.launch {
            try {
                val requests = repository.getAllRequests()

                _uiState.value = AdminDashboardUiState(
                    total = requests.size,
                    pending = requests.count { it.status == com.dbu.campusmaintenance.domain.model.RequestStatus.SUBMITTED },
                    approved = requests.count { it.status == com.dbu.campusmaintenance.domain.model.RequestStatus.APPROVED },
                    assigned = requests.count { it.status == com.dbu.campusmaintenance.domain.model.RequestStatus.ASSIGNED },
                    inProgress = requests.count { it.status == com.dbu.campusmaintenance.domain.model.RequestStatus.IN_PROGRESS },
                    resolved = requests.count { it.status == com.dbu.campusmaintenance.domain.model.RequestStatus.COMPLETED },
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = AdminDashboardUiState(
                    isLoading = false,
                    error = e.message
                )
            }
        }
    }
}
