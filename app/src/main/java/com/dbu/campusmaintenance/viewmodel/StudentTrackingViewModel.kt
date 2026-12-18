
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceFeedbackRepository
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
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

data class StudentFeedbackUiState(
    val requestId: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val feedback: MaintenanceFeedback? = null,
    val error: String? = null,
    val successMessage: String? = null
)

class StudentTrackingViewModel : ViewModel() {

    private val repository = FirebaseMaintenanceRequestRepository()
    private val feedbackRepository = FirebaseMaintenanceFeedbackRepository()

    private val _uiState = MutableStateFlow(StudentTrackingUiState())
    val uiState: StateFlow<StudentTrackingUiState> = _uiState.asStateFlow()

    private val _feedbackState = MutableStateFlow(StudentFeedbackUiState())
    val feedbackState: StateFlow<StudentFeedbackUiState> =
        _feedbackState.asStateFlow()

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

    fun loadFeedback(requestId: String) {
        if (requestId.isBlank()) return

        viewModelScope.launch {
            _feedbackState.value = StudentFeedbackUiState(
                requestId = requestId,
                isLoading = true
            )

            try {
                val feedback =
                    feedbackRepository.getFeedbackForRequest(requestId)

                _feedbackState.value = StudentFeedbackUiState(
                    requestId = requestId,
                    feedback = feedback
                )
            } catch (exception: Exception) {
                _feedbackState.value = StudentFeedbackUiState(
                    requestId = requestId,
                    error = exception.message
                        ?: "Failed to load feedback."
                )
            }
        }
    }

    fun submitFeedback(
        requestId: String,
        rating: Int,
        comment: String
    ) {
        if (requestId.isBlank()) return

        viewModelScope.launch {
            _feedbackState.value = _feedbackState.value.copy(
                requestId = requestId,
                isSubmitting = true,
                error = null,
                successMessage = null
            )

            val result = feedbackRepository.submitFeedback(
                requestId = requestId,
                rating = rating,
                comment = comment
            )

            result.fold(
                onSuccess = {
                    loadFeedbackAfterSubmission(requestId)
                },
                onFailure = { exception ->
                    _feedbackState.value = _feedbackState.value.copy(
                        isSubmitting = false,
                        error = exception.message
                            ?: "Failed to submit feedback."
                    )
                }
            )
        }
    }

    private suspend fun loadFeedbackAfterSubmission(requestId: String) {
        try {
            val feedback =
                feedbackRepository.getFeedbackForRequest(requestId)

            _feedbackState.value = StudentFeedbackUiState(
                requestId = requestId,
                feedback = feedback,
                successMessage = "Your feedback was submitted successfully."
            )
        } catch (exception: Exception) {
            _feedbackState.value = StudentFeedbackUiState(
                requestId = requestId,
                error = exception.message
                    ?: "Feedback was submitted, but could not be reloaded."
            )
        }
    }
}
