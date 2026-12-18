
package com.dbu.campusmaintenance.ui.staff.tasks

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import coil.compose.AsyncImage
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.domain.model.MaintenanceFeedback
import com.dbu.campusmaintenance.viewmodel.StaffTaskViewModel

private val Navy = Color(0xFF14243A)
private val Gold = Color(0xFFD6AD60)
private val Background = Color(0xFFF5F6FA)
private val Muted = Color(0xFF8490A3)

@Composable
fun StaffTaskScreen(
    request: MaintenanceRequest,
    viewModel: StaffTaskViewModel,
    onBack: () -> Unit
) {
    val isStartingWork by viewModel.isStartingWork.collectAsState()
    val error by viewModel.error.collectAsState()
    val workStarted by viewModel.workStarted.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val submissionSuccess by viewModel.submissionSuccess.collectAsState()
    val feedback by viewModel.feedback.collectAsState()
    val isLoadingFeedback by viewModel.isLoadingFeedback.collectAsState()
    val feedbackError by viewModel.feedbackError.collectAsState()

    LaunchedEffect(request.id, request.status) {
        if (request.status == RequestStatus.COMPLETED) {
            viewModel.loadFeedbackForRequest(request.id)
        }
    }

    var notes by remember { mutableStateOf("") }
    var selectedPhotos by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.size > 5) {
            photoError = "Please select no more than 5 photos."
        } else {
            selectedPhotos = uris
            photoError = null
        }
    }

    val displayedStatus = when {
        submissionSuccess -> RequestStatus.PENDING_VERIFICATION
        workStarted -> RequestStatus.IN_PROGRESS
        else -> request.status
    }

    Scaffold(
        containerColor = Background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Navy)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text("‹ Back", color = Gold, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.width(8.dp))

                Text(
                    "Task Details",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // TASK HEADER
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(listOf(Navy, Color(0xFF344F70))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(22.dp)
            ) {
                Text(
                    "MAINTENANCE REQUEST",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    request.title,
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(12.dp))
                StatusBadge(displayedStatus)
            }

            // PROBLEM DESCRIPTION
            DetailCard(title = "Problem Description") {
                Text(
                    request.description.ifBlank {
                        "No description provided."
                    },
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }

            // REQUEST INFORMATION
            DetailCard(title = "Request Information") {
                DetailRow("Location", request.location)
                DetailRow(
                    "Category",
                    request.category.toString().replace("_", " ")
                )
                DetailRow(
                    "Priority",
                    request.priority.toString().replace("_", " ")
                )
            }

            // REQUEST PHOTOS
            DetailCard(title = "Request Photos") {
                if (request.imageUrls.isEmpty()) {
                    Text(
                        "No photos attached to this request.",
                        color = Muted
                    )
                } else {
                    request.imageUrls.forEachIndexed { index, imageUrl ->
                        Text(
                            "Photo ${index + 1}",
                            color = Navy,
                            fontWeight = FontWeight.SemiBold
                        )

                        AsyncImage(
                            model = imageUrl,
                            contentDescription = "Request photo ${index + 1}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }

            // WORK PROGRESS
            DetailCard(title = "Work Progress") {
                when (displayedStatus) {

                    RequestStatus.ASSIGNED -> {
                        Text(
                            "This task is assigned to you and is ready to start.",
                            color = Muted
                        )

                        Button(
                            onClick = {
                                viewModel.startWork(request.id)
                            },
                            enabled = !isStartingWork,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Navy
                            )
                        ) {
                            if (isStartingWork) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Starting...")
                            } else {
                                Text("Start Work")
                            }
                        }
                    }

                    RequestStatus.IN_PROGRESS -> {
                        Text(
                            "Work is currently in progress. Add your completion details below.",
                            color = Muted
                        )

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Maintenance notes") },
                            placeholder = {
                                Text("Describe the work you completed...")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 5,
                            enabled = !isSubmitting
                        )

                        Text(
                            "Completion Photos (maximum 5)",
                            color = Navy,
                            fontWeight = FontWeight.SemiBold
                        )

                        OutlinedButton(
                            onClick = {
                                photoPicker.launch("image/*")
                            },
                            enabled = !isSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Select Completion Photos")
                        }

                        Text(
                            "${selectedPhotos.size} photo(s) selected",
                            color = Muted,
                            fontSize = 12.sp
                        )

                        photoError?.let {
                            Text(
                                it,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        selectedPhotos.forEachIndexed { index, uri ->
                            Column {
                                Text(
                                    "Completion Photo ${index + 1}",
                                    color = Navy,
                                    fontSize = 12.sp
                                )

                                AsyncImage(
                                    model = uri,
                                    contentDescription =
                                        "Selected completion photo ${index + 1}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.submitWork(
                                    requestId = request.id,
                                    notes = notes,
                                    photoUris = selectedPhotos
                                )
                            },
                            enabled = !isSubmitting &&
                                    notes.isNotBlank() &&
                                    selectedPhotos.isNotEmpty() &&
                                    selectedPhotos.size <= 5,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Navy
                            )
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Submitting...")
                            } else {
                                Text("Submit for Verification")
                            }
                        }
                    }

                    RequestStatus.PENDING_VERIFICATION -> {
                        Text(
                            "Your completed work is waiting for admin verification.",
                            color = Muted
                        )
                    }

                    RequestStatus.COMPLETED -> {
                        Text(
                            "This task has been completed and approved.",
                            color = Color(0xFF21865B),
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            "Student Feedback",
                            color = Navy,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        when {
                            isLoadingFeedback -> {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .align(Alignment.CenterHorizontally),
                                    color = Navy
                                )

                                Text(
                                    "Loading student feedback...",
                                    color = Muted
                                )
                            }

                            feedbackError != null -> {
                                Text(
                                    feedbackError ?: "Unable to load feedback.",
                                    color = MaterialTheme.colorScheme.error
                                )

                                OutlinedButton(
                                    onClick = {
                                        viewModel.loadFeedbackForRequest(request.id)
                                    }
                                ) {
                                    Text("Retry")
                                }
                            }

                            feedback != null -> {
                                StaffFeedbackCard(feedback = feedback!!)
                            }

                            else -> {
                                Text(
                                    "The student hasn't submitted feedback yet.",
                                    color = Muted,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    else -> {
                        Text(
                            "Current task status: $displayedStatus",
                            color = Muted
                        )
                    }
                }

                if (workStarted) {
                    Text(
                        "Work status successfully updated.",
                        color = Color(0xFF21865B),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (submissionSuccess) {
                    Text(
                        "Work submitted successfully for admin verification!",
                        color = Color(0xFF21865B),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                error?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun DetailCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                title,
                color = Navy,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            HorizontalDivider(color = Color(0xFFE8EBF0))
            content()
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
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
private fun StatusBadge(status: RequestStatus) {
    Surface(
        shape = RoundedCornerShape(50.dp),
        color = Gold.copy(alpha = 0.18f)
    ) {
        Text(
            status.toString().replace("_", " "),
            color = Gold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun StaffFeedbackCard(
    feedback: MaintenanceFeedback
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF9ED)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                "Student Rating",
                color = Navy,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "★".repeat(feedback.rating.coerceIn(0, 5)) +
                        "☆".repeat(5 - feedback.rating.coerceIn(0, 5)),
                color = Gold,
                fontSize = 25.sp
            )

            Text(
                "${feedback.rating}/5 stars",
                color = Navy,
                fontWeight = FontWeight.SemiBold
            )

            HorizontalDivider(color = Color(0xFFE8EBF0))

            Text(
                "Student Comment",
                color = Navy,
                fontWeight = FontWeight.Bold
            )

            Text(
                feedback.comment.ifBlank {
                    "The student didn't leave a comment."
                },
                color = Muted,
                fontSize = 14.sp,
                lineHeight = 21.sp
            )

            Text(
                "Feedback date: ${
                    java.text.SimpleDateFormat(
                        "dd MMM yyyy",
                        java.util.Locale.getDefault()
                    ).format(java.util.Date(feedback.createdAt))
                }",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}
