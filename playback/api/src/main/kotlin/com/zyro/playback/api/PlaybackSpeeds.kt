package com.zyro.playback.api

/**
 * Supported playback speed presets and clamping helpers.
 */
object PlaybackSpeeds {
    const val MIN_SPEED: Float = 0.25f
    const val MAX_SPEED: Float = 4.0f
    const val DEFAULT_SPEED: Float = 1.0f

    val SUPPORTED_SPEEDS: List<Float> = listOf(
        0.25f,
        0.5f,
        0.75f,
        1.0f,
        1.25f,
        1.5f,
        1.75f,
        2.0f,
        2.5f,
        3.0f,
        4.0f,
    )

    fun clamp(speed: Float): Float = speed.coerceIn(MIN_SPEED, MAX_SPEED)
}
