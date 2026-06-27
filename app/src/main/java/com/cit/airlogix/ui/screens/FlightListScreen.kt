package com.cit.airlogix.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cit.airlogix.data.model.Flight

@Composable
fun FlightListScreen(flights: List<Flight>, onFlightSelected: (Flight) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Flight Results", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
        
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(flights) { flight ->
                FlightItem(flight = flight, onClick = { onFlightSelected(flight) })
            }
        }
    }
}

@Composable
fun FlightItem(flight: Flight, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = flight.flightNumber, fontWeight = FontWeight.Bold)
                Text(text = "KES ${flight.adultFare}", color = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = flight.departureCode, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = flight.departureTime, fontSize = 12.sp)
                }
                Text(text = "➔", modifier = Modifier.padding(horizontal = 8.dp))
                Column {
                    Text(text = flight.arrivalCode, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(text = flight.arrivalTime, fontSize = 12.sp)
                }
            }
        }
    }
}
