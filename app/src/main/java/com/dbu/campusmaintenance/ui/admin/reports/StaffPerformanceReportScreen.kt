
package com.dbu.campusmaintenance.ui.admin.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.dbu.campusmaintenance.domain.model.StaffPerformanceReport
import com.dbu.campusmaintenance.viewmodel.AdminFeedbackReportUiState

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Muted = Color(0xFF8490A3)
private val Background = Color(0xFFF5F6FA)

@Composable
fun StaffPerformanceReportScreen(
    uiState: AdminFeedbackReportUiState,
    onStaffClick: (StaffPerformanceReport) -> Unit,
    onRefresh: () -> Unit,
    onBack: () -> Unit
) {
    val totalStaff = uiState.reports.size
    val totalReviews = uiState.reports.sumOf { it.totalReviews }

    val overallRating = if (totalReviews > 0) {
        uiState.reports.sumOf {
            it.feedback.sumOf { feedback -> feedback.rating }
        }.toDouble() / totalReviews
    } else {
        0.0
    }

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
                    "Staff Performance",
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

            Text(
                "Performance Overview",
                color = Navy,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Review maintenance staff based on student feedback.",
                color = Muted,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryCard(
                    "Staff",
                    totalStaff.toString(),
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Reviews",
                    totalReviews.toString(),
                    Modifier.weight(1f)
                )

                SummaryCard(
                    "Average",
                    if (totalReviews > 0) {
                        String.format("%.1f", overallRating)
                    } else {
                        "N/A"
                    },
                    Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Maintenance Staff",
                    color = Navy,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                TextButton(onClick = onRefresh) {
                    Text("Refresh", color = Navy)
                }
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Gold)
                    }
                }

                uiState.error != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            uiState.error,
                            color = MaterialTheme.colorScheme.error
                        )

                        Button(onClick = onRefresh) {
                            Text("Retry")
                        }
                    }
                }

                uiState.reports.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No maintenance staff found.",
                            color = Muted
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.reports,
                            key = { it.staffUid }
                        ) { report ->

                            StaffPerformanceCard(
                                report = report,
                                onClick = {
                                    onStaffClick(report)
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
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                title,
                color = Muted,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                value,
                color = Navy,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StaffPerformanceCard(
    report: StaffPerformanceReport,
    onClick: () -> Unit
) {
    val performance = when {
        report.totalReviews == 0 -> "Not yet rated"
        report.averageRating >= 4.0 -> "Strong performance"
        report.averageRating >= 3.0 -> "Needs improvement"
        else -> "Poor feedback"
    }

    val indicatorColor = when {
        report.totalReviews == 0 -> Muted
        report.averageRating >= 4.0 -> Color(0xFF21865A)
        report.averageRating >= 3.0 -> Color(0xFFD18B27)
        else -> Color(0xFFC44949)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        report.staffName.ifBlank { "Unnamed staff" },
                        color = Navy,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "${report.totalReviews} student reviews",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }

                Text(
                    if (report.totalReviews > 0) {
                        "★ %.1f/5".format(report.averageRating)
                    } else {
                        "Not rated"
                    },
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            Surface(
                color = indicatorColor.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50.dp)
            ) {
                Text(
                    performance,
                    color = indicatorColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(
                        horizontal = 12.dp,
                        vertical = 7.dp
                    )
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "View student feedback  ›",
                color = Navy,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
