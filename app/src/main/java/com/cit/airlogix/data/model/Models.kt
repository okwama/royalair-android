package com.cit.airlogix.data.model

import com.google.gson.annotations.SerializedName

// ── Generic wrapper ──────────────────────────────────────────────────────────

data class ApiResponse<T>(
        @SerializedName("status") val status: Boolean,
        @SerializedName("message") val message: String? = null,
        @SerializedName("data") val data: T? = null,
        @SerializedName("token") val token: String? = null,
        @SerializedName("user") val user: User? = null
)

// ── Auth models ───────────────────────────────────────────────────────────────

data class LoginRequest(
        @SerializedName("identifier") val identifier: String,
        @SerializedName("password") val password: String
)

data class RegisterRequest(
        @SerializedName("first_name") val firstName: String,
        @SerializedName("last_name") val lastName: String,
        @SerializedName("email") val email: String,
        @SerializedName("phone_number") val phoneNumber: String,
        @SerializedName("password") val password: String
)

data class UpdateProfileRequest(
        @SerializedName("first_name") val firstName: String? = null,
        @SerializedName("last_name") val lastName: String? = null,
        @SerializedName("email") val email: String? = null,
        @SerializedName("phone_number") val phoneNumber: String? = null
)

data class ChangePasswordRequest(
        @SerializedName("current_password") val currentPassword: String,
        @SerializedName("new_password") val newPassword: String
)

// ── User ─────────────────────────────────────────────────────────────────────

data class User(
        @SerializedName("id") val id: Int,
        @SerializedName("first_name") val firstName: String,
        @SerializedName("last_name") val lastName: String,
        @SerializedName("email") val email: String,
        @SerializedName("phone_number") val phoneNumber: String,
        @SerializedName("member_club") val memberClub: String? = null,
        @SerializedName("loyalty_points") val loyaltyPoints: Int? = null,
        @SerializedName("profile_photo_url") val profilePhotoUrl: String? = null
)

// ── Loyalty ───────────────────────────────────────────────────────────────────

data class LoyaltyInfo(
        @SerializedName("tier") val tier: String,
        @SerializedName("points") val points: Int,
        @SerializedName("points_to_next_tier") val pointsToNextTier: Int? = null,
        @SerializedName("next_tier") val nextTier: String? = null,
        @SerializedName("benefits") val benefits: List<String>? = null
)

data class LoyaltyHistoryItem(
        @SerializedName("id") val id: Int,
        @SerializedName("description") val description: String,
        @SerializedName("points") val points: Int,
        @SerializedName("type") val type: String, // "earn" | "redeem"
        @SerializedName("created_at") val createdAt: String
)

// ── Notifications ─────────────────────────────────────────────────────────────

data class AppNotification(
        @SerializedName("id") val id: Int,
        @SerializedName("title") val title: String,
        @SerializedName("message") val message: String,
        @SerializedName("is_read") val isRead: Boolean,
        @SerializedName("created_at") val createdAt: String,
        @SerializedName("type") val type: String? = null
)

data class UnreadCountData(@SerializedName("unread_count") val unreadCount: Int)

// ── Currency ──────────────────────────────────────────────────────────────────

data class CurrencyRates(
        @SerializedName("base") val base: String,
        @SerializedName("rates") val rates: Map<String, Double>
)

/** Matches the flat response from GET /currency/rates (no "data" wrapper). */
data class CurrencyRatesResponse(
        @SerializedName("status") val status: Boolean,
        @SerializedName("base") val base: String? = null,
        @SerializedName("rates") val rates: Map<String, Double>? = null
)

// ── Flight ────────────────────────────────────────────────────────────────────

data class Flight(
        @SerializedName("id") val id: Int,
        @SerializedName("flt") val flightNumber: String,
        @SerializedName("std") val departureTime: String,
        @SerializedName("sta") val arrivalTime: String,
        @SerializedName("adult_fare") val adultFare: String,
        @SerializedName("departure_city") val departureCity: String,
        @SerializedName("departure_code") val departureCode: String,
        @SerializedName("arrival_city") val arrivalCity: String,
        @SerializedName("arrival_code") val arrivalCode: String,
        @SerializedName("aircraft_name") val aircraftName: String? = null
)

// ── Booking ───────────────────────────────────────────────────────────────────

data class Booking(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("flight_series_id") val flightSeriesId: Int = 0,
        @SerializedName("user_id") val userId: Int? = null,
        @SerializedName("total_amount") val totalAmount: Double = 0.0,
        @SerializedName("cabin_class") val cabinClass: String? = null,
        @SerializedName("fare_per_passenger") val farePerPassenger: Double = 0.0,
        @SerializedName("payment_method") val paymentMethod: String? = null,
        @SerializedName("payment_status") val paymentStatus: String? = null,
        @SerializedName("passengers") val passengers: List<Passenger> = emptyList(),
        @SerializedName("departure_city") val departureCity: String? = null,
        @SerializedName("from_city") val fromCity: String? = null,
        @SerializedName("departure_code") val departureCode: String? = null,
        @SerializedName("from_code") val fromCode: String? = null,
        @SerializedName("arrival_city") val arrivalCity: String? = null,
        @SerializedName("to_city") val toCity: String? = null,
        @SerializedName("arrival_code") val arrivalCode: String? = null,
        @SerializedName("to_code") val toCode: String? = null,
        @SerializedName("flight_number") val flightNumber: String? = null,
        @SerializedName("booking_reference") val bookingReference: String? = null,
        @SerializedName("ticket_number") val ticketNumber: String? = null,
        @SerializedName("cabin_class_id") val cabinClassId: Int? = null,
        @SerializedName("aircraft_name") val aircraftName: String? = null
) {
        val effectiveDepartureCity: String? get() = departureCity ?: fromCity
        val effectiveDepartureCode: String? get() = departureCode ?: fromCode
        val effectiveArrivalCity: String? get() = arrivalCity ?: toCity
        val effectiveArrivalCode: String? get() = arrivalCode ?: toCode
}

data class Passenger(
        @SerializedName("title") val title: String? = null,
        @SerializedName("first_name") val firstName: String? = null,
        @SerializedName("last_name") val lastName: String? = null,
        @SerializedName("name")
        val name: String? = null, // Concatenated or for backward compatibility
        @SerializedName("email") val email: String? = null,
        @SerializedName("contact") val contact: String? = null,
        @SerializedName("identification") val identification: String? = null, // Passport Number
        @SerializedName("nationality") val nationality: String? = null,
        @SerializedName("date_of_birth") val dateOfBirth: String? = null,
        @SerializedName("passport_expiry") val passportExpiry: String? = null,
        @SerializedName("gender") val gender: String? = null,
        @SerializedName("age") val age: Int? = null,
        @SerializedName("passenger_type") val passengerType: String = "Adult",
        @SerializedName("pnr") val ticketNumber: String? = null // Individual 13-digit ticket number
)

data class PaymentInitiationRequest(
        @SerializedName("booking_id") val bookingId: Int? = null,
        @SerializedName("booking_reference") val bookingReference: String,
        @SerializedName("amount") val amount: Double,
        @SerializedName("phone_number") val phoneNumber: String? = null,
        @SerializedName("email") val email: String? = null,
        @SerializedName("payment_method") val paymentMethod: String? = null,
        @SerializedName("currency") val currency: String? = "USD"
)

data class PaymentStatusResponse(
        @SerializedName("status") val status: String, // "paid", "pending", "failed"
        @SerializedName("message") val message: String? = null
)

// ── Home Content ──────────────────────────────────────────────────────────────

data class HomeContent(
        @SerializedName("destinations") val destinations: List<Destination> = emptyList(),
        @SerializedName("offers") val offers: List<Offer> = emptyList(),
        @SerializedName("hotels") val hotels: List<PartnerHotel> = emptyList(),
        @SerializedName("experiences") val experiences: List<HomeExperience> = emptyList()
)

data class CabinClass(
        @SerializedName("id") val id: Int,
        @SerializedName("name") val name: String,
        @SerializedName("subtitle") val subtitle: String?,
        @SerializedName("base_price") val basePrice: Double,
        @SerializedName("baggage_allowance_kg") val baggageAllowance: Int?,
        @SerializedName("meal_service") val mealService: Int?
)

data class Destination(
        @SerializedName("id") val id: Int,
        @SerializedName("name") val name: String,
        @SerializedName("code") val code: String,
        @SerializedName("country") val country: String? = null,
        @SerializedName("city") val city: String,
        @SerializedName("image_url") val imageUrl: String? = null
)

data class Offer(
        @SerializedName("id") val id: Int,
        @SerializedName("title") val title: String,
        @SerializedName("description") val description: String? = null,
        @SerializedName("image_url") val imageUrl: String? = null,
        @SerializedName("promo_code") val promoCode: String? = null
)

data class PartnerHotel(
        @SerializedName("id") val id: Int,
        @SerializedName("name") val name: String,
        @SerializedName("location") val location: String,
        @SerializedName("image_url") val imageUrl: String? = null,
        @SerializedName("price_per_night") val pricePerNight: Double,
        @SerializedName("rating") val rating: Double? = null
)

data class HomeExperience(
        @SerializedName("id") val id: Int,
        @SerializedName("title") val title: String,
        @SerializedName("subtitle") val subtitle: String? = null,
        @SerializedName("icon") val icon: String? = null,
        @SerializedName("color_hex") val colorHex: String? = null
)
