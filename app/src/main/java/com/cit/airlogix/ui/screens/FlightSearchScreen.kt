package com.cit.airlogix.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cit.airlogix.data.model.Destination
import com.cit.airlogix.R
import com.cit.airlogix.ui.viewmodel.FlightSegment
import com.cit.airlogix.ui.viewmodel.FlightViewModel
import com.cit.airlogix.ui.viewmodel.TripType
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightSearchScreen(
        viewModel: FlightViewModel,
        user: com.cit.airlogix.data.model.User? = null,
        onSearch: () -> Unit
) {
        val tripType by viewModel.tripType.collectAsState()
        val from by viewModel.departureCity.collectAsState()
        val to by viewModel.destinationCity.collectAsState()
        val departureDate by viewModel.departureDate.collectAsState()
        val returnDate by viewModel.returnDate.collectAsState()
        val multiCitySegments by viewModel.multiCitySegments.collectAsState()
        val passengerCount by viewModel.passengerCount.collectAsState()
        val cabinClass by viewModel.cabinClass.collectAsState()

        val loading by viewModel.searchLoading.collectAsState()
        val destinations by viewModel.destinations.collectAsState()
        val destinationsLoading by viewModel.destinationsLoading.collectAsState()

        var showFromPicker by remember { mutableStateOf<Boolean?>(null) }
        var showSegmentPicker by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }
        var showDatePicker by remember { mutableStateOf<String?>(null) }

        // Destination Pickers
        if (showFromPicker != null) {
                AirportPickerDialog(
                        title =
                                if (showFromPicker == true) stringResource(R.string.select_departure)
                                else stringResource(R.string.select_destination),
                        airports = destinations,
                        onDismiss = { showFromPicker = null },
                        onSelect = {
                                if (showFromPicker == true) viewModel.setDepartureCity(it)
                                else viewModel.setDestinationCity(it)
                                showFromPicker = null
                        }
                )
        }

        if (showSegmentPicker != null) {
                val (index, isFrom) = showSegmentPicker!!
                AirportPickerDialog(
                        title = if (isFrom) stringResource(R.string.select_departure) else stringResource(R.string.select_destination),
                        airports = destinations,
                        onDismiss = { showSegmentPicker = null },
                        onSelect = {
                                val segment = multiCitySegments[index]
                                viewModel.updateMultiCitySegment(
                                        index,
                                        if (isFrom) segment.copy(from = it)
                                        else segment.copy(to = it)
                                )
                                showSegmentPicker = null
                        }
                )
        }

        if (showDatePicker != null) {
                val type = showDatePicker!!
                val datePickerState =
                        rememberDatePickerState(
                                initialSelectedDateMillis = System.currentTimeMillis()
                        )
                DatePickerDialog(
                        onDismissRequest = { showDatePicker = null },
                        confirmButton = {
                                TextButton(
                                        onClick = {
                                                datePickerState.selectedDateMillis?.let { ms ->
                                                        val isoDate =
                                                                java.text.SimpleDateFormat(
                                                                                "yyyy-MM-dd",
                                                                                java.util.Locale.US
                                                                        )
                                                                        .format(java.util.Date(ms))

                                                        when (type) {
                                                                "departure" ->
                                                                        viewModel.setDepartureDate(
                                                                                isoDate
                                                                        )
                                                                "return" ->
                                                                        viewModel.setReturnDate(
                                                                                isoDate
                                                                        )
                                                                else -> {
                                                                        val idx = type.toIntOrNull()
                                                                        if (idx != null) {
                                                                                viewModel
                                                                                        .updateMultiCitySegment(
                                                                                                idx,
                                                                                                multiCitySegments[
                                                                                                                idx]
                                                                                                        .copy(
                                                                                                                departureDate =
                                                                                                                        isoDate
                                                                                                        )
                                                                                        )
                                                                        }
                                                                }
                                                        }
                                                }
                                                showDatePicker = null
                                        }
                                ) { Text(stringResource(R.string.ok)) }
                        },
                        dismissButton = {
                                TextButton(onClick = { showDatePicker = null }) { Text(stringResource(R.string.cancel)) }
                        }
                ) { DatePicker(state = datePickerState) }
        }

        Scaffold(
                containerColor = Color(0xFFF5F5F5)
        ) { padding ->
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .padding(padding)
                                        .verticalScroll(rememberScrollState())
                ) {
                        // 1. Red Header
                        Box(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                                        .background(com.cit.airlogix.ui.theme.PrimaryRed)
                                        .padding(24.dp)
                        ) {
                                Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                Surface(
                                                        modifier = Modifier.size(48.dp),
                                                        shape = CircleShape,
                                                        color = Color.White.copy(alpha = 0.2f)
                                                ) {
                                                        Icon(
                                                                Icons.Default.Person,
                                                                null,
                                                                tint = Color.White,
                                                                modifier = Modifier.padding(8.dp)
                                                        )
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                        Text(
                                                                "Good Morning",
                                                                color = Color.White.copy(alpha = 0.8f),
                                                                style = MaterialTheme.typography.labelMedium
                                                        )
                                                        Text(
                                                                user?.firstName ?: "Guest",
                                                                color = Color.White,
                                                                style = MaterialTheme.typography.titleLarge,
                                                                fontWeight = FontWeight.Bold
                                                        )
                                                }
                                        }
                                        Surface(
                                                modifier = Modifier.size(40.dp),
                                                shape = CircleShape,
                                                color = Color.White.copy(alpha = 0.2f)
                                        ) {
                                                Icon(
                                                        Icons.Default.Notifications,
                                                        null,
                                                        tint = Color.White,
                                                        modifier = Modifier.padding(8.dp)
                                                )
                                        }
                                }
                        }

                        // 2. Search Form (Floating over header)
                        Column(
                                modifier = Modifier
                                        .padding(horizontal = 20.dp)
                                        .offset(y = (-60).dp)
                        ) {
                                TripTypeTabs(
                                        selectedType = tripType,
                                        onTypeSelected = { viewModel.setTripType(it) }
                                )

                                Spacer(Modifier.height(16.dp))

                                AnimatedContent(
                                        targetState = tripType,
                                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                                        label = "FormAnimation"
                                ) { targetType ->
                                        if (targetType == TripType.MULTI_CITY) {
                                                MultiCityForm(
                                                        viewModel = viewModel,
                                                        segments = multiCitySegments,
                                                        onAddSegment = { viewModel.addMultiCitySegment() },
                                                        onRemoveSegment = {
                                                                viewModel.removeMultiCitySegment(it)
                                                        },
                                                        onPickAirport = { idx, isFrom ->
                                                                showSegmentPicker = idx to isFrom
                                                        },
                                                        onPickDate = { showDatePicker = it.toString() }
                                                )
                                        } else {
                                                StandardForm(
                                                        viewModel = viewModel,
                                                        from = from,
                                                        to = to,
                                                        departureDate = departureDate,
                                                        returnDate = returnDate,
                                                        showReturn = targetType == TripType.RETURN,
                                                        onPickFrom = { showFromPicker = true },
                                                        onPickTo = { showFromPicker = false },
                                                        onPickDepartureDate = {
                                                                showDatePicker = "departure"
                                                        },
                                                        onPickReturnDate = { showDatePicker = "return" }
                                                )
                                        }
                                }

                                Spacer(Modifier.height(16.dp))

                                // Travelers & Class Card
                                ElevatedCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                                ) {
                                        Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Icon(Icons.Default.People, null, tint = com.cit.airlogix.ui.theme.PrimaryRed)
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                        Text("Travelers", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                        Text("$passengerCount Adult", fontWeight = FontWeight.Bold)
                                                }
                                                VerticalDivider(modifier = Modifier.height(32.dp).padding(horizontal = 16.dp))
                                                Icon(Icons.Default.Class, null, tint = com.cit.airlogix.ui.theme.PrimaryRed)
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                        Text("Class", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                                        Text(cabinClass, fontWeight = FontWeight.Bold)
                                                }
                                        }
                                }

                                Spacer(Modifier.height(24.dp))

                                Button(
                                        onClick = {
                                                viewModel.searchFlights()
                                                onSearch()
                                        },
                                        modifier = Modifier.fillMaxWidth().height(56.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = com.cit.airlogix.ui.theme.PrimaryRed),
                                        enabled = !loading
                                ) {
                                        if (loading) {
                                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                                        } else {
                                                Text("SEARCH FLIGHT", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        }
                                }

                                if (destinationsLoading) {
                                        Spacer(Modifier.height(16.dp))
                                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = com.cit.airlogix.ui.theme.PrimaryRed)
                                }

                                Spacer(Modifier.height(32.dp))

                                // 3. High Flyers Club Banner
                                ElevatedCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                                ) {
                                        Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                        Text("HIGH FLYERS CLUB", fontWeight = FontWeight.ExtraBold, color = com.cit.airlogix.ui.theme.PrimaryRed)
                                                        Text("Earn points on every trip", style = MaterialTheme.typography.labelMedium)
                                                }
                                                TextButton(onClick = {}) {
                                                        Text("SEE MORE", color = com.cit.airlogix.ui.theme.PrimaryRed, fontWeight = FontWeight.Bold)
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun TripTypeTabs(selectedType: TripType, onTypeSelected: (TripType) -> Unit) {
        Row(
                modifier =
                        Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
        ) {
                TripType.values().forEach { type ->
                        val isSelected = selectedType == type
                        Box(
                                modifier =
                                        Modifier.weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                        if (isSelected)
                                                                com.cit.airlogix.ui.theme.PrimaryRed
                                                        else Color.Transparent
                                                )
                                                .clickable { onTypeSelected(type) }
                                                .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                        ) {
                                Text(
                                        text = type.theName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.Gray
                                )
                        }
                }
        }
}

@Composable
private fun StandardForm(
        viewModel: FlightViewModel,
        from: Destination?,
        to: Destination?,
        departureDate: String,
        returnDate: String,
        showReturn: Boolean,
        onPickFrom: () -> Unit,
        onPickTo: () -> Unit,
        onPickDepartureDate: () -> Unit,
        onPickReturnDate: () -> Unit
) {
        ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
        ) {
                Column(Modifier.padding(16.dp)) {
                        SearchField(
                                label = "From",
                                value = from?.let { "${it.city} (${it.code})" } ?: "Select Airport",
                                icon = Icons.Default.FlightTakeoff,
                                onClick = onPickFrom
                        )

                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.5f))

                        SearchField(
                                label = "To",
                                value = to?.let { "${it.city} (${it.code})" } ?: "Select Airport",
                                icon = Icons.Default.FlightLand,
                                onClick = onPickTo
                        )

                        HorizontalDivider(Modifier.padding(vertical = 12.dp), color = Color.LightGray.copy(alpha = 0.5f))

                        Row(modifier = Modifier.fillMaxWidth()) {
                                Box(modifier = Modifier.weight(1f)) {
                                        SearchField(
                                                label = "Departure",
                                                value = viewModel.formatToDisplayDate(departureDate),
                                                icon = Icons.Default.CalendarToday,
                                                onClick = onPickDepartureDate
                                        )
                                }
                                if (showReturn) {
                                        VerticalDivider(modifier = Modifier.height(48.dp).padding(horizontal = 16.dp))
                                        Box(modifier = Modifier.weight(1f)) {
                                                SearchField(
                                                        label = "Return",
                                                        value = viewModel.formatToDisplayDate(returnDate),
                                                        icon = Icons.Default.Event,
                                                        onClick = onPickReturnDate
                                                )
                                        }
                                }
                        }
                }
        }
}

@Composable
private fun MultiCityForm(
        viewModel: FlightViewModel,
        segments: List<FlightSegment>,
        onAddSegment: () -> Unit,
        onRemoveSegment: (Int) -> Unit,
        onPickAirport: (Int, Boolean) -> Unit,
        onPickDate: (Int) -> Unit
) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                segments.forEachIndexed { index, segment ->
                        ElevatedCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
                        ) {
                                Column(Modifier.padding(16.dp)) {
                                        Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                        ) {
                                                Text(
                                                        "Flight ${index + 1}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = com.cit.airlogix.ui.theme.PrimaryRed
                                                )
                                                if (segments.size > 2) {
                                                        IconButton(onClick = { onRemoveSegment(index) }) {
                                                                Icon(Icons.Default.RemoveCircleOutline, null, tint = Color.Red)
                                                        }
                                                }
                                        }

                                        SearchField(
                                                label = "From",
                                                value = segment.from?.let { "${it.city} (${it.code})" } ?: "Select Airport",
                                                icon = Icons.Default.TripOrigin,
                                                onClick = { onPickAirport(index, true) }
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        SearchField(
                                                label = "To",
                                                value = segment.to?.let { "${it.city} (${it.code})" } ?: "Select Airport",
                                                icon = Icons.Default.Place,
                                                onClick = { onPickAirport(index, false) }
                                        )

                                        Spacer(Modifier.height(12.dp))

                                        SearchField(
                                                label = "Date",
                                                value = viewModel.formatToDisplayDate(segment.departureDate),
                                                icon = Icons.Default.CalendarToday,
                                                onClick = { onPickDate(index) }
                                        )
                                }
                        }
                }

                if (segments.size < 5) {
                        TextButton(
                                onClick = onAddSegment,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                                Icon(Icons.Default.Add, null, tint = com.cit.airlogix.ui.theme.PrimaryRed)
                                Spacer(Modifier.width(8.dp))
                                Text("Add another flight", color = com.cit.airlogix.ui.theme.PrimaryRed)
                        }
                }
        }
}

@Composable
private fun SearchField(
        label: String,
        value: String,
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        onClick: () -> Unit
) {
        Column(modifier = Modifier.fillMaxWidth().clickable { onClick() }) {
                Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, null, tint = com.cit.airlogix.ui.theme.PrimaryRed, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                                value,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                        )
                }
        }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AirportPickerDialog(
        title: String,
        airports: List<Destination>,
        onDismiss: () -> Unit,
        onSelect: (Destination) -> Unit
) {
        var searchText by remember { mutableStateOf("") }
        val filtered =
                airports.filter {
                        it.city.contains(searchText, ignoreCase = true) ||
                                it.code.contains(searchText, ignoreCase = true) ||
                                it.name.contains(searchText, ignoreCase = true)
                }

        Dialog(onDismissRequest = onDismiss) {
                Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp)
                ) {
                        Column(Modifier.padding(24.dp)) {
                                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                        Text(
                                                title,
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold
                                        )
                                        IconButton(onClick = onDismiss) {
                                                Icon(Icons.Default.Close, null)
                                        }
                                }
                                Spacer(Modifier.height(16.dp))

                                OutlinedTextField(
                                        value = searchText,
                                        onValueChange = { searchText = it },
                                        placeholder = { Text("Search city or airport") },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        leadingIcon = { Icon(Icons.Default.Search, null) },
                                        singleLine = true
                                )

                                Spacer(Modifier.height(16.dp))

                                if (filtered.isEmpty()) {
                                        Box(
                                                Modifier.fillMaxSize().weight(1f),
                                                contentAlignment = Alignment.Center
                                        ) {
                                                Text("No airports found", color = Color.Gray)
                                        }
                                } else {
                                        LazyColumn(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                                items(filtered) { airport ->
                                                        ListItem(
                                                                headlineContent = {
                                                                        Text(
                                                                                airport.city,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .SemiBold
                                                                        )
                                                                },
                                                                supportingContent = {
                                                                        Text(
                                                                                airport.name,
                                                                                fontSize = 12.sp
                                                                        )
                                                                },
                                                                trailingContent = {
                                                                        Text(
                                                                                airport.code,
                                                                                fontWeight =
                                                                                        FontWeight
                                                                                                .Bold,
                                                                                color =
                                                                                        com.cit.airlogix.ui.theme.PrimaryRed
                                                                        )
                                                                },
                                                                modifier =
                                                                        Modifier.clickable {
                                                                                        onSelect(
                                                                                                airport
                                                                                        )
                                                                                }
                                                                                .background(
                                                                                        Color(0xFFF5F5F5),
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                                )
                                                        )
                                                }
                                        }
                                }
                        }
                }
        }
}
