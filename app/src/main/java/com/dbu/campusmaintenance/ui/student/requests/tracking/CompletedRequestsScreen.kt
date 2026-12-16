
package com.dbu.campusmaintenance.ui.student.requests.tracking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.dbu.campusmaintenance.viewmodel.StudentTrackingViewModel

@Composable
fun CompletedRequestsScreen(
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

    LaunchedEffect(selectedRequest?.id) {
        selectedRequest?.let { request ->
            viewModel.loadFeedback(request.id)
        }
    }

    val completedRequests = state.requests.filter {
        it.status.name == "COMPLETED"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = if (selectedRequest == null) {
                "Completed Requests"
            } else {
                "Completed Request Details"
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
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text("Loading completed requests...")
                    }
                }

                state.error != null -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = state.error
                                ?: "Unable to load completed requests.",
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

                completedRequests.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("You don't have any completed requests yet.")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = completedRequests,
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
                    "Back to Completed Requests"
                } else {
                    "Back"
                }
            )
        }
    }
}
