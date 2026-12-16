
package com.dbu.campusmaintenance.ui.staff.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    unreadCount: Int,
    onRequestClick: (MaintenanceRequest) -> Unit,
    onNotificationsClick: () -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember {
        mutableStateOf<RequestStatus?>(null)
    }

    // SEARCH AND FILTER LOGIC
    val filteredRequests = requests.filter { request ->
        val query = searchQuery.trim()

        val matchesSearch = query.isBlank() ||
                request.title.contains(query, ignoreCase = true) ||
                request.description.contains(query, ignoreCase = true) ||
                request.location.contains(query, ignoreCase = true)

        val matchesStatus = selectedStatus == null ||
                request.status == selectedStatus

        matchesSearch && matchesStatus
    }

    Scaffold(
        containerColor = Background
    ) { padding ->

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
                                text = "CAMPUS FACILITY",
                                color = Gold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )

                            Text(
                                text = "MAINTENANCE SYSTEM",
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Text(
                                text = "M",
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
                        text = "Welcome back,",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 15.sp
                    )

                    Text(
                        text = staffName.ifBlank {
                            "Maintenance Staff"
                        },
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
                            text = "MAINTENANCE STAFF",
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
                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Staff Dashboard",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Manage your assigned maintenance work",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )
                        }

                        TextButton(
                            onClick = onLogout,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(
                                text = "Logout ↗",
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
                        text = "My Work Overview",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        text = "Your assigned maintenance activity",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }

            // FIRST STATISTICS ROW
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        icon = "📋",
                        title = "Total Tasks",
                        value = requests.size.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    StatisticCard(
                        icon = "🔧",
                        title = "In Progress",
                        value = requests.count {
                            it.status == RequestStatus.IN_PROGRESS
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // SECOND STATISTICS ROW
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatisticCard(
                        icon = "⏳",
                        title = "Assigned",
                        value = requests.count {
                            it.status == RequestStatus.ASSIGNED
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )

                    StatisticCard(
                        icon = "✓",
                        title = "Awaiting Approval",
                        value = requests.count {
                            it.status == RequestStatus.PENDING_VERIFICATION
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // NOTIFICATIONS BUTTON
            item {
                Card(
                    onClick = onNotificationsClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Navy
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔔",
                            fontSize = 28.sp
                        )

                        Spacer(Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Notifications",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "View updates and new assignments",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 12.sp
                            )
                        }

                        if (unreadCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = Gold
                            ) {
                                Text(
                                    text = if (unreadCount > 99) {
                                        "99+"
                                    } else {
                                        unreadCount.toString()
                                    },
                                    color = Navy,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(
                                        horizontal = 10.dp,
                                        vertical = 6.dp
                                    )
                                )
                            }

                            Spacer(Modifier.width(10.dp))
                        }

                        Text(
                            text = "View  ›",
                            color = Gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // TASK HEADING
            item {
                Column {
                    Text(
                        text = "My Assigned Tasks",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    Text(
                        text = "View and manage your assigned requests",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }

            // SEARCH FIELD
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text("Search by title, description or location...")
                    },
                    leadingIcon = {
                        Text("🔍")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            TextButton(
                                onClick = { searchQuery = "" }
                            ) {
                                Text("Clear")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Navy,
                        unfocusedBorderColor = Color(0xFFDCE1E9)
                    )
                )
            }

            // STATUS FILTERS
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Filter by Status",
                        color = Navy,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val filters = listOf(
                            null to "All",
                            RequestStatus.ASSIGNED to "Assigned",
                            RequestStatus.IN_PROGRESS to "In Progress",
                            RequestStatus.PENDING_VERIFICATION to "Pending Verification",
                            RequestStatus.COMPLETED to "Completed"
                        )

                        filters.forEach { (status, label) ->
                            val count = if (status == null) {
                                requests.size
                            } else {
                                requests.count { it.status == status }
                            }

                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = {
                                    selectedStatus = status
                                },
                                label = {
                                    Text("$label ($count)")
                                }
                            )
                        }
                    }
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
                        CircularProgressIndicator(
                            color = Navy
                        )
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
            else if (filteredRequests.isEmpty()) {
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
                            Text(
                                text = "📋",
                                fontSize = 36.sp
                            )

                            Spacer(Modifier.height(12.dp))

                            // Different message for no assignments vs no search results
                            Text(
                                text = if (requests.isEmpty()) {
                                    "No Assigned Tasks"
                                } else {
                                    "No Matching Tasks"
                                },
                                color = Navy,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )

                            Text(
                                text = if (requests.isEmpty()) {
                                    "New maintenance assignments will appear here."
                                } else {
                                    "Try another search term or select a different status."
                                },
                                color = Muted,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // FILTERED TASK CARDS
            else {
                items(
                    items = filteredRequests,
                    key = { it.id }
                ) { request ->
                    StaffTaskCard(
                        request = request,
                        onClick = {
                            onRequestClick(request)
                        }
                    )
                }
            }

            // FOOTER
            item {
                HorizontalDivider(
                    color = Color(0xFFE3E7EF)
                )

                Column {
                    Text(
                        text = "CAMPUS FACILITY MAINTENANCE",
                        color = Navy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )

                    Text(
                        text = "University Maintenance Management Platform",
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
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = icon,
                fontSize = 24.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = value,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = Navy
            )

            Text(
                text = title,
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
                text = request.title,
                color = Navy,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = request.description,
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "📍 ${request.location}",
                color = Navy,
                fontSize = 12.sp
            )

            Text(
                text = "Category: ${request.category}",
                color = Muted,
                fontSize = 12.sp
            )

            Text(
                text = "Priority: ${request.priority}",
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(50.dp),
                color = Gold.copy(alpha = 0.15f)
            ) {
                Text(
                    text = request.status.toString().replace("_", " "),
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
                    text = "Request Photos",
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
                text = "View Task  ›",
                color = Gold,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
