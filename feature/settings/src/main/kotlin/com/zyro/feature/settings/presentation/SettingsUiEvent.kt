package com.zyro.feature.settings.presentation

import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode

/**
 * Explicit user actions on the Settings screen.
 */
sealed interface SettingsUiEvent {
    data class OnThemeModeSelected(val themeMode: ThemeMode) : SettingsUiEvent
    data class OnDynamicColorToggled(val enabled: Boolean) : SettingsUiEvent
    data class OnOpenSheet(val sheet: SettingsCategorySheet) : SettingsUiEvent
    data object OnDismissSheet : SettingsUiEvent
    data class OnUpdatePlayerPreferences(
        val transform: (PlayerPreferences) -> PlayerPreferences,
    ) : SettingsUiEvent
    data class OnUpdateGesturePreferences(
        val transform: (GesturePreferences) -> GesturePreferences,
    ) : SettingsUiEvent
    data class OnUpdateSubtitlePreferences(
        val transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    ) : SettingsUiEvent
    data object OnRescanLibrary : SettingsUiEvent
    data class OnUnhideMedia(val mediaId: String) : SettingsUiEvent
    data object OnClearThumbnailCache : SettingsUiEvent
    data object OnDismissStatusMessage : SettingsUiEvent
}
