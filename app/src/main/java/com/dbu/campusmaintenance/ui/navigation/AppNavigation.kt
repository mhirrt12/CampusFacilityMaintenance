
package com.dbu.campusmaintenance.ui.navigation

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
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
import com.dbu.campusmaintenance.ui.student.StudentDashboardScreen
import com.dbu.campusmaintenance.viewmodel.AuthViewModel
import com.dbu.campusmaintenance.viewmodel.StudentDashboardViewModel
import com.dbu.campusmaintenance.ui.student.requests.create.CreateRequestScreen
import com.dbu.campusmaintenance.viewmodel.CreateRequestViewModel
import com.dbu.campusmaintenance.data.repository.ImageUploadRepositoryImpl
import com.dbu.campusmaintenance.ui.student.requests.tracking.StudentTrackingScreen
import com.dbu.campusmaintenance.viewmodel.StudentTrackingViewModel
import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.viewmodel.AdminDashboardViewModel
import com.dbu.campusmaintenance.ui.admin.requests.AdminRequestsScreen
import com.dbu.campusmaintenance.viewmodel.AdminRequestViewModel
import com.dbu.campusmaintenance.data.repository.FirebaseUserRepository
import com.dbu.campusmaintenance.ui.admin.assignments.AssignmentScreen
import com.dbu.campusmaintenance.viewmodel.AssignmentViewModel
import com.dbu.campusmaintenance.ui.staff.dashboard.StaffDashboardScreen
import com.dbu.campusmaintenance.viewmodel.StaffDashboardViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.ui.staff.tasks.StaffTaskScreen
import androidx.compose.runtime.remember
import com.dbu.campusmaintenance.viewmodel.StaffTaskViewModel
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
    val context = LocalContext.current
    var selectedStaffRequest by remember {
        mutableStateOf<MaintenanceRequest?>(null)
    }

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
        composable("admin/requests") {
            if (isAuthorized(profile, UserRole.ADMIN)) {

                val requestViewModel: AdminRequestViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(AdminRequestViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return AdminRequestViewModel(
                                    repository = FirebaseMaintenanceRequestRepository()
                                ) as T
                            }
                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                val requestState by requestViewModel.uiState.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    requestViewModel.loadRequests()
                }

                AdminRequestsScreen(
                    uiState = requestState,
                    onStatusFilter = requestViewModel::filterByStatus,
                    onCategoryFilter = requestViewModel::filterByCategory,
                    onClearFilters = requestViewModel::clearFilters,
                    onReviewRequest = requestViewModel::reviewRequest,
                    onUpdatePriority = requestViewModel::updatePriority,
                    onVerifyWork = requestViewModel::verifyCompletedWork
                )
            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
        // ADMIN STAFF ASSIGNMENT
        composable("admin/assignments") {
            if (isAuthorized(profile, UserRole.ADMIN)) {

                val assignmentViewModel: AssignmentViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(AssignmentViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return AssignmentViewModel(
                                    requestRepository = FirebaseMaintenanceRequestRepository(),
                                    userRepository = FirebaseUserRepository()
                                ) as T
                            }

                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                val assignmentState by assignmentViewModel.uiState.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    assignmentViewModel.loadAssignmentData()
                }

                AssignmentScreen(
                    uiState = assignmentState,
                    onAssignRequest = assignmentViewModel::assignRequest,
                    onRefresh = assignmentViewModel::loadAssignmentData
                )

            } else {
                LaunchedEffect(Unit) {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }
        // FIRST-TIME PASSWORD CHANGE
        composable("change-password") {
            if (
                profile != null &&
                profile.accountStatus in listOf(
                    AccountStatus.PENDING_ACTIVATION,
                    AccountStatus.ACTIVE
                ) &&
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

                val adminViewModel: AdminDashboardViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(AdminDashboardViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return AdminDashboardViewModel(
                                    repository = FirebaseMaintenanceRequestRepository()
                                ) as T
                            }
                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                val adminState by adminViewModel.uiState.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    adminViewModel.loadDashboard()
                }

                AdminDashboardScreen(
                    adminName = profile.fullName,
                    uiState = adminState,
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
                    },
                    onMaintenanceRequestsClick = {
                        navController.navigate("admin/requests")
                    } ,
                    onStaffAssignmentClick = {
                        navController.navigate("admin/assignments")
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

                val studentViewModel: StudentDashboardViewModel = viewModel()
                val studentState by
                studentViewModel.uiState.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    studentViewModel.loadStudentRequests(profile.uid)
                }

                StudentDashboardScreen(
                    studentName = profile.fullName,
                    studentId = profile.studentId ?: "Not assigned",
                    department = profile.department,
                    year = profile.year,
                    totalRequests = studentState.totalRequests,
                    pendingRequests = studentState.pendingRequests,
                    resolvedRequests = studentState.resolvedRequests,
                    isLoading = studentState.isLoading,
                    error = studentState.error,

                    onSubmitRequest = {
                        navController.navigate("student/create-request")
                    },

                    onViewRequests = {
                        navController.navigate("student/tracking")
                    },

                    onProfileClick = {
                        Toast.makeText(
                            context,
                            "Student profile screen is coming next.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },

                    onLogout = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo("student") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )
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
// STUDENT CREATE REQUEST
        composable("student/create-request") {
            if (isAuthorized(profile, UserRole.STUDENT)) {

                val imageUploadRepository = ImageUploadRepositoryImpl(
                    context.applicationContext
                )

                val createRequestViewModel: CreateRequestViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(CreateRequestViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return CreateRequestViewModel(
                                    imageUploadRepository = imageUploadRepository
                                ) as T
                            }
                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                CreateRequestScreen(
                    studentUid = profile!!.uid,
                    viewModel = createRequestViewModel,
                    onBack = {
                        navController.popBackStack()
                    },
                    onRequestSubmitted = {
                        navController.popBackStack()
                    }
                )

            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("student/create-request") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // STUDENT REQUEST TRACKING
        composable("student/tracking") {
            if (isAuthorized(profile, UserRole.STUDENT)) {

                val trackingViewModel: StudentTrackingViewModel = viewModel()

                StudentTrackingScreen(
                    studentUid = profile!!.uid,
                    viewModel = trackingViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )

            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo("student/tracking") {
                            inclusive = true
                        }
                    }
                }
            }
        }
        // MAINTENANCE STAFF DASHBOARD
        composable("staff") {
            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {

                val staffViewModel: StaffDashboardViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(StaffDashboardViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return StaffDashboardViewModel(
                                    repository = FirebaseMaintenanceRequestRepository()
                                ) as T
                            }
                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                val requests by staffViewModel.requests.collectAsState()
                val isLoading by staffViewModel.isLoading.collectAsState()
                val error by staffViewModel.error.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    staffViewModel.loadAssignedRequests(profile.uid)
                }

                StaffDashboardScreen(
                    staffName = profile.fullName,
                    requests = requests,
                    isLoading = isLoading,
                    error = error,onRequestClick = { request ->
                        selectedStaffRequest = request
                        navController.navigate("staff/task")
                    },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate("login") {
                            popUpTo("staff") {
                                inclusive = true
                            }
                            launchSingleTop = true
                        }
                    }
                )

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
        // STAFF TASK DETAILS

// STAFF TASK DETAILS
        composable("staff/task") {
            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {
                val imageUploadRepository = ImageUploadRepositoryImpl(
                    context.applicationContext
                )
                val taskViewModel: StaffTaskViewModel = viewModel(
                    factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(
                            modelClass: Class<T>
                        ): T {
                            if (modelClass.isAssignableFrom(StaffTaskViewModel::class.java)) {
                                @Suppress("UNCHECKED_CAST")
                                return StaffTaskViewModel(
                                    repository = FirebaseMaintenanceRequestRepository(),
                                    imageUploadRepository = imageUploadRepository
                                ) as T
                            }

                            throw IllegalArgumentException("Unknown ViewModel class")
                        }
                    }
                )

                val request = selectedStaffRequest

                if (request != null) {
                    StaffTaskScreen(
                        request = request,
                        viewModel = taskViewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                } else {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }

            } else {
                LaunchedEffect(Unit) {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }
        }

    }
}
