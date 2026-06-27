package com.cit.airlogix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.model.Flight
import com.cit.airlogix.ui.components.EmptyStateScreen
import com.cit.airlogix.ui.components.LoadingOverlay
import com.cit.airlogix.ui.viewmodel.FlightViewModel
import com.cit.airlogix.ui.viewmodel.PreferencesViewModel
import com.cit.airlogix.ui.viewmodel.SortOption
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightResultsScreen(
    viewModel: FlightViewModel,
    preferencesViewModel: PreferencesViewModel,
    onBack: () -> Unit,
    onFlightSelected: (Flight) -> Unit
) {
    val results by viewModel.sortedResults.collectAsState()
    val loading by viewModel.searchLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    val date by viewModel.travelDate.collectAsState()
    val sortBy by viewModel.sortBy.collectAsState()

    val selectedCurrency by preferencesViewModel.selectedCurrencyCode.collectAsState()
    val rates by preferencesViewModel.currencyRates.collectAsState()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("SEARCH RESULTS", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold) },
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
                
                DateStrip(
                    selectedDate = date,
                    onDateSelected = { isoDate -> viewModel.searchFlights(isoDate) }
                )
                
                if (results.isNotEmpty() && !loading) {
                    SortBar(
                        count = results.size,
                        selectedSort = sortBy,
                        onSortSelected = { viewModel.setSortOption(it) }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (loading) {
                LoadingOverlay(message = "Finding best flights...")
            } else if (error != null || results.isEmpty()) {
                EmptyStateScreen(
                    title = "No Flights Found",
                    subtitle = error ?: "We couldn't find any flights for this route on $date.",
                    icon = Icons.Default.AirplaneTicket,
                    actionLabel = "Modify Search",
                    onActionClick = onBack
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(results) { flight ->
                        val rate = rates?.rates?.get(selectedCurrency) ?: 1.0
                        val baseFare = flight.adultFare.toDoubleOrNull() ?: 0.0
                        val displayPrice = baseFare * rate
                        FlightResultCard(
                            flight = flight,
                            currencySymbol = selectedCurrency,
                            displayPrice = displayPrice,
                            onClick = { onFlightSelected(flight) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateStrip(selectedDate: String, onDateSelected: (String) -> Unit) {
    val apiFormat = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
    val displayDayFormat = java.text.SimpleDateFormat("EEE", java.util.Locale.US)
    val displayDateFormat = java.text.SimpleDateFormat("dd", java.util.Locale.US)

    val calendar = Calendar.getInstance()
    try {
        val current = apiFormat.parse(selectedDate)
        if (current != null) calendar.time = current
    } catch (e: Exception) {}

    // Show 7 days starting from selected date (or around it)
    val dates = remember(selectedDate) {
        val list = mutableListOf<java.util.Date>()
        val cal = Calendar.getInstance()
        try {
            val d = apiFormat.parse(selectedDate)
            if (d != null) cal.time = d
        } catch (e: Exception) {}
        
        // Offset back by 3 days to show context
        cal.add(Calendar.DAY_OF_YEAR, -3)
        repeat(7) {
            list.add(cal.time)
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(vertical = 8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(dates) { date ->
            val isoDate = apiFormat.format(date)
            val isSelected = isoDate == selectedDate
            
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.tertiary else Color.Transparent)
                    .clickable { onDateSelected(isoDate) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(displayDayFormat.format(date).uppercase(), color = Color.White, style = MaterialTheme.typography.labelSmall)
                Text(displayDateFormat.format(date), color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SortBar(count: Int, selectedSort: SortOption, onSortSelected: (SortOption) -> Unit) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.clickable { showMenu = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sort: ${selectedSort.label}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.ArrowDropDown, null, tint = MaterialTheme.colorScheme.primary)
                
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    SortOption.values().forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = {
                                onSortSelected(option)
                                showMenu = false
                            }
                        )
                    }
                }
            }
            
            Text(
                text = "$count Flights",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FlightResultCard(
    flight: Flight,
    currencySymbol: String,
    displayPrice: Double,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(flight.departureTime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(flight.departureCode, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.FlightTakeoff,
                        null,
                        Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(flight.flightNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(flight.arrivalTime, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                    Text(flight.arrivalCode, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "non-refundable",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "$currencySymbol ${displayPrice.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
