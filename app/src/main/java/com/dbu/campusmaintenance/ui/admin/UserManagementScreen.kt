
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dbu.campusmaintenance.data.model.UsernameGenerator
import com.dbu.campusmaintenance.data.remote.BackendUserService
import com.dbu.campusmaintenance.data.remote.ManagedUser
import com.dbu.campusmaintenance.viewmodel.UserManagementViewModel
import kotlinx.coroutines.launch
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import java.io.File

private val Navy = Color(0xFF101C36)
private val Gold = Color(0xFFD6AD60)
private val PageBackground = Color(0xFFF5F6FA)
private val MutedText = Color(0xFF788399)
private val SuccessGreen = Color(0xFF287A50)
private val DangerRed = Color(0xFFB42318)

@Composable
fun UserManagementScreen(
    onBack: () -> Unit,
    viewModel: UserManagementViewModel = viewModel()
) {
    var selectedRole by remember { mutableStateOf("STUDENT") }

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

    var selectedUser by remember { mutableStateOf<ManagedUser?>(null) }
    var selectedStatus by remember { mutableStateOf("") }
    var isUpdatingStatus by remember { mutableStateOf(false) }

    var resetUser by remember { mutableStateOf<ManagedUser?>(null) }
    var isResettingPassword by remember { mutableStateOf(false) }

    var resetUsername by remember { mutableStateOf("") }
    var resetTemporaryPassword by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var selectedExcelFile by remember {
        mutableStateOf<File?>(null)
    }

    val isImporting by viewModel.isImporting.collectAsState()
    val importResult by viewModel.importResult.collectAsState()

    val excelPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->

        if (uri != null) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                    ?: throw Exception("Cannot open selected file.")

                val tempFile = File(
                    context.cacheDir,
                    "student_import.xlsx"
                )

                inputStream.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                selectedExcelFile = tempFile
                errorMessage = ""
                successMessage = ""
                viewModel.clearImportResult()

            } catch (e: Exception) {
                errorMessage = e.message ?: "Could not read Excel file."
            }
        }
    }
    val backendUserService = remember { BackendUserService() }

    val isStudent = selectedRole == "STUDENT"

    val users by viewModel.users.collectAsState()
    val isLoadingUsers by viewModel.isLoading.collectAsState()
    val usersError by viewModel.error.collectAsState()
    val statusMessage by viewModel.message.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadUsers()
    }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            successMessage = statusMessage!!
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PageBackground)
    ) {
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
                    text = "Manage University Accounts",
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
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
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

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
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
                            placeholder = "Example: DBU123456",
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

                    Row(verticalAlignment = Alignment.CenterVertically) {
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
                            }
                        ) {
                            Text(
                                "Generate",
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

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            if (successMessage.isNotBlank()) {
                Text(
                    text = successMessage,
                    color = SuccessGreen,
                    fontSize = 13.sp
                )
            }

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
                            color = SuccessGreen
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

                        isStudent &&
                                !Regex("^DBU\\d{6}$").matches(
                                    studentId.trim().uppercase()
                                ) -> {
                            errorMessage =
                                "Student ID must be DBU followed by exactly 6 digits."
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
                                    val account = backendUserService.createAccount(
                                        fullName = fullName,
                                        department = department,
                                        role = selectedRole,
                                        studentId = if (isStudent) {
                                            studentId.trim().uppercase()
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

                                    fullName = ""
                                    studentId = ""
                                    department = ""
                                    year = ""

                                    generatedUsername =
                                        UsernameGenerator.generateCandidate()

                                    viewModel.loadUsers()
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
                colors = ButtonDefaults.buttonColors(containerColor = Navy)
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "BULK STUDENT IMPORT",
                        color = Navy,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    Text(
                        text = "Import multiple student accounts using an Excel spreadsheet.",
                        color = MutedText,
                        fontSize = 13.sp
                    )

                    OutlinedButton(
                        onClick = {
                            excelPicker.launch(
                                arrayOf(
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isImporting
                    ) {
                        Text("Choose Excel File (.xlsx)")
                    }

                    selectedExcelFile?.let { file ->
                        Text(
                            text = "Selected: ${file.name}",
                            color = SuccessGreen,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            selectedExcelFile?.let {
                                viewModel.importStudentsFromExcel(it)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = selectedExcelFile != null && !isImporting,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Navy
                        )
                    ) {
                        if (isImporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Import Students")
                        }
                    }

                    importResult?.let { result ->
                        Text(
                            text = "Successfully imported: ${result.importedCount}",
                            color = SuccessGreen,
                            fontWeight = FontWeight.Bold
                        )

                        if (result.errors.isNotEmpty()) {
                            Text(
                                text = "Import errors:",
                                color = DangerRed,
                                fontWeight = FontWeight.Bold
                            )

                            result.errors.forEach { error ->
                                Text(
                                    text = "• $error",
                                    color = DangerRed,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        if (result.imported.isNotEmpty()) {
                            Text(
                                text = "Temporary credentials",
                                color = Navy,
                                fontWeight = FontWeight.Bold
                            )

                            result.imported.forEach { account ->
                                Text(
                                    text = "Username: ${account.username}\nTemporary password: ${account.temporaryPassword}",
                                    color = Navy,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFE0E4EC))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Existing Accounts",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Navy
                    )

                    TextButton(
                        onClick = { viewModel.loadUsers() },
                        enabled = !isLoadingUsers
                    ) {
                        Text("Refresh", color = Navy)
                    }
                }

                if (isLoadingUsers) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Navy)
                    }
                }

                if (usersError != null) {
                    Text(
                        text = usersError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp
                    )
                }

                if (!isLoadingUsers && users.isEmpty() && usersError == null) {
                    Text(
                        text = "No accounts found.",
                        color = MutedText,
                        fontSize = 14.sp
                    )
                }

                users.forEach { user ->
                    ManagedUserCard(
                        user = user,
                        onActivate = {
                            selectedUser = user
                            selectedStatus = "ACTIVE"
                        },
                        onDisable = {
                            selectedUser = user
                            selectedStatus = "DISABLED"
                        },
                        onResetPassword = {
                            resetUser = user
                        }
                    )
                }
            }
        }
    }

    // Account activation and disable confirmation dialog.
    val userToUpdate = selectedUser

    if (userToUpdate != null) {
        val activating = selectedStatus == "ACTIVE"

        AlertDialog(
            onDismissRequest = {
                if (!isUpdatingStatus) selectedUser = null
            },
            title = {
                Text(if (activating) "Activate Account?" else "Disable Account?")
            },
            text = {
                Text(
                    if (activating) {
                        "Activate ${userToUpdate.fullName}'s account? They will be able to sign in and must change their temporary password."
                    } else {
                        "Disable ${userToUpdate.fullName}'s account? They will no longer be able to sign in."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isUpdatingStatus,
                    onClick = {
                        isUpdatingStatus = true
                        viewModel.updateAccountStatus(
                            userToUpdate.uid,
                            selectedStatus
                        )
                        selectedUser = null
                        isUpdatingStatus = false
                    }
                ) {
                    Text(
                        text = if (activating) "Activate" else "Disable",
                        color = if (activating) SuccessGreen else DangerRed
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isUpdatingStatus,
                    onClick = { selectedUser = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Password reset confirmation dialog.
    val userToReset = resetUser

    if (userToReset != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isResettingPassword) resetUser = null
            },
            title = {
                Text("Reset Account Password?")
            },
            text = {
                Text(
                    "Generate a new temporary password for ${userToReset.fullName}? Their next login will require a password change."
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isResettingPassword,
                    onClick = {
                        scope.launch {
                            isResettingPassword = true
                            errorMessage = ""
                            successMessage = ""
                            resetTemporaryPassword = ""
                            resetUsername = ""

                            try {
                                val result =
                                    backendUserService.resetManagedUserPassword(
                                        userToReset.uid
                                    )

                                resetUsername = result.username
                                resetTemporaryPassword = result.temporaryPassword

                                successMessage =
                                    "Password reset successfully. Share the temporary credentials securely."

                                viewModel.loadUsers()
                            } catch (e: Exception) {
                                errorMessage = e.message
                                    ?: "Failed to reset account password."
                            } finally {
                                isResettingPassword = false
                                resetUser = null
                            }
                        }
                    }
                ) {
                    if (isResettingPassword) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Reset Password", color = DangerRed)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isResettingPassword,
                    onClick = { resetUser = null }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // Display newly generated temporary password.
    if (resetTemporaryPassword.isNotBlank()) {
        AlertDialog(
            onDismissRequest = {
                resetTemporaryPassword = ""
                resetUsername = ""
            },
            title = {
                Text("Password Reset Successful")
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Username: $resetUsername")

                    Text(
                        text = "Temporary password:",
                        fontWeight = FontWeight.SemiBold
                    )

                    Surface(
                        color = PageBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = resetTemporaryPassword,
                            modifier = Modifier.padding(12.dp),
                            color = Navy,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Share this password securely. The user must change it at their next login.",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        resetTemporaryPassword = ""
                        resetUsername = ""
                    }
                ) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun ManagedUserCard(
    user: ManagedUser,
    onActivate: () -> Unit,
    onDisable: () -> Unit,
    onResetPassword: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(
                text = user.fullName,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Navy
            )

            Text("Username: ${user.username}")
            Text("Role: ${user.role}")
            Text("Department: ${user.department}")

            user.studentId?.let {
                Text("Student ID: $it")
            }

            user.year?.let {
                Text("Academic Year: $it")
            }

            Text(
                text = "Status: ${user.accountStatus}",
                color = when (user.accountStatus) {
                    "ACTIVE" -> SuccessGreen
                    "DISABLED" -> DangerRed
                    else -> MutedText
                },
                fontWeight = FontWeight.SemiBold
            )

            when (user.accountStatus) {
                "PENDING_ACTIVATION", "DISABLED" -> {
                    Button(
                        onClick = onActivate,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SuccessGreen
                        )
                    ) {
                        Text("Activate Account")
                    }
                }

                "ACTIVE" -> {
                    OutlinedButton(
                        onClick = onDisable,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = DangerRed
                        ),
                        border = BorderStroke(1.dp, DangerRed)
                    ) {
                        Text("Disable Account")
                    }

                    OutlinedButton(
                        onClick = onResetPassword,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Navy
                        ),
                        border = BorderStroke(1.dp, Navy)
                    ) {
                        Text("Reset Password")
                    }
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
        border = if (selected) null else BorderStroke(1.dp, Color.LightGray)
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
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
                Text(text = placeholder, color = MutedText)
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
