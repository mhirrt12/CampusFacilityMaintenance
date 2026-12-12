
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.remote.BackendUserService
import com.dbu.campusmaintenance.data.remote.ExcelImportResult
import com.dbu.campusmaintenance.data.remote.ManagedUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class UserManagementViewModel : ViewModel() {

    private val service = BackendUserService()

    private val _users = MutableStateFlow<List<ManagedUser>>(emptyList())
    val users: StateFlow<List<ManagedUser>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isImporting = MutableStateFlow(false)
    val isImporting: StateFlow<Boolean> = _isImporting.asStateFlow()

    private val _importResult = MutableStateFlow<ExcelImportResult?>(null)
    val importResult: StateFlow<ExcelImportResult?> =
        _importResult.asStateFlow()

    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                _users.value = service.getManagedUsers()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load accounts."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateAccountStatus(uid: String, status: String) {
        viewModelScope.launch {
            _error.value = null
            _message.value = null

            try {
                val result = service.updateManagedUserStatus(uid, status)
                _message.value = result
                loadUsers()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update account."
            }
        }
    }

    fun importStudentsFromExcel(file: File) {
        viewModelScope.launch {
            _isImporting.value = true
            _error.value = null
            _message.value = null
            _importResult.value = null

            try {
                val result = service.importStudentsFromExcel(file)
                _importResult.value = result

                if (result.importedCount > 0) {
                    _message.value =
                        "${result.importedCount} student accounts imported successfully."
                }

                loadUsers()
            } catch (e: Exception) {
                _error.value = e.message ?: "Excel import failed."
            } finally {
                _isImporting.value = false
            }
        }
    }

    fun clearImportResult() {
        _importResult.value = null
        _error.value = null
        _message.value = null
    }
}
