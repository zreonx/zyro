package com.zyro.core.designsystem.theme

import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private const val DEFAULT_ANIMATOR_SCALE = 1f
private const val DISABLED_ANIMATOR_SCALE = 0f
private const val STANDARD_A = 0.2f
private const val STANDARD_B = 0.0f
private const val STANDARD_C = 0.0f
private const val STANDARD_D = 1.0f
private const val EMPHASIZED_A = 0.22f
private const val EMPHASIZED_B = 1.0f
private const val EMPHASIZED_C = 0.36f
private const val EMPHASIZED_D = 1.0f

/**
 * Motion duration and easing tokens for purposeful, lightweight transitions.
 */
@Immutable
data class ZyroMotion(
    val fastMs: Int = 140,
    val normalMs: Int = 220,
    val slowMs: Int = 320,
    val standardEasing: Easing = CubicBezierEasing(STANDARD_A, STANDARD_B, STANDARD_C, STANDARD_D),
    val emphasizedEasing: Easing = CubicBezierEasing(
        EMPHASIZED_A,
        EMPHASIZED_B,
        EMPHASIZED_C,
        EMPHASIZED_D,
    ),
)

val LocalZyroMotion = staticCompositionLocalOf { ZyroMotion() }

val LocalReducedMotion = staticCompositionLocalOf { false }

internal fun readSystemReducedMotion(context: Context): Boolean {
    val scale = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            DEFAULT_ANIMATOR_SCALE,
        )
    }.getOrDefault(DEFAULT_ANIMATOR_SCALE)
    return scale <= DISABLED_ANIMATOR_SCALE
}

/**
 * Returns true when the user has disabled system animations via accessibility settings.
 */
@Composable
@ReadOnlyComposable
fun rememberReducedMotion(): Boolean = LocalReducedMotion.current
