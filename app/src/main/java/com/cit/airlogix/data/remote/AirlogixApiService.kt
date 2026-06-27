package com.cit.airlogix.data.remote

import com.cit.airlogix.data.model.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface AirlogixApiService {

        // ── Auth ───────────────────────────────────────────────────────────────

        @POST("auth/login")
        suspend fun login(@Body request: LoginRequest): Response<ApiResponse<User>>

        @POST("auth/register")
        suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

        @GET("auth/profile")
        suspend fun getProfile(@Header("Authorization") token: String): Response<ApiResponse<User>>

        @PUT("auth/profile")
        suspend fun updateProfile(
                @Header("Authorization") token: String,
                @Body request: UpdateProfileRequest
        ): Response<ApiResponse<User>>

        @PUT("auth/password")
        suspend fun changePassword(
                @Header("Authorization") token: String,
                @Body request: ChangePasswordRequest
        ): Response<ApiResponse<Any>>

        @Multipart
        @POST("auth/profile-photo")
        suspend fun uploadProfilePhoto(
                @Header("Authorization") token: String,
                @Part photo: MultipartBody.Part
        ): Response<ApiResponse<User>>

        @DELETE("auth/delete-account")
        suspend fun deleteAccount(
                @Header("Authorization") token: String
        ): Response<ApiResponse<Any>>

        // ── Flights ────────────────────────────────────────────────────────────

        @GET("flights/search")
        suspend fun searchFlights(
                @Query("from") from: String,
                @Query("to") to: String,
                @Query("date") date: String
        ): Response<ApiResponse<List<Flight>>>

        // ── Bookings ───────────────────────────────────────────────────────────

        @POST("bookings")
        suspend fun createBooking(@Body request: Booking): Response<ApiResponse<Booking>>

        @GET("bookings")
        suspend fun getMyBookings(
                @Header("Authorization") token: String,
                @Query("user_id") userId: Int
        ): Response<ApiResponse<List<Booking>>>

        // ── Loyalty ────────────────────────────────────────────────────────────

        @GET("loyalty/info")
        suspend fun getLoyaltyInfo(
                @Header("Authorization") token: String
        ): Response<ApiResponse<LoyaltyInfo>>

        @GET("loyalty/history")
        suspend fun getLoyaltyHistory(
                @Header("Authorization") token: String
        ): Response<ApiResponse<List<LoyaltyHistoryItem>>>

        // ── Notifications ──────────────────────────────────────────────────────

        @GET("notifications")
        suspend fun getNotifications(
                @Header("Authorization") token: String,
                @Query("limit") limit: Int = 50
        ): Response<ApiResponse<List<AppNotification>>>

        @GET("notifications/unread-count")
        suspend fun getUnreadCount(
                @Header("Authorization") token: String
        ): Response<ApiResponse<UnreadCountData>>

        @POST("notifications/read/{id}")
        suspend fun markNotificationRead(
                @Header("Authorization") token: String,
                @Path("id") id: Int
        ): Response<ApiResponse<Any>>

        @POST("notifications/read-all")
        suspend fun markAllNotificationsRead(
                @Header("Authorization") token: String
        ): Response<ApiResponse<Any>>

        @DELETE("notifications/{id}")
        suspend fun deleteNotification(
                @Header("Authorization") token: String,
                @Path("id") id: Int
        ): Response<ApiResponse<Any>>

        // ── Flights & Destinations ──────────────────────────────────────────

        @GET("destinations") suspend fun getDestinations(): Response<ApiResponse<List<Destination>>>

        @GET("cabin-classes") suspend fun getCabinClasses(): Response<ApiResponse<List<CabinClass>>>

        // ── Payments & Status ──────────────────────────────────────────────────

        @POST("payments/initiate")
        suspend fun initiatePayment(
                @Header("Authorization") token: String,
                @Body request: PaymentInitiationRequest
        ): Response<ApiResponse<Any>>

        @GET("payments/mpesa/status")
        suspend fun getMpesaStatus(
                @Header("Authorization") token: String,
                @Query("reference") reference: String
        ): Response<ApiResponse<PaymentStatusResponse>>

        @GET("payments/onafriq/status")
        suspend fun getOnafriqStatus(
                @Header("Authorization") token: String,
                @Query("reference") reference: String
        ): Response<ApiResponse<PaymentStatusResponse>>

        @GET("payments/dpo/verify")
        suspend fun verifyDpoPayment(
                @Header("Authorization") token: String,
                @Query("reference") reference: String
        ): Response<ApiResponse<PaymentStatusResponse>>

        // ── Home Content ─────────────────────────────────────────────────────

        @GET("home-content") suspend fun getHomeContent(): Response<ApiResponse<HomeContent>>

        // ── Currency ────────────────────────────────────────────────────────────

        @GET("currency/rates") suspend fun getCurrencyRates(): Response<CurrencyRatesResponse>
}
