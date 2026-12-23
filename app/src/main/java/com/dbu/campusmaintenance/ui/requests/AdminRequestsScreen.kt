
package com.dbu.campusmaintenance.ui.admin.requests

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.domain.model.RequestCategory
import com.dbu.campusmaintenance.domain.model.RequestPriority
import com.dbu.campusmaintenance.domain.model.RequestStatus
import com.dbu.campusmaintenance.viewmodel.AdminRequestUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRequestsScreen(
    uiState: AdminRequestUiState,
    onStatusFilter: (RequestStatus?) -> Unit,
    onCategoryFilter: (RequestCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onReviewRequest: (String, RequestStatus, String) -> Unit,
    onUpdatePriority: (MaintenanceRequest, RequestPriority) -> Unit,
    onVerifyWork: (String, Boolean, String) -> Unit
) {
    var selectedRequest by remember {
        mutableStateOf<MaintenanceRequest?>(null)
    }

    var reviewStatus by remember {
        mutableStateOf<RequestStatus?>(null)
    }

    var reviewReason by remember {
        mutableStateOf("")
    }
    var verificationDecision by remember {
        mutableStateOf<Boolean?>(null)
    }

    var showStatusMenu by remember {
        mutableStateOf(false)
    }

    var showCategoryMenu by remember {
        mutableStateOf(false)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Maintenance Requests") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            // Status and category filters
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Box {
                    OutlinedButton(
                        onClick = { showStatusMenu = true }
                    ) {
                        Text(
                            uiState.selectedStatus?.name
                                ?: "All statuses"
                        )
                    }

                    DropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = {
                            showStatusMenu = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All statuses") },
                            onClick = {
                                onStatusFilter(null)
                                showStatusMenu = false
                            }
                        )

                        RequestStatus.entries.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status.name) },
                                onClick = {
                                    onStatusFilter(status)
                                    showStatusMenu = false
                                }
                            )
                        }
                    }
                }

                Box {
                    OutlinedButton(
                        onClick = { showCategoryMenu = true }
                    ) {
                        Text(
                            uiState.selectedCategory?.name
                                ?: "All categories"
                        )
                    }

                    DropdownMenu(
                        expanded = showCategoryMenu,
                        onDismissRequest = {
                            showCategoryMenu = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All categories") },
                            onClick = {
                                onCategoryFilter(null)
                                showCategoryMenu = false
                            }
                        )

                        RequestCategory.entries.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.name) },
                                onClick = {
                                    onCategoryFilter(category)
                                    showCategoryMenu = false
                                }
                            )
                        }
                    }
                }
            }

            TextButton(onClick = onClearFilters) {
                Text("Clear filters")
            }

            // Request list
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator()
                }

                uiState.error != null -> {
                    Text("Error: ${uiState.error}")
                }

                uiState.filteredRequests.isEmpty() -> {
                    Text("No maintenance requests found.")
                }

                else -> {
                    Text(
                        "Requests: ${uiState.filteredRequests.size}"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = uiState.filteredRequests,
                            key = { it.id }
                        ) { request ->

                            var showPriorityMenu by remember(request.id) {
                                mutableStateOf(false)
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    selectedRequest = request
                                }
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        request.title,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text("Category: ${request.category.name}")
                                    Text("Status: ${request.status.name}")
                                    Text("Priority: ${request.priority.name}")
                                    Text("Location: ${request.location}")

                                    // Approve and reject only submitted requests
                                    if (request.status == RequestStatus.SUBMITTED) {
                                        Row {
                                            TextButton(
                                                onClick = {
                                                    selectedRequest = request
                                                    reviewStatus = RequestStatus.APPROVED
                                                    reviewReason = ""
                                                }
                                            ) {
                                                Text("Approve")
                                            }

                                            TextButton(
                                                onClick = {
                                                    selectedRequest = request
                                                    reviewStatus = RequestStatus.REJECTED
                                                    reviewReason = ""
                                                }
                                            ) {
                                                Text("Reject")
                                            }
                                        }
                                    } else {
                                        Text(
                                            "Current status: ${request.status.name}"
                                        )
                                    }
                                    // Verify completed maintenance work
                                    if (request.status == RequestStatus.PENDING_VERIFICATION) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    selectedRequest = request
                                                    verificationDecision = true
                                                    reviewReason = ""
                                                }
                                            ) {
                                                Text("Approve Work")
                                            }

                                            TextButton(
                                                onClick = {
                                                    selectedRequest = request
                                                    verificationDecision = false
                                                    reviewReason = ""
                                                }
                                            ) {
                                                Text("Reject Work")
                                            }
                                        }
                                    }

                                    // Priority selection
                                    Box {
                                        TextButton(
                                            onClick = {
                                                showPriorityMenu = true
                                            }
                                        ) {
                                            Text("Change priority")
                                        }

                                        DropdownMenu(
                                            expanded = showPriorityMenu,
                                            onDismissRequest = {
                                                showPriorityMenu = false
                                            }
                                        ) {
                                            RequestPriority.entries.forEach { priority ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(priority.name)
                                                    },
                                                    onClick = {
                                                        onUpdatePriority(
                                                            request,
                                                            priority
                                                        )
                                                        showPriorityMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Request details dialog with uploaded photos
    if (
        selectedRequest != null &&
        reviewStatus == null &&
        verificationDecision == null
    ) {
        val request = selectedRequest!!

        AlertDialog(
            onDismissRequest = {
                selectedRequest = null
            },
            title = {
                Text(request.title)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 450.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(request.description)

                    Text("Category: ${request.category}")
                    Text("Location: ${request.location}")
                    Text("Status: ${request.status}")
                    Text("Priority: ${request.priority}")
                    if (request.status == RequestStatus.PENDING_VERIFICATION ||
                        request.status == RequestStatus.COMPLETED ||
                        request.resolutionNotes != null ||
                        request.completionPhotoUrls.isNotEmpty()
                    ) {
                        Spacer(modifier = Modifier.height(1.dp))

                        Text(
                            "Maintenance Completion Evidence",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Resolution Notes:")

                        Text(
                            request.resolutionNotes
                                ?: "No resolution notes provided."
                        )

                        Text("Completion Photos:")

                        if (request.completionPhotoUrls.isEmpty()) {
                            Text("No completion photos uploaded.")
                        } else {
                            request.completionPhotoUrls.forEachIndexed { index, imageUrl ->
                                Text("Completion Photo ${index + 1}")

                                AsyncImage(
                                    model = imageUrl,
                                    contentDescription = "Completion photo ${index + 1}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(1.dp))

                    Text(
                        "Uploaded Photos",
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (request.imageUrls.isEmpty()) {
                        Text("No photos uploaded.")
                    } else {
                        request.imageUrls.forEachIndexed { index, imageUrl ->
                            Text("Photo ${index + 1}")

                            AsyncImage(
                                model = imageUrl,
                                contentDescription = "Maintenance request photo ${index + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedRequest = null
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }

    // Approval and rejection dialog
    if (selectedRequest != null && reviewStatus != null) {

        AlertDialog(
            onDismissRequest = {
                selectedRequest = null
                reviewStatus = null
                reviewReason = ""
            },
            title = {
                Text(
                    if (reviewStatus == RequestStatus.APPROVED) {
                        "Approve request"
                    } else {
                        "Reject request"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = reviewReason,
                    onValueChange = {
                        reviewReason = it
                    },
                    label = {
                        Text("Reason (required)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reviewReason.isNotBlank(),
                    onClick = {
                        onReviewRequest(
                            selectedRequest!!.id,
                            reviewStatus!!,
                            reviewReason.trim()
                        )

                        selectedRequest = null
                        reviewStatus = null
                        reviewReason = ""
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedRequest = null
                        reviewStatus = null
                        reviewReason = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
    // Completed work verification dialog
    if (selectedRequest != null && verificationDecision != null) {
        AlertDialog(
            onDismissRequest = {
                selectedRequest = null
                verificationDecision = null
                reviewReason = ""
            },
            title = {
                Text(
                    if (verificationDecision == true) {
                        "Approve completed work"
                    } else {
                        "Reject completed work"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = reviewReason,
                    onValueChange = {
                        reviewReason = it
                    },
                    label = {
                        Text("Verification reason (required)")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = reviewReason.isNotBlank(),
                    onClick = {
                        onVerifyWork(
                            selectedRequest!!.id,
                            verificationDecision!!,
                            reviewReason.trim()
                        )

                        selectedRequest = null
                        verificationDecision = null
                        reviewReason = ""
                    }
                ) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedRequest = null
                        verificationDecision = null
                        reviewReason = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
