package com.grit.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = GritPurple,
    onPrimary = OnDark,
    primaryContainer = GritPurpleDark,
    onPrimaryContainer = GritPurpleLight,
    secondary = GritPurpleLight,
    onSecondary = OnDark,
    secondaryContainer = Color(0xFF2A2A3E),
    onSecondaryContainer = GritPurpleLight,
    tertiary = StreakOrange,
    onTertiary = OnDark,
    background = BackgroundDark,
    onBackground = OnDark,
    surface = SurfaceDark,
    onSurface = OnDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnDarkSecondary,
    outline = Color(0xFF444444),
    error = HabitRed,
    onError = OnDark,
)

private val LightColorScheme = lightColorScheme(
    primary = GritPurple,
    onPrimary = OnDark,
    primaryContainer = Color(0xFFEDE9FF),
    onPrimaryContainer = GritPurpleDark,
    secondary = GritPurpleLight,
    onSecondary = OnDark,
    secondaryContainer = Color(0xFFF0EDFF),
    onSecondaryContainer = GritPurpleDark,
    tertiary = StreakOrange,
    onTertiary = OnDark,
    background = BackgroundLight,
    onBackground = OnLight,
    surface = SurfaceLight,
    onSurface = OnLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnLightSecondary,
    outline = Color(0xFFCCCCCC),
    error = HabitRed,
    onError = OnDark,
)

@Composable
fun GritTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GritTypography,
        content = content
    )
}
