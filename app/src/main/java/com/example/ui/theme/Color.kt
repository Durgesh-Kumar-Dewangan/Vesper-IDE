package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Dynamic snapshot-observable theme tokens (reactively updated by VesperTheme)
var VesperBlack by mutableStateOf(Color(0xFF0B0B0D))
var VesperSidebarBg by mutableStateOf(Color(0xFF101013))
var VesperCanvas by mutableStateOf(Color(0xFF121215))
var VesperSurface by mutableStateOf(Color(0xFF18181C))
var VesperSurfaceElevated by mutableStateOf(Color(0xFF1E1E23))
var VesperSurfaceCard by mutableStateOf(Color(0xFF24242A))
var VesperBorder by mutableStateOf(Color(0xFF27272E))
var VesperBorderBright by mutableStateOf(Color(0xFF363640))

// Accent & Segmented Pill tokens
var VesperIndigoPill by mutableStateOf(Color(0xFF2D296E))
var VesperIndigoBorder by mutableStateOf(Color(0xFF4741A6))
var VesperIndigoGlow by mutableStateOf(Color(0xFF818CF8))

// High-contrast Primary CTA tokens (White on Dark, Obsidian on Light)
var VesperPrimaryBtnBg by mutableStateOf(Color(0xFFFFFFFF))
var VesperPrimaryBtnFg by mutableStateOf(Color(0xFF111113))

var VesperTextPrimary by mutableStateOf(Color(0xFFF5F5F7))
var VesperTextSecondary by mutableStateOf(Color(0xFFA1A1AA))
var VesperTextMuted by mutableStateOf(Color(0xFF71717A))

// Static semantic syntax & status colors
val VesperBlue = Color(0xFF2563EB)
val VesperBlueBright = Color(0xFF3B82F6)
val VesperBlueGlow = Color(0xFF60A5FA)
val VesperBlueContainer = Color(0xFF19243D)

val VesperEmerald = Color(0xFF22C55E)
val VesperEmeraldContainer = Color(0xFF16271E)
val VesperAmber = Color(0xFFF59E0B)
val VesperAmberContainer = Color(0xFF292114)
val VesperCrimson = Color(0xFFEF4444)
val VesperCrimsonContainer = Color(0xFF2D1619)
val VesperViolet = Color(0xFFA855F7)
val VesperCyan = Color(0xFF06B6D4)
val VesperNeutralBadge = Color(0xFFA1A1AA)
