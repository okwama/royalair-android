package com.cit.airlogix.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AirplaneTicket
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cit.airlogix.R
import com.cit.airlogix.data.model.Booking
import com.cit.airlogix.ui.viewmodel.AuthViewModel
import com.cit.airlogix.ui.viewmodel.BookingViewModel
import com.cit.airlogix.ui.viewmodel.PreferencesViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
        bookingViewModel: BookingViewModel,
        authViewModel: AuthViewModel,
        preferencesViewModel: PreferencesViewModel,
        onViewTicket: (Int) -> Unit,
        onOpenPaymentMethods: () -> Unit
) {
        val user by authViewModel.currentUser.collectAsState()
        val bookings by bookingViewModel.bookings.collectAsState()
        val loading by bookingViewModel.bookingLoading.collectAsState()
        val selectedCurrency by preferencesViewModel.selectedCurrencyCode.collectAsState()
        var selectedTab by rememberSaveable { mutableStateOf(0) }

        val brandColor = com.cit.airlogix.ui.theme.PrimaryRed
        val visibleBookings = bookings.filter { if (selectedTab == 0) !it.isReservation() else it.isReservation() }

        LaunchedEffect(user) { user?.let { bookingViewModel.fetchMyBookings(it.id) } }

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = {
                                        Text(
                                                stringResource(R.string.my_trips),
                                                fontWeight = FontWeight.Bold
                                        )
                                },
                                actions = {
                                        IconButton(
                                                onClick = {
                                                        user?.let {
                                                                bookingViewModel.fetchMyBookings(
                                                                        it.id
                                                                )
                                                        }
                                                }
                                        ) {
                                                Icon(
                                                        Icons.Default.Refresh,
                                                        null,
                                                        tint = Color.White
                                                )
                                        }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = brandColor,
                                    titleContentColor = Color.White,
                                    actionIconContentColor = Color.White
                                )
                        )
                },
                containerColor = Color(0xFFF5F5F5)
        ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                        if (loading && bookings.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = brandColor)
                                }
                        } else if (bookings.isEmpty()) {
                                Column(
                                        Modifier.fillMaxSize().padding(horizontal = 32.dp),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        Icon(
                                                Icons.AutoMirrored.Filled.AirplaneTicket,
                                                null,
                                                Modifier.size(100.dp),
                                                tint = Color.Gray.copy(alpha = 0.2f)
                                        )
                                        Spacer(Modifier.height(24.dp))
                                        Text(
                                                stringResource(R.string.no_trips),
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                                stringResource(R.string.no_trips_desc),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Color.Gray,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                }
                        } else {
                                Column(Modifier.fillMaxSize()) {
                                        TabRow(selectedTabIndex = selectedTab, containerColor = Color.White, contentColor = brandColor) {
                                                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                                                        Text("BOOKINGS", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                                                }
                                                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                                                        Text("RESERVATIONS", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.Bold)
                                                }
                                        }

                                        if (visibleBookings.isEmpty()) {
                                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                        Text(if (selectedTab == 0) "No bookings yet" else "No reservations yet", color = Color.Gray)
                                                }
                                        } else {
                                                LazyColumn(
                                                        Modifier.fillMaxSize(),
                                                        contentPadding = PaddingValues(12.dp),
                                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                        items(visibleBookings) { booking ->
                                                                BookingItem(
                                                                        booking = booking,
                                                                        currency = selectedCurrency,
                                                                        onViewTicket = {
                                                                                booking.id?.let { onViewTicket(it) }
                                                                        },
                                                                        onOpenPaymentMethods = onOpenPaymentMethods
                                                                )
                                                        }
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
fun BookingItem(booking: Booking, currency: String, onViewTicket: () -> Unit, onOpenPaymentMethods: () -> Unit) {
        val brandColor = com.cit.airlogix.ui.theme.PrimaryRed
        val passengerLabel = booking.passengers.firstOrNull()?.let { p ->
                listOfNotNull(p.name, p.firstName, p.lastName)
                        .filter { it.isNotBlank() }
                        .firstOrNull()
                        ?: "Passenger"
        } ?: "Passenger"
        val isReservation = booking.isReservation()
        val context = LocalContext.current
        var showPayOptions by remember { mutableStateOf(false) }
        ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
        ) {
                Column(Modifier.padding(12.dp)) {
                        Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Text(
                                    "${booking.flightNumber ?: booking.flightSeriesId}",
                                    fontWeight = FontWeight.Bold,
                                    color = brandColor,
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                        if (isReservation) "RESERVED" else "BOOKED",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isReservation) Color(0xFFFB8C00) else Color(0xFF00C853)
                                )
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        val departureLabel = listOfNotNull(booking.effectiveDepartureCode, booking.effectiveDepartureCity).filter { it.isNotBlank() }.joinToString(" ")
                                        val departureText = departureLabel.ifBlank { "Unknown" }
                                        Text(departureText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                }

                                Icon(Icons.AutoMirrored.Filled.AirplaneTicket, null, tint = brandColor.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 8.dp))

                                Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1f)) {
                                        val arrivalLabel = listOfNotNull(booking.effectiveArrivalCode, booking.effectiveArrivalCity).filter { it.isNotBlank() }.joinToString(" ")
                                        val arrivalText = arrivalLabel.ifBlank { "Unknown" }
                                        Text(arrivalText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                                }
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
                        Spacer(Modifier.height(10.dp))

                        Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column(modifier = Modifier.weight(1f)) {
                                        Text(passengerLabel, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                        Text("${booking.passengers.size} traveler${if (booking.passengers.size != 1) "s" else ""} • ${booking.cabinClass ?: "Economy"}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                        if (!booking.bookingReference.isNullOrBlank()) {
                                                Text("Ref ${booking.bookingReference}", style = MaterialTheme.typography.labelSmall, color = brandColor)
                                        }
                                }

                                Text(
                                        "$currency ${String.format(java.util.Locale.US, "%.0f", booking.totalAmount)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold
                                )
                        }

                        if (booking.id != null) {
                                Spacer(Modifier.height(10.dp))
                                Button(
                                        onClick = {
                                                if (isReservation) showPayOptions = true else onViewTicket()
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = brandColor)
                                ) {
                                        Text(if (isReservation) "PAY NOW" else "VIEW TICKET", fontWeight = FontWeight.Bold)
                                }
                        }

                        if (showPayOptions) {
                                AlertDialog(
                                        onDismissRequest = { showPayOptions = false },
                                        title = { Text("Review your reservation") },
                                        text = {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Text("Please review your reservation before you continue to payment.")
                                                        Text("Route: ${booking.effectiveDepartureCode ?: "---"} → ${booking.effectiveArrivalCode ?: "---"}")
                                                        Text("Flight: ${booking.flightNumber ?: "—"}")
                                                        Text("Passengers: ${booking.passengers.size}")
                                                        Text("Amount: $currency ${String.format(java.util.Locale.US, "%.0f", booking.totalAmount)}")
                                                        Text("Reference: ${booking.bookingReference ?: "Pending"}")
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

private fun Booking.isReservation(): Boolean = paymentMethod?.equals("Reserve", ignoreCase = true) == true
