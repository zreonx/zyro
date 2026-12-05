package com.zyro.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.mutablePreferencesOf
import com.zyro.core.model.AppLanguage
import com.zyro.core.model.AppSettings
import com.zyro.core.model.DecoderMode
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataStoreSettingsPreferencesDataSourceTest {

    @Test
    fun defaultsMatchModelDefaults() = runTest {
        val dataSource = DataStoreSettingsPreferencesDataSource(InMemoryPreferencesDataStore())
        assertEquals(AppSettings(), dataSource.appSettings.first())
    }

    @Test
    fun updatesAllCoreProGeneralAndVaultPreferences() = runTest {
        val dataSource = DataStoreSettingsPreferencesDataSource(InMemoryPreferencesDataStore())

        dataSource.updatePlayerPreferences {
            it.copy(
                defaultSpeed = 1.5f,
                defaultAspectRatio = VideoAspectRatioMode.ZOOM,
                seekStepSeconds = 15,
                decoderMode = DecoderMode.SOFTWARE,
            )
        }
        dataSource.updateGesturePreferences {
            it.copy(gesturesEnabled = false, longPressBoostSpeed = 2.5f)
        }
        dataSource.updateSubtitleStylePreferences {
            it.copy(fontSizeSp = 22f, outlineEnabled = false)
        }
        dataSource.updateEqualizerPreferences {
            it.copy(
                enabled = true,
                preset = EqualizerPreset.CINEMA,
                bandLevelsDb = listOf(2f, 1f, 0f, 1.5f, 3f),
                bassBoostStrength = 400,
                volumeBoostPercent = 50,
            )
        }
        dataSource.updateVisualEnhancerPreferences {
            it.copy(
                preset = VisualEnhancerPreset.VIVID,
                contrast = 1.2f,
                saturation = 1.3f,
                nightModeEnabled = true,
                mirrorHorizontal = true,
            )
        }
        dataSource.updateGeneralPreferences {
            it.copy(
                language = AppLanguage.JAPANESE,
                showHistory = false,
                hasPromptedInitialPermission = true,
            )
        }
        dataSource.updateVaultPreferences {
            it.copy(isPinEnabled = true, pinHash = "abc", pinSalt = "def")
        }

        val updated = dataSource.appSettings.first()
        assertEquals(1.5f, updated.player.defaultSpeed, 0.001f)
        assertEquals(VideoAspectRatioMode.ZOOM, updated.player.defaultAspectRatio)
        assertEquals(15, updated.player.seekStepSeconds)
        assertEquals(DecoderMode.SOFTWARE, updated.player.decoderMode)
        assertFalse(updated.gestures.gesturesEnabled)
        assertEquals(2.5f, updated.gestures.longPressBoostSpeed, 0.001f)
        assertEquals(22f, updated.subtitles.fontSizeSp, 0.001f)
        assertFalse(updated.subtitles.outlineEnabled)
        assertTrue(updated.equalizer.enabled)
        assertEquals(EqualizerPreset.CINEMA, updated.equalizer.preset)
        assertEquals(50, updated.equalizer.volumeBoostPercent)
        assertEquals(VisualEnhancerPreset.VIVID, updated.visualEnhancer.preset)
        assertTrue(updated.visualEnhancer.nightModeEnabled)
        assertTrue(updated.visualEnhancer.mirrorHorizontal)
        assertEquals(AppLanguage.JAPANESE, updated.general.language)
        assertFalse(updated.general.showHistory)
        assertTrue(updated.general.hasPromptedInitialPermission)
        assertTrue(updated.vault.isPinEnabled)
        assertEquals("abc", updated.vault.pinHash)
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
