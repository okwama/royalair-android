package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.cit.airlogix.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(onBack: () -> Unit) {
        Scaffold(
                topBar = {
                        TopAppBar(
                                title = { Text(stringResource(R.string.help_center)) },
                                navigationIcon = {
                                        IconButton(onClick = onBack) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                        }
                                }
                        )
                }
        ) { padding ->
                Column(
                        Modifier.fillMaxSize().padding(padding).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                        Text(
                                stringResource(R.string.how_can_we_help),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                        )

                        ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(4.dp)) {
                                        HelpItem(
                                                Icons.Default.FlightTakeoff,
                                                stringResource(R.string.booking_flights),
                                                stringResource(R.string.booking_flights_desc)
                                        )
                                        HorizontalDivider(
                                                modifier = Modifier.padding(start = 56.dp)
                                        )
                                        HelpItem(
                                                Icons.Default.CreditCard,
                                                stringResource(R.string.payments),
                                                stringResource(R.string.payments_desc)
                                        )
                                        HorizontalDivider(
                                                modifier = Modifier.padding(start = 56.dp)
                                        )
                                        HelpItem(
                                                Icons.Default.AccountCircle,
                                                stringResource(R.string.account),
                                                stringResource(R.string.account_desc)
                                        )
                                        HorizontalDivider(
                                                modifier = Modifier.padding(start = 56.dp)
                                        )
                                        HelpItem(
                                                Icons.Default.Star,
                                                stringResource(R.string.airlogix_club),
                                                stringResource(R.string.airlogix_club_desc)
                                        )
                                }
                        }

                        Spacer(Modifier.height(8.dp))
                        Text(
                                stringResource(R.string.contact_us),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                        )

                        ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                                Column(Modifier.padding(4.dp)) {
                                        ListItem(
                                                leadingContent = {
                                                        Icon(
                                                                Icons.Default.Email,
                                                                null,
                                                                tint =
                                                                        MaterialTheme.colorScheme
                                                                                .primary
                                                        )
                                                },
                                                headlineContent = { Text(stringResource(R.string.email_support)) },
                                                supportingContent = { Text("support@airlogix.com") }
                                        )
                                        HorizontalDivider(
                                                modifier = Modifier.padding(start = 56.dp)
                                        )
                                        ListItem(
                                                leadingContent = {
                                                        Icon(
                                                                Icons.Default.Phone,
                                                                null,
                                                                tint =
                                                                        MaterialTheme.colorScheme
                                                                                .primary
                                                        )
                                                },
                                                headlineContent = { Text(stringResource(R.string.call_center)) },
                                                supportingContent = {
                                                        Text("+254 800 123 456 · 24/7")
                                                }
                                        )
                                }
                        }
                }
        }
}

@Composable
private fun HelpItem(icon: ImageVector, title: String, subtitle: String) {
        ListItem(
                leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) },
                headlineContent = { Text(title, fontWeight = FontWeight.Medium) },
                supportingContent = { Text(subtitle, fontSize = 12.sp) },
                trailingContent = {
                        Icon(
                                Icons.Default.ChevronRight,
                                null,
                                tint = MaterialTheme.colorScheme.onSurface.copy(0.3f)
                        )
                }
        )
}
