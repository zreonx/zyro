package com.zyro.core.datastore

import com.zyro.core.model.AppSettings
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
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
}
