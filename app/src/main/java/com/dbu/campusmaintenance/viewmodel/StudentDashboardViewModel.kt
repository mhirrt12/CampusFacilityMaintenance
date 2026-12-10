
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StudentDashboardUiState(
    val isLoading: Boolean = false,
    val requests: List<MaintenanceRequest> = emptyList(),
    val totalRequests: Int = 0,
    val pendingRequests: Int = 0,
    val resolvedRequests: Int = 0,
    val error: String? = null
)

class StudentDashboardViewModel(
    private val requestRepository: FirebaseMaintenanceRequestRepository =
        FirebaseMaintenanceRequestRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentDashboardUiState())
    val uiState: StateFlow<StudentDashboardUiState> =
        _uiState.asStateFlow()

    fun loadStudentRequests(studentUid: String) {
        if (studentUid.isBlank()) {
            _uiState.value = StudentDashboardUiState(
                error = "Student ID is missing."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val requests =
                    requestRepository.getRequestsByStudent(studentUid)

                _uiState.value = StudentDashboardUiState(
                    requests = requests,
                    totalRequests = requests.size,
                    pendingRequests = requests.count {
                        it.status in listOf(
                            RequestStatus.SUBMITTED,
                            RequestStatus.ASSIGNED,
                            RequestStatus.IN_PROGRESS
                        )
                    },
                    resolvedRequests = requests.count {
                        it.status == RequestStatus.COMPLETED
                    }
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message
                        ?: "Failed to load maintenance requests."
                )
            }
        }
    }
}
