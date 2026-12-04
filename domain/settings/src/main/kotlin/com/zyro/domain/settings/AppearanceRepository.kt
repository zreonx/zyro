package com.zyro.domain.settings

import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Domain repository contract for reading and updating appearance preferences.
 */
interface AppearanceRepository {
    val appearanceConfig: Flow<AppAppearanceConfig>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setDynamicColorEnabled(enabled: Boolean)
}
