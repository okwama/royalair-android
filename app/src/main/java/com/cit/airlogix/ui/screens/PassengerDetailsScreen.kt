package com.cit.airlogix.ui.screens

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.R
import com.cit.airlogix.data.model.Passenger
import com.cit.airlogix.ui.viewmodel.BookingViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PassengerDetailsScreen(
    viewModel: BookingViewModel,
    onBack: () -> Unit,
    onProceedToReview: () -> Unit
) {
    val passengers by viewModel.passengers.collectAsState()
    val loading by viewModel.bookingLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PASSENGER DETAILS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) },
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
                // 1. Contact Details Card (Compact)
                Text(
                    "CONTACT DETAILS",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        ContactInfoRow("Primary Contact", "${passengers.firstOrNull()?.firstName ?: "---"} ${passengers.firstOrNull()?.lastName ?: ""}")
                        ContactInfoRow("Phone", passengers.firstOrNull()?.contact ?: "---")
                        ContactInfoRow("Email", passengers.firstOrNull()?.email ?: "---")
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 2. Passenger Individual Cards
                Text(
                    "PASSENGER INFORMATION",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                
                passengers.forEachIndexed { index, passenger ->
                    PassengerCompactCard(
                        index = index,
                        passenger = passenger,
                        onUpdate = { viewModel.updatePassenger(index, it) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }

            // 3. Persistent Action Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                val isFormValid = passengers.all { 
                    !it.firstName.isNullOrBlank() && !it.lastName.isNullOrBlank() && !it.identification.isNullOrBlank() 
                }
                
                Button(
                    onClick = onProceedToReview,
                    enabled = isFormValid && !loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (loading) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                    } else {
                        Text("PROCEED TO REVIEW", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun PassengerCompactCard(
    index: Int,
    passenger: Passenger,
    onUpdate: (Passenger) -> Unit
) {
    val context = LocalContext.current
    
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Passenger ${index + 1}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(Modifier.height(12.dp))

            // Name
            CompactInputField("Full Name", "${passenger.firstName ?: ""} ${passenger.lastName ?: ""}") {
                val parts = it.split(" ", limit = 2)
                onUpdate(passenger.copy(firstName = parts.getOrNull(0) ?: "", lastName = parts.getOrNull(1) ?: ""))
            }
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.weight(1f)) {
                    CompactInputField("Nationality", passenger.nationality ?: "") {
                        onUpdate(passenger.copy(nationality = it))
                    }
                }
                Box(Modifier.weight(1f)) {
                    CompactInputField("DOB", passenger.dateOfBirth ?: "", isDate = true) {
                        val cal = Calendar.getInstance()
                        DatePickerDialog(context, { _, y, m, d ->
                            onUpdate(passenger.copy(dateOfBirth = "$d/${m+1}/$y"))
                        }, cal.get(Calendar.YEAR)-20, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                    }
                }
            }

            CompactInputField("Passport/ID Number", passenger.identification ?: "") {
                onUpdate(passenger.copy(identification = it))
            }
        }
    }
}

@Composable
private fun CompactInputField(
    label: String,
    value: String,
    isDate: Boolean = false,
    onValueChange: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .clickable { if (isDate) onValueChange(value) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (isDate) {
                Text(if (value.isEmpty()) "Select" else value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            } else {
                androidx.compose.foundation.text.BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface),
                    singleLine = true,
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text("Enter...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                        }
                        innerTextField()
                    }
                )
            }
        }
    }
}
