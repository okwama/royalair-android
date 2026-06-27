package com.cit.airlogix.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
fun LoginScreen(
        viewModel: AuthViewModel,
        onLoginSuccess: () -> Unit,
        onNavigateToRegister: () -> Unit
) {
        var phone by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        val authState by viewModel.authState.collectAsState()

        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                ) {
                        Spacer(modifier = Modifier.height(60.dp))

                        // Official Logo from res/drawable/app_logo.png
                        Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Airlogix Logo",
                                modifier = Modifier.size(140.dp).clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Text(
                                text = stringResource(R.string.sign_in),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                        )

                        Text(
                                text = stringResource(R.string.access_flights_bookings),
                                fontSize = 14.sp,
                                modifier = Modifier.alpha(0.6f)
                        )

                        Spacer(modifier = Modifier.height(48.dp))

                        // Phone / Email Field
                        OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                placeholder = { Text(stringResource(R.string.email_or_phone)) },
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
                                singleLine = true,
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor =
                                                        MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor =
                                                        MaterialTheme.colorScheme.onSurfaceVariant
                                                                .copy(alpha = 0.2f)
                                        )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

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
                                singleLine = true,
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor =
                                                        MaterialTheme.colorScheme.primary,
                                                unfocusedBorderColor =
                                                        MaterialTheme.colorScheme.surfaceVariant
                                                                .copy(alpha = 0.2f)
                                        )
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                                onClick = { viewModel.login(phone, password) },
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
                                                stringResource(R.string.login),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        TextButton(onClick = onNavigateToRegister) {
                                Text(
                                        text = stringResource(R.string.dont_have_account),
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
                        onLoginSuccess()
                }
        }
}
