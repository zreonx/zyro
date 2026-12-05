package com.zyro.domain.settings

import com.zyro.core.model.AppSettings
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VisualEnhancerPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface SettingsRepository {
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

class UpdateEqualizerPreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (EqualizerPreferences) -> EqualizerPreferences) {
        repository.updateEqualizerPreferences(transform)
    }
}

class UpdateVisualEnhancerPreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(
        transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
    ) {
        repository.updateVisualEnhancerPreferences(transform)
    }
}

class UpdateGeneralPreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (GeneralPreferences) -> GeneralPreferences) {
        repository.updateGeneralPreferences(transform)
    }
}

class UpdateVaultPreferencesUseCase @Inject constructor(
    private val repository: SettingsRepository,
) {
    suspend operator fun invoke(transform: (VaultPreferences) -> VaultPreferences) {
        repository.updateVaultPreferences(transform)
    }
}
