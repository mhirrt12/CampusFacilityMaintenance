
package com.dbu.campusmaintenance.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object AppRoutes {
    const val LOGIN = "login"
    const val STUDENT = "student"
    const val ADMIN = "admin"
    const val STAFF = "staff"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.LOGIN
    ) {
        composable(AppRoutes.LOGIN) {
            Text("Campus Maintenance - Login")
        }

        composable(AppRoutes.STUDENT) {
            Text("Student Dashboard")
        }

        composable(AppRoutes.ADMIN) {
            Text("Administrator Dashboard")
        }

        composable(AppRoutes.STAFF) {
            Text("Maintenance Staff Dashboard")
        }
    }
}
