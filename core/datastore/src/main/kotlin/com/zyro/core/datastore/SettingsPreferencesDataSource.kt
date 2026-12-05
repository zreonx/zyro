package com.zyro.core.datastore

import com.zyro.core.model.AppSettings
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VisualEnhancerPreferences
import kotlinx.coroutines.flow.Flow

/**
 * Full settings persistence contract backed by Preferences DataStore.
 */
interface SettingsPreferencesDataSource {
    val appSettings: Flow<AppSettings>

    suspend fun updatePlayerPreferences(transform: (PlayerPreferences) -> PlayerPreferences)

    suspend fun updateGesturePreferences(transform: (GesturePreferences) -> GesturePreferences)

    suspend fun updateSubtitleStylePreferences(
        transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    )

    suspend fun updateEqualizerPreferences(transform: (EqualizerPreferences) -> EqualizerPreferences)

    suspend fun updateVisualEnhancerPreferences(
        transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
    )

    suspend fun updateGeneralPreferences(transform: (GeneralPreferences) -> GeneralPreferences)

    suspend fun updateVaultPreferences(transform: (VaultPreferences) -> VaultPreferences)
}
