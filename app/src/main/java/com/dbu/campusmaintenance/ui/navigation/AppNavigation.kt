
package com.dbu.campusmaintenance.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserRole
import com.dbu.campusmaintenance.ui.auth.LoginScreen
import com.dbu.campusmaintenance.viewmodel.AuthViewModel
import com.dbu.campusmaintenance.ui.auth.ChangePasswordScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel = remember { AuthViewModel() }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { profile ->

                    val destination = when {
                        profile.mustChangePassword ||
                                profile.accountStatus == AccountStatus.PENDING_ACTIVATION ->
                            "change-password"

                        profile.role == UserRole.ADMIN -> "admin"
                        profile.role == UserRole.STUDENT -> "student"
                        profile.role == UserRole.MAINTENANCE_STAFF -> "staff"
                        else -> "login"
                    }

                    navController.navigate(destination) {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("change-password") {
            ChangePasswordScreen(
                authViewModel = authViewModel,
                onPasswordChanged = {
                    val profile = authViewModel.uiState.value.userProfile

                    val destination = when (profile?.role) {
                        UserRole.ADMIN -> "admin"
                        UserRole.STUDENT -> "student"
                        UserRole.MAINTENANCE_STAFF -> "staff"
                        else -> "login"
                    }

                    navController.navigate(destination) {
                        popUpTo("change-password") { inclusive = true }
                    }
                }
            )
        }

        composable("admin") {
            Text("Administrator Dashboard")
        }

        composable("student") {
            Text("Student Dashboard")
        }

        composable("staff") {
            Text("Maintenance Staff Dashboard")
        }
    }
}
