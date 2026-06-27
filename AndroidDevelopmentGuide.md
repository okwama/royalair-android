# Airlogix Android Development Guide (Comprehensive)

This guide provides technical specifications for building the Airlogix Android application, specifically focusing on API integration and UI alignment with the existing platform.

## 1. API Integration & Data Models

The Android app interacts with the PHP backend at `https://impulsepromotions.co.ke/api/airlogix`. 

### A. Authentication
All protected requests require a `Bearer` token in the `Authorization` header.

#### Login
*   **Endpoint**: `POST /login`
*   **Request Payload**:
    ```json
    {
      "phone": "0700123456",
      "password": "yourpassword"
    }
    ```
*   **Response Payload**:
    ```json
    {
      "status": true,
      "message": "Login successful",
      "token": "JWT_TOKEN_HERE",
      "user": {
        "id": 1,
        "first_name": "John",
        "last_name": "Doe",
        "email": "john@example.com",
        "phone_number": "0700123456",
        "member_club": "BRONZE",
        "loyalty_points": 1250,
        "profile_photo_url": "https://..."
      }
    }
    ```

#### Register
*   **Endpoint**: `POST /register`
*   **Request Payload**:
    ```json
    {
      "first_name": "John",
      "last_name": "Doe",
      "email": "john@example.com",
      "phone": "0700123456",
      "password": "yourpassword"
    }
    ```

### B. Flights & Search
#### Search Flights
*   **Endpoint**: `GET /flights/search?from=NBO&to=MBA&date=2024-11-26`
*   **Response Payload (`FlightSearchResponse`)**:
    ```json
    {
      "status": true,
      "data": [
        {
          "id": 101,
          "flt": "ALX101",
          "std": "08:00:00",
          "sta": "09:00:00",
          "adult_fare": "5500.00",
          "departure_city": "Nairobi",
          "departure_code": "NBO",
          "arrival_city": "Mombasa",
          "arrival_code": "MBA",
          "aircraft_name": "Boeing 737"
        }
      ]
    }
    ```

### C. Booking
#### Create Multi-Passenger Booking
*   **Endpoint**: `POST /bookings`
*   **Request Payload**:
    ```json
    {
      "flight_series_id": 101,
      "user_id": 1,
      "total_amount": 11000.0,
      "cabin_class": "Economy",
      "fare_per_passenger": 5500.0,
      "payment_method": "Mpesa",
      "passengers": [
        {
          "title": "Mr",
          "name": "Mr John Doe",
          "email": "john@example.com",
          "contact": "0700123456",
          "identification": "A1234567",
          "age": 30,
          "passenger_type": "adult"
        }
      ]
    }
    ```

## 2. UI Screens & Navigation

The Android app should follow these screen patterns (Jetpack Compose recommended):

### Core Navigation
1.  **SplashScreen**: Initial branding with logo and animations.
2.  **Onboarding/GetStarted**: Introduction to Airlogix services.
3.  **AuthFlow**: Login and Registration screens.
4.  **Main/Home**: Tabbed navigation (Home, Search, My Trips, Profile).

### Specific View Mappings

| iOS Views (SwiftUI) | Android Screen (Compose) | Purpose |
| :--- | :--- | :--- |
| `BookView` | `FlightSearchScreen` | Route selection (From/To), Date picker, Traveler count. |
| `FlightResultsView` | `FlightListScreen` | Display available flight series based on search. |
| `PassengerDetailsView` | `AddPassengersScreen` | Forms for entering traveler names/passports. |
| `SeatSelectionView` | `SeatMapScreen` | Visual seat selection (if active). |
| `PaymentView` | `CheckoutScreen` | Mpesa, Credit Card, or Paystack integration. |
| `MyTripsView` | `TripHistoryScreen` | List of confirmed and pending bookings. |
| `TicketView` | `BoardingPassScreen` | QR Code and full flight details for check-in. |
| `SideMenuView` | `NavigationDrawer` | Links to About, T&C, Support, and Logout. |

## 3. UI Implementation Details

*   **Colors**: Use `PrimaryRed` (#FF0000 or similar from iOS `glamourPrimary`) for action buttons and branding headers.
*   **Typography**: Use material design font hierarchies (DisplayLarge for titles, BodyMedium for text).
*   **State Management**: Use `ViewModel` with `StateFlow` to observe data changes.
*   **Networking**: Retrofit with `CoroutineCallAdapter` for safe API calls.

## 4. Key Models to Implement (Kotlin Data Classes)

*   `User.kt`: ID, Name, Loyalty, Membership Level.
*   `Flight.kt`: Number, Times, Origin/Dest, Price.
*   `Booking.kt`: Reference, Status (Confirmed/Pending), Date.
*   `Passenger.kt`: Name, Title, Passport, etc.
