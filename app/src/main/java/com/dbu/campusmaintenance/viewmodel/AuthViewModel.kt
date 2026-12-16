
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.remote.BackendAuthService
import com.dbu.campusmaintenance.data.repository.FirebaseAuthRepository
import com.dbu.campusmaintenance.data.repository.FirebaseUserRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = true,
    val userProfile: UserProfile? = null,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: FirebaseAuthRepository =
        FirebaseAuthRepository(),
    private val userRepository: FirebaseUserRepository =
        FirebaseUserRepository(),
    private val backendAuthService: BackendAuthService =
        BackendAuthService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
    }

    /**
     * Restore the existing Firebase Authentication session
     * when the application starts.
     */
    fun restoreSession() {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val uid = authRepository.getCurrentUserId()

                if (uid == null) {
                    _uiState.value = AuthUiState(
                        isLoading = false
                    )
                    return@launch
                }

                val profile = userRepository.getUserProfile(uid)
                    ?: throw Exception("User profile not found.")

                when (profile.accountStatus) {

                    AccountStatus.DISABLED -> {
                        authRepository.logout()

                        _uiState.value = AuthUiState(
                            isLoading = false,
                            error = "Your account is disabled."
                        )
                        return@launch
                    }

                    AccountStatus.ACTIVE -> {
                        // Restore the authenticated user.
                    }

                    AccountStatus.PENDING_ACTIVATION -> {
                        if (!profile.mustChangePassword) {
                            authRepository.logout()

                            _uiState.value = AuthUiState(
                                isLoading = false,
                                error = "Account activation is incomplete."
                            )
                            return@launch
                        }
                    }
                }

                _uiState.value = AuthUiState(
                    isLoading = false,
                    userProfile = profile
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState(
                    isLoading = false,
                    error = e.message ?: "Unable to restore your session."
                )
            }
        }
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val uid = authRepository.login(username, password)

                val profile = userRepository.getUserProfile(uid)
                    ?: throw Exception("User profile not found.")

                when (profile.accountStatus) {
                    AccountStatus.DISABLED -> {
                        throw Exception("Your account is disabled.")
                    }

                    AccountStatus.ACTIVE -> {
                        // Navigation handles password changes if required.
                    }

                    AccountStatus.PENDING_ACTIVATION -> {
                        if (!profile.mustChangePassword) {
                            throw Exception(
                                "Account activation is incomplete. Contact an administrator."
                            )
                        }
                    }
                }

                _uiState.value = AuthUiState(
                    isLoading = false,
                    userProfile = profile
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                authRepository.logout()

                _uiState.value = AuthUiState(
                    isLoading = false,
                    error = e.message ?: "Login failed."
                )
            }
        }
    }

    fun changeFirstPassword(newPassword: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val profile = _uiState.value.userProfile
                    ?: throw Exception("User profile not found.")

                if (
                    profile.accountStatus !in listOf(
                        AccountStatus.PENDING_ACTIVATION,
                        AccountStatus.ACTIVE
                    ) || !profile.mustChangePassword
                ) {
                    throw Exception(
                        "This account does not require a password change."
                    )
                }

                val uid = authRepository.getCurrentUserId()
                    ?: throw Exception("User is not logged in.")

                backendAuthService.completeFirstLogin(newPassword)

                val updatedProfile =
                    userRepository.getUserProfile(uid)
                        ?: throw Exception("User profile not found.")

                if (
                    updatedProfile.accountStatus != AccountStatus.ACTIVE ||
                    updatedProfile.mustChangePassword
                ) {
                    throw Exception(
                        "Account activation could not be verified."
                    )
                }

                _uiState.value = AuthUiState(
                    isLoading = false,
                    userProfile = updatedProfile
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Password change failed."
                )
            }
        }
    }

    fun logout() {
        authRepository.logout()

        _uiState.value = AuthUiState(
            isLoading = false
        )
    }
}
