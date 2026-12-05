package com.zyro.core.model

/**
 * Supported video scaling / aspect-ratio modes.
 */
enum class VideoAspectRatioMode {
    FIT,
    FILL,
    ZOOM,
    RATIO_16_9,
    RATIO_4_3,
    ORIGINAL,
}

data class PlayerPreferences(
    val defaultSpeed: Float = 1.0f,
    val defaultAspectRatio: VideoAspectRatioMode = VideoAspectRatioMode.FIT,
    val resumePlaybackEnabled: Boolean = true,
    val backgroundPlaybackDefault: Boolean = true,
    val seekStepSeconds: Int = 10,
    val decoderMode: DecoderMode = DecoderMode.AUTO,
)

data class GesturePreferences(
    val gesturesEnabled: Boolean = true,
    val doubleTapSeekEnabled: Boolean = true,
    val horizontalSwipeSeekEnabled: Boolean = true,
    val verticalBrightnessEnabled: Boolean = true,
    val verticalVolumeEnabled: Boolean = true,
    val longPressSpeedBoostEnabled: Boolean = true,
    val longPressBoostSpeed: Float = 2.0f,
    val pinchZoomEnabled: Boolean = true,
    val twoFingerLockEnabled: Boolean = true,
)

data class SubtitleStylePreferences(
    val fontSizeSp: Float = 18f,
    val textColorArgb: Long = 0xFFFFFFFFL,
    val backgroundAlpha: Float = 0.55f,
    val outlineEnabled: Boolean = true,
    val bottomPaddingDp: Int = 28,
)

data class AppSettings(
    val appearance: AppAppearanceConfig = AppAppearanceConfig(),
    val player: PlayerPreferences = PlayerPreferences(),
    val gestures: GesturePreferences = GesturePreferences(),
    val subtitles: SubtitleStylePreferences = SubtitleStylePreferences(),
    val equalizer: EqualizerPreferences = EqualizerPreferences(),
    val visualEnhancer: VisualEnhancerPreferences = VisualEnhancerPreferences(),
    val general: GeneralPreferences = GeneralPreferences(),
    val vault: VaultPreferences = VaultPreferences(),
)
