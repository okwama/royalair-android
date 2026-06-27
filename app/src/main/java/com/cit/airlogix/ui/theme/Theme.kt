package com.cit.airlogix.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Standardizing on Brand Colors within Material3 System
private val LightColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = PrimaryPurple.copy(alpha = 0.12f),
    onPrimaryContainer = PrimaryPurple,

    secondary = PrimaryPink,
    onSecondary = Color.White,

    tertiary = Color(0xFFFFA000),
    onTertiary = Color.White,

    background = Color(0xFFF8F9FA),
    onBackground = SecondaryBlack,

    surface = Color.White,
    onSurface = SecondaryBlack,

    surfaceVariant = Color(0xFFF3EEF5),
    onSurfaceVariant = Color(0xFF5E5E6A),

    outline = Color(0xFFD8D4DE),
    outlineVariant = Color(0xFFE7E0EB)
)

@Composable
fun AirlogixTheme(
    darkTheme: Boolean = false, // Forced Light Mode as requested previously
    dynamicColor: Boolean = false, // Forced off for consistent branding
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
