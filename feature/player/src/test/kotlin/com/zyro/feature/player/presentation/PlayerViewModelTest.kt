package com.zyro.feature.player.presentation

import android.view.SurfaceView
import com.zyro.core.common.playback.VideoSurfaceBinder
import com.zyro.core.model.AppSettings
import com.zyro.core.model.EqualizerPreferences
import com.zyro.core.model.EqualizerPreset
import com.zyro.core.model.GeneralPreferences
import com.zyro.core.model.GesturePreferences
import com.zyro.core.model.PlayerPreferences
import com.zyro.core.model.SubtitleStylePreferences
import com.zyro.core.model.VaultPreferences
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.core.testing.MainDispatcherRule
import com.zyro.domain.media.PlaybackProgressRepository
import com.zyro.domain.media.SavePlaybackProgressUseCase
import com.zyro.domain.media.SubtitleMediaPreference
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.SettingsRepository
import com.zyro.domain.settings.UpdateEqualizerPreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateVisualEnhancerPreferencesUseCase
import com.zyro.playback.api.AbRepeatRange
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.PlaybackState
import com.zyro.playback.api.PlaybackStatus
import com.zyro.playback.api.RepeatMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun playerEventsDispatchCoreAndAdvancedCommands() = runTest {
        val controller = FakePlaybackController()
        val binder = FakeSurfaceBinder()
        val settingsRepo = FakeSettingsRepository()
        val progressRepo = FakeProgressRepository()
        val viewModel = PlayerViewModel(
            playbackController = controller,
            videoSurfaceBinder = binder,
            observeAppSettings = ObserveAppSettingsUseCase(settingsRepo),
            updatePlayerPreferences = UpdatePlayerPreferencesUseCase(settingsRepo),
            updateSubtitleStylePreferences = UpdateSubtitleStylePreferencesUseCase(settingsRepo),
            updateEqualizerPreferences = UpdateEqualizerPreferencesUseCase(settingsRepo),
            updateVisualEnhancerPreferences = UpdateVisualEnhancerPreferencesUseCase(settingsRepo),
            savePlaybackProgress = SavePlaybackProgressUseCase(progressRepo),
        )

        val collectJob = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        try {
            assertTrue(controller.connected)

            viewModel.onEvent(PlayerUiEvent.OnPlayPauseClicked)
            assertTrue(viewModel.uiState.value.playbackState.isPlaying)

            viewModel.onEvent(PlayerUiEvent.OnForwardClicked)
            assertEquals(10_000L, viewModel.uiState.value.playbackState.positionMs)

            viewModel.onEvent(PlayerUiEvent.OnRewindClicked)
            assertEquals(0L, viewModel.uiState.value.playbackState.positionMs)

            viewModel.onEvent(PlayerUiEvent.OnSelectSpeed(2.0f))
            assertEquals(2.0f, viewModel.uiState.value.playbackState.playbackSpeed)

            viewModel.onEvent(PlayerUiEvent.OnCycleRepeatMode)
            assertEquals(RepeatMode.ONE, viewModel.uiState.value.playbackState.repeatMode)

            viewModel.onEvent(PlayerUiEvent.OnToggleBackgroundPlayback)
            assertFalse(viewModel.uiState.value.playbackState.isBackgroundPlaybackEnabled)

            viewModel.onEvent(PlayerUiEvent.OnToggleMute)
            assertTrue(viewModel.uiState.value.playbackState.isMuted)

            viewModel.onEvent(PlayerUiEvent.OnToggleNightMode)
            assertTrue(viewModel.uiState.value.visualEnhancer.nightModeEnabled)

            viewModel.onEvent(PlayerUiEvent.OnToggleMirror)
            assertTrue(viewModel.uiState.value.visualEnhancer.mirrorHorizontal)

            viewModel.onEvent(
                PlayerUiEvent.OnUpdateEqualizer {
                    it.copy(enabled = true, preset = EqualizerPreset.CINEMA)
                },
            )
            assertTrue(viewModel.uiState.value.equalizer.enabled)
            assertEquals(EqualizerPreset.CINEMA, viewModel.uiState.value.equalizer.preset)

            viewModel.onEvent(PlayerUiEvent.OnToggleLock)
            assertTrue(viewModel.uiState.value.isLocked)

            viewModel.onEvent(PlayerUiEvent.OnSelectAspectRatio(VideoAspectRatioMode.RATIO_16_9))
            assertEquals(VideoAspectRatioMode.RATIO_16_9, viewModel.uiState.value.aspectRatioMode)

            viewModel.onEvent(PlayerUiEvent.OnSetAudioOnlyMode(true))
            assertTrue(viewModel.uiState.value.playbackState.isAudioOnlyMode)

            viewModel.onEvent(PlayerUiEvent.OnSetSleepTimer(900_000L))
            assertEquals(900_000L, viewModel.uiState.value.playbackState.sleepTimerRemainingMs)

            viewModel.onEvent(PlayerUiEvent.OnSetAbRepeatA)
            viewModel.onEvent(PlayerUiEvent.OnForwardClicked)
            viewModel.onEvent(PlayerUiEvent.OnSetAbRepeatB)
            assertTrue(viewModel.uiState.value.playbackState.abRepeat.isActive)

            viewModel.onPlayerSurfaceLeft()
            assertTrue(binder.leftNotified)
        } finally {
            if (viewModel.uiState.value.playbackState.isPlaying) {
                viewModel.onEvent(PlayerUiEvent.OnPlayPauseClicked)
            }
            collectJob.cancel()
        }
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val state = MutableStateFlow(AppSettings())
        override val appSettings: Flow<AppSettings> = state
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

    private class FakeProgressRepository : PlaybackProgressRepository {
        override suspend fun getProgressPositionMs(mediaId: String): Long = 0L
        override suspend fun saveProgress(
            mediaId: String,
            positionMs: Long,
            durationMs: Long,
            recordHistory: Boolean,
        ) = Unit
        override suspend fun getSubtitlePreference(mediaId: String): SubtitleMediaPreference? = null
        override suspend fun saveSubtitlePreference(preference: SubtitleMediaPreference) = Unit
    }

    private class FakeSurfaceBinder : VideoSurfaceBinder {
        var leftNotified = false
        override fun attach(surfaceView: SurfaceView) = Unit
        override fun detach(surfaceView: SurfaceView) = Unit
        override fun onPlayerSurfaceLeft() {
            leftNotified = true
        }
    }

    @Suppress("TooManyFunctions")
    private class FakePlaybackController : PlaybackController {
        var connected = false
        private val _state = MutableStateFlow(
            PlaybackState(
                status = PlaybackStatus.PAUSED,
                queue = listOf(PlaybackMediaItem("1", "content://1", "Test.mp4")),
                currentIndex = 0,
                durationMs = 60_000L,
            ),
        )
        override val state: StateFlow<PlaybackState> = _state
        override fun connect() {
            connected = true
        }
        override fun setQueue(
            items: List<PlaybackMediaItem>,
            startIndex: Int,
            startPositionMs: Long,
            autoPlay: Boolean,
        ) = Unit
        override fun addToQueue(item: PlaybackMediaItem) = Unit
        override fun removeFromQueue(index: Int) = Unit
        override fun clearQueue() = Unit
        override fun play() {
            _state.value = _state.value.copy(status = PlaybackStatus.PLAYING)
        }
        override fun pause() {
            _state.value = _state.value.copy(status = PlaybackStatus.PAUSED)
        }
        override fun togglePlayPause() {
            if (_state.value.isPlaying) pause() else play()
        }
        override fun seekTo(positionMs: Long) {
            _state.value = _state.value.copy(positionMs = positionMs.coerceAtLeast(0L))
        }
        override fun seekBy(deltaMs: Long) {
            seekTo(_state.value.positionMs + deltaMs)
        }
        override fun skipToNext() = Unit
        override fun skipToPrevious() = Unit
        override fun skipToIndex(index: Int) = Unit
        override fun setPlaybackSpeed(speed: Float) {
            _state.value = _state.value.copy(playbackSpeed = speed)
        }
        override fun setRepeatMode(mode: RepeatMode) {
            _state.value = _state.value.copy(repeatMode = mode)
        }
        override fun cycleRepeatMode() {
            setRepeatMode(
                when (_state.value.repeatMode) {
                    RepeatMode.OFF -> RepeatMode.ONE
                    RepeatMode.ONE -> RepeatMode.ALL
                    RepeatMode.ALL -> RepeatMode.OFF
                },
            )
        }
        override fun setBackgroundPlaybackEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(isBackgroundPlaybackEnabled = enabled)
        }
        override fun selectAudioTrack(groupIndex: Int, trackIndex: Int) = Unit
        override fun selectSubtitleTrack(groupIndex: Int, trackIndex: Int) = Unit
        override fun setSubtitlesEnabled(enabled: Boolean) {
            _state.value = _state.value.copy(subtitlesEnabled = enabled)
        }
        override fun attachExternalSubtitle(uri: String, mimeType: String?, label: String) = Unit
        override fun setSubtitleSyncOffsetMs(offsetMs: Long) {
            _state.value = _state.value.copy(subtitleSyncOffsetMs = offsetMs)
        }
        override fun setAudioOnlyMode(enabled: Boolean) {
            _state.value = _state.value.copy(isAudioOnlyMode = enabled)
        }
        override fun setMuted(muted: Boolean) {
            _state.value = _state.value.copy(isMuted = muted)
        }
        override fun toggleMute() {
            setMuted(!_state.value.isMuted)
        }
        override fun setSleepTimer(durationMs: Long?) {
            _state.value = _state.value.copy(sleepTimerRemainingMs = durationMs)
        }
        override fun setAbRepeatPointA() {
            _state.value = _state.value.copy(abRepeat = AbRepeatRange(pointAMs = _state.value.positionMs))
        }
        override fun setAbRepeatPointB() {
            _state.value = _state.value.copy(
                abRepeat = _state.value.abRepeat.copy(pointBMs = _state.value.positionMs),
            )
        }
        override fun clearAbRepeat() {
            _state.value = _state.value.copy(abRepeat = AbRepeatRange())
        }
        override fun clearError() = Unit
        override fun retry() = Unit
        override fun release() = Unit
    }
}
