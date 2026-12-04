package com.zyro.core.datastore

import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow

/**
 * Local persistence contract for application appearance preferences.
 */
interface AppearancePreferencesDataSource {
    val appearanceConfig: Flow<AppAppearanceConfig>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setDynamicColorEnabled(enabled: Boolean)
}
