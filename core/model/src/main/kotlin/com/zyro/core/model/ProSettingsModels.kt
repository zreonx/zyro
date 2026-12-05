@file:Suppress("MagicNumber")

package com.zyro.core.model

/**
 * Preferred media decoding pipeline for [ExoPlayer].
 */
enum class DecoderMode(val displayName: String) {
    AUTO("HW+ (Auto)"),
    HARDWARE_ONLY("Hardware"),
    SOFTWARE("Software (FFmpeg)"),
}

/**
 * Audio equalizer presets mapped to 5-band gain offsets in dB (-12..+12 dB).
 */
enum class EqualizerPreset(val displayName: String) {
    FLAT("Flat"),
    CINEMA("Cinema"),
    BASS_BOOST("Bass Boost"),
    VOCAL("Vocal"),
    POP("Pop"),
    ROCK("Rock"),
    CLASSICAL("Classical"),
    NIGHT("Night"),
    CUSTOM("Custom"),
    ;

    fun defaultBandLevelsDb(): List<Float> = when (this) {
        FLAT, CUSTOM -> listOf(0f, 0f, 0f, 0f, 0f)
        CINEMA -> listOf(3.5f, 1.5f, 1.0f, 2.5f, 3.0f)
        BASS_BOOST -> listOf(7.0f, 4.5f, 0.5f, 0.0f, 1.5f)
        VOCAL -> listOf(-2.0f, 1.0f, 4.5f, 3.5f, 1.0f)
        POP -> listOf(-1.0f, 2.0f, 4.0f, 2.5f, -1.0f)
        ROCK -> listOf(4.5f, 2.5f, -1.0f, 2.5f, 4.5f)
        CLASSICAL -> listOf(3.5f, 2.0f, -1.0f, 2.5f, 3.5f)
        NIGHT -> listOf(-2.5f, 0.5f, 3.5f, 2.0f, -3.0f)
    }
}

/**
 * Persistent audio equalizer, bass boost, and loudness boost settings.
 */
data class EqualizerPreferences(
    val enabled: Boolean = false,
    val preset: EqualizerPreset = EqualizerPreset.FLAT,
    val bandLevelsDb: List<Float> = EqualizerPreset.FLAT.defaultBandLevelsDb(),
    val bassBoostStrength: Int = 0,
    val volumeBoostPercent: Int = 0,
)

/**
 * Visual picture enhancer presets inspired by XPlayer.
 */
enum class VisualEnhancerPreset(val displayName: String, val previewColorArgb: Long) {
    STANDARD("Original", 0xFF64748B),
    VIVID("Vivid", 0xFFEC4899),
    CINEMA("Cinema", 0xFF4D6BFF),
    ANIME("Anime", 0xFF8B5CF6),
    WARM("Warm", 0xFFF59E0B),
    COOL("Cool", 0xFF06B6D4),
    NIGHT("Night", 0xFFD97706),
    MONOCHROME("B&W", 0xFF94A3B8),
    CUSTOM("Custom", 0xFF22C55E),
}

/**
 * Picture quality, eye-care night mode, and horizontal mirror preferences.
 */
data class VisualEnhancerPreferences(
    val preset: VisualEnhancerPreset = VisualEnhancerPreset.STANDARD,
    val contrast: Float = 1.0f,
    val saturation: Float = 1.0f,
    val warmth: Float = 0.0f,
    val nightModeEnabled: Boolean = false,
    val mirrorHorizontal: Boolean = false,
) {
    val hasColorAdjustments: Boolean
        get() = kotlin.math.abs(contrast - 1.0f) > 0.02f ||
            kotlin.math.abs(saturation - 1.0f) > 0.02f ||
            kotlin.math.abs(warmth) > 0.02f

    companion object {
        fun fromPreset(
            preset: VisualEnhancerPreset,
            existing: VisualEnhancerPreferences = VisualEnhancerPreferences(),
        ): VisualEnhancerPreferences = when (preset) {
            VisualEnhancerPreset.STANDARD -> existing.copy(
                preset = preset,
                contrast = 1.0f,
                saturation = 1.0f,
                warmth = 0.0f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.VIVID -> existing.copy(
                preset = preset,
                contrast = 1.22f,
                saturation = 1.36f,
                warmth = 0.04f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.CINEMA -> existing.copy(
                preset = preset,
                contrast = 1.14f,
                saturation = 1.08f,
                warmth = 0.10f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.ANIME -> existing.copy(
                preset = preset,
                contrast = 1.18f,
                saturation = 1.45f,
                warmth = -0.02f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.WARM -> existing.copy(
                preset = preset,
                contrast = 1.06f,
                saturation = 1.10f,
                warmth = 0.24f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.COOL -> existing.copy(
                preset = preset,
                contrast = 1.08f,
                saturation = 1.04f,
                warmth = -0.22f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.NIGHT -> existing.copy(
                preset = preset,
                contrast = 0.94f,
                saturation = 0.90f,
                warmth = 0.30f,
                nightModeEnabled = true,
            )
            VisualEnhancerPreset.MONOCHROME -> existing.copy(
                preset = preset,
                contrast = 1.16f,
                saturation = 0.0f,
                warmth = 0.0f,
                nightModeEnabled = false,
            )
            VisualEnhancerPreset.CUSTOM -> existing.copy(preset = preset)
        }
    }
}

/**
 * Supported display language selection inside General settings.
 */
enum class AppLanguage(val code: String, val displayName: String) {
    SYSTEM("system", "System Default"),
    ENGLISH("en", "English"),
    SPANISH("es", "Español"),
    FRENCH("fr", "Français"),
    GERMAN("de", "Deutsch"),
    JAPANESE("ja", "日本語"),
    KOREAN("ko", "한국어"),
    CHINESE("zh", "中文"),
}

/**
 * General application behavior preferences.
 */
data class GeneralPreferences(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val showHistory: Boolean = true,
    val hasPromptedInitialPermission: Boolean = false,
)

/**
 * PIN protection state for the offline Private Vault.
 */
data class VaultPreferences(
    val isPinEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
)
