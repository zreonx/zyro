package com.zyro.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * Corner radius tokens for cards, controls, badges, and pills.
 */
@Immutable
data class ZyroShapes(
    val sm: RoundedCornerShape = RoundedCornerShape(8.dp),
    val md: RoundedCornerShape = RoundedCornerShape(12.dp),
    val lg: RoundedCornerShape = RoundedCornerShape(16.dp),
    val xl: RoundedCornerShape = RoundedCornerShape(20.dp),
    val full: RoundedCornerShape = RoundedCornerShape(999.dp),
)

val LocalZyroShapes = staticCompositionLocalOf { ZyroShapes() }
