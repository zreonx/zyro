package com.zyro.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized component dimensions and layout thresholds.
 */
@Immutable
data class ZyroDimens(
    val minTouchTarget: Dp = 48.dp,
    val iconSm: Dp = 16.dp,
    val iconMd: Dp = 20.dp,
    val iconLg: Dp = 24.dp,
    val borderHairline: Dp = 1.dp,
    val maxContentWidth: Dp = 640.dp,
    val sheetCornerRadius: Dp = 24.dp,
    val handleWidth: Dp = 36.dp,
    val handleHeight: Dp = 4.dp,
)

val LocalZyroDimens = staticCompositionLocalOf { ZyroDimens() }
