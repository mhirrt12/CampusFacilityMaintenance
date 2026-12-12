
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AssignmentUiState(
    val approvedRequests: List<MaintenanceRequest> = emptyList(),
    val availableStaff: List<UserProfile> = emptyList(),
    val isLoading: Boolean = false,
    val assigningRequestId: String? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class AssignmentViewModel(
    private val requestRepository: MaintenanceRequestRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssignmentUiState())
    val uiState: StateFlow<AssignmentUiState> = _uiState.asStateFlow()

    fun loadAssignmentData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val requests = requestRepository.getAllRequests()
                    .filter {
                        it.status == RequestStatus.APPROVED &&
                                it.assignedStaffUid == null
                    }

                val staff = userRepository.getActiveMaintenanceStaff()

                _uiState.value = _uiState.value.copy(
                    approvedRequests = requests,
                    availableStaff = staff,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to load assignment data."
                )
            }
        }
    }

    fun assignRequest(requestId: String, staffUid: String) {
        if (requestId.isBlank() || staffUid.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please select a request and staff member."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                assigningRequestId = requestId,
                errorMessage = null,
                successMessage = null
            )

            try {
                requestRepository.assignRequest(requestId, staffUid)

                _uiState.value = _uiState.value.copy(
                    assigningRequestId = null,
                    successMessage = "Request assigned successfully."
                )

                loadAssignmentData()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    assigningRequestId = null,
                    errorMessage = e.message ?: "Failed to assign request."
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}
