package com.zyro.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic color tokens for ZYRO's Gallery Alabaster (light) and Cinema Obsidian (dark) themes.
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
    background = Color(0xFFF7F8FA),
    surface = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFEFF1F5),
    surfaceElevated = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0E1117),
    textSecondary = Color(0xFF5B6270),
    textTertiary = Color(0xFF8A92A0),
    border = Color(0xFFE3E6EC),
    borderSubtle = Color(0xFFECEEF3),
    accent = Color(0xFF4A5AF8),
    onAccent = Color(0xFFFFFFFF),
    accentContainer = Color(0xFFECEEFF),
    onAccentContainer = Color(0xFF2632A8),
    success = Color(0xFF16A34A),
    warning = Color(0xFFD97706),
    error = Color(0xFFDC2626),
    info = Color(0xFF2563EB),
    isDark = false,
)

val ZyroDarkColors = ZyroColors(
    background = Color(0xFF090A0E),
    surface = Color(0xFF111319),
    surfaceSubtle = Color(0xFF171A22),
    surfaceElevated = Color(0xFF1D212B),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFF949BA8),
    textTertiary = Color(0xFF636A78),
    border = Color(0xFF252A36),
    borderSubtle = Color(0xFF1B1F29),
    accent = Color(0xFF7C8CFF),
    onAccent = Color(0xFF090B14),
    accentContainer = Color(0xFF1E2340),
    onAccentContainer = Color(0xFFDCE1FF),
    success = Color(0xFF4ADE80),
    warning = Color(0xFFFBBF24),
    error = Color(0xFFF87171),
    info = Color(0xFF60A5FA),
    isDark = true,
)

val LocalZyroColors = staticCompositionLocalOf { ZyroLightColors }
