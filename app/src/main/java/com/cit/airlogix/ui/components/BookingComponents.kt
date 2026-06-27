package com.cit.airlogix.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cit.airlogix.data.model.Flight

@Composable
fun BookingStepIndicator(currentStep: Int) {
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(vertical = 20.dp, horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
        ) {
                StepItem(
                        number = 1,
                        title = "Flight",
                        isActive = currentStep == 1,
                        isCompleted = currentStep > 1
                )
                StepLine(isCompleted = currentStep > 1)
                StepItem(
                        number = 2,
                        title = "Passengers",
                        isActive = currentStep == 2,
                        isCompleted = currentStep > 2
                )
                StepLine(isCompleted = currentStep > 2)
                StepItem(
                        number = 3,
                        title = "Review",
                        isActive = currentStep == 3,
                        isCompleted = currentStep > 3
                )
                StepLine(isCompleted = currentStep > 3)
                StepItem(
                        number = 4,
                        title = "Pay",
                        isActive = currentStep == 4,
                        isCompleted = currentStep > 4
                )
        }
}

@Composable
fun StepItem(number: Int, title: String, isActive: Boolean, isCompleted: Boolean) {
        val brandColor = com.cit.airlogix.ui.theme.PrimaryRed
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                        modifier =
                                Modifier.size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                                when {
                                                        isCompleted -> brandColor
                                                        isActive -> brandColor.copy(alpha = 0.2f)
                                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                                }
                                        )
                                        .then(
                                                if (isActive) Modifier.border(2.dp, brandColor, CircleShape)
                                                else Modifier
                                        ),
                        contentAlignment = Alignment.Center
                ) {
                        if (isCompleted) {
                                Icon(
                                        Icons.Default.Check,
                                        null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                )
                        } else {
                                Text(
                                        text = number.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isActive) brandColor else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                        }
                }
                Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 4.dp),
                        color = if (isActive || isCompleted) brandColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
        }
}

@Composable
fun StepLine(isCompleted: Boolean) {
        val brandColor = com.cit.airlogix.ui.theme.PrimaryRed
        Box(
                modifier =
                        Modifier.width(30.dp)
                                .height(2.dp)
                                .padding(horizontal = 4.dp)
                                .background(if (isCompleted) brandColor else MaterialTheme.colorScheme.surfaceVariant)
        )
}

@Composable
fun FlightSummaryCard(flight: Flight) {
        ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
        ) {
                Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.FlightTakeoff, null, tint = com.cit.airlogix.ui.theme.PrimaryRed)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                        Text(
                                                "${flight.departureCode} → ${flight.arrivalCode}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                                "${flight.departureCity} to ${flight.arrivalCity}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                        )
                                }
                        }
                }
        }
}
