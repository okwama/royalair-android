package com.cit.airlogix.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cit.airlogix.ui.viewmodel.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingSuccessScreen(
    bookingViewModel: BookingViewModel,
    onViewTrips: () -> Unit,
    onBackHome: () -> Unit,
    onOpenPaymentMethods: () -> Unit
) {
    val booking by bookingViewModel.bookingSuccess.collectAsState()
    val currentBooking by bookingViewModel.currentBooking.collectAsState()
    val successBooking = currentBooking ?: booking
    val context = LocalContext.current
    var showPayOptions by remember { mutableStateOf(false) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF2E7D32),
                modifier = Modifier.size(84.dp)
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "You're all set!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (successBooking?.paymentMethod?.equals("Reserve", ignoreCase = true) == true) "Your reservation has been saved." else "Your booking is confirmed.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(24.dp))

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.Start) {
                    DetailRow("Reference", successBooking?.bookingReference ?: successBooking?.ticketNumber ?: "Pending")
                    DetailRow("Route", "${successBooking?.effectiveDepartureCode ?: "---"} → ${successBooking?.effectiveArrivalCode ?: "---"}")
                    DetailRow("Flight", successBooking?.flightNumber ?: "—")
                    DetailRow("Passengers", "${successBooking?.passengers?.size ?: 1}")
                    DetailRow("Amount", "${successBooking?.totalAmount ?: 0.0}")
                    DetailRow("Status", successBooking?.paymentStatus?.replaceFirstChar { it.uppercase() } ?: "Reserved")
                }
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { showPayOptions = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("PAY NOW")
            }
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onViewTrips,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("VIEW MY TRIPS")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("BACK TO HOME")
            }

            if (showPayOptions) {
                AlertDialog(
                    onDismissRequest = { showPayOptions = false },
                    title = { Text("Review your reservation") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Please review your reservation before you continue to payment.")
                            Text("Route: ${successBooking?.effectiveDepartureCode ?: "---"} → ${successBooking?.effectiveArrivalCode ?: "---"}")
                            Text("Flight: ${successBooking?.flightNumber ?: "—"}")
                            Text("Passengers: ${successBooking?.passengers?.size ?: 1}")
                            Text("Amount: ${successBooking?.totalAmount ?: 0.0}")
                            Text("Reference: ${successBooking?.bookingReference ?: successBooking?.ticketNumber ?: "Pending"}")
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showPayOptions = false
                            onOpenPaymentMethods()
                        }) {
                            Text("Continue to pay")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showPayOptions = false
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+254800123456"))
                            context.startActivity(intent)
                        }) {
                            Text("Call airline")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}
