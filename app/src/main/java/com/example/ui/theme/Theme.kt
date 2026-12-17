package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.ThemeMode

val VesperShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun VesperTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPreset: AccentPreset = AccentPreset.INDIGO,
    content: @Composable () -> Unit
) {
    val accentPill = Color(accentPreset.pillHex)
    val accentBorder = Color(accentPreset.borderHex)
    val accentGlow = Color(accentPreset.glowHex)

    // Synchronously apply tokens before subtree reads them, and keep updated across recompositions
    applyPaletteTokens(themeMode, accentPill, accentBorder, accentGlow)
    SideEffect {
        applyPaletteTokens(themeMode, accentPill, accentBorder, accentGlow)
    }

    val colorScheme = if (themeMode == ThemeMode.LIGHT) {
        lightColorScheme(
            primary = accentBorder,
            onPrimary = Color.White,
            primaryContainer = accentPill.copy(alpha = 0.14f),
            onPrimaryContainer = accentBorder,
            secondary = VesperCyan,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFEAECEF),
            onSecondaryContainer = Color(0xFF18181B),
            tertiary = VesperEmerald,
            onTertiary = Color.White,
            background = Color(0xFFF6F7F9),
            onBackground = Color(0xFF111114),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111114),
            surfaceVariant = Color(0xFFECEEF2),
            onSurfaceVariant = Color(0xFF52525B),
            outline = Color(0xFFD4D4DC),
            outlineVariant = Color(0xFFB8B8C4),
            error = VesperCrimson,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = accentGlow,
            onPrimary = Color.White,
            primaryContainer = accentPill,
            onPrimaryContainer = Color.White,
            secondary = VesperCyan,
            onSecondary = Color(0xFF0B0B0D),
            secondaryContainer = VesperSurfaceElevated,
            onSecondaryContainer = VesperTextPrimary,
            tertiary = VesperEmerald,
            onTertiary = Color(0xFF0B0B0D),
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
            onError = Color.White,
            errorContainer = VesperCrimsonContainer,
            onErrorContainer = VesperCrimson
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = VesperTypography,
        shapes = VesperShapes,
        content = content
    )
}

private fun applyPaletteTokens(
    themeMode: ThemeMode,
    accentPill: Color,
    accentBorder: Color,
    accentGlow: Color
) {
    when (themeMode) {
        ThemeMode.DARK -> {
            VesperBlack = Color(0xFF0B0B0D)
            VesperSidebarBg = Color(0xFF101013)
            VesperCanvas = Color(0xFF121215)
            VesperSurface = Color(0xFF18181C)
            VesperSurfaceElevated = Color(0xFF1E1E23)
            VesperSurfaceCard = Color(0xFF24242A)
            VesperBorder = Color(0xFF27272E)
            VesperBorderBright = Color(0xFF363640)
            VesperTextPrimary = Color(0xFFF5F5F7)
            VesperTextSecondary = Color(0xFFA1A1AA)
            VesperTextMuted = Color(0xFF71717A)
            VesperPrimaryBtnBg = Color(0xFFFFFFFF)
            VesperPrimaryBtnFg = Color(0xFF111113)
            VesperIndigoPill = accentPill
            VesperIndigoBorder = accentBorder
            VesperIndigoGlow = accentGlow
        }

        ThemeMode.AMOLED -> {
            VesperBlack = Color(0xFF000000)
            VesperSidebarBg = Color(0xFF050507)
            VesperCanvas = Color(0xFF000000)
            VesperSurface = Color(0xFF0B0B0E)
            VesperSurfaceElevated = Color(0xFF121216)
            VesperSurfaceCard = Color(0xFF1A1A20)
            VesperBorder = Color(0xFF222229)
            VesperBorderBright = Color(0xFF343440)
            VesperTextPrimary = Color(0xFFFFFFFF)
            VesperTextSecondary = Color(0xFFA8A8B3)
            VesperTextMuted = Color(0xFF737380)
            VesperPrimaryBtnBg = Color(0xFFFFFFFF)
            VesperPrimaryBtnFg = Color(0xFF09090B)
            VesperIndigoPill = accentPill
            VesperIndigoBorder = accentBorder
            VesperIndigoGlow = accentGlow
        }

        ThemeMode.LIGHT -> {
            VesperBlack = Color(0xFFE9EBEF)
            VesperSidebarBg = Color(0xFFF0F2F5)
            VesperCanvas = Color(0xFFF6F7F9)
            VesperSurface = Color(0xFFFFFFFF)
            VesperSurfaceElevated = Color(0xFFF2F4F7)
            VesperSurfaceCard = Color(0xFFE7EAF0)
            VesperBorder = Color(0xFFDCE0E8)
            VesperBorderBright = Color(0xFFC2C7D3)
            VesperTextPrimary = Color(0xFF111114)
            VesperTextSecondary = Color(0xFF52525B)
            VesperTextMuted = Color(0xFF71717A)
            VesperPrimaryBtnBg = Color(0xFF111114)
            VesperPrimaryBtnFg = Color(0xFFFFFFFF)
            VesperIndigoPill = accentBorder
            VesperIndigoBorder = accentBorder
            VesperIndigoGlow = accentBorder
        }
    }
}
