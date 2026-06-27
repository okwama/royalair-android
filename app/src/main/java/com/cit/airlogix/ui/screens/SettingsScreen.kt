package com.cit.airlogix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.local.SessionManager
import com.cit.airlogix.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(sessionManager: SessionManager, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val isBiometricEnabled by sessionManager.isBiometricEnabled.collectAsState(initial = false)

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text(stringResource(R.string.settings)) },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cancel))
                            }
                        }
                )
            }
    ) { padding ->
        Column(
                modifier =
                        Modifier.fillMaxSize()
                                .background(MaterialTheme.colorScheme.background)
                                .padding(padding)
                                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                    text = stringResource(R.string.security),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    SettingsToggleRow(
                            icon = {
                                Icon(
                                        Icons.Default.Fingerprint,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            title = stringResource(R.string.biometric_login),
                            subtitle = stringResource(R.string.biometric_desc),
                            checked = isBiometricEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { sessionManager.setBiometricEnabled(enabled) }
                            }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                    text = stringResource(R.string.preferences),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(4.dp)) {
                    var notificationsEnabled by remember { mutableStateOf(true) }
                    SettingsToggleRow(
                            icon = {
                                Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                )
                            },
                            title = stringResource(R.string.push_notifications),
                            subtitle = stringResource(R.string.push_notifications_desc),
                            checked = notificationsEnabled,
                            onCheckedChange = { notificationsEnabled = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                    text = stringResource(R.string.about),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 8.dp)
            )

            ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                ListItem(
                        leadingContent = {
                            Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        headlineContent = { Text(stringResource(R.string.app_version)) },
                        supportingContent = { Text(stringResource(R.string.airlogix_version)) }
                )
            }
        }
    }
}

@Composable
private fun SettingsToggleRow(
        icon: @Composable () -> Unit,
        title: String,
        subtitle: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
            leadingContent = icon,
            headlineContent = { Text(title, fontWeight = FontWeight.Medium) },
            supportingContent = { Text(subtitle, fontSize = 12.sp) },
            trailingContent = { Switch(checked = checked, onCheckedChange = onCheckedChange) }
    )
}
