package com.zyro.feature.settings.presentation

import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.domain.media.VideoMedia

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
    data class OnUpdateEqualizerPreferences(
        val transform: (EqualizerPreferences) -> EqualizerPreferences,
    ) : SettingsUiEvent
    data class OnUpdateVisualEnhancerPreferences(
        val transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
    ) : SettingsUiEvent
    data class OnUpdateGesturePreferences(
        val transform: (GesturePreferences) -> GesturePreferences,
    ) : SettingsUiEvent
    data class OnUpdateSubtitlePreferences(
        val transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    ) : SettingsUiEvent
    data class OnUpdateGeneralPreferences(
        val transform: (GeneralPreferences) -> GeneralPreferences,
    ) : SettingsUiEvent
    data class OnSetupVaultPin(val pin: String) : SettingsUiEvent
    data class OnUnlockVault(val pin: String) : SettingsUiEvent
    data object OnClearVaultPin : SettingsUiEvent
    data object OnClearVaultError : SettingsUiEvent
    data class OnPlayVaultVideo(val video: VideoMedia) : SettingsUiEvent
    data object OnRescanLibrary : SettingsUiEvent
    data class OnUnhideMedia(val mediaId: String) : SettingsUiEvent
    data object OnClearThumbnailCache : SettingsUiEvent
    data object OnDismissStatusMessage : SettingsUiEvent
}
