package com.zyro.domain.settings

import javax.inject.Inject

/**
 * Persists whether Android dynamic color enhancement is enabled.
 */
class UpdateDynamicColorUseCase @Inject constructor(
    private val appearanceRepository: AppearanceRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        appearanceRepository.setDynamicColorEnabled(enabled)
    }
}
