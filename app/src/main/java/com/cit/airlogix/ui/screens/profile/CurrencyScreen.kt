package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.ui.viewmodel.PreferencesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(viewModel: PreferencesViewModel, onBack: () -> Unit) {
    val selected by viewModel.selectedCurrencyCode.collectAsState()
    val ratesLoading by viewModel.ratesLoading.collectAsState()
    val rates by viewModel.currencyRates.collectAsState()
    val options = viewModel.currencyOptions()

    Scaffold(
            topBar = {
                TopAppBar(
                        title = { Text("Currency") },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(Icons.AutoMirrored.Filled. ArrowBack, null)
                            }
                        },
                        actions = {
                            IconButton(onClick = { viewModel.loadRates() }) {
                                Icon(
                                        Icons.Default.Refresh,
                                        "Refresh rates",
                                        tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                )
            }
    ) { padding ->
        Column(
                Modifier.fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
        ) {
            Text(
                    "Select your display currency",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground.copy(0.6f)
            )

            // Live rates info row
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (ratesLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                            "Loading live rates…",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(0.5f)
                    )
                } else if (rates != null) {
                    Icon(
                            Icons.Default.Check,
                            null,
                            tint = Color(0xFF00C853),
                            modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                            "Live rates loaded · Base: ${rates?.base ?: "USD"}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(0.5f)
                    )
                } else {
                    Text(
                            "Could not load live rates — tap ↻ to retry",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            ElevatedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column {
                    options.forEachIndexed { i, option ->
                        val isSelected = option.code == selected
                        ListItem(
                                headlineContent = {
                                    Text(
                                            "${option.code} — ${option.name}",
                                            fontWeight =
                                                    if (isSelected) FontWeight.SemiBold
                                                    else FontWeight.Normal
                                    )
                                },
                                supportingContent = {
                                    option.rate?.let { rate ->
                                        val usdRate = if (option.code == "USD") 1.0 else rate
                                        Text(
                                                "1 USD = %.4f ${option.code}".format(usdRate),
                                                fontSize = 12.sp,
                                                color =
                                                        MaterialTheme.colorScheme.onSurface.copy(
                                                                0.5f
                                                        )
                                        )
                                    }
                                },
                                trailingContent = {
                                    if (isSelected)
                                            Icon(
                                                    Icons.Default.Check,
                                                    null,
                                                    tint = MaterialTheme.colorScheme.primary
                                            )
                                },
                                modifier = Modifier.clickable { viewModel.setCurrency(option.code) }
                        )
                        if (i < options.lastIndex)
                                HorizontalDivider(modifier = Modifier.padding(start = 16.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Current selection summary
            rates?.rates?.get(selected)?.let { rate ->
                ElevatedCard(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors =
                                CardDefaults.elevatedCardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                                "Selected: $selected",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                                "1 USD = ${"%.4f".format(rate)} $selected",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
                        )
                    }
                }
            }
        }
    }
}
