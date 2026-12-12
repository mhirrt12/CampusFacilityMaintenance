
package com.dbu.campusmaintenance.ui.staff.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Background = Color(0xFFF5F6FA)
private val Muted = Color(0xFF8490A3)

@Composable
fun StaffDashboardScreen(
    staffName: String,
    requests: List<MaintenanceRequest>,
    isLoading: Boolean,
    error: String?,
    onRequestClick: (MaintenanceRequest) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(containerColor = Background) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = 16.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // HEADER
            item {
                Column(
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
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(24.dp)
                ) {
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
                                "M",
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
                        staffName.ifBlank { "Maintenance Staff" },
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
                            "MAINTENANCE STAFF",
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
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Staff Dashboard",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Manage your assigned maintenance work",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }

                        TextButton(
                            onClick = onLogout,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                "Logout ↗",
                                color = Gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // OVERVIEW
            item {
                Column {
                    Text(
                        "My Work Overview",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        "Your assigned maintenance activity",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        "📋",
                        "Total Tasks",
                        requests.size.toString(),
                        Modifier.weight(1f)
                    )

                    StatisticCard(
                        "🔧",
                        "In Progress",
                        requests.count {
                            it.status == RequestStatus.IN_PROGRESS
                        }.toString(),
                        Modifier.weight(1f)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        "⏳",
                        "Assigned",
                        requests.count {
                            it.status == RequestStatus.ASSIGNED
                        }.toString(),
                        Modifier.weight(1f)
                    )

                    StatisticCard(
                        "✓",
                        "Awaiting Approval",
                        requests.count {
                            it.status == RequestStatus.PENDING_VERIFICATION
                        }.toString(),
                        Modifier.weight(1f)
                    )
                }
            }

            // TASK HEADING
            item {
                Column {
                    Text(
                        "My Assigned Tasks",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        "View and manage your assigned requests",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }

            // LOADING
            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Navy)
                    }
                }
            }

            // ERROR
            else if (error != null) {
                item {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // EMPTY STATE
            else if (requests.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("📋", fontSize = 36.sp)

                            Spacer(Modifier.height(12.dp))

                            Text(
                                "No Assigned Tasks",
                                color = Navy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Text(
                                "New maintenance assignments will appear here.",
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // TASK CARDS
            else {
                items(
                    items = requests,
                    key = { it.id }
                ) { request ->
                    StaffTaskCard(
                        request = request,
                        onClick = { onRequestClick(request) }
                    )
                }
            }

            // FOOTER
            item {
                HorizontalDivider(color = Color(0xFFE3E7EF))

                Column {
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
                }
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
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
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
private fun StaffTaskCard(
    request: MaintenanceRequest,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Text(
                request.title,
                color = Navy,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                request.description,
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                "📍 ${request.location}",
                color = Navy,
                fontSize = 12.sp
            )

            Text(
                "Category: ${request.category}",
                color = Muted,
                fontSize = 12.sp
            )

            Text(
                "Priority: ${request.priority}",
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Gold.copy(alpha = 0.15f)
            ) {
                Text(
                    request.status.toString().replace("_", " "),
                    color = Navy,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    )
                )
            }

            if (request.imageUrls.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))

                Text(
                    "Request Photos",
                    color = Navy,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                request.imageUrls.take(3).forEach { imageUrl ->
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Maintenance request photo",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "View Task  ›",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
