
package com.dbu.campusmaintenance.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.remote.BackendAuthService
import com.dbu.campusmaintenance.data.repository.FirebaseAuthRepository
import com.dbu.campusmaintenance.data.repository.FirebaseUserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.util.Log
import com.google.firebase.auth.FirebaseAuth

data class AuthUiState(
    val isLoading: Boolean = false,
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

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            try {
                val uid = authRepository.login(username, password)
                FirebaseAuth.getInstance().currentUser?.getIdToken(true)
                    ?.addOnSuccessListener { result ->
                        Log.d("FIREBASE_TOKEN", result.token ?: "Token is null")
                    }
                    ?.addOnFailureListener { error ->
                        Log.e("FIREBASE_TOKEN", "Token error", error)
                    }

                val profile = userRepository.getUserProfile(uid)
                    ?: throw Exception("User profile not found.")

                when (profile.accountStatus) {
                    AccountStatus.DISABLED -> {
                        throw Exception("Your account is disabled.")
                    }

                    AccountStatus.ACTIVE -> {
                        if (profile.mustChangePassword) {
                            throw Exception(
                                "Account status is inconsistent. Contact an administrator."
                            )
                        }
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
                    userProfile = profile
                )

            } catch (e: Exception) {
                authRepository.logout()

                _uiState.value = AuthUiState(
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
                    profile.accountStatus != AccountStatus.PENDING_ACTIVATION ||
                    !profile.mustChangePassword
                ) {
                    throw Exception(
                        "This account does not require first-time activation."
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
                    throw Exception("Account activation could not be verified.")
                }

                _uiState.value = AuthUiState(
                    userProfile = updatedProfile
                )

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
        _uiState.value = AuthUiState()
    }
}
