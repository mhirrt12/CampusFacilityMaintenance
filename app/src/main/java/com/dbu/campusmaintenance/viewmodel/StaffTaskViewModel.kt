
package com.dbu.campusmaintenance.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceFeedbackRepository
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
import com.dbu.campusmaintenance.domain.repository.ImageUploadRepository
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StaffTaskViewModel(
    private val repository: MaintenanceRequestRepository,
    private val imageUploadRepository: ImageUploadRepository,
    private val feedbackRepository: FirebaseMaintenanceFeedbackRepository =
        FirebaseMaintenanceFeedbackRepository()
) : ViewModel() {

    private val _isStartingWork = MutableStateFlow(false)
    val isStartingWork = _isStartingWork.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _workStarted = MutableStateFlow(false)
    val workStarted = _workStarted.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()

    private val _submissionSuccess = MutableStateFlow(false)
    val submissionSuccess = _submissionSuccess.asStateFlow()

    // Feedback state
    private val _feedback = MutableStateFlow<MaintenanceFeedback?>(null)
    val feedback = _feedback.asStateFlow()

    private val _isLoadingFeedback = MutableStateFlow(false)
    val isLoadingFeedback = _isLoadingFeedback.asStateFlow()

    private val _feedbackError = MutableStateFlow<String?>(null)
    val feedbackError = _feedbackError.asStateFlow()

    fun loadFeedbackForRequest(requestId: String) {
        if (_isLoadingFeedback.value) return

        viewModelScope.launch {
            _isLoadingFeedback.value = true
            _feedbackError.value = null
            _feedback.value = null

            try {
                val staffFeedback = feedbackRepository.getFeedbackForStaff()

                _feedback.value = staffFeedback.firstOrNull {
                    it.requestId == requestId
                }
            } catch (exception: Exception) {
                _feedbackError.value = exception.message
                    ?: "Unable to load student feedback."
            } finally {
                _isLoadingFeedback.value = false
            }
        }
    }

    fun startWork(requestId: String) {
        if (_isStartingWork.value) return

        viewModelScope.launch {
            _isStartingWork.value = true
            _error.value = null
            _workStarted.value = false

            try {
                repository.startAssignedWork(requestId)
                _workStarted.value = true
            } catch (exception: Exception) {
                _error.value = exception.message
                    ?: "Unable to start maintenance work."
            } finally {
                _isStartingWork.value = false
            }
        }
    }

    fun submitWork(
        requestId: String,
        notes: String,
        photoUris: List<Uri>
    ) {
        if (_isSubmitting.value) return

        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null
            _submissionSuccess.value = false

            try {
                require(notes.isNotBlank()) {
                    "Please enter maintenance notes."
                }

                require(photoUris.isNotEmpty()) {
                    "Please select at least one completion photo."
                }

                require(photoUris.size <= 5) {
                    "You can select a maximum of 5 photos."
                }

                val uploadedPhotoUrls =
                    imageUploadRepository.uploadImages(photoUris)

                repository.submitWorkForVerification(
                    requestId = requestId,
                    notes = notes,
                    completionPhotoUrls = uploadedPhotoUrls
                )

                _submissionSuccess.value = true
            } catch (exception: Exception) {
                _error.value = exception.message
                    ?: "Unable to submit completed work."
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun clearMessages() {
        _error.value = null
        _workStarted.value = false
        _submissionSuccess.value = false
    }
}
