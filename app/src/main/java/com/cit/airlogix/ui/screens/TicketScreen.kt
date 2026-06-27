package com.cit.airlogix.ui.screens

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.R
import com.cit.airlogix.ui.viewmodel.BookingViewModel
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketScreen(bookingId: Int, viewModel: BookingViewModel, onDone: () -> Unit) {
        val booking by viewModel.currentBooking.collectAsState()
        val loading by viewModel.bookingLoading.collectAsState()
        val qrBitmap = remember(booking?.bookingReference, booking?.ticketNumber, booking?.id) {
                val content = listOfNotNull(
                        booking?.bookingReference,
                        booking?.ticketNumber,
                        booking?.id?.toString()
                ).firstOrNull { !it.isNullOrBlank() } ?: "RoyalAirSarl-${booking?.id ?: "0000"}"

                try {
                        val writer = QRCodeWriter()
                        val bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, 512, 512)
                        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888)
                        for (x in 0 until 512) {
                                for (y in 0 until 512) {
                                        bitmap.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
                                }
                        }
                        bitmap.asImageBitmap()
                } catch (_: Exception) {
                        null
                }
        }

        LaunchedEffect(bookingId) { viewModel.fetchBookingDetails(bookingId) }

        Scaffold(
                topBar = {
                        TopAppBar(
                                title = { Text("ETICKET", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                                navigationIcon = {
                                        IconButton(onClick = onDone) {
                                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                                        }
                                },
                                actions = {
                                    IconButton(onClick = {}) { Icon(Icons.Default.Download, null) }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = com.cit.airlogix.ui.theme.PrimaryRed,
                                        titleContentColor = Color.White,
                                        navigationIconContentColor = Color.White,
                                        actionIconContentColor = Color.White
                                )
                        )
                },
                containerColor = Color(0xFFF5F5F5)
        ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                        if (loading && booking == null) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = com.cit.airlogix.ui.theme.PrimaryRed)
                                }
                        } else if (booking != null) {
                                val b = booking!!
                                Column(
                                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        ElevatedCard(
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(24.dp),
                                                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                                        ) {
                                                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                        val isReserved = b.paymentMethod?.contains("Reserve", true) == true
                                                        val p = b.passengers.firstOrNull()
                                                        val travelDate = b.bookingReference?.takeIf { it.isNotBlank() } ?: ""

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Image(
                                                                painter = painterResource(id = R.drawable.app_logo),
                                                                contentDescription = "Airlogix Logo",
                                                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(12.dp)),
                                                                contentScale = ContentScale.Fit
                                                            )
                                                            Column(horizontalAlignment = Alignment.End) {
                                                                Text("E-TICKET", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                                Text("RoyalAirSarl", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = com.cit.airlogix.ui.theme.PrimaryRed)
                                                            }
                                                        }

                                                        if (isReserved) {
                                                            Spacer(Modifier.height(12.dp))
                                                            Surface(
                                                                color = Color(0xFFFFA000).copy(alpha = 0.1f),
                                                                shape = RoundedCornerShape(8.dp)
                                                            ) {
                                                                Text(
                                                                    "RESERVATION ONLY - PAYMENT PENDING",
                                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                                    color = Color(0xFFFFA000),
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Bold
                                                                )
                                                            }
                                                        }

                                                        Spacer(Modifier.height(18.dp))

                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Column(modifier = Modifier.weight(1f)) {
                                                                Text("FROM", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                                Text(b.effectiveDepartureCode ?: "---", fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = com.cit.airlogix.ui.theme.PrimaryRed)
                                                                Text(b.effectiveDepartureCity ?: "---", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                                            }
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Icon(Icons.Default.MoreVert, null, tint = Color.Gray, modifier = Modifier.rotate(90f))
                                                                Text("Direct", fontSize = 10.sp, color = Color.Gray)
                                                            }
                                                            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                                                Text("TO", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                                Text(b.effectiveArrivalCode ?: "---", fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, color = com.cit.airlogix.ui.theme.PrimaryRed)
                                                                Text(b.effectiveArrivalCity ?: "---", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                                            }
                                                        }

                                                        Spacer(Modifier.height(16.dp))
                                                        Text(
                                                            text = b.flightNumber ?: "—",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Color.Gray,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Spacer(Modifier.height(8.dp))
                                                        Text(
                                                            text = travelDate.ifBlank { "05 JUL 2026" },
                                                            style = MaterialTheme.typography.headlineMedium,
                                                            fontWeight = FontWeight.Black,
                                                            color = Color.Black,
                                                            textAlign = TextAlign.Center
                                                        )
                                                        Spacer(Modifier.height(18.dp))

                                                        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.4f))
                                                        Spacer(Modifier.height(14.dp))

                                                        TicketDetailRow("PASSENGER", p?.name ?: "${p?.firstName ?: ""} ${p?.lastName ?: ""}".trim().ifBlank { "Passenger" })
                                                        TicketDetailRow("EMAIL", p?.email ?: "—")
                                                        TicketDetailRow("PHONE", p?.contact ?: "—")
                                                        TicketDetailRow("CLASS", b.cabinClass ?: "Economy")
                                                        TicketDetailRow("BOOKING ID", b.bookingReference ?: b.ticketNumber ?: "—")

                                                        Spacer(Modifier.height(20.dp))

                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(Color(0xFFF7F7F7), RoundedCornerShape(16.dp))
                                                                .padding(16.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(140.dp)
                                                                        .background(Color.White, RoundedCornerShape(12.dp))
                                                                        .padding(12.dp),
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    if (qrBitmap != null) {
                                                                        Image(
                                                                            bitmap = qrBitmap,
                                                                            contentDescription = "Booking QR code",
                                                                            modifier = Modifier.fillMaxSize(),
                                                                            contentScale = ContentScale.Fit
                                                                        )
                                                                    } else {
                                                                        Text("QR unavailable", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                                    }
                                                                }
                                                                Spacer(Modifier.height(8.dp))
                                                                Text("Scan QR code at check-in", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                            }
                                                        }

                                                        Spacer(Modifier.height(16.dp))
                                                        Text("ENJOY TRAVELING WITH US", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                        Spacer(Modifier.height(6.dp))
                                                        Text("RoyalAirSarl", fontWeight = FontWeight.Black, color = com.cit.airlogix.ui.theme.PrimaryRed, fontSize = 16.sp)
                                                }
                                        }

                                        Spacer(Modifier.height(24.dp))

                                        Button(
                                                onClick = onDone,
                                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = com.cit.airlogix.ui.theme.PrimaryRed)
                                        ) {
                                                Text("DOWNLOAD TICKET", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                        
                                        Spacer(Modifier.height(16.dp))
                                        
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            Button(
                                                onClick = onDone,
                                                modifier = Modifier.weight(1f).height(48.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = com.cit.airlogix.ui.theme.PrimaryRed)
                                            ) {
                                                Text("TICKET STATUS", fontSize = 12.sp)
                                            }
                                            Surface(
                                                modifier = Modifier.size(48.dp).clickable { onDone() },
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.White,
                                                shadowElevation = 2.dp
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Default.Home, null, tint = Color.Gray)
                                                }
                                            }
                                        }
                                }
                        }
                }
        }
}

@Composable
fun TicketDetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
