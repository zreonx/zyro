package com.zyro.domain.settings

import com.zyro.core.model.AppSettings
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface SettingsRepository {
    val appSettings: Flow<AppSettings>

    suspend fun updatePlayerPreferences(transform: (PlayerPreferences) -> PlayerPreferences)

    suspend fun updateGesturePreferences(transform: (GesturePreferences) -> GesturePreferences)

    suspend fun updateSubtitleStylePreferences(
        transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
    )
}

class ObserveAppSettingsUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    operator fun invoke(): Flow<AppSettings> = repository.appSettings
}

class UpdatePlayerPreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (PlayerPreferences) -> PlayerPreferences) {
        repository.updatePlayerPreferences(transform)
    }
}

class UpdateGesturePreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (GesturePreferences) -> GesturePreferences) {
        repository.updateGesturePreferences(transform)
    }
}

class UpdateSubtitleStylePreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (SubtitleStylePreferences) -> SubtitleStylePreferences) {
        repository.updateSubtitleStylePreferences(transform)
    }
}
