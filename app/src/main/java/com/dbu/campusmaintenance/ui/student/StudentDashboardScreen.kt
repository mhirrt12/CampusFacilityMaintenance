
package com.dbu.campusmaintenance.ui.student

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

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Background = Color(0xFFF5F6FA)
private val Muted = Color(0xFF8490A3)

@Composable
fun StudentDashboardScreen(
    studentName: String,
    studentId: String,
    department: String,
    year: Int?,
    totalRequests: Int,
    pendingRequests: Int,
    resolvedRequests: Int,
    isLoading: Boolean,
    error: String?,
    onSubmitRequest: () -> Unit,
    onViewRequests: () -> Unit,
    onCompletedRequests: () -> Unit,
    onProfileClick: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(containerColor = Background) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {

            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Navy,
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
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
                                fontSize = 12.sp
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Text(
                                "S",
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

                    Spacer(Modifier.height(30.dp))

                    Text(
                        "Welcome back,",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 15.sp
                    )

                    Text(
                        studentName.ifBlank { "Student" },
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
                            "STUDENT ACCOUNT",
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

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Student Dashboard",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Manage your maintenance requests",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }

                        TextButton(onClick = onLogout) {
                            Text("Logout ↗", color = Gold)
                        }
                    }
                }
            }

            Column(Modifier.padding(20.dp)) {

                // Student information
                Text(
                    "My Information",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Spacer(Modifier.height(12.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        InfoRow("University ID", studentId.ifBlank { "Not available" })
                        InfoRow("Department", department.ifBlank { "Not available" })
                        InfoRow("Academic Year", year?.toString() ?: "Not available")
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Request overview
                Text(
                    "My Requests",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Text(
                    "Your maintenance activity at a glance",
                    fontSize = 13.sp,
                    color = Muted
                )

                Spacer(Modifier.height(16.dp))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Navy)
                    }
                } else if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatisticCard(
                            "📋", "Total", totalRequests,
                            Modifier.weight(1f)
                        )
                        StatisticCard(
                            "⏳", "Pending", pendingRequests,
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        StatisticCard(
                            "✓", "Resolved", resolvedRequests,
                            Modifier.weight(1f)
                        )
                        StatisticCard(
                            "🏫", "My Campus", 0,
                            Modifier.weight(1f)
                        )
                    }

                    if (totalRequests == 0) {
                        Text(
                            "You haven't submitted any maintenance requests yet.",
                            color = Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                // Quick actions
                Text(
                    "Quick Actions",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Spacer(Modifier.height(16.dp))

                ActionCard(
                    "➕",
                    "Submit Maintenance Request",
                    "Report a new campus facility problem",
                    onSubmitRequest
                )

                ActionCard(
                    "📋",
                    "Track My Requests",
                    "View the status of your submitted requests",
                    onViewRequests
                )
                ActionCard(
                    "✅",
                    "Completed Requests",
                    "View completed work and submit your feedback",
                    onCompletedRequests
                )

                Spacer(Modifier.height(24.dp))

                HorizontalDivider(color = Color(0xFFE3E7EF))

                Spacer(Modifier.height(16.dp))

                Text(
                    "CAMPUS FACILITY MAINTENANCE",
                    color = Navy,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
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
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Muted, fontSize = 13.sp)
        Text(
            value,
            color = Navy,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StatisticCard(
    icon: String,
    title: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(icon, fontSize = 24.sp)
            Spacer(Modifier.height(12.dp))
            Text(
                value.toString(),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )
            Text(title, fontSize = 12.sp, color = Muted)
        }
    }
}

@Composable
private fun ActionCard(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit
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
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(icon, fontSize = 25.sp)

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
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
                    fontSize = 11.sp
                )
            }

            Text("›", fontSize = 28.sp, color = Gold)
        }
    }
}
