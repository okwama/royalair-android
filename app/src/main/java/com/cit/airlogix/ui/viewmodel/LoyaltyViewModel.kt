package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.LoyaltyHistoryItem
import com.cit.airlogix.data.model.LoyaltyInfo
import com.cit.airlogix.data.repository.AirlogixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LoyaltyViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _info = MutableStateFlow<LoyaltyInfo?>(null)
    val info: StateFlow<LoyaltyInfo?> = _info.asStateFlow()

    private val _history = MutableStateFlow<List<LoyaltyHistoryItem>>(emptyList())
    val history: StateFlow<List<LoyaltyHistoryItem>> = _history.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            repository
                    .getLoyaltyInfo()
                    .onSuccess {
                        if (it.status) _info.value = it.data else _error.value = it.message
                    }
                    .onFailure { _error.value = it.message }

            repository.getLoyaltyHistory().onSuccess {
                if (it.status) _history.value = it.data ?: emptyList()
            }
            _loading.value = false
        }
    }
}
