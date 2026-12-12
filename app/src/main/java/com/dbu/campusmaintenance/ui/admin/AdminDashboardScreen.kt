
package com.dbu.campusmaintenance.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbu.campusmaintenance.viewmodel.AdminDashboardUiState

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Background = Color(0xFFF5F6FA)
private val Muted = Color(0xFF8490A3)

@Composable
fun AdminDashboardScreen(
    adminName: String = "Administrator",
    uiState: AdminDashboardUiState,
    onLogout: () -> Unit = {},
    onUserManagementClick: () -> Unit = {},
    onMaintenanceRequestsClick: () -> Unit = {},
    onStaffAssignmentClick: () -> Unit = {}
){
    Scaffold(containerColor = Background) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // Premium header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF14243A),
                                Color(0xFF263E5C),
                                Color(0xFF344F70)
                            )
                        ),
                        shape = RoundedCornerShape(
                            bottomStart = 32.dp,
                            bottomEnd = 32.dp
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                "CAMPUS FACILITY",
                                color = Gold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                "MAINTENANCE SYSTEM",
                                color = Color.White,
                                fontSize = 12.sp,
                                letterSpacing = 1.sp
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "A",
                                color = Gold,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(
                                    horizontal = 15.dp,
                                    vertical = 10.dp
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(32.dp))

                    Text(
                        "Welcome back,",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 15.sp
                    )

                    Text(
                        adminName,
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Gold.copy(alpha = 0.17f)
                    ) {
                        Text(
                            "★  SYSTEM ADMINISTRATOR",
                            color = Gold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            )
                        )
                    }

                    Spacer(Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Control Center",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Manage your campus operations",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }

                        TextButton(onClick = onLogout) {
                            Text(
                                "Logout  ↗",
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {

                Text(
                    "Overview",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Text(
                    "Your campus maintenance at a glance",
                    fontSize = 13.sp,
                    color = Muted
                )

                Spacer(Modifier.height(16.dp))

                // Request statistics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        "📋", "Total",
                        uiState.total.toString(),
                        Modifier.weight(1f)
                    )
                    StatisticCard(
                        "⏳", "Pending",
                        uiState.pending.toString(),
                        Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        "✓", "Approved",
                        uiState.approved.toString(),
                        Modifier.weight(1f)
                    )
                    StatisticCard(
                        "🛠", "Assigned",
                        uiState.assigned.toString(),
                        Modifier.weight(1f)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        "🔧", "In Progress",
                        uiState.inProgress.toString(),
                        Modifier.weight(1f)
                    )
                    StatisticCard(
                        "✓", "Resolved",
                        uiState.resolved.toString(),
                        Modifier.weight(1f)
                    )
                }

                if (uiState.isLoading) {
                    Spacer(Modifier.height(12.dp))
                    CircularProgressIndicator()
                }

                uiState.error?.let { error ->
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp
                    )
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    "Management",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Text(
                    "Manage your system from one place",
                    fontSize = 13.sp,
                    color = Muted
                )

                Spacer(Modifier.height(16.dp))

                ManagementCard(
                    icon = "👤",
                    title = "User Management",
                    description = "Create and manage student and staff accounts",
                    tag = "ACCOUNTS",
                    onClick = onUserManagementClick
                )

                ManagementCard(
                    icon = "📋",
                    title = "Maintenance Requests",
                    description = "Review, approve and assign maintenance requests",
                    tag = "OPERATIONS",
                    onClick = onMaintenanceRequestsClick
                )
                ManagementCard(
                    icon = "🛠",
                    title = "Staff Assignment",
                    description = "Assign approved maintenance requests to available staff",
                    tag = "STAFF OPERATIONS",
                    onClick = onStaffAssignmentClick
                )
                ManagementCard(
                    icon = "📊",
                    title = "Reports & Analytics",
                    description = "Monitor maintenance activity and performance",
                    tag = "ANALYTICS"
                )

                ManagementCard(
                    icon = "⚙",
                    title = "System Settings",
                    description = "Manage system configuration and preferences",
                    tag = "SYSTEM"
                )

                Spacer(Modifier.height(20.dp))

                HorizontalDivider(color = Color(0xFFE3E7EF))

                Spacer(Modifier.height(16.dp))

                Text(
                    "CAMPUS FACILITY MAINTENANCE",
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                )

                Text(
                    "University Maintenance Management Platform",
                    color = Muted,
                    fontSize = 11.sp
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun StatisticCard(
    icon: String,
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(icon, fontSize = 24.sp)

            Spacer(Modifier.height(12.dp))

            Text(
                value,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Text(
                title,
                fontSize = 12.sp,
                color = Muted
            )
        }
    }
}

@Composable
private fun ManagementCard(
    icon: String,
    title: String,
    description: String,
    tag: String,
    onClick: () -> Unit = {}
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF0F2F7)
            ) {
                Text(
                    icon,
                    fontSize = 25.sp,
                    modifier = Modifier.padding(13.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tag,
                    color = Gold,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    title,
                    color = Navy,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    description,
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }

            Text(
                "›",
                fontSize = 28.sp,
                color = Gold
            )
        }
    }
}
