package com.zyro.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens for ZYRO's light and dark themes.
 */
@Immutable
data class ZyroColors(
    val background: Color,
    val surface: Color,
    val surfaceSubtle: Color,
    val surfaceElevated: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val border: Color,
    val borderSubtle: Color,
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val info: Color,
    val isDark: Boolean,
)

val ZyroLightColors = ZyroColors(
    background = Color(0xFFFAFAFA),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFF3F5F8),
    surfaceElevated = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF526074),
    textTertiary = Color(0xFF7B889B),
    border = Color(0xFFE4E8EF),
    borderSubtle = Color(0xFFEEF1F6),
    accent = Color(0xFF2558E8),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFEBF0FF),
    onAccentContainer = Color(0xFF14338A),
    success = Color(0xFF15803D),
    warning = Color(0xFFB45309),
    error = Color(0xFFC81E1E),
    info = Color(0xFF1D4ED8),
    isDark = false,
)

val ZyroDarkColors = ZyroColors(
    background = Color(0xFF0B0F17),
    surface = Color(0xFF121824),
    surfaceSubtle = Color(0xFF192130),
    surfaceElevated = Color(0xFF1E283A),
    textPrimary = Color(0xFFF4F7FB),
    textSecondary = Color(0xFF97A4B8),
    textTertiary = Color(0xFF6B788D),
    border = Color(0xFF243044),
    borderSubtle = Color(0xFF1B2435),
    accent = Color(0xFF6B93FF),
    onAccent = Color(0xFF081226),
    accentContainer = Color(0xFF1B2A4A),
    onAccentContainer = Color(0xFFD6E2FF),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    info = Color(0xFF60A5FA),
    isDark = true,
)

val LocalZyroColors = staticCompositionLocalOf { ZyroLightColors }
