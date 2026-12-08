
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.repository.FirebaseAuthRepository
import com.dbu.campusmaintenance.data.repository.FirebaseUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


data class AuthUiState(
    val isLoading: Boolean = false,
    val userProfile: UserProfile? = null,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: FirebaseAuthRepository =
        FirebaseAuthRepository(),
    private val userRepository: FirebaseUserRepository =
        FirebaseUserRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val uid = authRepository.login(username, password)
                val profile = userRepository.getUserProfile(uid)

                if (profile == null) {
                    authRepository.logout()
                    throw Exception("User profile not found")
                }

                if (profile.accountStatus.name == "DISABLED") {
                    authRepository.logout()
                    throw Exception("Your account is disabled")
                }

                _uiState.value = AuthUiState(userProfile = profile)

            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = e.message ?: "Login failed"
                )
            }
        }
    }

    fun changeFirstPassword(newPassword: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val uid = authRepository.getCurrentUserId()
                    ?: throw Exception("User is not logged in")

                authRepository.changePassword(newPassword)
                userRepository.completeFirstLogin(uid)

                val profile = userRepository.getUserProfile(uid)
                    ?: throw Exception("User profile not found")

                _uiState.value = AuthUiState(userProfile = profile)

            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    error = e.message ?: "Password change failed"
                )
            }
        }
    }

    fun logout() {
        authRepository.logout()
        _uiState.value = AuthUiState()
    }
}
