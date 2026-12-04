package com.zyro

import com.zyro.core.model.AppAppearanceConfig
import com.zyro.core.model.ThemeMode
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.settings.AppearanceRepository
import com.zyro.domain.settings.ObserveAppearanceConfigUseCase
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
    fun uiStateTransitionsFromLoadingToSuccessWithObservedConfig() = runTest {
        val stateFlow = MutableStateFlow(
            AppAppearanceConfig(
                themeMode = ThemeMode.LIGHT,
                dynamicColorEnabled = true,
            ),
        )
        val repository = object : AppearanceRepository {
            override val appearanceConfig: Flow<AppAppearanceConfig> = stateFlow
            override suspend fun setThemeMode(mode: ThemeMode) = Unit
            override suspend fun setDynamicColorEnabled(enabled: Boolean) = Unit
        }
        val playbackController: PlaybackController = mockk(relaxed = true) {
            every { state } returns MutableStateFlow(PlaybackState())
        }
        val viewModel = MainActivityViewModel(
            observeAppearanceConfig = ObserveAppearanceConfigUseCase(repository),
            playbackController = playbackController,
        )

        assertEquals(MainActivityUiState.Loading, viewModel.uiState.value)

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(
            MainActivityUiState.Success(
                AppAppearanceConfig(
                    themeMode = ThemeMode.LIGHT,
                    dynamicColorEnabled = true,
                ),
            ),
            viewModel.uiState.value,
        )

        viewModel.toggleMiniPlayback()
        verify(exactly = 1) { playbackController.togglePlayPause() }

        collectJob.cancel()
    }
}
