package com.zyro.domain.settings

import com.zyro.core.model.ThemeMode
import javax.inject.Inject

/**
 * Persists the user's selected [ThemeMode].
 */
class UpdateThemeModeUseCase @Inject constructor(
    private val appearanceRepository: AppearanceRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) {
        appearanceRepository.setThemeMode(mode)
    }
}
