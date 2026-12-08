
package com.dbu.campusmaintenance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dbu.campusmaintenance.ui.navigation.AppNavigation
import com.dbu.campusmaintenance.ui.theme.CampusFacilityMaintenanceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusFacilityMaintenanceTheme {
                AppNavigation()
            }
        }
    }
}
