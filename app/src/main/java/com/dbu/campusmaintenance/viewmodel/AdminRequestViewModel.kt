
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestCategory
import com.dbu.campusmaintenance.domain.model.RequestPriority
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminRequestUiState(
    val requests: List<MaintenanceRequest> = emptyList(),
    val selectedStatus: RequestStatus? = null,
    val selectedCategory: RequestCategory? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val message: String? = null
) {
    val filteredRequests: List<MaintenanceRequest>
        get() = requests.filter { request ->
            (selectedStatus == null || request.status == selectedStatus) &&
                    (selectedCategory == null || request.category == selectedCategory)
        }
}

class AdminRequestViewModel(
    private val repository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRequestUiState())
    val uiState: StateFlow<AdminRequestUiState> = _uiState.asStateFlow()

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val requests = repository.getAllRequests()

                _uiState.value = _uiState.value.copy(
                    requests = requests,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load requests."
                )
            }
        }
    }

    fun filterByStatus(status: RequestStatus?) {
        _uiState.value = _uiState.value.copy(selectedStatus = status)
    }

    fun filterByCategory(category: RequestCategory?) {
        _uiState.value = _uiState.value.copy(selectedCategory = category)
    }

    fun clearFilters() {
        _uiState.value = _uiState.value.copy(
            selectedStatus = null,
            selectedCategory = null
        )
    }

    fun reviewRequest(
        requestId: String,
        status: RequestStatus,
        reason: String
    ) {
        viewModelScope.launch {
            try {
                repository.reviewRequest(requestId, status, reason)

                _uiState.value = _uiState.value.copy(
                    message = "Request ${status.name.lowercase()} successfully.",
                    error = null
                )

                loadRequests()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to review request."
                )
            }
        }
    }
    fun verifyCompletedWork(
        requestId: String,
        approved: Boolean,
        reason: String
    ) {
        viewModelScope.launch {
            try {
                repository.verifyCompletedWork(
                    requestId = requestId,
                    approved = approved,
                    reason = reason
                )

                _uiState.value = _uiState.value.copy(
                    message = if (approved) {
                        "Work approved successfully."
                    } else {
                        "Work rejected. Staff can continue the task."
                    },
                    error = null
                )

                loadRequests()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to verify completed work."
                )
            }
        }
    }
    fun updatePriority(
        request: MaintenanceRequest,
        priority: RequestPriority
    ) {
        viewModelScope.launch {
            try {
                repository.updateRequest(
                    request.copy(priority = priority)
                )

                _uiState.value = _uiState.value.copy(
                    message = "Priority updated successfully.",
                    error = null
                )

                loadRequests()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to update priority."
                )
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(
            message = null,
            error = null
        )
    }
}
