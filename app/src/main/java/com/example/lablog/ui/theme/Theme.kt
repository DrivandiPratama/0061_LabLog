package com.example.lablog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// LIGHT MODE
private val LightColorScheme = lightColorScheme(
    primary = LabBlue,
    onPrimary = Color.White,
    primaryContainer = LabBlueLight,
    onPrimaryContainer = LabBlueDark,

    secondary = LabTeal,
    onSecondary = Color.White,
    secondaryContainer = LabTealLight,
    onSecondaryContainer = Color(0xFF115E59),

    tertiary = LabNavy,
    onTertiary = Color.White,

    background = LabBackground,
    onBackground = LabTextPrimary,

    surface = LabSurface,
    onSurface = LabTextPrimary,
    surfaceVariant = LabBackground,
    onSurfaceVariant = LabTextSecondary,

    outline = LabTextSecondary,
    outlineVariant = LabBorder,

    error = LabError,
    onError = Color.White,
    errorContainer = LabErrorLight,
    onErrorContainer = Color(0xFF991B1B)
)

// DARK MODE
private val DarkColorScheme = darkColorScheme(
    primary = LabDarkPrimary,
    onPrimary = LabNavy,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = LabBlueLight,

    secondary = Color(0xFF5EEAD4),
    onSecondary = LabNavy,
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = LabTealLight,

    tertiary = LabDarkText,
    onTertiary = LabNavy,

    background = LabDarkBackground,
    onBackground = LabDarkText,

    surface = LabDarkSurface,
    onSurface = LabDarkText,
    surfaceVariant = LabDarkBorder,
    onSurfaceVariant = LabDarkTextSecondary,

    outline = LabDarkTextSecondary,
    outlineVariant = LabDarkBorder,

    error = Color(0xFFFCA5A5),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = LabErrorLight
)

@Composable
fun LablogTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}