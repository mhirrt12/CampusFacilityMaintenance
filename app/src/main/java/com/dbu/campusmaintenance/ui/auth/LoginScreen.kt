package com.dbu.campusmaintenance.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.dbu.campusmaintenance.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: (com.dbu.campusmaintenance.data.model.UserProfile) -> Unit
) {
    val state by authViewModel.uiState.collectAsState()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // Color palette
    val backgroundColor = Color(0xFFF8FAFC)
    val primaryBlue = Color(0xFF2563EB)
    val buttonBlue = Color(0xFFB7C9F7)
    val darkText = Color(0xFF1E293B)
    val secondaryText = Color(0xFF64748B)
    val borderColor = Color(0xFFCBD5E1)

    LaunchedEffect(state.userProfile) {
        state.userProfile?.let {
            onLoginSuccess(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Campus Facility Maintenance",
            style = MaterialTheme.typography.headlineSmall,
            color = darkText,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = {
                Text("Username")
            },
            placeholder = {
                Text(
                    "DBU12345678",
                    color = secondaryText
                )
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = darkText,
                unfocusedTextColor = darkText,
                focusedBorderColor = primaryBlue,
                unfocusedBorderColor = borderColor,
                focusedLabelColor = primaryBlue,
                unfocusedLabelColor = secondaryText,
                cursorColor = primaryBlue,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = {
                Text("Password")
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = darkText,
                unfocusedTextColor = darkText,
                focusedBorderColor = primaryBlue,
                unfocusedBorderColor = borderColor,
                focusedLabelColor = primaryBlue,
                unfocusedLabelColor = secondaryText,
                cursorColor = primaryBlue,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                authViewModel.login(username.trim(), password)
            },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = buttonBlue,
                contentColor = darkText,
                disabledContainerColor = buttonBlue.copy(alpha = 0.5f),
                disabledContentColor = darkText.copy(alpha = 0.5f)
            )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = darkText
                )
            } else {
                Text(
                    "Login",
                    color = darkText
                )
            }
        }

        state.error?.let { error ->
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}