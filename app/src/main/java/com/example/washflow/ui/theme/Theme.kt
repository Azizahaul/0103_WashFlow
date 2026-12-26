package com.example.washflow.ui.theme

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

private val DarkColorScheme = darkColorScheme(
    primary = WashFlowTeal80,
    onPrimary = WashFlowTealDark,
    primaryContainer = Color(0xFF1A4F60),
    onPrimaryContainer = WashFlowTealLight,
    secondary = WashFlowSecondary80,
    tertiary = WashFlowMint80
)

private val LightColorScheme = lightColorScheme(
    primary = WashFlowTeal,
    onPrimary = Color.White,
    primaryContainer = WashFlowTealLight,
    onPrimaryContainer = WashFlowTealDark,
    secondary = WashFlowSecondary,
    onSecondary = Color.White,
    secondaryContainer = WashFlowSecondaryLight,
    onSecondaryContainer = WashFlowTealDark,
    tertiary = WashFlowMint,
    onTertiary = Color.White,
    background = WashFlowBackground,
    surface = Color.White,
    onBackground = Color(0xFF171D1F),
    onSurface = Color(0xFF171D1F)
)

@Composable
fun WashflowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dimatikan agar warna tema WashFlow selalu aktif di semua versi Android
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}