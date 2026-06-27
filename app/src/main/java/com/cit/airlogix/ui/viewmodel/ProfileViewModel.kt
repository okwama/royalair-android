package com.cit.airlogix.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cit.airlogix.data.model.UpdateProfileRequest
import com.cit.airlogix.data.model.User
import com.cit.airlogix.data.repository.AirlogixRepository
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

sealed class ProfileUiState {
    object Loading : ProfileUiState()
    object Idle : ProfileUiState()
    data class Success(val message: String) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

class ProfileViewModel(private val repository: AirlogixRepository) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Idle)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            // Show cached user immediately for snappy display
            val cached = repository.sessionManager.user.first()
            if (cached != null) _user.value = cached
            // Always refresh from network
            repository.getProfile().getOrNull()?.data?.let { _user.value = it }
        }
    }

    fun updateProfile(firstName: String, lastName: String, email: String, phone: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            val result =
                    repository.updateProfile(
                            UpdateProfileRequest(firstName, lastName, email, phone)
                    )
            result
                    .onSuccess { resp ->
                        if (resp.status) {
                            _user.value = resp.data ?: _user.value
                            _uiState.value = ProfileUiState.Success("Profile updated successfully")
                        } else {
                            _uiState.value = ProfileUiState.Error(resp.message ?: "Update failed")
                        }
                    }
                    .onFailure {
                        _uiState.value = ProfileUiState.Error(it.message ?: "An error occurred")
                    }
        }
    }

    fun changePassword(current: String, newPass: String) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            val result = repository.changePassword(current, newPass)
            result
                    .onSuccess { resp ->
                        if (resp.status) _uiState.value = ProfileUiState.Success("Password changed")
                        else _uiState.value = ProfileUiState.Error(resp.message ?: "Failed")
                    }
                    .onFailure {
                        _uiState.value = ProfileUiState.Error(it.message ?: "An error occurred")
                    }
        }
    }

    fun uploadPhoto(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            try {
                val stream = context.contentResolver.openInputStream(uri) ?: return@launch
                val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
                tempFile.outputStream().use { stream.copyTo(it) }
                val reqFile = tempFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("photo", tempFile.name, reqFile)
                val result = repository.uploadProfilePhoto(part)
                result
                        .onSuccess { resp ->
                            if (resp.status) {
                                _user.value = resp.data ?: _user.value
                                _uiState.value = ProfileUiState.Success("Photo updated")
                            } else
                                    _uiState.value =
                                            ProfileUiState.Error(resp.message ?: "Upload failed")
                        }
                        .onFailure {
                            _uiState.value = ProfileUiState.Error(it.message ?: "An error occurred")
                        }
            } catch (e: Exception) {
                _uiState.value = ProfileUiState.Error(e.message ?: "Upload error")
            }
        }
    }

    fun deleteAccount(onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            val result = repository.deleteAccount()
            result
                    .onSuccess { resp ->
                        if (resp.status) onDone()
                        else _uiState.value = ProfileUiState.Error(resp.message ?: "Failed")
                    }
                    .onFailure {
                        _uiState.value = ProfileUiState.Error(it.message ?: "An error occurred")
                    }
        }
    }

    fun resetState() {
        _uiState.value = ProfileUiState.Idle
    }
}
