
package com.dbu.campusmaintenance.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbu.campusmaintenance.data.model.UsernameGenerator
import com.dbu.campusmaintenance.data.remote.BackendUserService
import kotlinx.coroutines.launch

private val Navy = Color(0xFF101C36)
private val Gold = Color(0xFFD6AD60)
private val PageBackground = Color(0xFFF5F6FA)
private val MutedText = Color(0xFF788399)

@Composable
fun UserManagementScreen(
    onBack: () -> Unit
) {
    var selectedRole by remember {
        mutableStateOf("STUDENT")
    }

    var fullName by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    var generatedUsername by remember {
        mutableStateOf(UsernameGenerator.generateCandidate())
    }

    var isCreating by remember { mutableStateOf(false) }

    var createdUsername by remember { mutableStateOf("") }
    var createdPassword by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val backendUserService = remember { BackendUserService() }

    val isStudent = selectedRole == "STUDENT"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {

        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column {
                Text(
                    text = "USER MANAGEMENT",
                    color = Gold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "Create University Account",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Introduction
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "New Account",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Navy
                )

                Text(
                    text = "Prepare an account for a student or maintenance staff member.",
                    fontSize = 14.sp,
                    color = MutedText
                )
            }

            // Role selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ACCOUNT TYPE",
                        color = MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        RoleOption(
                            title = "Student",
                            selected = isStudent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedRole = "STUDENT"
                                errorMessage = ""
                                successMessage = ""
                                createdUsername = ""
                                createdPassword = ""
                            }
                        )

                        RoleOption(
                            title = "Maintenance Staff",
                            selected = !isStudent,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedRole = "MAINTENANCE_STAFF"
                                errorMessage = ""
                                successMessage = ""
                                createdUsername = ""
                                createdPassword = ""
                            }
                        )
                    }
                }
            }

            // Personal information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "PERSONAL INFORMATION",
                        color = MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    FormField(
                        label = "Full Name",
                        value = fullName,
                        placeholder = "Enter full name",
                        onValueChange = {
                            fullName = it
                            errorMessage = ""
                            successMessage = ""
                        }
                    )

                    if (isStudent) {
                        FormField(
                            label = "University Student ID",
                            value = studentId,
                            placeholder = "Example: DBU1601283",
                            onValueChange = {
                                studentId = it
                                errorMessage = ""
                                successMessage = ""
                            }
                        )
                    }

                    FormField(
                        label = "Department",
                        value = department,
                        placeholder = "Enter department",
                        onValueChange = {
                            department = it
                            errorMessage = ""
                            successMessage = ""
                        }
                    )

                    if (isStudent) {
                        FormField(
                            label = "Academic Year",
                            value = year,
                            placeholder = "Example: 3",
                            onValueChange = {
                                year = it
                                errorMessage = ""
                                successMessage = ""
                            }
                        )
                    }
                }
            }

            // Account credentials
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Navy.copy(alpha = 0.05f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ACCOUNT CREDENTIALS",
                        color = Navy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Text(
                        text = "Username format preview",
                        color = MutedText,
                        fontSize = 13.sp
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = generatedUsername,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        TextButton(
                            onClick = {
                                generatedUsername =
                                    UsernameGenerator.generateCandidate()
                                errorMessage = ""
                                successMessage = ""
                            }
                        ) {
                            Text(
                                text = "Generate",
                                color = Navy,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "The backend generates and reserves the actual unique username. A temporary password is generated during account creation.",
                        color = MutedText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // Error message
            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // Success message
            if (successMessage.isNotBlank()) {
                Text(
                    text = successMessage,
                    color = Color(0xFF287A50),
                    fontSize = 13.sp
                )
            }

            // Created account credentials
            if (createdUsername.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ACCOUNT CREATED SUCCESSFULLY",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF287A50)
                        )

                        Text("Username: $createdUsername")

                        Text("Temporary password: $createdPassword")

                        Text(
                            text = "Keep these credentials private. The user must change the password at first login.",
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Create account button
            Button(
                onClick = {
                    errorMessage = ""
                    successMessage = ""
                    createdUsername = ""
                    createdPassword = ""

                    when {
                        fullName.isBlank() -> {
                            errorMessage = "Please enter the full name."
                        }

                        department.isBlank() -> {
                            errorMessage = "Please enter the department."
                        }

                        isStudent && studentId.isBlank() -> {
                            errorMessage = "Please enter the student ID."
                        }

                        isStudent && year.toIntOrNull() == null -> {
                            errorMessage = "Academic year must be a number."
                        }

                        isStudent && (year.toIntOrNull() ?: 0) < 1 -> {
                            errorMessage = "Academic year must be at least 1."
                        }

                        else -> {
                            isCreating = true

                            scope.launch {
                                try {
                                    val account =
                                        backendUserService.createAccount(
                                            fullName = fullName,
                                            department = department,
                                            role = selectedRole,
                                            studentId = if (isStudent) {
                                                studentId
                                            } else {
                                                null
                                            },
                                            year = if (isStudent) {
                                                year.toIntOrNull()
                                            } else {
                                                null
                                            }
                                        )

                                    createdUsername = account.username
                                    createdPassword = account.temporaryPassword

                                    successMessage =
                                        "University account created successfully."

                                    // Clear the form after success.
                                    fullName = ""
                                    studentId = ""
                                    department = ""
                                    year = ""

                                    generatedUsername =
                                        UsernameGenerator.generateCandidate()

                                } catch (e: Exception) {
                                    errorMessage = e.message
                                        ?: "Account creation failed."
                                } finally {
                                    isCreating = false
                                }
                            }
                        }
                    }
                },
                enabled = !isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Navy
                )
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Create Account",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleOption(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Navy else PageBackground,
        border = if (selected) null else BorderStroke(
            1.dp,
            Color.LightGray
        )
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = title,
                color = if (selected) Color.White else Navy,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Text(
            text = label,
            color = Navy,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = placeholder,
                    color = MutedText
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Gold,
                unfocusedBorderColor = Color(0xFFE0E4EC),
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}
