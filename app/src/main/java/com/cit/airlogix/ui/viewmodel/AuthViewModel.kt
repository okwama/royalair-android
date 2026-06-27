package com.cit.airlogix.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.LoginRequest
import com.cit.airlogix.data.model.RegisterRequest
import com.cit.airlogix.data.model.User
import com.cit.airlogix.data.repository.AirlogixRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: User, val token: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // The currently authenticated user (kept in sync with session)
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Check for a persisted session on startup
        viewModelScope.launch {
            val token = repository.sessionManager.token.first()
            val user = repository.sessionManager.user.first()
            if (token != null && user != null) {
                _currentUser.value = user
                _authState.value = AuthState.Success(user, token)
            } else {
                _authState.value = AuthState.Idle
            }
        }
    }

    fun login(phone: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = repository.login(LoginRequest(phone, pass))
            result
                    .onSuccess { response ->
                        if (response.status && response.user != null && response.token != null) {
                            _currentUser.value = response.user
                            _authState.value = AuthState.Success(response.user, response.token)
                        } else {
                            _authState.value = AuthState.Error(response.message ?: "Login failed")
                        }
                    }
                    .onFailure {
                        _authState.value = AuthState.Error(it.message ?: "An error occurred")
                    }
        }
    }

    fun register(firstName: String, lastName: String, email: String, phone: String, pass: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val request = RegisterRequest(firstName, lastName, email, phone, pass)
            val result = repository.register(request)
            result
                    .onSuccess { response ->
                        if (response.status && response.user != null && response.token != null) {
                            _currentUser.value = response.user
                            _authState.value = AuthState.Success(response.user, response.token)
                        } else {
                            _authState.value =
                                    AuthState.Error(response.message ?: "Registration failed")
                        }
                    }
                    .onFailure {
                        _authState.value = AuthState.Error(it.message ?: "An error occurred")
                    }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentUser.value = null
            _authState.value = AuthState.Idle
        }
    }
}
