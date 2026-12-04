package com.zyro.data.settings

import com.zyro.core.datastore.SettingsPreferencesDataSource
import com.zyro.core.model.AppSettings
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.domain.settings.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataSource: SettingsPreferencesDataSource,
) : SettingsRepository {

    override val appSettings: Flow<AppSettings> = dataSource.appSettings

    override suspend fun updatePlayerPreferences(
        transform: (PlayerPreferences) -> PlayerPreferences,
    ) {
        dataSource.updatePlayerPreferences(transform)
    }

    override suspend fun updateGesturePreferences(
        transform: (GesturePreferences) -> GesturePreferences,
    ) {
        dataSource.updateGesturePreferences(transform)
    }

    override suspend fun updateSubtitleStylePreferences(
        transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    ) {
        dataSource.updateSubtitleStylePreferences(transform)
    }
}
