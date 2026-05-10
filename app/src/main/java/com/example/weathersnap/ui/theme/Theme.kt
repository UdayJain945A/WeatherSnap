package com.example.weathersnap.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    onPrimary = Color.Black,

    secondary = HeaderCardBackground,
    onSecondary = HeaderCardText,

    background = AppBackground,
    onBackground = TextPrimary,

    surface = CardBackground,
    onSurface = TextPrimary,
    
    surfaceVariant = CardBackground,
    onSurfaceVariant = TextSecondary
)

@Composable
fun WeatherSnapTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme, // Force dark theme to match design
        typography = Typography(),
        content = content
    )
}