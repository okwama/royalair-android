package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.Booking
import com.cit.airlogix.data.model.Flight
import com.cit.airlogix.data.model.Passenger
import com.cit.airlogix.data.model.PaymentInitiationRequest
import com.cit.airlogix.data.repository.AirlogixRepository
import com.cit.airlogix.ui.components.PaymentPollingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay

class BookingViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _selectedFlight = MutableStateFlow<Flight?>(null)
    val selectedFlight = _selectedFlight.asStateFlow()

    private val _passengers = MutableStateFlow<List<Passenger>>(emptyList())
    val passengers = _passengers.asStateFlow()

    private val _bookings = MutableStateFlow<List<Booking>>(emptyList())
    val bookings = _bookings.asStateFlow()

    private val _bookingLoading = MutableStateFlow(false)
    val bookingLoading = _bookingLoading.asStateFlow()

    private val _bookingSuccess = MutableStateFlow<Booking?>(null)
    val bookingSuccess = _bookingSuccess.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    private val _pollingState = MutableStateFlow(PaymentPollingState.IDLE)
    val pollingState = _pollingState.asStateFlow()

    private val _pollingError = MutableStateFlow<String?>(null)
    val pollingError = _pollingError.asStateFlow()

    private val _currentBooking = MutableStateFlow<Booking?>(null)
    val currentBooking = _currentBooking.asStateFlow()

    private val _currentUser = MutableStateFlow<com.cit.airlogix.data.model.User?>(null)
    val currentUser = _currentUser.asStateFlow()

    init {
        viewModelScope.launch { repository.getCurrentUser().collect { _currentUser.value = it } }
    }

    fun selectFlight(flight: Flight, passengerCount: Int = 1) {
        _selectedFlight.value = flight
        initializePassengers(passengerCount)
    }

    private fun initializePassengers(count: Int) {
        viewModelScope.launch {
            val passengerList = mutableListOf<Passenger>()

            // Try to auto-fill first passenger from session
            val currentUser = _currentUser.value
            if (currentUser != null) {
                passengerList.add(
                        Passenger(
                                firstName = currentUser.firstName,
                                lastName = currentUser.lastName,
                                email = currentUser.email,
                                contact = currentUser.phoneNumber,
                                name = "${currentUser.firstName} ${currentUser.lastName}",
                                passengerType = "Adult"
                        )
                )
            } else {
                passengerList.add(Passenger(passengerType = "Adult"))
            }

            // Fill the rest with empty passengers
            for (i in 1 until count) {
                passengerList.add(Passenger(passengerType = "Adult"))
            }

            _passengers.value = passengerList
        }
    }

    fun updatePassenger(index: Int, passenger: Passenger) {
        val currentList = _passengers.value.toMutableList()
        if (index in currentList.indices) {
            currentList[index] = passenger
            _passengers.value = currentList
        }
    }

    fun clearStatus() {
        _bookingSuccess.value = null
        _error.value = null
    }

    private fun normalizePassengersForBooking(passengers: List<Passenger>): List<Passenger> {
        return passengers.mapIndexed { index, passenger ->
            val effectiveName =
                passenger.name?.trim()?.takeIf { it.isNotEmpty() }
                    ?: listOf(passenger.firstName, passenger.lastName)
                        .filterNotNull()
                        .joinToString(" ")
                        .trim()
                        .takeIf { it.isNotEmpty() }
                    ?: "Passenger ${index + 1}"
            val effectiveNationality = passenger.nationality?.trim()?.takeIf { it.isNotEmpty() } ?: "Kenyan"
            val effectiveAge = passenger.age ?: 18
            val effectiveTitle = passenger.title?.trim()?.takeIf { it.isNotEmpty() } ?: "Mr"
            val effectivePassengerType = passenger.passengerType.takeIf { it.isNotBlank() } ?: "Adult"

            passenger.copy(
                title = effectiveTitle,
                firstName = passenger.firstName?.trim(),
                lastName = passenger.lastName?.trim(),
                name = effectiveName,
                email = passenger.email?.trim(),
                contact = passenger.contact?.trim(),
                identification = passenger.identification?.trim(),
                nationality = effectiveNationality,
                age = effectiveAge,
                passengerType = effectivePassengerType
            )
        }
    }

    private fun buildBooking(paymentMethod: String): Booking {
        val flight = _selectedFlight.value ?: error("No flight selected")
        return Booking(
            flightSeriesId = flight.id,
            userId = _currentUser.value?.id,
            totalAmount = (flight.adultFare.toDoubleOrNull() ?: 0.0) * _passengers.value.size,
            cabinClassId = 1,
            farePerPassenger = flight.adultFare.toDoubleOrNull() ?: 0.0,
            paymentMethod = paymentMethod,
            paymentStatus = "pending",
            passengers = normalizePassengersForBooking(_passengers.value),
            departureCity = flight.departureCity,
            departureCode = flight.departureCode,
            arrivalCity = flight.arrivalCity,
            arrivalCode = flight.arrivalCode,
            flightNumber = flight.flightNumber,
            aircraftName = flight.aircraftName
        )
    }

    fun createBooking(paymentMethod: String = "M-Pesa") {
        val flight =
                _selectedFlight.value
                        ?: run {
                            _error.value = "No flight selected"
                            return
                        }

        if (_passengers.value.isEmpty()) {
            _error.value = "At least one passenger is required"
            return
        }

        viewModelScope.launch {
            _bookingLoading.value = true
            _error.value = null

            val currentUserId = _currentUser.value?.id
            val booking = buildBooking(paymentMethod).copy(userId = currentUserId)

            repository
                    .createBooking(booking)
                    .onSuccess { resp ->
                        if (resp.status && resp.data != null) {
                            _bookingSuccess.value = resp.data
                            _currentBooking.value = resp.data
                            // Only refresh "My Trips" if a user is logged in; guest bookings
                            // will be linked later via the "Find booking" flow.
                            currentUserId?.let { fetchMyBookings(it) }
                        } else {
                            _error.value = resp.message ?: "Booking failed"
                        }
                        _bookingLoading.value = false
                    }
                    .onFailure {
                        _error.value = it.message ?: "Network error"
                        _bookingLoading.value = false
                    }
        }
    }

    fun fetchMyBookings(userId: Int) {
        viewModelScope.launch {
            _bookingLoading.value = true
            repository
                    .getMyBookings(userId)
                    .onSuccess { resp ->
                        if (resp.status) {
                            _bookings.value = resp.data ?: emptyList()
                        }
                        _bookingLoading.value = false
                    }
                    .onFailure { _bookingLoading.value = false }
        }
    }

    fun fetchBookingDetails(bookingId: Int) {
        viewModelScope.launch {
            _bookingLoading.value = true
            repository
                    .getMyBookings(_currentUser.value?.id ?: 0)
                    .onSuccess { resp ->
                        if (resp.status) {
                            _currentBooking.value = resp.data?.find { it.id == bookingId }
                        }
                        _bookingLoading.value = false
                    }
                    .onFailure { _bookingLoading.value = false }
        }
    }

    fun clearCurrentBooking() {
        _currentBooking.value = null
    }

    // ── Payment Polling Logic ──────────────────────────────────────────────

    fun initiateMobilePayment(method: String, phoneNumber: String, email: String? = null) {
        val flight = _selectedFlight.value ?: return

        viewModelScope.launch {
            _pollingState.value = PaymentPollingState.SENDING_PUSH
            _pollingError.value = null
            _bookingLoading.value = true

            // 1. Create Booking first to get Reference (if not already created)
            val currentUserId = _currentUser.value?.id
            val bookingToCreate = buildBooking(method).copy(userId = currentUserId)

            repository
                    .createBooking(bookingToCreate)
                    .onSuccess { resp ->
                        if (resp.status && resp.data != null) {
                            val createdBooking = resp.data
                            _bookingSuccess.value = createdBooking
                            _currentBooking.value = createdBooking

                            // 2. Initiate Payment using the actual Reference
                            val initRequest =
                                    PaymentInitiationRequest(
                                            bookingId = createdBooking.id,
                                            bookingReference = createdBooking.bookingReference
                                                            ?: "",
                                            amount = createdBooking.totalAmount,
                                            phoneNumber = phoneNumber,
                                            email = email ?: _currentUser.value?.email,
                                            paymentMethod = method
                                    )

                            repository
                                    .initiatePayment(initRequest)
                                    .onSuccess { initResp ->
                                        if (initResp.status) {
                                            _pollingState.value =
                                                    PaymentPollingState.WAITING_FOR_PIN
                                            pollPaymentStatus(
                                                    method,
                                                    createdBooking.bookingReference ?: ""
                                            )
                                        } else {
                                            _pollingState.value = PaymentPollingState.FAILED
                                            _pollingError.value =
                                                    initResp.message ?: "Initiation failed"
                                        }
                                        _bookingLoading.value = false
                                    }
                                    .onFailure {
                                        _pollingState.value = PaymentPollingState.FAILED
                                        _pollingError.value = it.message ?: "Network error"
                                        _bookingLoading.value = false
                                    }
                        } else {
                            _error.value = resp.message ?: "Booking failed"
                            _pollingState.value = PaymentPollingState.FAILED
                            _bookingLoading.value = false
                        }
                    }
                    .onFailure {
                        _error.value = it.message ?: "Network error"
                        _pollingState.value = PaymentPollingState.FAILED
                        _bookingLoading.value = false
                    }
        }
    }

    private fun pollPaymentStatus(method: String, bookingReference: String) {
        viewModelScope.launch {
            // Check status every 5 seconds for max 2 minutes (24 attempts)
            var attempts = 0
            while (attempts < 24 && _pollingState.value != PaymentPollingState.CANCELLED) {
                delay(5000)
                attempts++

                repository
                        .getPaymentStatus(method, bookingReference)
                        .onSuccess { resp ->
                            if (resp.status) {
                                when (resp.data?.status?.lowercase()) {
                                    "paid" -> {
                                        _pollingState.value = PaymentPollingState.SUCCESS
                                        return@launch
                                    }
                                    "failed" -> {
                                        _pollingState.value = PaymentPollingState.FAILED
                                        _pollingError.value = resp.data.message ?: "Payment failed"
                                        return@launch
                                    }
                                // "pending" -> continue polling
                                }
                            }
                        }
                        .onFailure {
                            // Network error during poll, we continue until timeout
                        }
            }

            if (_pollingState.value != PaymentPollingState.SUCCESS &&
                            _pollingState.value != PaymentPollingState.CANCELLED &&
                            _pollingState.value != PaymentPollingState.FAILED
            ) {
                _pollingState.value = PaymentPollingState.FAILED
                _pollingError.value =
                        "Transaction timed out. Please check your phone or contact support."
            }
        }
    }

    fun cancelPolling() {
        _pollingState.value = PaymentPollingState.CANCELLED
    }

    fun closePolling() {
        _pollingState.value = PaymentPollingState.IDLE
        _pollingError.value = null
    }
}
