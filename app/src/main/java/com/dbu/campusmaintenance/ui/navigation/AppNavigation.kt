
package com.dbu.campusmaintenance.ui.navigation

import android.widget.Toast

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.dbu.campusmaintenance.ui.student.requests.tracking.CompletedRequestsScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import kotlinx.coroutines.launch

import com.dbu.campusmaintenance.data.model.AccountStatus
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.data.model.UserRole

import com.dbu.campusmaintenance.data.repository.FirebaseMaintenanceRequestRepository
import com.dbu.campusmaintenance.data.repository.FirebaseNotificationRepository
import com.dbu.campusmaintenance.data.repository.FirebaseUserRepository
import com.dbu.campusmaintenance.data.repository.ImageUploadRepositoryImpl

import com.dbu.campusmaintenance.domain.model.MaintenanceRequest

import com.dbu.campusmaintenance.ui.auth.LoginScreen
import com.dbu.campusmaintenance.ui.auth.ChangePasswordScreen

import com.dbu.campusmaintenance.ui.admin.AdminDashboardScreen
import com.dbu.campusmaintenance.ui.admin.UserManagementScreen
import com.dbu.campusmaintenance.ui.admin.requests.AdminRequestsScreen
import com.dbu.campusmaintenance.ui.admin.assignments.AssignmentScreen

import com.dbu.campusmaintenance.ui.student.StudentDashboardScreen
import com.dbu.campusmaintenance.ui.student.requests.create.CreateRequestScreen
import com.dbu.campusmaintenance.ui.student.requests.tracking.StudentTrackingScreen

import com.dbu.campusmaintenance.ui.staff.dashboard.StaffDashboardScreen
import com.dbu.campusmaintenance.ui.staff.tasks.StaffTaskScreen
import com.dbu.campusmaintenance.ui.staff.notifications.StaffNotificationsScreen

import com.dbu.campusmaintenance.viewmodel.AuthViewModel
import com.dbu.campusmaintenance.viewmodel.StudentDashboardViewModel
import com.dbu.campusmaintenance.viewmodel.CreateRequestViewModel
import com.dbu.campusmaintenance.viewmodel.StudentTrackingViewModel
import com.dbu.campusmaintenance.viewmodel.AdminDashboardViewModel
import com.dbu.campusmaintenance.viewmodel.AdminRequestViewModel
import com.dbu.campusmaintenance.viewmodel.AssignmentViewModel
import com.dbu.campusmaintenance.viewmodel.StaffDashboardViewModel
import com.dbu.campusmaintenance.viewmodel.StaffTaskViewModel
import com.dbu.campusmaintenance.viewmodel.StaffNotificationsViewModel

import com.dbu.campusmaintenance.domain.model.StaffPerformanceReport
import com.dbu.campusmaintenance.ui.admin.reports.StaffPerformanceReportScreen
import com.dbu.campusmaintenance.ui.admin.reports.StaffFeedbackDetailsScreen
import com.dbu.campusmaintenance.viewmodel.AdminFeedbackReportViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

    // One shared notification ViewModel for the staff dashboard
    // and the staff notification screen.
    val staffNotificationsViewModel: StaffNotificationsViewModel =
        viewModel(
            factory = object : ViewModelProvider.Factory {

                override fun <T : ViewModel> create(
                    modelClass: Class<T>
                ): T {

                    if (
                        modelClass.isAssignableFrom(
                            StaffNotificationsViewModel::class.java
                        )
                    ) {
                        @Suppress("UNCHECKED_CAST")
                        return StaffNotificationsViewModel(
                            repository = FirebaseNotificationRepository()
                        ) as T
                    }

                    throw IllegalArgumentException(
                        "Unknown ViewModel class"
                    )
                }
            }
        )

    val authState by authViewModel.uiState.collectAsState()

    val coroutineScope = rememberCoroutineScope()

    val profile = authState.userProfile

    val context = LocalContext.current

    var selectedStaffRequest by remember {
        mutableStateOf<MaintenanceRequest?>(null)
    }
    var selectedStaffReport by remember {
        mutableStateOf<StaffPerformanceReport?>(null)
    }


    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        // SESSION RESTORATION
        composable("splash") {

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            LaunchedEffect(authState.isLoading, profile) {

                if (!authState.isLoading) {

                    val destination = when {
                        profile == null -> "login"

                        profile.mustChangePassword ||
                                profile.accountStatus == AccountStatus.PENDING_ACTIVATION ->
                            "change-password"

                        else -> getDashboardDestination(profile) ?: "login"
                    }

                    navController.navigate(destination) {

                        popUpTo("splash") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            }
        }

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


        // ADMIN REQUESTS
        composable("admin/requests") {

            if (isAuthorized(profile, UserRole.ADMIN)) {

                val requestViewModel: AdminRequestViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {

                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            if (
                                modelClass.isAssignableFrom(
                                    AdminRequestViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return AdminRequestViewModel(
                                    repository =
                                        FirebaseMaintenanceRequestRepository()
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class"
                            )
                        }
                    }
                )

                val requestState by
                requestViewModel.uiState.collectAsState()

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
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            }
        }


        // ADMIN STAFF ASSIGNMENT
        composable("admin/assignments") {

            if (isAuthorized(profile, UserRole.ADMIN)) {

                val assignmentViewModel: AssignmentViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {

                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            if (
                                modelClass.isAssignableFrom(
                                    AssignmentViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return AssignmentViewModel(
                                    requestRepository =
                                        FirebaseMaintenanceRequestRepository(),
                                    userRepository =
                                        FirebaseUserRepository()
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class"
                            )
                        }
                    }
                )

                val assignmentState by
                assignmentViewModel.uiState.collectAsState()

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
                        popUpTo(0) {
                            inclusive = true
                        }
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
                    factory = object : ViewModelProvider.Factory {

                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            if (
                                modelClass.isAssignableFrom(
                                    AdminDashboardViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return AdminDashboardViewModel(
                                    repository =
                                        FirebaseMaintenanceRequestRepository()
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class"
                            )
                        }
                    }
                )

                val adminState by
                adminViewModel.uiState.collectAsState()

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
                    },

                    onStaffAssignmentClick = {
                        navController.navigate("admin/assignments")
                    },
                    onReportsClick = {
                        navController.navigate("admin/reports")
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

        // ADMIN STAFF PERFORMANCE REPORTS
        composable("admin/reports") {

            if (isAuthorized(profile, UserRole.ADMIN)) {

                val reportViewModel: AdminFeedbackReportViewModel = viewModel()

                val reportState by
                reportViewModel.uiState.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    reportViewModel.loadReports()
                }

                StaffPerformanceReportScreen(
                    uiState = reportState,

                    onStaffClick = { report ->
                        selectedStaffReport = report
                        navController.navigate("admin/reports/details")
                    },

                    onRefresh = reportViewModel::loadReports,

                    onBack = {
                        navController.popBackStack()
                    }
                )

            } else {

                LaunchedEffect(Unit) {

                    authViewModel.logout()

                    navController.navigate("login") {
                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            }
        }


// ADMIN STAFF FEEDBACK DETAILS
        composable("admin/reports/details") {

            if (isAuthorized(profile, UserRole.ADMIN)) {

                val report = selectedStaffReport

                if (report != null) {

                    StaffFeedbackDetailsScreen(
                        report = report,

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
                        popUpTo(0) {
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
                    onCompletedRequests = {
                        navController.navigate("student/completed-requests")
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

                val imageUploadRepository =
                    ImageUploadRepositoryImpl(context.applicationContext)

                val createRequestViewModel: CreateRequestViewModel =
                    viewModel(
                        factory = object : ViewModelProvider.Factory {

                            override fun <T : ViewModel> create(
                                modelClass: Class<T>
                            ): T {

                                if (
                                    modelClass.isAssignableFrom(
                                        CreateRequestViewModel::class.java
                                    )
                                ) {
                                    @Suppress("UNCHECKED_CAST")
                                    return CreateRequestViewModel(
                                        imageUploadRepository =
                                            imageUploadRepository
                                    ) as T
                                }

                                throw IllegalArgumentException(
                                    "Unknown ViewModel class"
                                )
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
// STUDENT COMPLETED REQUESTS
        composable("student/completed-requests") {

            if (isAuthorized(profile, UserRole.STUDENT)) {

                val completedViewModel: StudentTrackingViewModel = viewModel()

                CompletedRequestsScreen(
                    studentUid = profile!!.uid,
                    viewModel = completedViewModel,
                    onBack = {
                        navController.popBackStack()
                    }
                )

            } else {

                LaunchedEffect(Unit) {
                    authViewModel.logout()

                    navController.navigate("login") {
                        popUpTo("student/completed-requests") {
                            inclusive = true
                        }
                    }
                }
            }
        }

        // MAINTENANCE STAFF DASHBOARD
        composable("staff") {

            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {

                // Shared notification state.
                val allNotifications by
                staffNotificationsViewModel.notifications.collectAsState()

                // Count unread notifications only.
                val unreadCount = allNotifications.count {
                    !it.isRead
                }

                val staffViewModel: StaffDashboardViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {

                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            if (
                                modelClass.isAssignableFrom(
                                    StaffDashboardViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return StaffDashboardViewModel(
                                    repository =
                                        FirebaseMaintenanceRequestRepository()
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class"
                            )
                        }
                    }
                )

                val requests by
                staffViewModel.requests.collectAsState()

                val isLoading by
                staffViewModel.isLoading.collectAsState()

                val error by
                staffViewModel.error.collectAsState()

                LaunchedEffect(profile!!.uid) {

                    staffViewModel.loadAssignedRequests(profile.uid)

                    // Load notifications for the dashboard badge.
                    staffNotificationsViewModel.loadNotifications(profile.uid)
                }

                StaffDashboardScreen(
                    staffName = profile.fullName,
                    requests = requests,
                    isLoading = isLoading,
                    error = error,

                    // Number displayed on the Notifications button.
                    unreadCount = unreadCount,

                    onRequestClick = { request ->

                        selectedStaffRequest = request

                        navController.navigate("staff/task")
                    },

                    onNotificationsClick = {
                        navController.navigate("staff/notifications")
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


        // STAFF NOTIFICATION HISTORY
        composable("staff/notifications") {

            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {

                // Reuse the same ViewModel used by the dashboard.
                val notificationViewModel = staffNotificationsViewModel

                val allNotifications by
                notificationViewModel.notifications.collectAsState()

                // Hide read notifications from this screen.
                val unreadNotifications = allNotifications.filter {
                    !it.isRead
                }

                val notificationsLoading by
                notificationViewModel.isLoading.collectAsState()

                val notificationsError by
                notificationViewModel.error.collectAsState()

                LaunchedEffect(profile!!.uid) {
                    notificationViewModel.loadNotifications(profile.uid)
                }

                StaffNotificationsScreen(
                    notifications = unreadNotifications,
                    isLoading = notificationsLoading,
                    error = notificationsError,

                    onNotificationClick = { notification ->

                        coroutineScope.launch {

                            try {

                                // 1. Check that the notification has a request ID.
                                val requestId =
                                    notification.relatedRequestId

                                if (requestId.isNullOrBlank()) {

                                    Toast.makeText(
                                        context,
                                        "This notification has no related request.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    return@launch
                                }

                                // 2. Retrieve the related request.
                                val requestRepository =
                                    FirebaseMaintenanceRequestRepository()

                                val request =
                                    requestRepository.getRequestById(requestId)

                                if (request == null) {

                                    Toast.makeText(
                                        context,
                                        "Maintenance request not found.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    return@launch
                                }

                                // 3. Confirm that this task is assigned to this staff member.
                                if (request.assignedStaffUid != profile.uid) {

                                    Toast.makeText(
                                        context,
                                        "This request is not assigned to your account.",
                                        Toast.LENGTH_LONG
                                    ).show()

                                    return@launch
                                }

                                // 4. Mark the notification as read in Firestore.
                                FirebaseNotificationRepository()
                                    .markAsRead(notification.id)

                                // 5. Refresh the shared notification state.
                                notificationViewModel.loadNotifications(
                                    profile.uid
                                )

                                // 6. Open the task.
                                selectedStaffRequest = request

                                navController.navigate("staff/task")

                            } catch (exception: Exception) {

                                Toast.makeText(
                                    context,
                                    exception.message
                                        ?: "Unable to open this notification.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },

                    onBack = {
                        navController.popBackStack()
                    }
                )

            } else {

                LaunchedEffect(Unit) {

                    authViewModel.logout()

                    navController.navigate("login") {

                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            }
        }


        // STAFF TASK DETAILS
        composable("staff/task") {

            if (isAuthorized(profile, UserRole.MAINTENANCE_STAFF)) {

                val imageUploadRepository =
                    ImageUploadRepositoryImpl(context.applicationContext)

                val taskViewModel: StaffTaskViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {

                        override fun <T : ViewModel> create(
                            modelClass: Class<T>
                        ): T {

                            if (
                                modelClass.isAssignableFrom(
                                    StaffTaskViewModel::class.java
                                )
                            ) {
                                @Suppress("UNCHECKED_CAST")
                                return StaffTaskViewModel(
                                    repository =
                                        FirebaseMaintenanceRequestRepository(),
                                    imageUploadRepository =
                                        imageUploadRepository
                                ) as T
                            }

                            throw IllegalArgumentException(
                                "Unknown ViewModel class"
                            )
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

                        popUpTo(0) {
                            inclusive = true
                        }
                    }
                }
            }
        }
    }
}
