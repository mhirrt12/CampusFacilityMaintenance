
package com.dbu.campusmaintenance.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestCategory
import com.dbu.campusmaintenance.domain.repository.MaintenanceRequestRepository
import com.dbu.campusmaintenance.domain.repository.ImageUploadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreateRequestUiState(
    val title: String = "",
    val description: String = "",
    val category: RequestCategory = RequestCategory.OTHER,
    val building: String = "",
    val room: String = "",
    val selectedImages: List<Uri> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val success: Boolean = false
)

class CreateRequestViewModel(
    private val imageUploadRepository: ImageUploadRepository,
    private val repository: MaintenanceRequestRepository =
        FirebaseMaintenanceRequestRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateRequestUiState())
    val uiState: StateFlow<CreateRequestUiState> = _uiState.asStateFlow()

    fun updateTitle(value: String) {
        _uiState.value = _uiState.value.copy(title = value, error = null)
    }

    fun updateDescription(value: String) {
        _uiState.value = _uiState.value.copy(description = value, error = null)
    }

    fun updateCategory(value: RequestCategory) {
        _uiState.value = _uiState.value.copy(category = value, error = null)
    }

    fun updateBuilding(value: String) {
        _uiState.value = _uiState.value.copy(building = value, error = null)
    }

    fun updateRoom(value: String) {
        _uiState.value = _uiState.value.copy(room = value, error = null)
    }

    fun updateImages(images: List<Uri>) {
        _uiState.value = _uiState.value.copy(
            selectedImages = images.distinct().take(5),
            error = null
        )
    }

    fun submitRequest(studentUid: String) {
        val state = _uiState.value

        if (state.isLoading) return

        if (studentUid.isBlank()) {
            _uiState.value = state.copy(error = "Student account not found.")
            return
        }

        if (state.title.isBlank() ||
            state.description.isBlank() ||
            state.building.isBlank() ||
            state.room.isBlank()
        ) {
            _uiState.value = state.copy(
                error = "Please complete all required fields."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isLoading = true, error = null)

            try {
                // Upload selected images to Cloudinary.
                val imageUrls = imageUploadRepository.uploadImages(
                    state.selectedImages
                )

                // Save the request and Cloudinary URLs in Firestore.
                val request = MaintenanceRequest(
                    submittedByUid = studentUid,
                    title = state.title.trim(),
                    description = state.description.trim(),
                    category = state.category,
                    location = "${state.building.trim()}, ${state.room.trim()}",
                    imageUrls = imageUrls
                )

                repository.createRequest(request)

                _uiState.value = CreateRequestUiState(success = true)

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to submit request."
                )
            }
        }
    }

    fun clearSuccess() {
        _uiState.value = CreateRequestUiState()
    }
}
