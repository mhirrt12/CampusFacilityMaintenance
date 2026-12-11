
package com.dbu.campusmaintenance.ui.student.requests.tracking

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.viewmodel.StudentTrackingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun StudentTrackingScreen(
    studentUid: String,
    viewModel: StudentTrackingViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var selectedRequest by remember {
        mutableStateOf<MaintenanceRequest?>(null)
    }

    androidx.compose.runtime.LaunchedEffect(studentUid) {
        viewModel.observeStudentRequests(studentUid)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = if (selectedRequest == null) {
                "My Maintenance Requests"
            } else {
                "Request Details"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedRequest != null) {
            RequestDetails(
                request = selectedRequest!!,
                onBack = { selectedRequest = null }
            )
        } else {
            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Text("Loading your requests...")
                    }
                }

                state.error != null -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.error ?: "Something went wrong.",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = {
                                viewModel.observeStudentRequests(studentUid)
                            }
                        ) {
                            Text("Retry")
                        }
                    }
                }

                state.requests.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("You have not submitted any requests yet.")
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.requests,
                            key = { it.id }
                        ) { request ->
                            RequestCard(
                                request = request,
                                onClick = {
                                    selectedRequest = request
                                }
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                if (selectedRequest != null) {
                    selectedRequest = null
                } else {
                    onBack()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (selectedRequest != null) "Back to Requests" else "Back")
        }
    }
}

@Composable
private fun RequestCard(
    request: MaintenanceRequest,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = request.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Category: ${request.category.name.replace("_", " ")}")
            Text("Location: ${request.location}")

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Status: ")
                Text(
                    text = request.status.name.replace("_", " "),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Text(
                text = "Submitted: ${formatDate(request.createdAt)}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Tap to view details",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun RequestDetails(
    request: MaintenanceRequest,
    onBack: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = request.title,
                style = MaterialTheme.typography.titleLarge
            )
            Text("Description: ${request.description}")
            Text("Category: ${request.category.name}")
            Text("Location: ${request.location}")
            Text("Priority: ${request.priority.name}")
            Text("Current status: ${request.status.name.replace("_", " ")}")
            Text("Submitted: ${formatDate(request.createdAt)}")
            Text("Last updated: ${formatDate(request.updatedAt)}")
        }

        item {
            Text(
                text = "Assigned Maintenance Staff",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                request.assignedStaffUid
                    ?: "No maintenance staff assigned yet."
            )
        }

        item {
            Text(
                text = "Status History",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (request.statusHistory.isEmpty()) {
            item {
                Text("No status history available.")
            }
        } else {
            items(request.statusHistory) { history ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = history.status.name.replace("_", " "),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text("Date: ${formatDate(history.changedAt)}")
                        Text("Note: ${history.note}")
                    }
                }
            }
        }

        if (request.status.name == "COMPLETED") {
            item {
                Text(
                    text = "Resolution Information",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    request.resolutionNotes
                        ?: "No resolution notes provided."
                )
                Text(
                    "Completion photos: ${request.completionPhotoUrls.size}"
                )
            }
        }
    }
}

private fun formatDate(timestamp: Long): String {
    if (timestamp <= 0L) return "Unknown"

    return SimpleDateFormat(
        "dd MMM yyyy, hh:mm a",
        Locale.getDefault()
    ).format(Date(timestamp))
}
