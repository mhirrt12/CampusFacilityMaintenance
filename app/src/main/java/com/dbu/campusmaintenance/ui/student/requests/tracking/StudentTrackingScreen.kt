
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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.viewmodel.StudentFeedbackUiState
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
    val feedbackState by viewModel.feedbackState.collectAsState()

    var selectedRequest by remember {
        mutableStateOf<MaintenanceRequest?>(null)
    }

    LaunchedEffect(studentUid) {
        viewModel.observeStudentRequests(studentUid)
    }

    LaunchedEffect(selectedRequest?.id, selectedRequest?.status) {
        val request = selectedRequest

        if (request?.status?.name == "COMPLETED") {
            viewModel.loadFeedback(request.id)
        }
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
                modifier = Modifier.weight(1f),
                request = selectedRequest!!,
                feedbackState = feedbackState,
                onRetryFeedback = {
                    viewModel.loadFeedback(selectedRequest!!.id)
                },
                onSubmitFeedback = { rating, comment ->
                    viewModel.submitFeedback(
                        requestId = selectedRequest!!.id,
                        rating = rating,
                        comment = comment
                    )
                }
            )
        } else {
            when {
                state.isLoading -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Text("Loading your requests...")
                    }
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier.weight(1f),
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
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("You have not submitted any requests yet.")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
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
            Text(
                if (selectedRequest != null) {
                    "Back to Requests"
                } else {
                    "Back"
                }
            )
        }
    }
}

@Composable
fun RequestCard(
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
fun RequestDetails(
    modifier: Modifier = Modifier,
    request: MaintenanceRequest,
    feedbackState: StudentFeedbackUiState,
    onRetryFeedback: () -> Unit,
    onSubmitFeedback: (Int, String) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // MAIN REQUEST INFORMATION
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = request.title,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = "Description",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(request.description)

                    Text(
                        text = "Category: ${request.category.name.replace("_", " ")}"
                    )

                    Text(
                        text = "Location: ${request.location}"
                    )

                    Text(
                        text = "Priority: ${request.priority.name.replace("_", " ")}"
                    )

                    Text(
                        text = "Status: ${request.status.name.replace("_", " ")}",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        text = "Submitted: ${formatDate(request.createdAt)}",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        text = "Last updated: ${formatDate(request.updatedAt)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // STATUS HISTORY
        item {
            Text(
                text = "Request Progress",
                style = MaterialTheme.typography.titleMedium
            )
        }

        if (request.statusHistory.isEmpty()) {
            item {
                Text("No progress updates available yet.")
            }
        } else {
            items(request.statusHistory) { history ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = history.status.name.replace("_", " "),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = formatDate(history.changedAt),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // COMPLETION INFORMATION
        if (request.status.name == "COMPLETED") {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Work Completed",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            text = request.resolutionNotes
                                ?.takeIf { it.isNotBlank() }
                                ?: "No completion details provided."
                        )

                        if (request.completionPhotoUrls.isNotEmpty()) {
                            Text(
                                text = "Completion photos: ${request.completionPhotoUrls.size}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // STUDENT FEEDBACK
            item {
                FeedbackSection(
                    requestId = request.id,
                    feedbackState = feedbackState,
                    onRetry = onRetryFeedback,
                    onSubmit = onSubmitFeedback
                )
            }
        }
    }
}


@Composable
private fun FeedbackSection(
    requestId: String,
    feedbackState: StudentFeedbackUiState,
    onRetry: () -> Unit,
    onSubmit: (Int, String) -> Unit
) {
    var selectedRating by remember(requestId) {
        mutableStateOf(0)
    }

    var comment by remember(requestId) {
        mutableStateOf("")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Rate the Maintenance Work",
                style = MaterialTheme.typography.titleMedium
            )

            when {
                feedbackState.requestId != requestId ||
                        feedbackState.isLoading -> {

                    CircularProgressIndicator()
                    Text("Checking your feedback...")
                }

                feedbackState.error != null &&
                        feedbackState.feedback == null -> {

                    Text(
                        text = feedbackState.error,
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(onClick = onRetry) {
                        Text("Retry")
                    }
                }

                feedbackState.feedback != null -> {
                    val savedRating =
                        feedbackState.feedback.rating.coerceIn(0, 5)

                    Text("You have already submitted your feedback.")

                    Text(
                        text = "Your rating: ${
                            "★".repeat(savedRating)
                        }${
                            "☆".repeat(5 - savedRating)
                        }",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (feedbackState.feedback.comment.isNotBlank()) {
                        Text("Your comment:")
                        Text(feedbackState.feedback.comment)
                    } else {
                        Text("You did not add a comment.")
                    }

                    feedbackState.successMessage?.let { message ->
                        Text(
                            text = message,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                else -> {
                    Text("How would you rate the completed work?")

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        (1..5).forEach { star ->
                            Text(
                                text = if (star <= selectedRating) "★" else "☆",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    selectedRating = star
                                }
                            )
                        }
                    }

                    Text(
                        text = if (selectedRating == 0) {
                            "Select a rating"
                        } else {
                            "$selectedRating out of 5 stars"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )

                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = {
                            Text("Comment (optional)")
                        },
                        placeholder = {
                            Text("Share your experience...")
                        },
                        minLines = 3,
                        maxLines = 5
                    )

                    if (feedbackState.error != null) {
                        Text(
                            text = feedbackState.error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        onClick = {
                            onSubmit(selectedRating, comment)
                        },
                        enabled = selectedRating in 1..5 &&
                                !feedbackState.isSubmitting,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (feedbackState.isSubmitting) {
                            CircularProgressIndicator()
                        } else {
                            Text("Submit Feedback")
                        }
                    }
                }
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
