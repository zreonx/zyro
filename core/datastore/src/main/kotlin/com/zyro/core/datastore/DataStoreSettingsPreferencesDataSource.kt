package com.zyro.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.AppLanguage
import com.zyro.core.model.AppSettings
import com.zyro.core.model.DecoderMode
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.model.VisualEnhancerPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

private const val EQ_BAND_COUNT = 5

class DataStoreSettingsPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsPreferencesDataSource {

    override val appSettings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> mapAllSettings(prefs) }

    override suspend fun updatePlayerPreferences(
        transform: (PlayerPreferences) -> PlayerPreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readPlayerPreferences(prefs))
            prefs[KEY_DEFAULT_SPEED] = updated.defaultSpeed
            prefs[KEY_DEFAULT_ASPECT] = updated.defaultAspectRatio.name
            prefs[KEY_RESUME_PLAYBACK] = updated.resumePlaybackEnabled
            prefs[KEY_BG_PLAYBACK_DEFAULT] = updated.backgroundPlaybackDefault
            prefs[KEY_SEEK_STEP_SECONDS] = updated.seekStepSeconds
            prefs[KEY_DECODER_MODE] = updated.decoderMode.name
        }
    }

    override suspend fun updateGesturePreferences(
        transform: (GesturePreferences) -> GesturePreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readGesturePreferences(prefs))
            prefs[KEY_GESTURES_ENABLED] = updated.gesturesEnabled
            prefs[KEY_DOUBLE_TAP_SEEK] = updated.doubleTapSeekEnabled
            prefs[KEY_HORIZONTAL_SWIPE_SEEK] = updated.horizontalSwipeSeekEnabled
            prefs[KEY_VERTICAL_BRIGHTNESS] = updated.verticalBrightnessEnabled
            prefs[KEY_VERTICAL_VOLUME] = updated.verticalVolumeEnabled
            prefs[KEY_LONG_PRESS_BOOST] = updated.longPressSpeedBoostEnabled
            prefs[KEY_LONG_PRESS_SPEED] = updated.longPressBoostSpeed
            prefs[KEY_PINCH_ZOOM] = updated.pinchZoomEnabled
            prefs[KEY_TWO_FINGER_LOCK] = updated.twoFingerLockEnabled
        }
    }

    override suspend fun updateSubtitleStylePreferences(
        transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readSubtitlePreferences(prefs))
            prefs[KEY_SUBTITLE_FONT_SIZE] = updated.fontSizeSp
            prefs[KEY_SUBTITLE_COLOR] = updated.textColorArgb
            prefs[KEY_SUBTITLE_BG_ALPHA] = updated.backgroundAlpha
            prefs[KEY_SUBTITLE_OUTLINE] = updated.outlineEnabled
            prefs[KEY_SUBTITLE_BOTTOM_PADDING] = updated.bottomPaddingDp
        }
    }

    override suspend fun updateEqualizerPreferences(
        transform: (EqualizerPreferences) -> EqualizerPreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readEqualizerPreferences(prefs))
            prefs[KEY_EQ_ENABLED] = updated.enabled
            prefs[KEY_EQ_PRESET] = updated.preset.name
            prefs[KEY_EQ_BANDS] = updated.bandLevelsDb.take(EQ_BAND_COUNT).joinToString(",")
            prefs[KEY_EQ_BASS_BOOST] = updated.bassBoostStrength
            prefs[KEY_EQ_VOLUME_BOOST] = updated.volumeBoostPercent
        }
    }

    override suspend fun updateVisualEnhancerPreferences(
        transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readVisualEnhancerPreferences(prefs))
            prefs[KEY_VE_PRESET] = updated.preset.name
            prefs[KEY_VE_CONTRAST] = updated.contrast
            prefs[KEY_VE_SATURATION] = updated.saturation
            prefs[KEY_VE_WARMTH] = updated.warmth
            prefs[KEY_VE_NIGHT_MODE] = updated.nightModeEnabled
            prefs[KEY_VE_MIRROR] = updated.mirrorHorizontal
        }
    }

    override suspend fun updateGeneralPreferences(
        transform: (GeneralPreferences) -> GeneralPreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readGeneralPreferences(prefs))
            prefs[KEY_GENERAL_LANGUAGE] = updated.language.name
            prefs[KEY_GENERAL_SHOW_HISTORY] = updated.showHistory
            prefs[KEY_GENERAL_PROMPTED_PERM] = updated.hasPromptedInitialPermission
        }
    }

    override suspend fun updateVaultPreferences(
        transform: (VaultPreferences) -> VaultPreferences,
    ) {
        dataStore.edit { prefs ->
            val updated = transform(readVaultPreferences(prefs))
            prefs[KEY_VAULT_PIN_ENABLED] = updated.isPinEnabled
            prefs[KEY_VAULT_PIN_HASH] = updated.pinHash
            prefs[KEY_VAULT_PIN_SALT] = updated.pinSalt
        }
    }
}

private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
private val KEY_DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
private val KEY_DEFAULT_SPEED = floatPreferencesKey("player_default_speed")
private val KEY_DEFAULT_ASPECT = stringPreferencesKey("player_default_aspect")
private val KEY_RESUME_PLAYBACK = booleanPreferencesKey("player_resume_playback")
private val KEY_BG_PLAYBACK_DEFAULT = booleanPreferencesKey("player_bg_playback_default")
private val KEY_SEEK_STEP_SECONDS = intPreferencesKey("player_seek_step_seconds")
private val KEY_DECODER_MODE = stringPreferencesKey("player_decoder_mode")
private val KEY_GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
private val KEY_DOUBLE_TAP_SEEK = booleanPreferencesKey("gestures_double_tap_seek")
private val KEY_HORIZONTAL_SWIPE_SEEK = booleanPreferencesKey("gestures_horizontal_seek")
private val KEY_VERTICAL_BRIGHTNESS = booleanPreferencesKey("gestures_vertical_brightness")
private val KEY_VERTICAL_VOLUME = booleanPreferencesKey("gestures_vertical_volume")
private val KEY_LONG_PRESS_BOOST = booleanPreferencesKey("gestures_long_press_boost")
private val KEY_LONG_PRESS_SPEED = floatPreferencesKey("gestures_long_press_speed")
private val KEY_PINCH_ZOOM = booleanPreferencesKey("gestures_pinch_zoom")
private val KEY_TWO_FINGER_LOCK = booleanPreferencesKey("gestures_two_finger_lock")
private val KEY_SUBTITLE_FONT_SIZE = floatPreferencesKey("subtitle_font_size")
private val KEY_SUBTITLE_COLOR = longPreferencesKey("subtitle_color_argb")
private val KEY_SUBTITLE_BG_ALPHA = floatPreferencesKey("subtitle_bg_alpha")
private val KEY_SUBTITLE_OUTLINE = booleanPreferencesKey("subtitle_outline")
private val KEY_SUBTITLE_BOTTOM_PADDING = intPreferencesKey("subtitle_bottom_padding")
private val KEY_EQ_ENABLED = booleanPreferencesKey("eq_enabled")
private val KEY_EQ_PRESET = stringPreferencesKey("eq_preset")
private val KEY_EQ_BANDS = stringPreferencesKey("eq_bands")
private val KEY_EQ_BASS_BOOST = intPreferencesKey("eq_bass_boost")
private val KEY_EQ_VOLUME_BOOST = intPreferencesKey("eq_volume_boost")
private val KEY_VE_PRESET = stringPreferencesKey("ve_preset")
private val KEY_VE_CONTRAST = floatPreferencesKey("ve_contrast")
private val KEY_VE_SATURATION = floatPreferencesKey("ve_saturation")
private val KEY_VE_WARMTH = floatPreferencesKey("ve_warmth")
private val KEY_VE_NIGHT_MODE = booleanPreferencesKey("ve_night_mode")
private val KEY_VE_MIRROR = booleanPreferencesKey("ve_mirror")
private val KEY_GENERAL_LANGUAGE = stringPreferencesKey("general_language")
private val KEY_GENERAL_SHOW_HISTORY = booleanPreferencesKey("general_show_history")
private val KEY_GENERAL_PROMPTED_PERM = booleanPreferencesKey("general_prompted_perm")
private val KEY_VAULT_PIN_ENABLED = booleanPreferencesKey("vault_pin_enabled")
private val KEY_VAULT_PIN_HASH = stringPreferencesKey("vault_pin_hash")
private val KEY_VAULT_PIN_SALT = stringPreferencesKey("vault_pin_salt")

private fun mapAllSettings(prefs: Preferences): AppSettings {
    val rawTheme = prefs[KEY_THEME_MODE]
    val themeMode = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
    return AppSettings(
        appearance = AppAppearanceConfig(
            themeMode = themeMode,
            dynamicColorEnabled = prefs[KEY_DYNAMIC_COLOR_ENABLED] ?: false,
        ),
        player = readPlayerPreferences(prefs),
        gestures = readGesturePreferences(prefs),
        subtitles = readSubtitlePreferences(prefs),
        equalizer = readEqualizerPreferences(prefs),
        visualEnhancer = readVisualEnhancerPreferences(prefs),
        general = readGeneralPreferences(prefs),
        vault = readVaultPreferences(prefs),
    )
}

private fun readPlayerPreferences(prefs: Preferences): PlayerPreferences {
    val defaults = PlayerPreferences()
    val rawAspect = prefs[KEY_DEFAULT_ASPECT]
    val aspect = VideoAspectRatioMode.entries.firstOrNull { it.name == rawAspect }
        ?: defaults.defaultAspectRatio
    val rawDecoder = prefs[KEY_DECODER_MODE]
    val decoder = DecoderMode.entries.firstOrNull { it.name == rawDecoder }
        ?: defaults.decoderMode
    return PlayerPreferences(
        defaultSpeed = prefs[KEY_DEFAULT_SPEED] ?: defaults.defaultSpeed,
        defaultAspectRatio = aspect,
        resumePlaybackEnabled = prefs[KEY_RESUME_PLAYBACK] ?: defaults.resumePlaybackEnabled,
        backgroundPlaybackDefault = prefs[KEY_BG_PLAYBACK_DEFAULT]
            ?: defaults.backgroundPlaybackDefault,
        seekStepSeconds = prefs[KEY_SEEK_STEP_SECONDS] ?: defaults.seekStepSeconds,
        decoderMode = decoder,
    )
}

private fun readGesturePreferences(prefs: Preferences): GesturePreferences {
    val defaults = GesturePreferences()
    return GesturePreferences(
        gesturesEnabled = prefs[KEY_GESTURES_ENABLED] ?: defaults.gesturesEnabled,
        doubleTapSeekEnabled = prefs[KEY_DOUBLE_TAP_SEEK] ?: defaults.doubleTapSeekEnabled,
        horizontalSwipeSeekEnabled = prefs[KEY_HORIZONTAL_SWIPE_SEEK]
            ?: defaults.horizontalSwipeSeekEnabled,
        verticalBrightnessEnabled = prefs[KEY_VERTICAL_BRIGHTNESS]
            ?: defaults.verticalBrightnessEnabled,
        verticalVolumeEnabled = prefs[KEY_VERTICAL_VOLUME] ?: defaults.verticalVolumeEnabled,
        longPressSpeedBoostEnabled = prefs[KEY_LONG_PRESS_BOOST]
            ?: defaults.longPressSpeedBoostEnabled,
        longPressBoostSpeed = prefs[KEY_LONG_PRESS_SPEED] ?: defaults.longPressBoostSpeed,
        pinchZoomEnabled = prefs[KEY_PINCH_ZOOM] ?: defaults.pinchZoomEnabled,
        twoFingerLockEnabled = prefs[KEY_TWO_FINGER_LOCK] ?: defaults.twoFingerLockEnabled,
    )
}

private fun readSubtitlePreferences(prefs: Preferences): SubtitleStylePreferences {
    val defaults = SubtitleStylePreferences()
    return SubtitleStylePreferences(
        fontSizeSp = prefs[KEY_SUBTITLE_FONT_SIZE] ?: defaults.fontSizeSp,
        textColorArgb = prefs[KEY_SUBTITLE_COLOR] ?: defaults.textColorArgb,
        backgroundAlpha = prefs[KEY_SUBTITLE_BG_ALPHA] ?: defaults.backgroundAlpha,
        outlineEnabled = prefs[KEY_SUBTITLE_OUTLINE] ?: defaults.outlineEnabled,
        bottomPaddingDp = prefs[KEY_SUBTITLE_BOTTOM_PADDING] ?: defaults.bottomPaddingDp,
    )
}

private fun readEqualizerPreferences(prefs: Preferences): EqualizerPreferences {
    val defaults = EqualizerPreferences()
    val rawPreset = prefs[KEY_EQ_PRESET]
    val preset = EqualizerPreset.entries.firstOrNull { it.name == rawPreset } ?: defaults.preset
    val parsedBands = prefs[KEY_EQ_BANDS]
        ?.split(',')
        ?.mapNotNull { it.toFloatOrNull() }
        ?.takeIf { it.size == EQ_BAND_COUNT }
        ?: defaults.bandLevelsDb
    return EqualizerPreferences(
        enabled = prefs[KEY_EQ_ENABLED] ?: defaults.enabled,
        preset = preset,
        bandLevelsDb = parsedBands,
        bassBoostStrength = prefs[KEY_EQ_BASS_BOOST] ?: defaults.bassBoostStrength,
        volumeBoostPercent = prefs[KEY_EQ_VOLUME_BOOST] ?: defaults.volumeBoostPercent,
    )
}

private fun readVisualEnhancerPreferences(prefs: Preferences): VisualEnhancerPreferences {
    val defaults = VisualEnhancerPreferences()
    val rawPreset = prefs[KEY_VE_PRESET]
    val preset = VisualEnhancerPreset.entries.firstOrNull { it.name == rawPreset } ?: defaults.preset
    return VisualEnhancerPreferences(
        preset = preset,
        contrast = prefs[KEY_VE_CONTRAST] ?: defaults.contrast,
        saturation = prefs[KEY_VE_SATURATION] ?: defaults.saturation,
        warmth = prefs[KEY_VE_WARMTH] ?: defaults.warmth,
        nightModeEnabled = prefs[KEY_VE_NIGHT_MODE] ?: defaults.nightModeEnabled,
        mirrorHorizontal = prefs[KEY_VE_MIRROR] ?: defaults.mirrorHorizontal,
    )
}

private fun readGeneralPreferences(prefs: Preferences): GeneralPreferences {
    val defaults = GeneralPreferences()
    val rawLang = prefs[KEY_GENERAL_LANGUAGE]
    val lang = AppLanguage.entries.firstOrNull { it.name == rawLang } ?: defaults.language
    return GeneralPreferences(
        language = lang,
        showHistory = prefs[KEY_GENERAL_SHOW_HISTORY] ?: defaults.showHistory,
        hasPromptedInitialPermission = prefs[KEY_GENERAL_PROMPTED_PERM]
            ?: defaults.hasPromptedInitialPermission,
    )
}

private fun readVaultPreferences(prefs: Preferences): VaultPreferences {
    val defaults = VaultPreferences()
    return VaultPreferences(
        isPinEnabled = prefs[KEY_VAULT_PIN_ENABLED] ?: defaults.isPinEnabled,
        pinHash = prefs[KEY_VAULT_PIN_HASH] ?: defaults.pinHash,
        pinSalt = prefs[KEY_VAULT_PIN_SALT] ?: defaults.pinSalt,
    )
}
