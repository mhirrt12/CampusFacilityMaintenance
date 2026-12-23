
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import com.dbu.campusmaintenance.data.repository.FirebaseNotificationRepository
import com.dbu.campusmaintenance.domain.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewModelScope

class StaffNotificationsViewModel(
    private val repository: FirebaseNotificationRepository =
        FirebaseNotificationRepository()
) : ViewModel() {

    private val _notifications =
        MutableStateFlow<List<Notification>>(emptyList())

    val notifications: StateFlow<List<Notification>> =
        _notifications.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isUpdating = MutableStateFlow(false)
    val isUpdating: StateFlow<Boolean> = _isUpdating.asStateFlow()

    // The list contains only unread notifications.
    val unreadCount: Int
        get() = _notifications.value.size

    fun loadNotifications(staffUid: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val result = repository.getNotificationsByUser(staffUid)

                _notifications.value = result
                    .filter { !it.isRead }
                    .sortedByDescending { it.createdAt }

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load notifications."
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun markAsRead(notificationId: String) {
        _isUpdating.value = true
        _error.value = null

        try {
            repository.markAsRead(notificationId)

            // Remove it from the unread list after Firestore confirms.
            _notifications.value =
                _notifications.value.filterNot {
                    it.id == notificationId
                }

        } catch (e: Exception) {
            _error.value =
                e.message ?: "Failed to update notification."
            throw e
        } finally {
            _isUpdating.value = false
        }
    }
}
