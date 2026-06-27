package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.*
import com.cit.airlogix.data.repository.AirlogixRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _destinations = MutableStateFlow<List<Destination>>(emptyList())
    val destinations: StateFlow<List<Destination>> = _destinations.asStateFlow()

    private val _offers = MutableStateFlow<List<Offer>>(emptyList())
    val offers: StateFlow<List<Offer>> = _offers.asStateFlow()

    private val _hotels = MutableStateFlow<List<PartnerHotel>>(emptyList())
    val hotels: StateFlow<List<PartnerHotel>> = _hotels.asStateFlow()

    private val _experiences = MutableStateFlow<List<HomeExperience>>(emptyList())
    val experiences: StateFlow<List<HomeExperience>> = _experiences.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Current user for greeting / loyalty card
    val currentUser: StateFlow<User?> =
            repository.sessionManager.user.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        fetchHomeContent()
    }

    fun fetchHomeContent() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository
                    .getHomeContent()
                    .onSuccess { resp ->
                        if (resp.status) {
                            resp.data?.let { content ->
                                _destinations.value = content.destinations
                                _offers.value = content.offers
                                _hotels.value = content.hotels
                                _experiences.value = content.experiences
                            }
                        } else {
                            _errorMessage.value = resp.message ?: "Failed to load"
                        }
                    }
                    .onFailure { e -> _errorMessage.value = e.message ?: "Network error" }
            _isLoading.value = false
        }
    }
}
