package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.cit.airlogix.ui.viewmodel.ProfileUiState
import com.cit.airlogix.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecurityScreen(
        viewModel: ProfileViewModel,
        onBack: () -> Unit,
        onAccountDeleted: () -> Unit
) {
        var currentPassword by remember { mutableStateOf("") }
        var newPassword by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }
        var showCurrent by remember { mutableStateOf(false) }
        var showNew by remember { mutableStateOf(false) }
        var showDeleteDialog by remember { mutableStateOf(false) }
        val uiState by viewModel.uiState.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(uiState) {
                if (uiState is ProfileUiState.Success) {
                        snackbarHostState.showSnackbar((uiState as ProfileUiState.Success).message)
                        currentPassword = ""
                        newPassword = ""
                        confirmPassword = ""
                        viewModel.resetState()
                } else if (uiState is ProfileUiState.Error) {
                        snackbarHostState.showSnackbar((uiState as ProfileUiState.Error).message)
                        viewModel.resetState()
                }
        }

        if (showDeleteDialog) {
                AlertDialog(
                        onDismissRequest = { showDeleteDialog = false },
                        title = { Text("Delete Account") },
                        text = {
                                Text("Are you sure? This action is permanent and cannot be undone.")
                        },
                        confirmButton = {
                                TextButton(
                                        onClick = {
                                                showDeleteDialog = false
                                                viewModel.deleteAccount { onAccountDeleted() }
                                        }
                                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                        },
                        dismissButton = {
                                TextButton(onClick = { showDeleteDialog = false }) {
                                        Text("Cancel")
                                }
                        }
                )
        }

        Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                        TopAppBar(
                                title = { Text("Privacy & Security") },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                        }
                                }
                        )
                }
        ) { padding ->
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(padding)
                                        .verticalScroll(rememberScrollState())
                                        .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                        Text(
                                "Change Password",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                        )

                        OutlinedTextField(
                                value = currentPassword,
                                onValueChange = { currentPassword = it },
                                label = { Text("Current Password") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                visualTransformation =
                                        if (showCurrent) VisualTransformation.None
                                        else PasswordVisualTransformation(),
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Password),
                                trailingIcon = {
                                        IconButton(onClick = { showCurrent = !showCurrent }) {
                                                Icon(
                                                        if (showCurrent) Icons.Default.VisibilityOff
                                                        else Icons.Default.Visibility,
                                                        null
                                                )
                                        }
                                }
                        )
                        OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                label = { Text("New Password") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                visualTransformation =
                                        if (showNew) VisualTransformation.None
                                        else PasswordVisualTransformation(),
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Password),
                                trailingIcon = {
                                        IconButton(onClick = { showNew = !showNew }) {
                                                Icon(
                                                        if (showNew) Icons.Default.VisibilityOff
                                                        else Icons.Default.Visibility,
                                                        null
                                                )
                                        }
                                }
                        )
                        OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Confirm New Password") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Password),
                                isError =
                                        confirmPassword.isNotEmpty() &&
                                                confirmPassword != newPassword,
                                supportingText = {
                                        if (confirmPassword.isNotEmpty() &&
                                                        confirmPassword != newPassword
                                        )
                                                Text(
                                                        "Passwords do not match",
                                                        color = MaterialTheme.colorScheme.error
                                                )
                                }
                        )

                        Button(
                                onClick = {
                                        viewModel.changePassword(currentPassword, newPassword)
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                enabled =
                                        uiState !is ProfileUiState.Loading &&
                                                currentPassword.isNotBlank() &&
                                                newPassword.isNotBlank() &&
                                                newPassword == confirmPassword
                        ) {
                                if (uiState is ProfileUiState.Loading)
                                        CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                        )
                                else Text("Update Password", fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))

                        Text(
                                "Danger Zone",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                        )

                        OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors =
                                        ButtonDefaults.outlinedButtonColors(
                                                contentColor = MaterialTheme.colorScheme.error
                                        ),
                                border =
                                        ButtonDefaults.outlinedButtonBorder.copy(
                                                brush =
                                                        androidx.compose.ui.graphics.SolidColor(
                                                                MaterialTheme.colorScheme.error
                                                        )
                                        )
                        ) { Text("Delete My Account", fontWeight = FontWeight.SemiBold) }
                }
        }
}
