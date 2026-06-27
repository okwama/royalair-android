package com.cit.airlogix.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cit.airlogix.R
import com.cit.airlogix.ui.viewmodel.ProfileUiState
import com.cit.airlogix.ui.viewmodel.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalInfoScreen(viewModel: ProfileViewModel, onBack: () -> Unit) {
        val user by viewModel.user.collectAsState()
        val uiState by viewModel.uiState.collectAsState()
        val context = LocalContext.current

        var firstName by remember(user) { mutableStateOf(user?.firstName ?: "") }
        var lastName by remember(user) { mutableStateOf(user?.lastName ?: "") }
        var email by remember(user) { mutableStateOf(user?.email ?: "") }
        var phone by remember(user) { mutableStateOf(user?.phoneNumber ?: "") }

        // Photo picker
        val photoPicker =
                rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                        uri?.let { viewModel.uploadPhoto(context, it) }
                }

        val snackbarHostState = remember { SnackbarHostState() }
        LaunchedEffect(uiState) {
                if (uiState is ProfileUiState.Success) {
                        snackbarHostState.showSnackbar((uiState as ProfileUiState.Success).message)
                        viewModel.resetState()
                } else if (uiState is ProfileUiState.Error) {
                        snackbarHostState.showSnackbar((uiState as ProfileUiState.Error).message)
                        viewModel.resetState()
                }
        }

        Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                        TopAppBar(
                                title = { Text(stringResource(R.string.personal_information)) },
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
                                stringResource(R.string.edit_profile_details),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )

                        OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                label = { Text(stringResource(R.string.first_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                        )

                        OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                label = { Text(stringResource(R.string.last_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                        )

                        OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text(stringResource(R.string.email)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text(stringResource(R.string.phone_number)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        Button(
                                onClick = {
                                        viewModel.updateProfile(firstName, lastName, email, phone)
                                },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                enabled = uiState !is ProfileUiState.Loading
                        ) {
                                if (uiState is ProfileUiState.Loading)
                                        CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                strokeWidth = 2.dp
                                        )
                                else Text(stringResource(R.string.save_changes), fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                                onClick = { photoPicker.launch("image/*") },
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                shape = RoundedCornerShape(12.dp)
                        ) { Text(stringResource(R.string.change_profile_photo)) }
                }
        }
}
