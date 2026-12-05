package com.zyro.feature.settings.presentation

import androidx.compose.runtime.Immutable
import com.zyro.core.model.AppSettings
import com.zyro.core.model.ThemeMode
import com.zyro.domain.media.VideoMedia

enum class SettingsCategorySheet {
    NONE,
    PLAYER,
    EQUALIZER,
    VISUAL_ENHANCER,
    GESTURES,
    SUBTITLES,
    VAULT,
    GENERAL,
    PROPERTIES,
}

/**
 * Immutable UI state for the Settings screen.
 */
@Immutable
data class SettingsUiState(
    val settings: AppSettings = AppSettings(),
    val hiddenMedia: List<VideoMedia> = emptyList(),
    val isScanningLibrary: Boolean = false,
    val activeSheet: SettingsCategorySheet = SettingsCategorySheet.NONE,
    val isVaultUnlocked: Boolean = false,
    val vaultError: String? = null,
    val statusMessage: String? = null,
    val isLoaded: Boolean = false,
) {
    val themeMode: ThemeMode
        get() = settings.appearance.themeMode

    val dynamicColorEnabled: Boolean
        get() = settings.appearance.dynamicColorEnabled
}
