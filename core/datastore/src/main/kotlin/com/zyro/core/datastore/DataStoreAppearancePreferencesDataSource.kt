package com.zyro.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

/**
 * [AppearancePreferencesDataSource] backed by Jetpack Preferences DataStore.
 */
class DataStoreAppearancePreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : AppearancePreferencesDataSource {

    override val appearanceConfig: Flow<AppAppearanceConfig> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val rawTheme = preferences[KEY_THEME_MODE]
            val themeMode = ThemeMode.entries.firstOrNull { it.name == rawTheme } ?: ThemeMode.SYSTEM
            val dynamicColor = preferences[KEY_DYNAMIC_COLOR_ENABLED] ?: false
            AppAppearanceConfig(
                themeMode = themeMode,
                dynamicColorEnabled = dynamicColor,
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.name
        }
    }

    override suspend fun setDynamicColorEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_DYNAMIC_COLOR_ENABLED] = enabled
        }
    }

    private companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
    }
}
