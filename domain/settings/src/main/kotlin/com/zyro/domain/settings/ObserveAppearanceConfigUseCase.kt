package com.zyro.domain.settings

import com.zyro.core.model.AppAppearanceConfig
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes the current [AppAppearanceConfig] stream.
 */
class ObserveAppearanceConfigUseCase @Inject constructor(
    private val appearanceRepository: AppearanceRepository,
) {
    operator fun invoke(): Flow<AppAppearanceConfig> = appearanceRepository.appearanceConfig
}
