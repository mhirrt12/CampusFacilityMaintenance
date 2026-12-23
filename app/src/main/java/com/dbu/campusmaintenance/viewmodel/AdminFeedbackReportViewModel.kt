
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseStaffPerformanceRepository
import com.dbu.campusmaintenance.domain.model.StaffPerformanceReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AdminFeedbackReportUiState(
    val reports: List<StaffPerformanceReport> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class AdminFeedbackReportViewModel(
    private val repository: FirebaseStaffPerformanceRepository =
        FirebaseStaffPerformanceRepository()
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AdminFeedbackReportUiState())

    val uiState: StateFlow<AdminFeedbackReportUiState> =
        _uiState.asStateFlow()

    fun loadReports() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val reports = repository.getStaffPerformanceReports()

                _uiState.value = AdminFeedbackReportUiState(
                    reports = reports
                )
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = exception.message
                        ?: "Unable to load staff performance reports."
                )
            }
        }
    }
}
