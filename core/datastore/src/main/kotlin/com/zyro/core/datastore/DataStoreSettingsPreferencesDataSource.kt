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
import com.zyro.core.model.AppSettings
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
import com.zyro.core.model.VideoAspectRatioMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class DataStoreSettingsPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsPreferencesDataSource {

    override val appSettings: Flow<AppSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs -> mapSettings(prefs) }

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

    private fun mapSettings(prefs: Preferences): AppSettings {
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
        )
    }

    private fun readPlayerPreferences(prefs: Preferences): PlayerPreferences {
        val defaults = PlayerPreferences()
        val rawAspect = prefs[KEY_DEFAULT_ASPECT]
        val aspect = VideoAspectRatioMode.entries.firstOrNull { it.name == rawAspect }
            ?: defaults.defaultAspectRatio
        return PlayerPreferences(
            defaultSpeed = prefs[KEY_DEFAULT_SPEED] ?: defaults.defaultSpeed,
            defaultAspectRatio = aspect,
            resumePlaybackEnabled = prefs[KEY_RESUME_PLAYBACK] ?: defaults.resumePlaybackEnabled,
            backgroundPlaybackDefault = prefs[KEY_BG_PLAYBACK_DEFAULT]
                ?: defaults.backgroundPlaybackDefault,
            seekStepSeconds = prefs[KEY_SEEK_STEP_SECONDS] ?: defaults.seekStepSeconds,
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

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val KEY_DEFAULT_SPEED = floatPreferencesKey("player_default_speed")
        val KEY_DEFAULT_ASPECT = stringPreferencesKey("player_default_aspect")
        val KEY_RESUME_PLAYBACK = booleanPreferencesKey("player_resume_playback")
        val KEY_BG_PLAYBACK_DEFAULT = booleanPreferencesKey("player_bg_playback_default")
        val KEY_SEEK_STEP_SECONDS = intPreferencesKey("player_seek_step_seconds")
        val KEY_GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
        val KEY_DOUBLE_TAP_SEEK = booleanPreferencesKey("gestures_double_tap_seek")
        val KEY_HORIZONTAL_SWIPE_SEEK = booleanPreferencesKey("gestures_horizontal_seek")
        val KEY_VERTICAL_BRIGHTNESS = booleanPreferencesKey("gestures_vertical_brightness")
        val KEY_VERTICAL_VOLUME = booleanPreferencesKey("gestures_vertical_volume")
        val KEY_LONG_PRESS_BOOST = booleanPreferencesKey("gestures_long_press_boost")
        val KEY_LONG_PRESS_SPEED = floatPreferencesKey("gestures_long_press_speed")
        val KEY_PINCH_ZOOM = booleanPreferencesKey("gestures_pinch_zoom")
        val KEY_TWO_FINGER_LOCK = booleanPreferencesKey("gestures_two_finger_lock")
        val KEY_SUBTITLE_FONT_SIZE = floatPreferencesKey("subtitle_font_size")
        val KEY_SUBTITLE_COLOR = longPreferencesKey("subtitle_color_argb")
        val KEY_SUBTITLE_BG_ALPHA = floatPreferencesKey("subtitle_bg_alpha")
        val KEY_SUBTITLE_OUTLINE = booleanPreferencesKey("subtitle_outline")
        val KEY_SUBTITLE_BOTTOM_PADDING = intPreferencesKey("subtitle_bottom_padding")
    }
}
