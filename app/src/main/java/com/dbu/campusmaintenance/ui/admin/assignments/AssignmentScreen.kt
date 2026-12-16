
package com.dbu.campusmaintenance.ui.admin.assignments

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dbu.campusmaintenance.data.model.UserProfile
import com.dbu.campusmaintenance.domain.model.MaintenanceRequest
import com.dbu.campusmaintenance.viewmodel.AssignmentUiState
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentScreen(
    uiState: AssignmentUiState,
    onAssignRequest: (String, String) -> Unit,
    onRefresh: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Staff Assignment") },
                actions = {
                    TextButton(onClick = onRefresh) {
                        Text("Refresh")
                    }
                }
            )
        }
    ) { paddingValues ->

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                ) {
                    uiState.errorMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    uiState.successMessage?.let {
                        Text(it, color = MaterialTheme.colorScheme.primary)
                    }

                    if (uiState.approvedRequests.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No approved requests waiting for assignment.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = uiState.approvedRequests,
                                key = { it.id }

                            ) { request ->
                                AssignmentRequestCard(
                                    request = request,
                                    staff = uiState.availableStaff,
                                    isAssigning =
                                        uiState.assigningRequestId == request.id,
                                    onAssign = { staffUid ->
                                        onAssignRequest(request.id, staffUid)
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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignmentRequestCard(
    request: MaintenanceRequest,
    staff: List<UserProfile>,
    isAssigning: Boolean,
    onAssign: (String) -> Unit
) {
    var selectedStaffUid by remember(request.id) {
        mutableStateOf("")
    }

    var dropdownExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = request.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Category: ${request.category.name}")
            Text("Location: ${request.location}")
            Text("Priority: ${request.priority.name}")

            Spacer(modifier = Modifier.height(1.dp))

            if (staff.isEmpty()) {
                Text(
                    text = "No active maintenance staff available.",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = {
                        dropdownExpanded = !dropdownExpanded
                    }
                ) {
                    OutlinedTextField(
                        value = staff.firstOrNull {
                            it.uid == selectedStaffUid
                        }?.fullName ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Select maintenance staff") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                expanded = dropdownExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = {
                            dropdownExpanded = false
                        }
                    ) {
                        staff.forEach { member ->
                            DropdownMenuItem(
                                text = {
                                    Text(member.fullName)
                                },
                                onClick = {
                                    selectedStaffUid = member.uid
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        onAssign(selectedStaffUid)
                    },
                    enabled = selectedStaffUid.isNotBlank() && !isAssigning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isAssigning) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Assign Staff")
                    }
                }
            }
        }
    }
}
