package com.zyro

import android.graphics.Bitmap
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.AppLanguage
import com.zyro.core.model.AppSettings
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.ThemeMode
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.settings.AppearanceRepository
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.ObserveAppearanceConfigUseCase
import com.zyro.domain.settings.SettingsRepository
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackState
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainActivityViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun uiStateTransitionsFromLoadingToSuccessWithObservedConfigAndLanguage() = runTest {
        val stateFlow = MutableStateFlow(
            AppAppearanceConfig(
                themeMode = ThemeMode.LIGHT,
                dynamicColorEnabled = false,
            ),
        )
        val settingsFlow = MutableStateFlow(
            AppSettings(
                general = GeneralPreferences(language = AppLanguage.SPANISH),
            ),
        )
        val repository = object : AppearanceRepository {
            override val appearanceConfig: Flow<AppAppearanceConfig> = stateFlow
            override suspend fun setThemeMode(mode: ThemeMode) = Unit
            override suspend fun setDynamicColorEnabled(enabled: Boolean) = Unit
        }
        val settingsRepository = object : SettingsRepository {
            override val appSettings: Flow<AppSettings> = settingsFlow
            override suspend fun updatePlayerPreferences(transform: (PlayerPreferences) -> PlayerPreferences) = Unit
            override suspend fun updateGesturePreferences(transform: (GesturePreferences) -> GesturePreferences) = Unit
            override suspend fun updateSubtitleStylePreferences(
                transform: (SubtitleStylePreferences) -> SubtitleStylePreferences,
            ) = Unit
            override suspend fun updateEqualizerPreferences(
                transform: (EqualizerPreferences) -> EqualizerPreferences,
            ) = Unit
            override suspend fun updateVisualEnhancerPreferences(
                transform: (VisualEnhancerPreferences) -> VisualEnhancerPreferences,
            ) = Unit
            override suspend fun updateGeneralPreferences(transform: (GeneralPreferences) -> GeneralPreferences) = Unit
            override suspend fun updateVaultPreferences(transform: (VaultPreferences) -> VaultPreferences) = Unit
        }
        val playbackController: PlaybackController = mockk(relaxed = true) {
            every { state } returns MutableStateFlow(PlaybackState())
        }
        val thumbnailLoader = object : VideoThumbnailLoader {
            override suspend fun loadThumbnail(uri: String, modifiedEpochSec: Long): Bitmap? = null
            override fun clearCaches() = Unit
        }
        val viewModel = MainActivityViewModel(
            observeAppearanceConfig = ObserveAppearanceConfigUseCase(repository),
            observeAppSettings = ObserveAppSettingsUseCase(settingsRepository),
            playbackController = playbackController,
            thumbnailLoader = thumbnailLoader,
        )

        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(
            MainActivityUiState.Success(
                appearanceConfig = AppAppearanceConfig(
                    themeMode = ThemeMode.LIGHT,
                    dynamicColorEnabled = false,
                ),
                languageCode = "es",
            ),
            viewModel.uiState.value,
        )

        settingsFlow.value = AppSettings(
            general = GeneralPreferences(language = AppLanguage.JAPANESE),
        )
        assertEquals("ja", (viewModel.uiState.value as MainActivityUiState.Success).languageCode)

        viewModel.toggleMiniPlayback()
        viewModel.skipNextMiniPlayback()
        verify(exactly = 1) { playbackController.togglePlayPause() }
        verify(exactly = 1) { playbackController.skipToNext() }

        collectJob.cancel()
    }
}
