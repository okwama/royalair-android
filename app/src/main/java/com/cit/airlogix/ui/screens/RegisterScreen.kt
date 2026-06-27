package com.cit.airlogix.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.R
import com.cit.airlogix.ui.viewmodel.AuthState
import com.cit.airlogix.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
        viewModel: AuthViewModel,
        onRegisterSuccess: () -> Unit,
        onNavigateToLogin: () -> Unit
) {
        var firstName by remember { mutableStateOf("") }
        var lastName by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        val authState by viewModel.authState.collectAsState()

        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                ) {
                        Spacer(modifier = Modifier.height(30.dp))

                        // Logo
                        Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Airlogix Logo",
                                modifier = Modifier.size(90.dp).clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                text = stringResource(R.string.create_account),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                                text = stringResource(R.string.join_airlogix),
                                fontSize = 14.sp,
                                modifier = Modifier.alpha(0.6f)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // First Name Field
                        OutlinedTextField(
                                value = firstName,
                                onValueChange = { firstName = it },
                                placeholder = { Text(stringResource(R.string.first_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = {
                                        Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 12.dp)
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                        modifier =
                                                                Modifier.width(1.dp)
                                                                        .height(24.dp)
                                                                        .background(
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onSurfaceVariant
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.3f
                                                                                        )
                                                                        )
                                                )
                                        }
                                },
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Last Name Field
                        OutlinedTextField(
                                value = lastName,
                                onValueChange = { lastName = it },
                                placeholder = { Text(stringResource(R.string.last_name)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = {
                                        Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 12.dp)
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Person,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                        modifier =
                                                                Modifier.width(1.dp)
                                                                        .height(24.dp)
                                                                        .background(
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onSurfaceVariant
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.3f
                                                                                        )
                                                                        )
                                                )
                                        }
                                },
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Email Field
                        OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = { Text(stringResource(R.string.email_address)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = {
                                        Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 12.dp)
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Email,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                        modifier =
                                                                Modifier.width(1.dp)
                                                                        .height(24.dp)
                                                                        .background(
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onSurfaceVariant
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.3f
                                                                                        )
                                                                        )
                                                )
                                        }
                                },
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Phone Field
                        OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = { Text(stringResource(R.string.phone_number)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = {
                                        Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 12.dp)
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Phone,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                        modifier =
                                                                Modifier.width(1.dp)
                                                                        .height(24.dp)
                                                                        .background(
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onSurfaceVariant
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.3f
                                                                                        )
                                                                        )
                                                )
                                        }
                                },
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Password Field
                        OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = { Text(stringResource(R.string.password)) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                leadingIcon = {
                                        Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 12.dp)
                                        ) {
                                                Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Box(
                                                        modifier =
                                                                Modifier.width(1.dp)
                                                                        .height(24.dp)
                                                                        .background(
                                                                                MaterialTheme
                                                                                        .colorScheme
                                                                                        .onSurfaceVariant
                                                                                        .copy(
                                                                                                alpha =
                                                                                                        0.3f
                                                                                        )
                                                                        )
                                                )
                                        }
                                },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions =
                                        KeyboardOptions(keyboardType = KeyboardType.Password),
                                singleLine = true
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                                onClick = {
                                        viewModel.register(
                                                firstName,
                                                lastName,
                                                email,
                                                phone,
                                                password
                                        )
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                enabled = authState !is AuthState.Loading
                        ) {
                                if (authState is AuthState.Loading) {
                                        CircularProgressIndicator(
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                modifier = Modifier.size(24.dp),
                                                strokeWidth = 2.dp
                                        )
                                } else {
                                        Text(
                                                stringResource(R.string.register),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(onClick = onNavigateToLogin) {
                                Text(
                                        text = stringResource(R.string.already_have_account),
                                        color = MaterialTheme.colorScheme.primary
                                )
                        }

                        if (authState is AuthState.Error) {
                                Text(
                                        text = (authState as AuthState.Error).message,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 16.dp),
                                        fontSize = 14.sp
                                )
                        }
                }
        }

        LaunchedEffect(authState) {
                if (authState is AuthState.Success) {
                        onRegisterSuccess()
                }
        }
}
