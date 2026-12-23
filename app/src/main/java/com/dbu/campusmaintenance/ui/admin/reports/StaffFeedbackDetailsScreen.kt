
package com.dbu.campusmaintenance.ui.admin.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
import com.dbu.campusmaintenance.domain.model.StaffPerformanceReport
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Muted = Color(0xFF8490A3)
private val Background = Color(0xFFF5F6FA)

@Composable
fun StaffFeedbackDetailsScreen(
    report: StaffPerformanceReport,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("‹ Back", color = Gold)
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    "Staff Feedback",
                    color = Color.White,
                    fontSize = 19.sp,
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

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Navy
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        "STAFF PERFORMANCE",
                        color = Gold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        report.staffName.ifBlank { "Unnamed staff" },
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "Average rating",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )

                            Text(
                                if (report.totalReviews > 0) {
                                    "★ %.1f / 5".format(report.averageRating)
                                } else {
                                    "Not rated"
                                },
                                color = Gold,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "Total reviews",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 12.sp
                            )

                            Text(
                                report.totalReviews.toString(),
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                "Student Feedback",
                color = Navy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            if (report.feedback.isEmpty()) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No student feedback has been submitted for this staff member yet.",
                        color = Muted
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = report.feedback,
                        key = { it.requestId }
                    ) { feedback ->

                        FeedbackCard(feedback)
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedbackCard(
    feedback: MaintenanceFeedback
) {
    val formattedDate = rememberFeedbackDate(feedback.createdAt)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Student rating",
                    color = Navy,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                Text(
                    "★ ${feedback.rating}/5",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = if (feedback.comment.isBlank()) {
                    "No comment provided."
                } else {
                    feedback.comment
                },
                color = Navy,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )

            Spacer(Modifier.height(12.dp))

            HorizontalDivider(color = Color(0xFFE3E7EF))

            Spacer(Modifier.height(8.dp))

            Text(
                "Submitted: $formattedDate",
                color = Muted,
                fontSize = 11.sp
            )

            Text(
                "Request ID: ${feedback.requestId}",
                color = Muted,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun rememberFeedbackDate(timestamp: Long): String {
    if (timestamp <= 0L) return "Unknown date"

    return SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
