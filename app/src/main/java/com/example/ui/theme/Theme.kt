package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = VoltBluePrimary,
    onPrimary = VoltPureWhite,
    primaryContainer = VoltBlueContainer,
    onPrimaryContainer = VoltBlueDark,
    secondary = VoltCyanAccent,
    onSecondary = VoltPureWhite,
    secondaryContainer = VoltCyanContainer,
    onSecondaryContainer = VoltBlueDark,
    tertiary = VoltSuccess,
    onTertiary = VoltPureWhite,
    tertiaryContainer = VoltSuccessBg,
    onTertiaryContainer = VoltSuccess,
    background = VoltBackground,
    onBackground = VoltTextPrimary,
    surface = VoltPureWhite,
    onSurface = VoltTextPrimary,
    surfaceVariant = VoltSurfaceVariant,
    onSurfaceVariant = VoltTextSecondary,
    outline = VoltBorderStrong,
    outlineVariant = VoltBorder,
    error = VoltError,
    onError = VoltPureWhite,
    errorContainer = VoltErrorBg,
    onErrorContainer = VoltError,
)

private val DarkColorScheme = darkColorScheme(
    primary = VoltDarkPrimary,
    onPrimary = VoltBlueDark,
    primaryContainer = VoltDarkPrimaryContainer,
    onPrimaryContainer = VoltPureWhite,
    secondary = VoltCyanAccent,
    onSecondary = VoltBlueDark,
    background = VoltDarkBg,
    onBackground = VoltDarkTextPrimary,
    surface = VoltDarkSurface,
    onSurface = VoltDarkTextPrimary,
    surfaceVariant = VoltDarkSurfaceVariant,
    onSurfaceVariant = VoltDarkTextSecondary,
    outline = VoltDarkBorder,
    outlineVariant = VoltDarkBorder,
    error = VoltError,
    onError = VoltPureWhite,
)

val VoltPeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun VoltPeTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    // Keep clean crisp Blue & White fintech aesthetic as default per user request
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VoltPeTypography,
        shapes = VoltPeShapes,
        content = content,
    )
}
