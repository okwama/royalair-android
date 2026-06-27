package com.cit.airlogix

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cit.airlogix.di.AirlogixProvider
import com.cit.airlogix.ui.screens.LoginScreen
import com.cit.airlogix.ui.screens.MainScreen
import com.cit.airlogix.ui.screens.OnboardingScreen
import com.cit.airlogix.ui.screens.RegisterScreen
import com.cit.airlogix.ui.theme.AirlogixTheme
import com.cit.airlogix.ui.viewmodel.AuthState
import com.cit.airlogix.ui.viewmodel.AuthViewModel
import com.cit.airlogix.ui.viewmodel.ViewModelFactory

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context?) {
        if (newBase != null) {
            // Read the persisted language preference (blocking, before UI is up)
            val prefs = newBase.getSharedPreferences("airlogix_fallback", Context.MODE_PRIVATE)
            val langCode = prefs.getString("pref_language", "en") ?: "en"
            super.attachBaseContext(com.cit.airlogix.util.LocaleHelper.wrap(newBase, langCode))
        } else {
            super.attachBaseContext(newBase)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        // Initialize the provider with application context (safe to call multiple times)
        AirlogixProvider.init(this)
        enableEdgeToEdge()
        setContent {
            AirlogixTheme {
                Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                ) { AppNavigation() }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel =
            viewModel(factory = ViewModelFactory(AirlogixProvider.repository))
    val authState by authViewModel.authState.collectAsState()
    val onboardingCompleted by
            AirlogixProvider.sessionManager.onboardingCompleted.collectAsState(initial = false)

    // While we're checking the persisted session, show a loading spinner
    if (authState is AuthState.Loading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // Choose the start destination based on onboarding + auth
    val startDest =
            when {
                !onboardingCompleted -> "onboarding"
                authState is AuthState.Success -> "main"
                else -> "login"
            }

    NavHost(navController = navController, startDestination = startDest) {
        composable("onboarding") {
            OnboardingScreen(
                    sessionManager = AirlogixProvider.sessionManager,
                    onFinished = {
                        val next =
                                if (authState is AuthState.Success) {
                                    "main"
                                } else {
                                    "login"
                                }
                        navController.navigate(next) {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
            )
        }
        composable("login") {
            LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = {
                        navController.navigate("main") { popUpTo("login") { inclusive = true } }
                    },
                    onNavigateToRegister = { navController.navigate("register") }
            )
        }
        composable("register") {
            RegisterScreen(
                    viewModel = authViewModel,
                    onRegisterSuccess = {
                        navController.navigate("main") { popUpTo("login") { inclusive = true } }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
            )
        }
        composable("main") {
            MainScreen(
                    authViewModel = authViewModel,
                    onLogout = {
                        navController.navigate("login") { popUpTo("main") { inclusive = true } }
                    }
            )
        }
    }
}
