package com.zyro.feature.settings.presentation

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.AppLanguage
import com.zyro.core.model.AppSettings
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.media.HiddenMediaRepository
import com.zyro.domain.media.LibraryScanResult
import com.zyro.domain.media.MediaLibraryRepository
import com.zyro.domain.media.ObserveHiddenMediaUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.UnhideMediaUseCase
import com.zyro.domain.media.VideoFolder
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.settings.AppearanceRepository
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.SettingsRepository
import com.zyro.domain.settings.UpdateDynamicColorUseCase
import com.zyro.domain.settings.UpdateEqualizerPreferencesUseCase
import com.zyro.domain.settings.UpdateGeneralPreferencesUseCase
import com.zyro.domain.settings.UpdateGesturePreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateThemeModeUseCase
import com.zyro.domain.settings.UpdateVaultPreferencesUseCase
import com.zyro.domain.settings.UpdateVisualEnhancerPreferencesUseCase
import com.zyro.playback.api.PlaybackController
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiStateUpdatesForAppearanceProPreferencesVaultPinAndCacheClear() = runTest {
        val fakeSettings = FakeCombinedSettingsRepository()
        val hiddenRepo = mockk<HiddenMediaRepository>(relaxed = true) {
            coVerify(exactly = 0) { unhideMedia(any()) }
        }
        every { hiddenRepo.observeHiddenMedia() } returns MutableStateFlow(emptyList())
        val playbackController = mockk<PlaybackController>(relaxed = true)
        val mediaRepo = FakeMediaRepo()
        var cacheCleared = false
        val loader = object : VideoThumbnailLoader {
            override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null
            override fun clearCaches() {
                cacheCleared = true
            }
        }

        val viewModel = SettingsViewModel(
            observeAppSettings = ObserveAppSettingsUseCase(fakeSettings),
            observeHiddenMedia = ObserveHiddenMediaUseCase(hiddenRepo),
            updateThemeMode = UpdateThemeModeUseCase(fakeSettings),
            updateDynamicColor = UpdateDynamicColorUseCase(fakeSettings),
            updatePlayerPreferences = UpdatePlayerPreferencesUseCase(fakeSettings),
            updateEqualizerPreferences = UpdateEqualizerPreferencesUseCase(fakeSettings),
            updateVisualEnhancerPreferences = UpdateVisualEnhancerPreferencesUseCase(fakeSettings),
            updateGesturePreferences = UpdateGesturePreferencesUseCase(fakeSettings),
            updateSubtitleStylePreferences = UpdateSubtitleStylePreferencesUseCase(fakeSettings),
            updateGeneralPreferences = UpdateGeneralPreferencesUseCase(fakeSettings),
            updateVaultPreferences = UpdateVaultPreferencesUseCase(fakeSettings),
            scanMediaLibrary = ScanMediaLibraryUseCase(mediaRepo),
            unhideMedia = UnhideMediaUseCase(hiddenRepo),
            playbackController = playbackController,
            thumbnailLoader = loader,
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertTrue(viewModel.uiState.value.isLoaded)
        viewModel.onEvent(SettingsUiEvent.OnThemeModeSelected(ThemeMode.DARK))
        viewModel.onEvent(SettingsUiEvent.OnDynamicColorToggled(true))
        viewModel.onEvent(SettingsUiEvent.OnUpdatePlayerPreferences { it.copy(seekStepSeconds = 30) })
        viewModel.onEvent(
            SettingsUiEvent.OnUpdateEqualizerPreferences {
                it.copy(enabled = true, preset = EqualizerPreset.BASS_BOOST)
            },
        )
        viewModel.onEvent(
            SettingsUiEvent.OnUpdateGeneralPreferences {
                it.copy(language = AppLanguage.ENGLISH, showHistory = false)
            },
        )
        viewModel.onEvent(SettingsUiEvent.OnClearThumbnailCache)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertTrue(viewModel.uiState.value.dynamicColorEnabled)
        assertEquals(30, viewModel.uiState.value.settings.player.seekStepSeconds)
        assertTrue(viewModel.uiState.value.settings.equalizer.enabled)
        assertEquals(AppLanguage.ENGLISH, viewModel.uiState.value.settings.general.language)
        assertFalse(viewModel.uiState.value.settings.general.showHistory)
        assertTrue(cacheCleared)

        // Vault PIN setup, wrong unlock, and valid unlock
        viewModel.onEvent(SettingsUiEvent.OnSetupVaultPin("2580"))
        assertTrue(viewModel.uiState.value.settings.vault.isPinEnabled)
        viewModel.onEvent(SettingsUiEvent.OnOpenSheet(SettingsCategorySheet.VAULT))
        assertFalse(viewModel.uiState.value.isVaultUnlocked)

        viewModel.onEvent(SettingsUiEvent.OnUnlockVault("0000"))
        assertFalse(viewModel.uiState.value.isVaultUnlocked)
        assertNotNull(viewModel.uiState.value.vaultError)

        viewModel.onEvent(SettingsUiEvent.OnUnlockVault("2580"))
        assertTrue(viewModel.uiState.value.isVaultUnlocked)

        collectJob.cancel()
    }

    private class FakeCombinedSettingsRepository : AppearanceRepository, SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val appearanceConfig: Flow<AppAppearanceConfig>
            get() = MutableStateFlow(state.value.appearance)
        override val appSettings: Flow<AppSettings> = state

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(
                appearance = state.value.appearance.copy(themeMode = mode),
            )
        }

        override suspend fun setDynamicColorEnabled(enabled: Boolean) {
            state.value = state.value.copy(
                appearance = state.value.appearance.copy(dynamicColorEnabled = enabled),
            )
        }

        override suspend fun updatePlayerPreferences(transform: (PlayerPreferences) -> PlayerPreferences) {
            state.value = state.value.copy(player = transform(state.value.player))
        }

        override suspend fun updateGesturePreferences(transform: (GesturePreferences) -> GesturePreferences) {
            state.value = state.value.copy(gestures = transform(state.value.gestures))
        }

        override suspend fun updateSubtitleStylePreferences(
            transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
        ) {
            state.value = state.value.copy(subtitles = transform(state.value.subtitles))
        }

        override suspend fun updateEqualizerPreferences(
            transform: (EqualizerPreferences) -> EqualizerPreferences,
        ) {
            state.value = state.value.copy(equalizer = transform(state.value.equalizer))
        }

        override suspend fun updateVisualEnhancerPreferences(
            transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
        ) {
            state.value = state.value.copy(visualEnhancer = transform(state.value.visualEnhancer))
        }

        override suspend fun updateGeneralPreferences(transform: (GeneralPreferences) -> GeneralPreferences) {
            state.value = state.value.copy(general = transform(state.value.general))
        }

        override suspend fun updateVaultPreferences(transform: (VaultPreferences) -> VaultPreferences) {
            state.value = state.value.copy(vault = transform(state.value.vault))
        }
    }

    private class FakeMediaRepo : MediaLibraryRepository {
        override fun observeLibraryVideos(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override fun observeContinueWatching(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override fun observeFolders(): Flow<List<VideoFolder>> = MutableStateFlow(emptyList())
        override fun observeRecentHistory(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override suspend fun scanLibrary(): LibraryScanResult = LibraryScanResult(true, 0, 0)
        override suspend fun addSafFolder(treeUri: String): LibraryScanResult = LibraryScanResult(true, 0, 1)
        override suspend fun removeSafFolder(folderId: String) = Unit
        override suspend fun toggleFavorite(mediaId: String): Boolean = true
        override suspend fun clearHistory() = Unit
    }
}
