package com.zyro.feature.settings.presentation

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.AppSettings
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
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
import com.zyro.domain.settings.UpdateGesturePreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateThemeModeUseCase
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiStateUpdatesForAppearancePlaybackPreferencesAndCacheClear() = runTest {
        val fakeSettings = FakeCombinedSettingsRepository()
        val hiddenRepo = mockk<HiddenMediaRepository>(relaxed = true) {
            coVerify(exactly = 0) { unhideMedia(any()) }
        }
        io.mockk.every { hiddenRepo.observeHiddenMedia() } returns MutableStateFlow(emptyList())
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
            updateGesturePreferences = UpdateGesturePreferencesUseCase(fakeSettings),
            updateSubtitleStylePreferences = UpdateSubtitleStylePreferencesUseCase(fakeSettings),
            scanMediaLibrary = ScanMediaLibraryUseCase(mediaRepo),
            unhideMedia = UnhideMediaUseCase(hiddenRepo),
            thumbnailLoader = loader,
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertTrue(viewModel.uiState.value.isLoaded)
        viewModel.onEvent(SettingsUiEvent.OnThemeModeSelected(ThemeMode.DARK))
        viewModel.onEvent(SettingsUiEvent.OnDynamicColorToggled(true))
        viewModel.onEvent(SettingsUiEvent.OnUpdatePlayerPreferences { it.copy(seekStepSeconds = 30) })
        viewModel.onEvent(SettingsUiEvent.OnClearThumbnailCache)

        assertEquals(ThemeMode.DARK, viewModel.uiState.value.themeMode)
        assertTrue(viewModel.uiState.value.dynamicColorEnabled)
        assertEquals(30, viewModel.uiState.value.settings.player.seekStepSeconds)
        assertTrue(cacheCleared)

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
    }

    private class FakeMediaRepo : MediaLibraryRepository {
        override fun observeLibraryVideos(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override fun observeContinueWatching(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override fun observeFolders(): Flow<List<VideoFolder>> = MutableStateFlow(emptyList())
        override fun observeRecentHistory(): Flow<List<VideoMedia>> = MutableStateFlow(emptyList())
        override suspend fun scanLibrary(): LibraryScanResult = LibraryScanResult(true, 0, 0)
        override suspend fun addSafFolder(treeUri: String): LibraryScanResult = LibraryScanResult(true, 0, 0)
        override suspend fun removeSafFolder(folderId: String) = Unit
        override suspend fun toggleFavorite(mediaId: String): Boolean = true
        override suspend fun clearHistory() = Unit
    }
}
