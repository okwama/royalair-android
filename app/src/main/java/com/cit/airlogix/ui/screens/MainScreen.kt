package com.cit.airlogix.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cit.airlogix.di.AirlogixProvider
import com.cit.airlogix.ui.screens.profile.*
import com.cit.airlogix.ui.viewmodel.*

sealed class BottomNavItem(
        val route: String,
        val icon: androidx.compose.ui.graphics.vector.ImageVector,
        val label: String
) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Home")
    object Search : BottomNavItem("search", Icons.Default.Search, "Search")
    object MyTrips : BottomNavItem("my_trips", Icons.Default.History, "Trips")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profile")
}

@Composable
fun MainScreen(authViewModel: AuthViewModel, onLogout: () -> Unit) {
    val navController = rememberNavController()
    val factory = ViewModelFactory(AirlogixProvider.repository)

    val profileViewModel: ProfileViewModel = viewModel(factory = factory)
    val loyaltyViewModel: LoyaltyViewModel = viewModel(factory = factory)
    val notificationsViewModel: NotificationsViewModel = viewModel(factory = factory)
    val preferencesViewModel: PreferencesViewModel = viewModel(factory = factory)
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val flightViewModel: FlightViewModel = viewModel(factory = factory)
    val bookingViewModel: BookingViewModel = viewModel(factory = factory)

    val currentUser by authViewModel.currentUser.collectAsState()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val items =
            listOf(
                    BottomNavItem.Home,
                    BottomNavItem.Search,
                    BottomNavItem.MyTrips,
                    BottomNavItem.Profile
            )

    Scaffold(
            bottomBar = {
                if (currentRoute in items.map { it.route }) {
                    NavigationBar {
                        items.forEach { item ->
                            NavigationBarItem(
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    selected = currentRoute == item.route,
                                    onClick = {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                            )
                        }
                    }
                }
            }
    ) { innerPadding ->
        NavHost(
                navController = navController,
                startDestination = BottomNavItem.Home.route,
                modifier = Modifier.padding(innerPadding)
        ) {
            // ── Bottom tabs ────────────────────────────────────────
            composable(BottomNavItem.Home.route) {
                HomeScreen(
                        homeViewModel = homeViewModel,
                        flightViewModel = flightViewModel,
                        onNavigateToClub = { navController.navigate("profile/club") },
                        onNavigateToTrips = {
                            navController.navigate(BottomNavItem.MyTrips.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToNotifications = {
                            navController.navigate("profile/notifications")
                        },
                        onSearch = { navController.navigate("flight_results") }
                )
            }
            composable(BottomNavItem.Search.route) {
                FlightSearchScreen(
                        viewModel = flightViewModel,
                        user = currentUser,
                        onSearch = { navController.navigate("flight_results") }
                )
            }
            composable("flight_results") {
                FlightResultsScreen(
                        viewModel = flightViewModel,
                        preferencesViewModel = preferencesViewModel,
                        onBack = { navController.popBackStack() },
                        onFlightSelected = { flight ->
                            bookingViewModel.selectFlight(
                                    flight,
                                    flightViewModel.passengerCount.value
                            )
                            navController.navigate("passenger_details")
                        }
                )
            }
            composable("passenger_details") {
                PassengerDetailsScreen(
                        viewModel = bookingViewModel,
                        onBack = { navController.popBackStack() },
                        onProceedToReview = { navController.navigate("checkout") }
                )
            }
            composable("checkout") {
                CheckoutScreen(
                        viewModel = bookingViewModel,
                        preferencesViewModel = preferencesViewModel,
                        onBack = { navController.popBackStack() },
                        onComplete = {
                            navController.navigate("booking_success") {
                                popUpTo("checkout") { inclusive = true }
                            }
                        }
                )
            }
            composable("booking_success") {
                BookingSuccessScreen(
                    bookingViewModel = bookingViewModel,
                    onViewTrips = {
                        navController.navigate(BottomNavItem.MyTrips.route) {
                            popUpTo(BottomNavItem.Home.route)
                        }
                    },
                    onBackHome = {
                        navController.navigate(BottomNavItem.Home.route) {
                            popUpTo(0)
                        }
                    },
                    onOpenPaymentMethods = { navController.navigate("profile/payment_methods") }
                )
            }
            composable(BottomNavItem.MyTrips.route) {
                MyTripsScreen(
                        bookingViewModel = bookingViewModel,
                        authViewModel = authViewModel,
                        preferencesViewModel = preferencesViewModel,
                        onViewTicket = { bookingId -> navController.navigate("ticket/$bookingId") },
                        onOpenPaymentMethods = { navController.navigate("profile/payment_methods") }
                )
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                        user = currentUser,
                        onNavigate = { route -> navController.navigate(route) },
                        onLogout = {
                            authViewModel.logout()
                            onLogout()
                        }
                )
            }

            // ── Profile sub-screens ────────────────────────────────
            composable("profile/personal_info") {
                PersonalInfoScreen(
                        viewModel = profileViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/payment_methods") {
                PaymentMethodsScreen(onBack = { navController.popBackStack() })
            }
            composable("profile/club") {
                AirlogixClubScreen(
                        viewModel = loyaltyViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/notifications") {
                NotificationsScreen(
                        viewModel = notificationsViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/privacy") {
                PrivacySecurityScreen(
                        viewModel = profileViewModel,
                        onBack = { navController.popBackStack() },
                        onAccountDeleted = {
                            authViewModel.logout()
                            onLogout()
                        }
                )
            }
            composable("settings") {
                SettingsScreen(
                        sessionManager = AirlogixProvider.sessionManager,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/language") {
                LanguageScreen(
                        viewModel = preferencesViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/currency") {
                CurrencyScreen(
                        viewModel = preferencesViewModel,
                        onBack = { navController.popBackStack() }
                )
            }
            composable("profile/help") {
                HelpCenterScreen(onBack = { navController.popBackStack() })
            }
            composable("profile/about") { AboutScreen(onBack = { navController.popBackStack() }) }
            composable("ticket/{bookingId}") { backStackEntry ->
                val bookingId = backStackEntry.arguments?.getString("bookingId")?.toIntOrNull() ?: 0
                TicketScreen(
                        bookingId = bookingId,
                        viewModel = bookingViewModel,
                        onDone = {
                            // Clear current booking
                            bookingViewModel.clearCurrentBooking()
                            // Navigate back to My Trips
                            navController.popBackStack()
                        }
                )
            }
        }
    }
}
