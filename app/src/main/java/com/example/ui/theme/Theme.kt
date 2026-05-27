package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CyberSky,
    secondary = CyberPurple,
    tertiary = CyberMint,
    background = SpaceDeepBg,
    surface = GlassCardBg,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = Color(0x3300F0FF),
    secondaryContainer = Color(0x33B026FF)
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    background = Color(0xFFF0F4FC),
    surface = Color.White,
    onBackground = Color(0xFF0F1426),
    onSurface = Color(0xFF0F1426),
    primaryContainer = Color(0xFFE0F4FB),
    secondaryContainer = Color(0xFFF0EAFC)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Allow forcing dark theme for a consistent futuristic app container
    forceDark: Boolean = true,
    content: @Composable () -> Unit,
) {
    val useDark = forceDark || darkTheme
    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
