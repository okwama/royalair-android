package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.CabinClass
import com.cit.airlogix.data.model.Destination
import com.cit.airlogix.data.model.Flight
import com.cit.airlogix.data.repository.AirlogixRepository
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TripType(val theName: String) {
    RETURN("Return"),
    ONE_WAY("One Way"),
    MULTI_CITY("Multi-city")
}

enum class SortOption(val label: String) {
    PRICE("Price"),
    DURATION("Duration"),
    DEPARTURE("Departure Time")
}

data class FlightSegment(
        val id: String = UUID.randomUUID().toString(),
        val from: Destination? = null,
        val to: Destination? = null,
        val departureDate: String = "" // Stored in YYYY-MM-DD
)

class FlightViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val apiDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val uiDateFormat = SimpleDateFormat("d MMM yyyy", Locale.US)

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading = _searchLoading.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Flight>>(emptyList())
    val searchResults = _searchResults.asStateFlow()

    private val _destinations = MutableStateFlow<List<Destination>>(emptyList())
    val destinations = _destinations.asStateFlow()

    private val _destinationsLoading = MutableStateFlow(false)
    val destinationsLoading = _destinationsLoading.asStateFlow()

    private val _cabinClasses = MutableStateFlow<List<CabinClass>>(emptyList())
    val cabinClasses = _cabinClasses.asStateFlow()

    private val _selectedCabinClass = MutableStateFlow<CabinClass?>(null)
    val selectedCabinClass = _selectedCabinClass.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    // Search criteria state (Dates stored in YYYY-MM-DD)
    private val _tripType = MutableStateFlow(TripType.ONE_WAY)
    val tripType = _tripType.asStateFlow()

    private val _departureCity = MutableStateFlow<Destination?>(null)
    val departureCity = _departureCity.asStateFlow()

    private val _destinationCity = MutableStateFlow<Destination?>(null)
    val destinationCity = _destinationCity.asStateFlow()

    private val _departureDate = MutableStateFlow("")
    val departureDate = _departureDate.asStateFlow()

    private val _returnDate = MutableStateFlow("")
    val returnDate = _returnDate.asStateFlow()

    private val _passengerCount = MutableStateFlow(1)
    val passengerCount = _passengerCount.asStateFlow()

    private val _cabinClass = MutableStateFlow("Economy")
    val cabinClass = _cabinClass.asStateFlow()

    private val _nationality = MutableStateFlow("Select")
    val nationality = _nationality.asStateFlow()

    private val _sortBy = MutableStateFlow(SortOption.PRICE)
    val sortBy = _sortBy.asStateFlow()

    // Multi-city state
    private val _multiCitySegments = MutableStateFlow(listOf(FlightSegment(), FlightSegment()))
    val multiCitySegments = _multiCitySegments.asStateFlow()

    // Derived state for results display (Header in Results Screen)
    val displayFrom =
            combine(tripType, departureCity, multiCitySegments) { type, dep, segments ->
                        if (type == TripType.MULTI_CITY) segments.firstOrNull()?.from else dep
                    }
                    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val displayTo =
            combine(tripType, destinationCity, multiCitySegments) { type, dest, segments ->
                        if (type == TripType.MULTI_CITY) segments.firstOrNull()?.to else dest
                    }
                    .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val travelDate =
            combine(tripType, departureDate, multiCitySegments) { type, depDate, segments ->
                        val rawDate =
                                if (type == TripType.MULTI_CITY)
                                        segments.firstOrNull()?.departureDate ?: ""
                                else depDate
                        formatToDisplayDate(rawDate)
                    }
                    .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    // Sorted results
    val sortedResults =
            combine(_searchResults, _sortBy) { results, sort ->
                        when (sort) {
                            SortOption.PRICE ->
                                    results.sortedBy { it.adultFare.toDoubleOrNull() ?: 0.0 }
                            SortOption.DURATION -> results
                            SortOption.DEPARTURE -> results.sortedBy { it.departureTime }
                        }
                    }
                    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        val calendar = Calendar.getInstance()
        val today = apiDateFormat.format(calendar.time)
        calendar.add(Calendar.DAY_OF_YEAR, 7)
        val nextWeek = apiDateFormat.format(calendar.time)

        _departureDate.value = today
        _returnDate.value = nextWeek

        _multiCitySegments.value =
                listOf(
                        FlightSegment(departureDate = today),
                        FlightSegment(departureDate = nextWeek)
                )

        fetchDestinations()
        fetchCabinClasses()
    }

    fun formatToDisplayDate(isoDate: String): String {
        return try {
            val date = apiDateFormat.parse(isoDate)
            if (date != null) uiDateFormat.format(date) else isoDate
        } catch (e: Exception) {
            isoDate
        }
    }

    fun fetchDestinations() {
        viewModelScope.launch {
            _destinationsLoading.value = true
            repository
                    .getDestinations()
                    .onSuccess { resp ->
                        if (resp.status) {
                            val data = resp.data ?: emptyList()
                            _destinations.value = data
                            if (data.isNotEmpty()) {
                                if (_departureCity.value == null) {
                                    _departureCity.value = data.find { it.code == "NBO" } ?: data[0]
                                }
                                if (_destinationCity.value == null) {
                                    _destinationCity.value =
                                            data.find { it.code == "MBA" }
                                                    ?: data.getOrNull(1) ?: data[0]
                                }

                                val segments = _multiCitySegments.value.toMutableList()
                                if (segments[0].from == null) {
                                    segments[0] =
                                            segments[0].copy(
                                                    from = data.find { it.code == "NBO" } ?: data[0]
                                            )
                                }
                                if (segments[0].to == null) {
                                    segments[0] =
                                            segments[0].copy(
                                                    to = data.find { it.code == "MBA" }
                                                                    ?: data.getOrNull(1) ?: data[0]
                                            )
                                }
                                _multiCitySegments.value = segments
                            }
                        }
                    }
                    .onFailure { _error.value = "Failed to load airports" }
            _destinationsLoading.value = false
        }
    }

    fun fetchCabinClasses() {
        viewModelScope.launch {
            repository.getCabinClasses().onSuccess { resp ->
                if (resp.status) {
                    _cabinClasses.value = resp.data ?: emptyList()
                    // Default to first class if none selected
                    if (_selectedCabinClass.value == null) {
                        _selectedCabinClass.value = resp.data?.firstOrNull()
                    }
                }
            }
        }
    }

    fun selectCabinClass(cabinClass: CabinClass) {
        _selectedCabinClass.value = cabinClass
    }

    fun setTripType(type: TripType) {
        _tripType.value = type
    }

    fun setDepartureCity(city: Destination) {
        _departureCity.value = city
    }

    fun setDestinationCity(city: Destination) {
        _destinationCity.value = city
    }

    fun setDepartureDate(date: String) {
        _departureDate.value = date
        val segments = _multiCitySegments.value.toMutableList()
        if (segments.isNotEmpty()) {
            segments[0] = segments[0].copy(departureDate = date)
            _multiCitySegments.value = segments
        }
    }

    fun setReturnDate(date: String) {
        _returnDate.value = date
    }

    fun setPassengerCount(count: Int) {
        _passengerCount.value = count
    }

    fun setCabinClass(label: String) {
        _cabinClass.value = label
    }

    fun setNationality(value: String) {
        _nationality.value = value
    }

    fun setSortOption(option: SortOption) {
        _sortBy.value = option
    }

    fun updateMultiCitySegment(index: Int, segment: FlightSegment) {
        val segments = _multiCitySegments.value.toMutableList()
        if (index in segments.indices) {
            segments[index] = segment
            _multiCitySegments.value = segments
        }
    }

    fun addMultiCitySegment() {
        if (_multiCitySegments.value.size < 5) {
            val lastSegment = _multiCitySegments.value.last()
            val nextSegment =
                    FlightSegment(from = lastSegment.to, departureDate = lastSegment.departureDate)
            _multiCitySegments.value = _multiCitySegments.value + nextSegment
        }
    }

    fun removeMultiCitySegment(index: Int) {
        if (_multiCitySegments.value.size > 2) {
            val segments = _multiCitySegments.value.toMutableList()
            segments.removeAt(index)
            _multiCitySegments.value = segments
        }
    }

    fun searchFlights(specificDate: String? = null) {
        viewModelScope.launch {
            val from = displayFrom.value?.code ?: ""
            val to = displayTo.value?.code ?: ""
            val rawDate = specificDate ?:
                    if (tripType.value == TripType.MULTI_CITY) {
                        _multiCitySegments.value.firstOrNull()?.departureDate ?: ""
                    } else {
                        _departureDate.value
                    }

            if (from.isEmpty() || to.isEmpty()) {
                _error.value = "Origin and destination are required"
                return@launch
            }

            _searchLoading.value = true
            _error.value = null
            
            // If it's a date-toggle from results, update the stored departure date to keep UI consistent
            if (specificDate != null && tripType.value != TripType.MULTI_CITY) {
                _departureDate.value = specificDate
            }

            repository
                    .searchFlights(from = from, to = to, date = rawDate)
                    .onSuccess { resp ->
                        if (resp.status) {
                            _searchResults.value = resp.data ?: emptyList()
                        } else {
                            _error.value = resp.message ?: "No flights found for this date"
                            _searchResults.value = emptyList()
                        }
                        _searchLoading.value = false
                    }
                    .onFailure {
                        _error.value = it.message ?: "Network error"
                        _searchLoading.value = false
                        _searchResults.value = emptyList()
                    }
        }
    }
}
