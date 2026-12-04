package com.zyro.data.settings

import com.zyro.core.datastore.AppearancePreferencesDataSource
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import com.zyro.domain.settings.AppearanceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Data-layer implementation of [AppearanceRepository] backed by [AppearancePreferencesDataSource].
 */
class AppearanceRepositoryImpl @Inject constructor(
    private val preferencesDataSource: AppearancePreferencesDataSource,
) : AppearanceRepository {

    override val appearanceConfig: Flow<AppAppearanceConfig> = preferencesDataSource.appearanceConfig

    override suspend fun setThemeMode(mode: ThemeMode) {
        preferencesDataSource.setThemeMode(mode)
    }

    override suspend fun setDynamicColorEnabled(enabled: Boolean) {
        preferencesDataSource.setDynamicColorEnabled(enabled)
    }
}
