package com.zyro.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.zyro.core.model.AppSettings
import com.zyro.core.model.VideoAspectRatioMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DataStoreSettingsPreferencesDataSourceTest {

    @Test
    fun defaultsMatchModelDefaults() = runTest {
        val dataSource = DataStoreSettingsPreferencesDataSource(InMemoryPreferencesDataStore())
        assertEquals(AppSettings(), dataSource.appSettings.first())
    }

    @Test
    fun updatesPlayerGestureAndSubtitlePreferences() = runTest {
        val dataSource = DataStoreSettingsPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.updatePlayerPreferences {
            it.copy(
                defaultSpeed = 1.5f,
                defaultAspectRatio = VideoAspectRatioMode.ZOOM,
                seekStepSeconds = 15,
            )
        }
        dataSource.updateGesturePreferences {
            it.copy(gesturesEnabled = false, longPressBoostSpeed = 2.5f)
        }
        dataSource.updateSubtitleStylePreferences {
            it.copy(fontSizeSp = 22f, outlineEnabled = false)
        }

        val updated = dataSource.appSettings.first()
        assertEquals(1.5f, updated.player.defaultSpeed, 0.001f)
        assertEquals(VideoAspectRatioMode.ZOOM, updated.player.defaultAspectRatio)
        assertEquals(15, updated.player.seekStepSeconds)
        assertFalse(updated.gestures.gesturesEnabled)
        assertEquals(2.5f, updated.gestures.longPressBoostSpeed, 0.001f)
        assertEquals(22f, updated.subtitles.fontSizeSp, 0.001f)
        assertFalse(updated.subtitles.outlineEnabled)
    }

    private class InMemoryPreferencesDataStore(
        initial: MutablePreferences = mutablePreferencesOf(),
    ) : DataStore<Preferences> {
        private val state = MutableStateFlow<Preferences>(initial)
        override val data: Flow<Preferences> = state

        override suspend fun updateData(
            transform: suspend (t: Preferences) -> Preferences,
        ): Preferences {
            val next = transform(state.value.toMutablePreferences())
            state.value = next
            return next
        }
    }
}
