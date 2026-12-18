
package com.dbu.campusmaintenance.ui.staff.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbu.campusmaintenance.domain.model.Notification
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Background = Color(0xFFF5F6FA)
private val Muted = Color(0xFF8490A3)

@Composable
fun StaffNotificationsScreen(
    notifications: List<Notification>,
    isLoading: Boolean,
    error: String?,
    onNotificationClick: (Notification) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("‹ Back", color = Gold)
                }

                Text(
                    text = "Notifications",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            val unreadCount = notifications.count { !it.isRead }

            Text(
                text = "Your Notifications",
                color = Navy,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(5.dp))

            Text(
                text = "$unreadCount unread notification(s)",
                color = Muted,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(20.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Navy)
                    }
                }

                error != null -> {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🔔", fontSize = 42.sp)

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = "No Notifications Yet",
                                color = Navy,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "New updates will appear here.",
                                color = Muted,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = notifications,
                            key = { it.id }
                        ) { notification ->

                            NotificationCard(
                                notification = notification,
                                onClick = {
                                    onNotificationClick(notification)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = if (notification.isRead) Muted else Gold,
                            shape = CircleShape
                        )
                )

                Spacer(Modifier.width(10.dp))

                Text(
                    text = notification.title,
                    modifier = Modifier.weight(1f),
                    color = Navy,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                if (!notification.isRead) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = Gold.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "NEW",
                            color = Navy,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            )
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = notification.message,
                color = Muted,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = formatNotificationDate(notification.createdAt),
                color = Muted,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Tap to view request →",
                color = Navy,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatNotificationDate(timestamp: Long): String {
    if (timestamp <= 0L) return "Date unavailable"

    return SimpleDateFormat(
        "MMM dd, yyyy • hh:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
