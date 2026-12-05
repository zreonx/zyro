package com.zyro.feature.player.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.playback.VideoSurfaceBinder
import com.zyro.core.model.AppSettings
import com.zyro.core.model.DecoderMode
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.domain.media.SavePlaybackProgressUseCase
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.UpdateEqualizerPreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateVisualEnhancerPreferencesUseCase
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MILLIS_PER_SECOND = 1_000L
private const val CONTROLS_AUTO_HIDE_MS = 3_500L
private const val HUD_AUTO_HIDE_MS = 1_100L
private const val PROGRESS_SAVE_INTERVAL_MS = 5_000L
private const val MIN_ZOOM_SCALE = 1.0f
private const val MAX_ZOOM_SCALE = 3.0f
private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
@Suppress("LongParameterList", "TooManyFunctions")
class PlayerViewModel @Inject constructor(
    private val playbackController: PlaybackController,
    val videoSurfaceBinder: VideoSurfaceBinder,
    observeAppSettings: ObserveAppSettingsUseCase,
    private val updatePlayerPreferences: UpdatePlayerPreferencesUseCase,
    private val updateSubtitleStylePreferences: UpdateSubtitleStylePreferencesUseCase,
    private val updateEqualizerPreferences: UpdateEqualizerPreferencesUseCase,
    private val updateVisualEnhancerPreferences: UpdateVisualEnhancerPreferencesUseCase,
    private val savePlaybackProgress: SavePlaybackProgressUseCase,
) : ViewModel() {

    private val interactionState = MutableStateFlow(PlayerInteractionState())
    private var autoHideJob: Job? = null
    private var hudClearJob: Job? = null
    private var progressSaverJob: Job? = null
    private var lastRecordedHistoryId: String? = null
    private var speedBeforeBoost: Float? = null

    val uiState: StateFlow<PlayerUiState> = combine(
        playbackController.state,
        observeAppSettings(),
        interactionState,
    ) { playbackState, settings, interaction ->
        PlayerUiState(
            playbackState = playbackState,
            playerPreferences = settings.player,
            gesturePreferences = settings.gestures,
            subtitleStyle = settings.subtitles,
            equalizer = settings.equalizer,
            visualEnhancer = settings.visualEnhancer,
            areControlsVisible = interaction.areControlsVisible || playbackState.error != null,
            isScrubbing = interaction.isScrubbing,
            scrubPositionMs = interaction.scrubPositionMs,
            isLocked = interaction.isLocked,
            aspectRatioMode = interaction.aspectRatioMode ?: settings.player.defaultAspectRatio,
            zoomScale = interaction.zoomScale,
            activeSheet = interaction.activeSheet,
            hudFeedback = interaction.hudFeedback,
            captureTrigger = interaction.captureTrigger,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = PlayerUiState(playbackState = playbackController.state.value),
    )

    init {
        playbackController.connect()
        viewModelScope.launch {
            val initialSettings = observeAppSettings().first()
            applyInitialSettings(initialSettings)
        }
        observePlaybackChanges()
    }

    private fun applyInitialSettings(settings: AppSettings) {
        interactionState.update { it.copy(aspectRatioMode = settings.player.defaultAspectRatio) }
        val current = playbackController.state.value
        if (current.currentItem == null) {
            playbackController.setPlaybackSpeed(settings.player.defaultSpeed)
            playbackController.setBackgroundPlaybackEnabled(settings.player.backgroundPlaybackDefault)
        }
    }

    private fun observePlaybackChanges() {
        viewModelScope.launch {
            playbackController.state.collect { state ->
                handlePlaybackStateSideEffects(state)
            }
        }
    }

    private fun handlePlaybackStateSideEffects(state: PlaybackState) {
        val currentId = state.currentItem?.id
        if (state.isPlaying && currentId != null && currentId != lastRecordedHistoryId) {
            lastRecordedHistoryId = currentId
            persistProgressSnapshot(state, recordHistory = true)
        }
        if (state.isPlaying) {
            startProgressSaver()
        } else {
            stopProgressSaver()
            if (currentId != null && state.positionMs > 0L) {
                persistProgressSnapshot(state, recordHistory = false)
            }
        }
        if (canAutoHideControls(isPlaying = state.isPlaying)) {
            scheduleAutoHide()
        } else {
            cancelAutoHide()
        }
    }

    fun onEvent(event: PlayerUiEvent) {
        when (event) {
            PlayerUiEvent.OnToggleControls -> toggleControls()
            PlayerUiEvent.OnToggleLock -> toggleLock()
            is PlayerUiEvent.OnScrubChanged -> startScrubbing(event.positionMs)
            PlayerUiEvent.OnScrubFinished -> commitScrub()
            is PlayerUiEvent.OnOpenSheet -> openSheet(event.sheet)
            PlayerUiEvent.OnDismissSheet -> dismissSheet()
            PlayerUiEvent.OnRetryClicked -> playbackController.retry()
            PlayerUiEvent.OnDismissError -> playbackController.clearError()
            is PlayerUiEvent.OnSelectAspectRatio -> selectAspectRatio(event.mode)
            PlayerUiEvent.OnCycleAspectRatio -> cycleAspectRatio()
            is PlayerUiEvent.OnPinchZoomChanged -> updateZoomScale(event.scale)
            else -> handleProOrGestureEvent(event)
        }
    }

    private fun handleProOrGestureEvent(event: PlayerUiEvent) {
        when (event) {
            is PlayerUiEvent.OnSelectDecoderMode -> selectDecoderMode(event.mode)
            is PlayerUiEvent.OnUpdateEqualizer -> viewModelScope.launch {
                updateEqualizerPreferences(event.transform)
            }
            is PlayerUiEvent.OnUpdateVisualEnhancer -> viewModelScope.launch {
                updateVisualEnhancerPreferences(event.transform)
            }
            PlayerUiEvent.OnToggleNightMode -> toggleNightMode()
            PlayerUiEvent.OnToggleMirror -> toggleMirror()
            PlayerUiEvent.OnToggleMute -> toggleMute()
            PlayerUiEvent.OnRequestScreenshot -> requestScreenshot()
            is PlayerUiEvent.OnScreenshotResult -> handleScreenshotResult(event.saved)
            is PlayerUiEvent.OnGestureSeekPreview,
            is PlayerUiEvent.OnGestureSeekCommit,
            is PlayerUiEvent.OnDoubleTapSeek,
            is PlayerUiEvent.OnShowBrightnessHud,
            is PlayerUiEvent.OnShowVolumeHud,
            PlayerUiEvent.OnStartSpeedBoost,
            PlayerUiEvent.OnEndSpeedBoost,
            -> handleGestureEvent(event)
            else -> handleTrackOrTransportEvent(event)
        }
    }

    private fun handleTrackOrTransportEvent(event: PlayerUiEvent) {
        when (event) {
            is PlayerUiEvent.OnSelectAudioTrack,
            is PlayerUiEvent.OnSelectSubtitleTrack,
            is PlayerUiEvent.OnSetSubtitlesEnabled,
            is PlayerUiEvent.OnAttachExternalSubtitle,
            is PlayerUiEvent.OnSubtitleSyncOffsetChanged,
            is PlayerUiEvent.OnSetSubtitleFontSize,
            is PlayerUiEvent.OnSetAudioOnlyMode,
            is PlayerUiEvent.OnSetSleepTimer,
            PlayerUiEvent.OnSetAbRepeatA,
            PlayerUiEvent.OnSetAbRepeatB,
            PlayerUiEvent.OnClearAbRepeat,
            -> handleTrackAndModeEvent(event)
            else -> handleTransportEvent(event)
        }
    }

    private fun handleTransportEvent(event: PlayerUiEvent) {
        val seekStepMs = uiState.value.playerPreferences.seekStepSeconds * MILLIS_PER_SECOND
        when (event) {
            PlayerUiEvent.OnPlayPauseClicked -> playbackController.togglePlayPause()
            PlayerUiEvent.OnRewindClicked -> playbackController.seekBy(-seekStepMs)
            PlayerUiEvent.OnForwardClicked -> playbackController.seekBy(seekStepMs)
            PlayerUiEvent.OnPreviousClicked -> playbackController.skipToPrevious()
            PlayerUiEvent.OnNextClicked -> playbackController.skipToNext()
            is PlayerUiEvent.OnSelectSpeed -> {
                playbackController.setPlaybackSpeed(event.speed)
                interactionState.update { it.copy(activeSheet = PlayerSheet.NONE) }
            }
            PlayerUiEvent.OnCycleRepeatMode -> playbackController.cycleRepeatMode()
            PlayerUiEvent.OnToggleBackgroundPlayback -> {
                val current = playbackController.state.value.isBackgroundPlaybackEnabled
                playbackController.setBackgroundPlaybackEnabled(!current)
            }
            is PlayerUiEvent.OnSelectQueueItem -> {
                playbackController.skipToIndex(event.index)
                interactionState.update { it.copy(activeSheet = PlayerSheet.NONE) }
            }
            is PlayerUiEvent.OnRemoveQueueItem -> playbackController.removeFromQueue(event.index)
            else -> Unit
        }
        resetAutoHideIfVisible()
    }

    private fun handleTrackAndModeEvent(event: PlayerUiEvent) {
        when (event) {
            is PlayerUiEvent.OnSelectAudioTrack -> {
                playbackController.selectAudioTrack(event.groupIndex, event.trackIndex)
                interactionState.update { it.copy(activeSheet = PlayerSheet.NONE) }
            }
            is PlayerUiEvent.OnSelectSubtitleTrack -> {
                playbackController.selectSubtitleTrack(event.groupIndex, event.trackIndex)
                interactionState.update { it.copy(activeSheet = PlayerSheet.NONE) }
            }
            is PlayerUiEvent.OnSetSubtitlesEnabled ->
                playbackController.setSubtitlesEnabled(event.enabled)
            is PlayerUiEvent.OnAttachExternalSubtitle ->
                playbackController.attachExternalSubtitle(event.uri, event.mimeType, event.label)
            is PlayerUiEvent.OnSubtitleSyncOffsetChanged ->
                playbackController.setSubtitleSyncOffsetMs(event.offsetMs)
            is PlayerUiEvent.OnSetSubtitleFontSize -> viewModelScope.launch {
                updateSubtitleStylePreferences { it.copy(fontSizeSp = event.fontSizeSp) }
            }
            is PlayerUiEvent.OnSetAudioOnlyMode ->
                playbackController.setAudioOnlyMode(event.enabled)
            is PlayerUiEvent.OnSetSleepTimer ->
                playbackController.setSleepTimer(event.durationMs)
            PlayerUiEvent.OnSetAbRepeatA -> playbackController.setAbRepeatPointA()
            PlayerUiEvent.OnSetAbRepeatB -> playbackController.setAbRepeatPointB()
            PlayerUiEvent.OnClearAbRepeat -> playbackController.clearAbRepeat()
            else -> Unit
        }
        resetAutoHideIfVisible()
    }

    private fun handleGestureEvent(event: PlayerUiEvent) {
        when (event) {
            is PlayerUiEvent.OnGestureSeekPreview -> {
                showHud(PlayerHudFeedback.SeekPreview(event.previewMs, event.deltaMs), autoClear = false)
            }
            is PlayerUiEvent.OnGestureSeekCommit -> {
                playbackController.seekTo(event.targetMs)
                clearHud()
            }
            is PlayerUiEvent.OnDoubleTapSeek -> {
                val stepMs = uiState.value.playerPreferences.seekStepSeconds * MILLIS_PER_SECOND
                val delta = if (event.forward) stepMs else -stepMs
                playbackController.seekBy(delta)
                val previewPos = (playbackController.state.value.positionMs + delta).coerceAtLeast(0L)
                showHud(PlayerHudFeedback.SeekPreview(previewPos, delta), autoClear = true)
            }
            is PlayerUiEvent.OnShowBrightnessHud ->
                showHud(PlayerHudFeedback.Brightness(event.fraction), autoClear = true)
            is PlayerUiEvent.OnShowVolumeHud ->
                showHud(PlayerHudFeedback.Volume(event.fraction), autoClear = true)
            PlayerUiEvent.OnStartSpeedBoost -> startSpeedBoost()
            PlayerUiEvent.OnEndSpeedBoost -> endSpeedBoost()
            else -> Unit
        }
    }

    fun onPlayerSurfaceLeft() {
        persistProgressSnapshot(playbackController.state.value, recordHistory = false)
        videoSurfaceBinder.onPlayerSurfaceLeft()
    }

    private fun selectDecoderMode(mode: DecoderMode) {
        viewModelScope.launch {
            updatePlayerPreferences { it.copy(decoderMode = mode) }
        }
        showHud(PlayerHudFeedback.Message("Decoder: ${mode.displayName} (next session)"), autoClear = true)
        resetAutoHideIfVisible()
    }

    private fun toggleNightMode() {
        val next = !uiState.value.visualEnhancer.nightModeEnabled
        viewModelScope.launch {
            updateVisualEnhancerPreferences { it.copy(nightModeEnabled = next) }
        }
        showHud(PlayerHudFeedback.Message(if (next) "Night mode on" else "Night mode off"), autoClear = true)
        resetAutoHideIfVisible()
    }

    private fun toggleMirror() {
        val next = !uiState.value.visualEnhancer.mirrorHorizontal
        viewModelScope.launch {
            updateVisualEnhancerPreferences { it.copy(mirrorHorizontal = next) }
        }
        showHud(PlayerHudFeedback.Message(if (next) "Mirror flipped" else "Mirror normal"), autoClear = true)
        resetAutoHideIfVisible()
    }

    private fun toggleMute() {
        playbackController.toggleMute()
        val nowMuted = playbackController.state.value.isMuted
        showHud(PlayerHudFeedback.Message(if (nowMuted) "Muted" else "Unmuted"), autoClear = true)
        resetAutoHideIfVisible()
    }

    private fun requestScreenshot() {
        interactionState.update { it.copy(captureTrigger = it.captureTrigger + 1) }
        resetAutoHideIfVisible()
    }

    private fun handleScreenshotResult(saved: Boolean) {
        val text = if (saved) "Screenshot saved to Pictures/ZYRO" else "Unable to capture frame"
        showHud(PlayerHudFeedback.Message(text), autoClear = true)
    }

    private fun startSpeedBoost() {
        if (speedBeforeBoost != null) return
        val boostSpeed = uiState.value.gesturePreferences.longPressBoostSpeed
        speedBeforeBoost = playbackController.state.value.playbackSpeed
        playbackController.setPlaybackSpeed(boostSpeed)
        showHud(PlayerHudFeedback.SpeedBoost(boostSpeed), autoClear = false)
    }

    private fun endSpeedBoost() {
        val original = speedBeforeBoost ?: return
        speedBeforeBoost = null
        playbackController.setPlaybackSpeed(original)
        clearHud()
    }

    private fun toggleControls() {
        val nextVisible = !interactionState.value.areControlsVisible
        interactionState.update { it.copy(areControlsVisible = nextVisible) }
        if (nextVisible) resetAutoHideIfVisible() else cancelAutoHide()
    }

    private fun toggleLock() {
        val nextLocked = !interactionState.value.isLocked
        interactionState.update {
            it.copy(
                isLocked = nextLocked,
                areControlsVisible = !nextLocked,
                activeSheet = PlayerSheet.NONE,
            )
        }
        val label = if (nextLocked) "Screen locked" else "Screen unlocked"
        showHud(PlayerHudFeedback.Message(label), autoClear = true)
    }

    private fun selectAspectRatio(mode: VideoAspectRatioMode) {
        interactionState.update {
            it.copy(
                aspectRatioMode = mode,
                zoomScale = MIN_ZOOM_SCALE,
                activeSheet = PlayerSheet.NONE,
            )
        }
        showHud(PlayerHudFeedback.Message("Aspect: ${mode.name}"), autoClear = true)
    }

    private fun cycleAspectRatio() {
        val entries = VideoAspectRatioMode.entries
        val current = uiState.value.aspectRatioMode
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        selectAspectRatio(next)
    }

    private fun updateZoomScale(scale: Float) {
        val clamped = scale.coerceIn(MIN_ZOOM_SCALE, MAX_ZOOM_SCALE)
        interactionState.update { it.copy(zoomScale = clamped) }
    }

    private fun startScrubbing(positionMs: Long) {
        cancelAutoHide()
        interactionState.update {
            it.copy(
                isScrubbing = true,
                scrubPositionMs = positionMs,
                areControlsVisible = true,
            )
        }
    }

    private fun commitScrub() {
        val targetPosition = interactionState.value.scrubPositionMs
        interactionState.update { it.copy(isScrubbing = false) }
        playbackController.seekTo(targetPosition)
        resetAutoHideIfVisible()
    }

    private fun openSheet(sheet: PlayerSheet) {
        cancelAutoHide()
        interactionState.update {
            it.copy(activeSheet = sheet, areControlsVisible = true)
        }
    }

    private fun dismissSheet() {
        interactionState.update { it.copy(activeSheet = PlayerSheet.NONE) }
        resetAutoHideIfVisible()
    }

    private fun showHud(feedback: PlayerHudFeedback, autoClear: Boolean) {
        hudClearJob?.cancel()
        interactionState.update { it.copy(hudFeedback = feedback) }
        if (autoClear) {
            hudClearJob = viewModelScope.launch {
                delay(HUD_AUTO_HIDE_MS)
                interactionState.update { it.copy(hudFeedback = null) }
            }
        }
    }

    private fun clearHud() {
        hudClearJob?.cancel()
        hudClearJob = null
        interactionState.update { it.copy(hudFeedback = null) }
    }

    private fun startProgressSaver() {
        if (progressSaverJob?.isActive == true) return
        progressSaverJob = viewModelScope.launch {
            while (isActive) {
                delay(PROGRESS_SAVE_INTERVAL_MS)
                val state = playbackController.state.value
                if (!state.isPlaying) break
                persistProgressSnapshot(state, recordHistory = false)
            }
        }
    }

    private fun stopProgressSaver() {
        progressSaverJob?.cancel()
        progressSaverJob = null
    }

    private fun persistProgressSnapshot(state: PlaybackState, recordHistory: Boolean) {
        val item = state.currentItem ?: return
        viewModelScope.launch {
            savePlaybackProgress(
                mediaId = item.id,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                recordHistory = recordHistory,
            )
        }
    }

    private fun canAutoHideControls(isPlaying: Boolean): Boolean {
        val current = interactionState.value
        val controlsAreFree = current.areControlsVisible && !current.isScrubbing && !current.isLocked
        return isPlaying && controlsAreFree && current.activeSheet == PlayerSheet.NONE
    }

    private fun resetAutoHideIfVisible() {
        if (canAutoHideControls(isPlaying = playbackController.state.value.isPlaying)) {
            scheduleAutoHide()
        } else {
            cancelAutoHide()
        }
    }

    private fun scheduleAutoHide() {
        autoHideJob?.cancel()
        autoHideJob = viewModelScope.launch {
            delay(CONTROLS_AUTO_HIDE_MS)
            interactionState.update { it.copy(areControlsVisible = false) }
        }
    }

    private fun cancelAutoHide() {
        autoHideJob?.cancel()
        autoHideJob = null
    }

    private data class PlayerInteractionState(
        val areControlsVisible: Boolean = true,
        val isScrubbing: Boolean = false,
        val scrubPositionMs: Long = 0L,
        val isLocked: Boolean = false,
        val aspectRatioMode: VideoAspectRatioMode? = null,
        val zoomScale: Float = 1f,
        val activeSheet: PlayerSheet = PlayerSheet.NONE,
        val hudFeedback: PlayerHudFeedback? = null,
        val captureTrigger: Int = 0,
    )
}
