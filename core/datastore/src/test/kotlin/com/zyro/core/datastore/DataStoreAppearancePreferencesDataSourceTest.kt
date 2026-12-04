package com.zyro.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class DataStoreAppearancePreferencesDataSourceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun defaultsToSystemThemeAndDisabledDynamicColor() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tempFolder.newFolder(), "defaults.preferences_pb") },
        )
        val dataSource = DataStoreAppearancePreferencesDataSource(dataStore)

        assertEquals(
            AppAppearanceConfig(themeMode = ThemeMode.SYSTEM, dynamicColorEnabled = false),
            dataSource.appearanceConfig.first(),
        )
    }

    @Test
    fun persistsSingleWriteWithRealPreferenceDataStore() = runTest {
        val dataStore = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = { File(tempFolder.newFolder(), "persisted.preferences_pb") },
        )
        val dataSource = DataStoreAppearancePreferencesDataSource(dataStore)

        dataSource.setThemeMode(ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, dataSource.appearanceConfig.first().themeMode)
    }

    @Test
    fun updatesThemeModeAndDynamicColor() = runTest {
        val dataStore = InMemoryPreferencesDataStore()
        val dataSource = DataStoreAppearancePreferencesDataSource(dataStore)

        dataSource.setThemeMode(ThemeMode.DARK)
        dataSource.setDynamicColorEnabled(true)

        assertEquals(
            AppAppearanceConfig(themeMode = ThemeMode.DARK, dynamicColorEnabled = true),
            dataSource.appearanceConfig.first(),
        )
    }

    @Test
    fun fallsBackToSystemThemeWhenStoredValueIsUnknown() = runTest {
        val dataStore = InMemoryPreferencesDataStore(
            initial = mutablePreferencesOf(stringPreferencesKey("theme_mode") to "UNKNOWN_MODE"),
        )
        val dataSource = DataStoreAppearancePreferencesDataSource(dataStore)

        assertEquals(ThemeMode.SYSTEM, dataSource.appearanceConfig.first().themeMode)
    }

    @Test
    fun emitsDefaultConfigWhenDataStoreThrowsIoException() = runTest {
        val failingDataStore = object : DataStore<Preferences> {
            override val data: Flow<Preferences> = MutableStateFlow(Unit).map {
                throw IOException("Simulated disk read error")
            }

            override suspend fun updateData(
                transform: suspend (t: Preferences) -> Preferences,
            ): Preferences = emptyPreferences()
        }
        val dataSource = DataStoreAppearancePreferencesDataSource(failingDataStore)

        assertEquals(AppAppearanceConfig(), dataSource.appearanceConfig.first())
    }

    private class InMemoryPreferencesDataStore(
        initial: MutablePreferences = mutablePreferencesOf(),
    ) : DataStore<Preferences> {
        private val state = MutableStateFlow<Preferences>(initial)

        override val data: Flow<Preferences> = state

        override suspend fun updateData(
            transform: suspend (t: Preferences) -> Preferences,
        ): Preferences {
            val updated = transform(state.value.toMutablePreferences())
            state.value = updated
            return updated
        }
    }
}
