package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val VesperDarkColorScheme = darkColorScheme(
    primary = VesperBlueBright,
    onPrimary = VesperTextPrimary,
    primaryContainer = VesperBlueContainer,
    onPrimaryContainer = VesperBlueGlow,
    secondary = VesperCyan,
    onSecondary = VesperBlack,
    secondaryContainer = VesperSurfaceElevated,
    onSecondaryContainer = VesperTextPrimary,
    tertiary = VesperEmerald,
    onTertiary = VesperBlack,
    tertiaryContainer = VesperEmeraldContainer,
    onTertiaryContainer = VesperEmerald,
    background = VesperCanvas,
    onBackground = VesperTextPrimary,
    surface = VesperSurface,
    onSurface = VesperTextPrimary,
    surfaceVariant = VesperSurfaceCard,
    onSurfaceVariant = VesperTextSecondary,
    outline = VesperBorder,
    outlineVariant = VesperBorderBright,
    error = VesperCrimson,
    onError = VesperTextPrimary,
    errorContainer = VesperCrimsonContainer,
    onErrorContainer = VesperCrimson
)

val VesperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VesperTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VesperDarkColorScheme,
        typography = VesperTypography,
        shapes = VesperShapes,
        content = content
    )
}
