package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cit.airlogix.data.repository.AirlogixRepository

class ViewModelFactory(private val repository: AirlogixRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository) as T
            modelClass.isAssignableFrom(ProfileViewModel::class.java) ->
                    ProfileViewModel(repository) as T
            modelClass.isAssignableFrom(LoyaltyViewModel::class.java) ->
                    LoyaltyViewModel(repository) as T
            modelClass.isAssignableFrom(NotificationsViewModel::class.java) ->
                    NotificationsViewModel(repository) as T
            modelClass.isAssignableFrom(PreferencesViewModel::class.java) ->
                    PreferencesViewModel(repository) as T
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(repository) as T
            modelClass.isAssignableFrom(FlightViewModel::class.java) ->
                    FlightViewModel(repository) as T
            modelClass.isAssignableFrom(BookingViewModel::class.java) ->
                    BookingViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
