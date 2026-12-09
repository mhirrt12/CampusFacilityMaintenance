
package com.dbu.campusmaintenance.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.model.UserRole
import com.dbu.campusmaintenance.ui.auth.LoginScreen
import com.dbu.campusmaintenance.ui.auth.ChangePasswordScreen
import com.dbu.campusmaintenance.ui.admin.AdminDashboardScreen
import com.dbu.campusmaintenance.ui.admin.UserManagementScreen
import com.dbu.campusmaintenance.viewmodel.AuthViewModel

private fun isAuthorized(
    profile: UserProfile?,
    requiredRole: UserRole
): Boolean {
    return profile != null &&
            profile.role == requiredRole &&
            profile.accountStatus == AccountStatus.ACTIVE &&
            !profile.mustChangePassword
}

private fun getDashboardDestination(
    profile: UserProfile?
): String? {
    if (
        profile == null ||
        profile.accountStatus != AccountStatus.ACTIVE ||
        profile.mustChangePassword
    ) {
        return null
    }

    return when (profile.role) {
        UserRole.ADMIN -> "admin"
        UserRole.STUDENT -> "student"
        UserRole.MAINTENANCE_STAFF -> "staff"
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.uiState.collectAsState()

    val profile = authState.userProfile

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { loggedInProfile ->

                    val destination =
                        if (
                            loggedInProfile.mustChangePassword ||
                            loggedInProfile.accountStatus ==
                            AccountStatus.PENDING_ACTIVATION
                        ) {
                            "change-password"
                        } else {
                            getDashboardDestination(loggedInProfile)
                                ?: "login"
                        }

                    if (destination == "login") {
                        authViewModel.logout()
                    } else {
                        navController.navigate(destination) {
                            popUpTo("login") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        // FIRST-TIME PASSWORD CHANGE
        composable("change-password") {
            if (
                profile != null &&
                profile.accountStatus == AccountStatus.PENDING_ACTIVATION &&
                profile.mustChangePassword
            ) {
                ChangePasswordScreen(
                    authViewModel = authViewModel,
                    onPasswordChanged = {
                        val destination =
                            getDashboardDestination(
                                authViewModel.uiState.value.userProfile
                            )

                        if (destination != null) {
                            navController.navigate(destination) {
                                popUpTo("change-password") {
                                    inclusive = true
                                }
                                launchSingleTop = true
                            }
                        } else {
                            authViewModel.logout()
                            navController.navigate("login") {
                                popUpTo("change-password") {
                                    inclusive = true
                                }
                            }
                        }
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("change-password") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // ADMIN DASHBOARD
        composable("admin") {
            if (isAuthorized(profile, UserRole.ADMIN)) {
                AdminDashboardScreen(
                    adminName = profile!!.fullName,
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo("login") {
                                inclusive = true
                            }
                        }
                    },
                    onUserManagementClick = {
                        navController.navigate("user-management")
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("admin") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // ADMIN USER MANAGEMENT
        composable("user-management") {
            if (isAuthorized(profile, UserRole.ADMIN)) {
                UserManagementScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("user-management") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // STUDENT DASHBOARD
        composable("student") {
            if (isAuthorized(profile, UserRole.STUDENT)) {
                Text("Student Dashboard")
            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("student") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // MAINTENANCE STAFF DASHBOARD
        composable("staff") {
            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {
                Text("Maintenance Staff Dashboard")
            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("staff") {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }
}
