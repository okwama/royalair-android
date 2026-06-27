package com.cit.airlogix.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.R
import com.cit.airlogix.ui.components.PaymentPollingDialog
import com.cit.airlogix.ui.components.PaymentPollingState
import com.cit.airlogix.ui.viewmodel.BookingViewModel
import com.cit.airlogix.ui.viewmodel.PreferencesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: BookingViewModel,
    preferencesViewModel: PreferencesViewModel,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    val flight by viewModel.selectedFlight.collectAsState()
    val passengers by viewModel.passengers.collectAsState()
    val loading by viewModel.bookingLoading.collectAsState()
    val success by viewModel.bookingSuccess.collectAsState()
    val error by viewModel.error.collectAsState()
    val selectedCurrency by preferencesViewModel.selectedCurrencyCode.collectAsState()
    val rates by preferencesViewModel.currencyRates.collectAsState()

    val pollingState by viewModel.pollingState.collectAsState()
    val pollingError by viewModel.pollingError.collectAsState()

    val currentUser by viewModel.currentUser.collectAsState()

    var selectedPayment by remember { mutableStateOf("M-Pesa") }
    var phoneNumber by remember { mutableStateOf("") }

    LaunchedEffect(currentUser) {
        if (phoneNumber.isEmpty() && currentUser?.phoneNumber != null) {
            phoneNumber = currentUser?.phoneNumber ?: ""
        }
    }

    LaunchedEffect(success) {
        if (success != null && pollingState == PaymentPollingState.IDLE) {
            onComplete()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("REVIEW & PAY", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // 1. Trip Summary
                Text("YOUR TRIP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(flight?.departureCode ?: "---", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                            Icon(Icons.Default.ArrowForward, null, modifier = Modifier.padding(horizontal = 12.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(flight?.arrivalCode ?: "---", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                            Spacer(Modifier.weight(1f))
                            Text(flight?.flightNumber ?: "---", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${flight?.departureCity} to ${flight?.arrivalCity}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // 2. Payment Selection
                Text("PAYMENT METHOD", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                
                PaymentMethodItem("M-Pesa", "Instant Push Payment", Icons.Default.Smartphone, selectedPayment == "M-Pesa") { selectedPayment = "M-Pesa" }
                Spacer(Modifier.height(8.dp))
                PaymentMethodItem("Onafriq", "Orange/Vodacom Money", Icons.Default.AccountBalanceWallet, selectedPayment == "Onafriq") { selectedPayment = "Onafriq" }
                Spacer(Modifier.height(8.dp))
                PaymentMethodItem("Credit Card", "Stripe Gateway", Icons.Default.CreditCard, selectedPayment == "Card") { selectedPayment = "Card" }

                AnimatedVisibility(visible = selectedPayment == "M-Pesa" || selectedPayment == "Onafriq") {
                    Column(Modifier.padding(top = 16.dp)) {
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone)
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // 3. Price Breakdown
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        val rate = rates?.rates?.get(selectedCurrency) ?: 1.0
                        val baseFare = flight?.adultFare?.toDoubleOrNull() ?: 0.0
                        val total = (baseFare * rate * passengers.size).toInt()

                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Amount", color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f))
                            Text("$selectedCurrency $total", color = MaterialTheme.colorScheme.onSecondary, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                        }
                    }
                }
                
                if (error != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            // 4. Action Bar (Two primary buttons)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.createBooking("Reserve") },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !loading
                    ) {
                        Text("RESERVE ONLY", fontWeight = FontWeight.Bold)
                    }
                    
                    Button(
                        onClick = {
                            if (selectedPayment == "M-Pesa" || selectedPayment == "Onafriq") {
                                viewModel.initiateMobilePayment(selectedPayment, phoneNumber)
                            } else {
                                viewModel.createBooking(selectedPayment)
                            }
                        },
                        modifier = Modifier.weight(1.5f).height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !loading && (selectedPayment == "Card" || phoneNumber.isNotBlank())
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                        } else {
                            Text("RESERVE & PAY", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        PaymentPollingDialog(
            state = pollingState,
            errorMessage = pollingError,
            onCancel = { viewModel.cancelPolling() },
            onDismiss = {
                if (pollingState == PaymentPollingState.SUCCESS) {
                    onComplete()
                }
                viewModel.closePolling()
            }
        )
    }
}

@Composable
private fun PaymentMethodItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = isSelected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
        }
    }
}
