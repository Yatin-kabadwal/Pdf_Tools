package com.pdftools.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AppColorScheme = darkColorScheme(
    primary = Color(0xFF7C6FE0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF2D2650),
    onPrimaryContainer = Color(0xFFD4CEFF),
    secondary = Color(0xFF00B4D8),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF003647),
    onSecondaryContainer = Color(0xFFB3EEFF),
    tertiary = Color(0xFF52B788),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF1A3D2B),
    onTertiaryContainer = Color(0xFFB7EFCD),
    background = Color(0xFF0F0F14),
    onBackground = Color(0xFFE8E6F0),
    surface = Color(0xFF1A1A24),
    onSurface = Color(0xFFE8E6F0),
    surfaceVariant = Color(0xFF232330),
    onSurfaceVariant = Color(0xFFAAABBF),
    outline = Color(0xFF3A3A50),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3D1515),
    onErrorContainer = Color(0xFFFFB3B3),
)

@Composable
fun PDFToolsTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color(0xFF0F0F14).toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = Typography,
        content = content
    )
}