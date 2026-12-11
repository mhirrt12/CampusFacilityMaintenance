package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class StudentTrackingUiState(
    val isLoading: Boolean = true,
    val requests: List<MaintenanceRequest> = emptyList(),
    val error: String? = null
)

class StudentTrackingViewModel : ViewModel() {

    private val repository = FirebaseMaintenanceRequestRepository()

    private val _uiState = MutableStateFlow(StudentTrackingUiState())
    val uiState: StateFlow<StudentTrackingUiState> = _uiState.asStateFlow()

    fun observeStudentRequests(studentUid: String) {
        if (studentUid.isBlank()) {
            _uiState.value = StudentTrackingUiState(
                isLoading = false,
                error = "Student account not found."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = StudentTrackingUiState(isLoading = true)

            repository.observeStudentRequests(studentUid)
                .catch { exception ->
                    _uiState.value = StudentTrackingUiState(
                        isLoading = false,
                        error = exception.message
                            ?: "Failed to load your requests."
                    )
                }
                .collect { requests ->
                    _uiState.value = StudentTrackingUiState(
                        isLoading = false,
                        requests = requests
                    )
                }
        }
    }
}