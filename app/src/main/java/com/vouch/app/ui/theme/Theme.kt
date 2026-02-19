// ui/theme/Theme.kt
// Root Compose theme for Vouch. Applies colors, typography, and shapes
// to the entire app via MaterialTheme. Supports light and dark mode.

package com.vouch.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Light color scheme — calm, off-white, indigo accents
private val LightColorScheme = lightColorScheme(
    primary = VouchPrimary,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = VouchPrimaryLight.copy(alpha = 0.15f),
    onPrimaryContainer = VouchPrimaryDark,
    secondary = VouchSecondary,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = VouchBackground,
    onBackground = VouchOnBackground,
    surface = VouchSurface,
    onSurface = VouchOnSurface,
    surfaceVariant = VouchSurfaceVariant,
    onSurfaceVariant = VouchOnSurfaceMuted,
    error = VouchError,
    outline = VouchOnSurfaceMuted.copy(alpha = 0.4f),
)

// Dark color scheme
private val DarkColorScheme = darkColorScheme(
    primary = VouchPrimaryLight,
    onPrimary = VouchDarkBackground,
    primaryContainer = VouchPrimary.copy(alpha = 0.2f),
    onPrimaryContainer = VouchPrimaryLight,
    secondary = VouchSecondary,
    onSecondary = VouchDarkBackground,
    background = VouchDarkBackground,
    onBackground = VouchDarkOnBackground,
    surface = VouchDarkSurface,
    onSurface = VouchDarkOnBackground,
    surfaceVariant = VouchDarkSurfaceVariant,
    onSurfaceVariant = VouchOnSurfaceMuted,
    error = VouchError,
    outline = VouchOnSurfaceMuted.copy(alpha = 0.3f),
)

@Composable
fun VouchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VouchTypography,
        shapes = VouchShapes,
        content = content
    )
}
