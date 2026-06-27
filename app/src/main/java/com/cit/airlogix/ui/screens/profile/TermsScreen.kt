package com.cit.airlogix.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsScreen(onBack: () -> Unit) {
        Scaffold(
                topBar = {
                        TopAppBar(
                                title = { Text("Terms & Conditions") },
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
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        TermsSection(
                                "1. Acceptance of Terms",
                                "By accessing and using the Airlogix application, you agree to be bound by these Terms and Conditions. If you do not agree, please discontinue use of the application immediately."
                        )

                        TermsSection(
                                "2. Booking & Reservations",
                                "All bookings are subject to availability. Prices displayed are inclusive of taxes and fees unless otherwise stated. Airlogix reserves the right to cancel bookings in cases of pricing errors."
                        )

                        TermsSection(
                                "3. Cancellations & Refunds",
                                "Cancellation policies vary by fare type. Refunds, if applicable, will be processed to the original payment method within 7–14 business days."
                        )

                        TermsSection(
                                "4. Loyalty Program",
                                "Points earned through the Airlogix Club are non-transferable and cannot be exchanged for cash. Airlogix reserves the right to modify tier thresholds and benefits at any time."
                        )

                        TermsSection(
                                "5. Privacy",
                                "Your personal data is processed in accordance with our Privacy Policy. We do not sell your data to third parties."
                        )

                        TermsSection(
                                "6. Limitation of Liability",
                                "Airlogix is not liable for delays, cancellations, or any losses arising from events beyond our control including but not limited to weather, strikes, or government actions."
                        )

                        TermsSection(
                                "7. Governing Law",
                                "These terms are governed by the laws of the Republic of Kenya. Any disputes will be subject to the exclusive jurisdiction of Kenyan courts."
                        )

                        Spacer(Modifier.height(8.dp))
                        Text(
                                "Last updated: February 2024",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(0.4f)
                        )
                }
        }
}

@Composable
private fun TermsSection(title: String, body: String) {
        Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                        body,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(0.75f),
                        lineHeight = 22.sp
                )
        }
}
