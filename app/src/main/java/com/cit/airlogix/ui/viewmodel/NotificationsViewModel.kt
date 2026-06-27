package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.AppNotification
import com.cit.airlogix.data.repository.AirlogixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NotificationsViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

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
                    .getNotifications()
                    .onSuccess {
                        if (it.status) _notifications.value = it.data ?: emptyList()
                        else _error.value = it.message
                    }
                    .onFailure { _error.value = it.message }
            _loading.value = false
        }
    }

    fun markRead(id: Int) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
            _notifications.value =
                    _notifications.value.map { if (it.id == id) it.copy(isRead = true) else it }
        }
    }

    fun markAllRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            _notifications.value = _notifications.value.map { it.copy(isRead = true) }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            repository.deleteNotification(id)
            _notifications.value = _notifications.value.filter { it.id != id }
        }
    }
}
