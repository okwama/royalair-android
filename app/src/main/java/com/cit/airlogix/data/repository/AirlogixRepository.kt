package com.cit.airlogix.data.repository

import com.cit.airlogix.data.local.SessionManager
import com.cit.airlogix.data.model.*
import com.cit.airlogix.data.remote.AirlogixApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import retrofit2.Response

class AirlogixRepository(
        private val apiService: AirlogixApiService,
        val sessionManager: SessionManager
) {

    // ── Helpers ────────────────────────────────────────────────────────────

    private suspend fun bearerToken(): String {
        val t = sessionManager.token.first() ?: ""
        return "Bearer $t"
    }

    private suspend fun <T> safeApiCall(apiCall: suspend () -> Response<T>): Result<T> =
            withContext(Dispatchers.IO) {
                try {
                    val response = apiCall()
                    if (response.isSuccessful && response.body() != null)
                            Result.success(response.body()!!)
                    else Result.failure(Exception(response.message() ?: "API Call Failed"))
                } catch (e: Exception) {
                    Result.failure(e)
                }
            }

    // ── Auth ───────────────────────────────────────────────────────────────

    suspend fun login(request: LoginRequest): Result<ApiResponse<User>> =
            safeApiCall { apiService.login(request) }.also { result ->
                result.getOrNull()?.let { resp ->
                    if (resp.status && resp.user != null && resp.token != null)
                            sessionManager.saveSession(resp.token, resp.user)
                }
            }

    suspend fun register(request: RegisterRequest): Result<ApiResponse<User>> =
            safeApiCall { apiService.register(request) }.also { result ->
                result.getOrNull()?.let { resp ->
                    if (resp.status && resp.user != null && resp.token != null)
                            sessionManager.saveSession(resp.token, resp.user)
                }
            }

    suspend fun logout() = sessionManager.clearSession()

    // ── Profile ────────────────────────────────────────────────────────────

    suspend fun getProfile(): Result<ApiResponse<User>> = safeApiCall {
        apiService.getProfile(bearerToken())
    }

    suspend fun updateProfile(request: UpdateProfileRequest): Result<ApiResponse<User>> =
            safeApiCall { apiService.updateProfile(bearerToken(), request) }.also { result ->
                result.getOrNull()?.data?.let { updatedUser ->
                    val token = sessionManager.token.first() ?: ""
                    sessionManager.saveSession(token, updatedUser)
                }
            }

    suspend fun changePassword(current: String, new: String): Result<ApiResponse<Any>> =
            safeApiCall {
                apiService.changePassword(bearerToken(), ChangePasswordRequest(current, new))
            }

    suspend fun uploadProfilePhoto(part: MultipartBody.Part): Result<ApiResponse<User>> =
            safeApiCall { apiService.uploadProfilePhoto(bearerToken(), part) }.also { result ->
                result.getOrNull()?.data?.let { updatedUser ->
                    val token = sessionManager.token.first() ?: ""
                    sessionManager.saveSession(token, updatedUser)
                }
            }

    suspend fun deleteAccount(): Result<ApiResponse<Any>> =
            safeApiCall { apiService.deleteAccount(bearerToken()) }.also {
                if (it.isSuccess) sessionManager.clearSession()
            }

    // ── Loyalty ────────────────────────────────────────────────────────────

    suspend fun getLoyaltyInfo(): Result<ApiResponse<LoyaltyInfo>> = safeApiCall {
        apiService.getLoyaltyInfo(bearerToken())
    }

    suspend fun getLoyaltyHistory(): Result<ApiResponse<List<LoyaltyHistoryItem>>> = safeApiCall {
        apiService.getLoyaltyHistory(bearerToken())
    }

    // ── Notifications ──────────────────────────────────────────────────────

    suspend fun getNotifications(): Result<ApiResponse<List<AppNotification>>> = safeApiCall {
        apiService.getNotifications(bearerToken())
    }

    suspend fun markNotificationRead(id: Int): Result<ApiResponse<Any>> = safeApiCall {
        apiService.markNotificationRead(bearerToken(), id)
    }

    suspend fun markAllNotificationsRead(): Result<ApiResponse<Any>> = safeApiCall {
        apiService.markAllNotificationsRead(bearerToken())
    }

    suspend fun deleteNotification(id: Int): Result<ApiResponse<Any>> = safeApiCall {
        apiService.deleteNotification(bearerToken(), id)
    }

    // ── Flights ────────────────────────────────────────────────────────────

    suspend fun searchFlights(
            from: String,
            to: String,
            date: String
    ): Result<ApiResponse<List<Flight>>> = safeApiCall { apiService.searchFlights(from, to, date) }

    // ── Bookings ───────────────────────────────────────────────────────────

    suspend fun createBooking(booking: Booking): Result<ApiResponse<Booking>> = safeApiCall {
        apiService.createBooking(booking)
    }

    suspend fun getMyBookings(userId: Int): Result<ApiResponse<List<Booking>>> = safeApiCall {
        apiService.getMyBookings(bearerToken(), userId)
    }

    suspend fun getPaymentStatus(
            method: String,
            reference: String
    ): Result<ApiResponse<PaymentStatusResponse>> = safeApiCall {
        when (method.lowercase()) {
            "mpesa" -> apiService.getMpesaStatus(bearerToken(), reference)
            "onafriq" -> apiService.getOnafriqStatus(bearerToken(), reference)
            "dpo" -> apiService.verifyDpoPayment(bearerToken(), reference)
            else -> throw Exception("Unsupported payment method for polling")
        }
    }

    suspend fun initiatePayment(request: PaymentInitiationRequest): Result<ApiResponse<Any>> =
            safeApiCall {
                apiService.initiatePayment(bearerToken(), request)
            }

    // ── Home Content ──────────────────────────────────────────────────────

    suspend fun getHomeContent(): Result<ApiResponse<HomeContent>> = safeApiCall {
        apiService.getHomeContent()
    }

    // ── Currency ───────────────────────────────────────────────────────────

    suspend fun getCurrencyRates(): Result<CurrencyRatesResponse> = safeApiCall {
        apiService.getCurrencyRates()
    }

    // ── Destinations ─────────────────────────────────────────────────────

    suspend fun getDestinations(): Result<ApiResponse<List<Destination>>> = safeApiCall {
        apiService.getDestinations()
    }

    suspend fun getCabinClasses(): Result<ApiResponse<List<CabinClass>>> = safeApiCall {
        apiService.getCabinClasses()
    }

    // ── Session ──────────────────────────────────────────────────────────

    fun getCurrentUser() = sessionManager.user
}
