package com.cit.airlogix.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AirplaneTicket
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cit.airlogix.R
import com.cit.airlogix.data.model.*
import com.cit.airlogix.ui.components.LoadingOverlay
import com.cit.airlogix.ui.viewmodel.FlightViewModel
import com.cit.airlogix.ui.viewmodel.HomeViewModel
import com.cit.airlogix.ui.viewmodel.TripType
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel,
    flightViewModel: FlightViewModel,
    onNavigateToClub: () -> Unit,
    onNavigateToTrips: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onSearch: () -> Unit
) {
    val user by homeViewModel.currentUser.collectAsState()
    val destinations by homeViewModel.destinations.collectAsState()
    val offers by homeViewModel.offers.collectAsState()
    val hotels by homeViewModel.hotels.collectAsState()
    val experiences by homeViewModel.experiences.collectAsState()
    val isLoading by homeViewModel.isLoading.collectAsState()

    val tripType by flightViewModel.tripType.collectAsState()
    val from by flightViewModel.departureCity.collectAsState()
    val to by flightViewModel.destinationCity.collectAsState()
    val departureDate by flightViewModel.departureDate.collectAsState()
    val returnDate by flightViewModel.returnDate.collectAsState()
    val searchLoading by flightViewModel.searchLoading.collectAsState()
    val nationality by flightViewModel.nationality.collectAsState()
    val passengerCount by flightViewModel.passengerCount.collectAsState()

    var showFromPicker by remember { mutableStateOf<Boolean?>(null) }
    var showDatePicker by remember { mutableStateOf<String?>(null) }
    var showNationalityDialog by remember { mutableStateOf(false) }

    // Pre-loading transition dialog
    if (searchLoading) {
        androidx.compose.ui.window.Dialog(onDismissRequest = {}) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(200.dp)
            ) {
                LoadingOverlay(message = "Searching flights...")
            }
        }
    }

    if (showNationalityDialog) {
        var tempNationality by remember { mutableStateOf(if (nationality == "Select") "" else nationality) }
        androidx.compose.ui.window.Dialog(onDismissRequest = { showNationalityDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.padding(24.dp).fillMaxWidth()
            ) {
                Column(Modifier.padding(24.dp)) {
                    Text("Enter Nationality", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = tempNationality,
                        onValueChange = { tempNationality = it },
                        placeholder = { Text("e.g. Kenya") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { flightViewModel.setNationality(tempNationality); showNationalityDialog = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("CONFIRM") }
                }
            }
        }
    }

    if (showFromPicker != null) {
        AirportPickerDialog(
            title = if (showFromPicker == true) "Origin" else "Destination",
            airports = destinations,
            onDismiss = { showFromPicker = null },
            onSelect = {
                if (showFromPicker == true) flightViewModel.setDepartureCity(it)
                else flightViewModel.setDestinationCity(it)
                showFromPicker = null
            }
        )
    }

    if (showDatePicker != null) {
        val type = showDatePicker!!
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { showDatePicker = null },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val isoDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date(ms))
                        if (type == "departure") flightViewModel.setDepartureDate(isoDate)
                        else flightViewModel.setReturnDate(isoDate)
                    }
                    showDatePicker = null
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = null }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { homeViewModel.fetchHomeContent() },
            modifier = Modifier.padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // 1. BRANDED HEADER
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    // World map or Pattern decoration
                    Icon(
                        Icons.Default.Public,
                        null,
                        modifier = Modifier
                            .size(300.dp)
                            .offset(x = 150.dp, y = (-50).dp),
                        tint = Color.White.copy(alpha = 0.1f)
                    )
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp)
                            .statusBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(46.dp),
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.2f)
                            ) {
                                Icon(
                                    Icons.Default.Person, 
                                    null, 
                                    tint = Color.White, 
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(
                                    "Good Morning", 
                                    color = Color.White.copy(alpha = 0.8f), 
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    user?.firstName ?: "Guest", 
                                    color = Color.White, 
                                    style = MaterialTheme.typography.headlineSmall, 
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = onNavigateToNotifications,
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(Icons.Default.Notifications, null, tint = Color.White)
                        }
                    }
                }

                // 2. SEARCH OVERLAY
                ElevatedCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .offset(y = (-58).dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 8.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        HomeTripTypeTabs(
                            selectedType = tripType,
                            onTypeSelected = { flightViewModel.setTripType(it) }
                        )

                        Spacer(Modifier.height(16.dp))

                        // Origin & Destination
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                    .padding(12.dp)
                            ) {
                                HomeSearchField(
                                    label = "From",
                                    value = from?.let { "${it.city} (${it.code})" } ?: "Select Origin",
                                    icon = Icons.Default.FlightTakeoff,
                                    onClick = { showFromPicker = true }
                                )
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
                                HomeSearchField(
                                    label = "To",
                                    value = to?.let { "${it.city} (${it.code})" } ?: "Select Destination",
                                    icon = Icons.Default.FlightLand,
                                    onClick = { showFromPicker = false }
                                )
                            }
                            
                            // Swap Button
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 8.dp)
                                    .size(36.dp)
                                    .clickable {
                                        val f = from; val t = to
                                        if (f != null) flightViewModel.setDestinationCity(f)
                                        if (t != null) flightViewModel.setDepartureCity(t)
                                    },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.SwapVert, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Dates
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                onClick = { showDatePicker = "departure" }
                            ) {
                                HomeSearchFieldCompact("Departure", flightViewModel.formatToDisplayDate(departureDate), Icons.Default.CalendarToday)
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                onClick = { if (tripType == TripType.ONE_WAY) flightViewModel.setTripType(TripType.RETURN); showDatePicker = "return" }
                            ) {
                                HomeSearchFieldCompact("Return", if (tripType == TripType.RETURN) flightViewModel.formatToDisplayDate(returnDate) else "+ Add date", Icons.Default.CalendarToday)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Travelers & Nationality
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                HomeSearchFieldCompact("Travelers", "$passengerCount Adult", Icons.Default.Person)
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(16.dp),
                                onClick = { showNationalityDialog = true }
                            ) {
                                HomeSearchFieldCompact("Nationality", nationality, Icons.Default.Public)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        Button(
                            onClick = {
                                flightViewModel.searchFlights()
                                onSearch()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            enabled = !searchLoading
                        ) {
                            if (searchLoading) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                            } else {
                                Text("SEARCH FLIGHT", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // 3. ENRICHED CONTENT
                Column(
                    modifier = Modifier
                        .offset(y = (-24).dp)
                        .padding(bottom = 12.dp)
                ) {
                    if (user != null) {
                        BrandedLoyaltyCard(user!!, onNavigateToClub)
                        Spacer(Modifier.height(12.dp))
                    }

                    if (isLoading) {
                        HomeSkeletonSection("Popular Routes")
                        Spacer(Modifier.height(12.dp))
                        HomeSkeletonSection("Exclusive Offers")
                        Spacer(Modifier.height(12.dp))
                        HomeSkeletonSection("Stay Smart")
                        Spacer(Modifier.height(12.dp))
                        HomeSkeletonSection("Trip Moments")
                    } else {
                        if (destinations.isNotEmpty()) {
                            HomeSectionHeader("Popular Routes", "See all", {})
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(destinations.take(6)) { dest ->
                                    PopularRouteCard(dest)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        if (offers.isNotEmpty()) {
                            HomeSectionHeader("Exclusive Offers", null, {})
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(offers.take(4)) { offer ->
                                    OfferCardCompact(offer)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        if (hotels.isNotEmpty()) {
                            HomeSectionHeader("Stay Smart", null, {})
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(hotels.take(4)) { hotel ->
                                    HotelCardCompact(hotel)
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        if (experiences.isNotEmpty()) {
                            HomeSectionHeader("Trip Moments", null, {})
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(experiences.take(6)) { experience ->
                                    ExperienceChip(experience)
                                }
                            }
                        }
                    }
                }
                
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun HomeTripTypeTabs(selectedType: TripType, onTypeSelected: (TripType) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(6.dp)) {
            val isOneWay = selectedType == TripType.ONE_WAY
            TripTypeToggle(
                label = "ONE WAY", 
                isSelected = isOneWay, 
                onClick = { onTypeSelected(TripType.ONE_WAY) },
                modifier = Modifier.weight(1f)
            )
            TripTypeToggle(
                label = "ROUND TRIP", 
                isSelected = !isOneWay, 
                onClick = { onTypeSelected(TripType.RETURN) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TripTypeToggle(label: String, isSelected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    Surface(
        onClick = onClick,
        color = if (isSelected) MaterialTheme.colorScheme.tertiary else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
            Text(
                text = label,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun HomeSearchField(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(16.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HomeSearchFieldCompact(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun HomeSectionHeader(title: String, action: String?, onAction: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        if (action != null) {
            TextButton(onClick = onAction) {
                Text(action, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun HomeSkeletonSection(title: String) {
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(3) {
                Card(
                    modifier = Modifier.size(width = 150.dp, height = 180.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(Modifier.fillMaxSize().padding(12.dp)) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(70.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier
                                .fillMaxWidth(0.7f)
                                .height(12.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(999.dp))
                        )
                        Spacer(Modifier.height(8.dp))
                        Box(
                            Modifier
                                .fillMaxWidth(0.5f)
                                .height(10.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(999.dp))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandedLoyaltyCard(user: User, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondary)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("HIGH FLYERS CLUB", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("${user.memberClub ?: "Bronze"} Member", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(8.dp))
                Text("${user.loyaltyPoints ?: 0} Loyalty Points", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
            }
            Icon(Icons.Default.Stars, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(48.dp))
        }
    }
}

@Composable
private fun PopularRouteCard(dest: Destination) {
    val accent = remember(dest.id) { routeAccent(dest.id) }
    Card(
        modifier = Modifier.size(width = 150.dp, height = 180.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.95f))
    ) {
        Box(Modifier.fillMaxSize()) {
            if (!dest.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = dest.imageUrl,
                    contentDescription = dest.city,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Column(Modifier.align(Alignment.BottomStart).padding(12.dp)) {
                Text(dest.city, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Text(dest.country ?: dest.name, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                Spacer(Modifier.height(8.dp))
                Surface(shape = RoundedCornerShape(999.dp), color = Color.White.copy(alpha = 0.18f)) {
                    Text(dest.code, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun OfferCardCompact(offer: Offer) {
    ElevatedCard(
        modifier = Modifier.width(240.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(12.dp)) {
            if (!offer.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = offer.imageUrl,
                    contentDescription = offer.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.height(8.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(Icons.Default.LocalOffer, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(offer.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(offer.promoCode ?: "Limited time deal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                offer.description ?: "Tap in for a smarter way to fly with exclusive benefits.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HotelCardCompact(hotel: PartnerHotel) {
    ElevatedCard(
        modifier = Modifier.width(190.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(12.dp)) {
            if (!hotel.imageUrl.isNullOrBlank()) {
                AsyncImage(
                    model = hotel.imageUrl,
                    contentDescription = hotel.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(78.dp).clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.height(8.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Hotel, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(hotel.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.height(8.dp))
            Text(hotel.location, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text("From ${String.format(Locale.US, "%.0f", hotel.pricePerNight)} USD", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                if (hotel.rating != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text(String.format(Locale.US, "%.1f", hotel.rating), style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExperienceChip(experience: HomeExperience) {
    ElevatedCard(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(12.dp),
                color = experienceColor(experience.colorHex).copy(alpha = 0.14f)
            ) {
                Icon(
                    imageVector = experienceIcon(experience.icon),
                    contentDescription = null,
                    tint = experienceColor(experience.colorHex),
                    modifier = Modifier.padding(6.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(experience.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
                if (!experience.subtitle.isNullOrBlank()) {
                    Text(experience.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
            }
        }
    }
}

private fun routeAccent(id: Int): Color = when (id % 4) {
    1 -> Color(0xFF4F46E5)
    2 -> Color(0xFF0F766E)
    3 -> Color(0xFFBE185D)
    else -> Color(0xFF2563EB)
}

private fun experienceColor(hex: String?): Color {
    val fallback = Color(0xFF2563EB)
    if (hex.isNullOrBlank()) return fallback
    return try {
        val normalized = if (hex.startsWith("#")) hex else "#$hex"
        Color(android.graphics.Color.parseColor(normalized))
    } catch (_: IllegalArgumentException) {
        fallback
    }
}

private fun experienceIcon(iconName: String?): androidx.compose.ui.graphics.vector.ImageVector = when (iconName?.lowercase(Locale.US)) {
    "hotel" -> Icons.Default.Hotel
    "food", "restaurant", "dining" -> Icons.Default.Restaurant
    "beach" -> Icons.Default.BeachAccess
    "spa" -> Icons.Default.Spa
    "car" -> Icons.Default.DirectionsCar
    "city", "culture", "museum" -> Icons.Default.LocationCity
    else -> Icons.Default.Explore
}
