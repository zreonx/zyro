package com.zyro.playback.implementation

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.view.SurfaceView
import android.view.TextureView
import androidx.annotation.OptIn
import androidx.core.content.ContextCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.zyro.core.common.coroutines.ApplicationScope
import com.zyro.core.common.coroutines.Dispatcher
import com.zyro.core.common.coroutines.ZyroDispatchers
import com.zyro.core.common.playback.VideoSurfaceBinder
import com.zyro.playback.api.AbRepeatRange
import com.zyro.playback.api.EngineLifecycle
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackError
import com.zyro.playback.api.PlaybackErrorCode
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.PlaybackSignalSnapshot
import com.zyro.playback.api.PlaybackSpeeds
import com.zyro.playback.api.PlaybackState
import com.zyro.playback.api.PlaybackStateMachine
import com.zyro.playback.api.PlaybackStatus
import com.zyro.playback.api.RepeatMode
import com.zyro.playback.api.VideoDimensions
import com.zyro.playback.session.ZyroPlaybackService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import javax.inject.Inject
import javax.inject.Singleton

private const val POSITION_TICK_MS = 250L
private const val SLEEP_TICK_MS = 1_000L
private const val DEFAULT_SEEK_MIN_MS = 0L

/**
 * Media3 [MediaController]-backed implementation of [PlaybackController] and [VideoSurfaceBinder].
 */
@Singleton
@Suppress("TooManyFunctions")
class Media3PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    @ApplicationScope private val applicationScope: CoroutineScope,
    @Dispatcher(ZyroDispatchers.MAIN) private val mainDispatcher: CoroutineDispatcher,
) : PlaybackController, VideoSurfaceBinder {

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var isConnecting = false
    private var isReleased = false
    private var hasStartedPlayback = false
    private var currentError: PlaybackError? = null
    private var surfaceRef: WeakReference<SurfaceView>? = null
    private var textureRef: WeakReference<TextureView>? = null
    private var tickerJob: Job? = null
    private var sleepTimerJob: Job? = null
    private val pendingActions = mutableListOf<(MediaController) -> Unit>()

    private val playerListener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            if (player.isPlaying) {
                hasStartedPlayback = true
                currentError = null
            }
            syncStateFromPlayer(player)
        }

        override fun onTracksChanged(tracks: Tracks) {
            _state.update { current ->
                current.copy(
                    audioTracks = Media3TrackMapper.mapAudioTracks(tracks),
                    subtitleTracks = Media3TrackMapper.mapSubtitleTracks(tracks),
                )
            }
        }

        @OptIn(UnstableApi::class)
        override fun onCues(cueGroup: CueGroup) {
            val cues = cueGroup.cues.mapNotNull { cue ->
                cue.text?.toString()?.takeIf { it.isNotBlank() }
            }
            _state.update { it.copy(activeSubtitleCues = cues) }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            _state.update { current ->
                current.copy(
                    videoDimensions = VideoDimensions(
                        width = videoSize.width,
                        height = videoSize.height,
                        pixelWidthHeightRatio = videoSize.pixelWidthHeightRatio,
                    ),
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            currentError = Media3ErrorMapper.map(error)
            mediaController?.let(::syncStateFromPlayer)
        }
    }

    override fun connect() {
        applicationScope.launch(mainDispatcher) {
            connectOnMain()
        }
    }

    override fun setQueue(
        items: List<PlaybackMediaItem>,
        startIndex: Int,
        startPositionMs: Long,
        autoPlay: Boolean,
    ) {
        if (items.isEmpty()) {
            clearQueue()
            return
        }
        val safeIndex = startIndex.coerceIn(0, items.lastIndex)
        val safePosition = startPositionMs.coerceAtLeast(DEFAULT_SEEK_MIN_MS)

        executeOnController { controller ->
            hasStartedPlayback = autoPlay
            currentError = null
            val mediaItems = items.map(Media3MediaItemMapper::toMedia3Item)
            _state.update { current ->
                current.copy(
                    status = PlaybackStatus.LOADING,
                    queue = items,
                    currentIndex = safeIndex,
                    positionMs = safePosition,
                    activeSubtitleCues = emptyList(),
                    abRepeat = AbRepeatRange(),
                    error = null,
                )
            }
            controller.setMediaItems(mediaItems, safeIndex, safePosition)
            controller.prepare()
            controller.playWhenReady = autoPlay
            syncStateFromPlayer(controller)
        }
    }

    override fun addToQueue(item: PlaybackMediaItem) {
        executeOnController { controller ->
            controller.addMediaItem(Media3MediaItemMapper.toMedia3Item(item))
            if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                controller.prepare()
            }
            syncStateFromPlayer(controller)
        }
    }

    override fun removeFromQueue(index: Int) {
        executeOnController { controller ->
            if (index in 0 until controller.mediaItemCount) {
                controller.removeMediaItem(index)
                syncStateFromPlayer(controller)
            }
        }
    }

    override fun clearQueue() {
        executeOnController { controller ->
            hasStartedPlayback = false
            currentError = null
            controller.clearMediaItems()
            controller.stop()
            _state.update {
                it.copy(
                    activeSubtitleCues = emptyList(),
                    abRepeat = AbRepeatRange(),
                )
            }
            syncStateFromPlayer(controller)
        }
    }

    override fun play() {
        executeOnController { controller ->
            currentError = null
            if (controller.playbackState == Player.STATE_ENDED) {
                controller.seekTo(DEFAULT_SEEK_MIN_MS)
            } else if (controller.playbackState == Player.STATE_IDLE && controller.mediaItemCount > 0) {
                controller.prepare()
            }
            controller.play()
            syncStateFromPlayer(controller)
        }
    }

    override fun pause() {
        executeOnController { controller ->
            controller.pause()
            syncStateFromPlayer(controller)
        }
    }

    override fun togglePlayPause() {
        if (_state.value.isPlaying) {
            pause()
        } else {
            play()
        }
    }

    override fun seekTo(positionMs: Long) {
        executeOnController { controller ->
            seekControllerTo(controller, positionMs)
        }
    }

    override fun seekBy(deltaMs: Long) {
        executeOnController { controller ->
            val currentPos = controller.currentPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
            seekControllerTo(controller, currentPos + deltaMs)
        }
    }

    private fun seekControllerTo(controller: MediaController, positionMs: Long) {
        val duration = controller.duration.takeIf { it > 0L && it != C.TIME_UNSET }
        val target = if (duration != null) {
            positionMs.coerceIn(DEFAULT_SEEK_MIN_MS, duration)
        } else {
            positionMs.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
        }
        controller.seekTo(target)
        _state.update { it.copy(positionMs = target) }
    }

    override fun skipToNext() {
        executeOnController { controller ->
            if (controller.hasNextMediaItem()) {
                _state.update { it.copy(abRepeat = AbRepeatRange(), activeSubtitleCues = emptyList()) }
                controller.seekToNextMediaItem()
                syncStateFromPlayer(controller)
            }
        }
    }

    override fun skipToPrevious() {
        executeOnController { controller ->
            if (controller.hasPreviousMediaItem()) {
                _state.update { it.copy(abRepeat = AbRepeatRange(), activeSubtitleCues = emptyList()) }
                controller.seekToPreviousMediaItem()
                syncStateFromPlayer(controller)
            }
        }
    }

    override fun skipToIndex(index: Int) {
        executeOnController { controller ->
            if (index in 0 until controller.mediaItemCount) {
                hasStartedPlayback = true
                currentError = null
                _state.update { it.copy(abRepeat = AbRepeatRange(), activeSubtitleCues = emptyList()) }
                controller.seekToDefaultPosition(index)
                controller.prepare()
                controller.play()
                syncStateFromPlayer(controller)
            }
        }
    }

    override fun setPlaybackSpeed(speed: Float) {
        val clamped = PlaybackSpeeds.clamp(speed)
        executeOnController { controller ->
            controller.setPlaybackSpeed(clamped)
            _state.update { it.copy(playbackSpeed = clamped) }
        }
    }

    override fun setRepeatMode(mode: RepeatMode) {
        executeOnController { controller ->
            controller.repeatMode = Media3MediaItemMapper.toMedia3RepeatMode(mode)
            _state.update { it.copy(repeatMode = mode) }
        }
    }

    override fun cycleRepeatMode() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.OFF
        }
        setRepeatMode(next)
    }

    override fun setBackgroundPlaybackEnabled(enabled: Boolean) {
        _state.update { it.copy(isBackgroundPlaybackEnabled = enabled) }
    }

    override fun selectAudioTrack(groupIndex: Int, trackIndex: Int) {
        selectTrackFromGroup(
            trackType = C.TRACK_TYPE_AUDIO,
            groupIndex = groupIndex,
            trackIndex = trackIndex,
        )
    }

    override fun selectSubtitleTrack(groupIndex: Int, trackIndex: Int) {
        _state.update { it.copy(subtitlesEnabled = true) }
        selectTrackFromGroup(
            trackType = C.TRACK_TYPE_TEXT,
            groupIndex = groupIndex,
            trackIndex = trackIndex,
        )
    }

    override fun setSubtitlesEnabled(enabled: Boolean) {
        executeOnController { controller ->
            val updatedParams = controller.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enabled)
                .build()
            controller.trackSelectionParameters = updatedParams
            _state.update {
                it.copy(
                    subtitlesEnabled = enabled,
                    activeSubtitleCues = if (enabled) it.activeSubtitleCues else emptyList(),
                )
            }
        }
    }

    override fun attachExternalSubtitle(uri: String, mimeType: String?, label: String) {
        executeOnController { controller ->
            val currentIndex = controller.currentMediaItemIndex
            if (currentIndex !in 0 until controller.mediaItemCount) return@executeOnController
            val currentItem = controller.getMediaItemAt(currentIndex)
            val resolvedMime = Media3TrackMapper.resolveSubtitleMimeType(label, mimeType)
            val subtitleConfig = MediaItem.SubtitleConfiguration.Builder(Uri.parse(uri))
                .setId("ext_${uri.hashCode()}")
                .setMimeType(resolvedMime)
                .setLabel(label)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()

            val existingConfigs = currentItem.localConfiguration?.subtitleConfigurations.orEmpty()
            val updatedItem = currentItem.buildUpon()
                .setSubtitleConfigurations(existingConfigs + subtitleConfig)
                .build()

            val resumePosition = controller.currentPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
            val wasPlaying = controller.playWhenReady
            controller.replaceMediaItem(currentIndex, updatedItem)
            controller.seekTo(currentIndex, resumePosition)
            controller.prepare()
            controller.playWhenReady = wasPlaying
            setSubtitlesEnabled(true)
        }
    }

    override fun setSubtitleSyncOffsetMs(offsetMs: Long) {
        _state.update { it.copy(subtitleSyncOffsetMs = offsetMs) }
    }

    override fun setAudioOnlyMode(enabled: Boolean) {
        executeOnController { controller ->
            val updatedParams = controller.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO, enabled)
                .build()
            controller.trackSelectionParameters = updatedParams
            _state.update { it.copy(isAudioOnlyMode = enabled) }
        }
    }

    override fun setMuted(muted: Boolean) {
        executeOnController { controller ->
            controller.volume = if (muted) 0f else 1f
            _state.update { it.copy(isMuted = muted) }
        }
    }

    override fun toggleMute() {
        setMuted(!_state.value.isMuted)
    }

    override fun setSleepTimer(durationMs: Long?) {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        if (durationMs == null || durationMs <= 0L) {
            _state.update { it.copy(sleepTimerRemainingMs = null) }
            return
        }
        _state.update { it.copy(sleepTimerRemainingMs = durationMs) }
        sleepTimerJob = applicationScope.launch(mainDispatcher) {
            var remaining: Long = durationMs
            while (isActive && remaining > 0L) {
                delay(SLEEP_TICK_MS)
                remaining = (remaining - SLEEP_TICK_MS).coerceAtLeast(0L)
                _state.update { it.copy(sleepTimerRemainingMs = remaining) }
            }
            if (remaining <= 0L) {
                _state.update { it.copy(sleepTimerRemainingMs = null) }
                pause()
            }
        }
    }

    override fun setAbRepeatPointA() {
        val pos = _state.value.positionMs
        _state.update { current ->
            val existingB = current.abRepeat.pointBMs
            val clearedB = if (existingB != null && existingB <= pos) null else existingB
            current.copy(abRepeat = AbRepeatRange(pointAMs = pos, pointBMs = clearedB))
        }
    }

    override fun setAbRepeatPointB() {
        val pos = _state.value.positionMs
        _state.update { current ->
            val pointA = current.abRepeat.pointAMs ?: 0L
            if (pos > pointA) {
                current.copy(abRepeat = AbRepeatRange(pointAMs = pointA, pointBMs = pos))
            } else {
                current
            }
        }
    }

    override fun clearAbRepeat() {
        _state.update { it.copy(abRepeat = AbRepeatRange()) }
    }

    override fun clearError() {
        currentError = null
        mediaController?.let(::syncStateFromPlayer) ?: _state.update { it.copy(error = null) }
    }

    override fun retry() {
        executeOnController { controller ->
            currentError = null
            if (controller.mediaItemCount > 0) {
                controller.prepare()
                controller.play()
            }
            syncStateFromPlayer(controller)
        }
    }

    override fun release() {
        applicationScope.launch(mainDispatcher) {
            isReleased = true
            isConnecting = false
            hasStartedPlayback = false
            currentError = null
            pendingActions.clear()
            sleepTimerJob?.cancel()
            sleepTimerJob = null
            stopPositionTicker()
            detachActiveSurface()
            mediaController?.removeListener(playerListener)
            mediaController = null
            controllerFuture?.let(MediaController::releaseFuture)
            controllerFuture = null
            _state.value = PlaybackState(status = PlaybackStatus.RELEASED)
        }
    }

    override fun attach(surfaceView: SurfaceView) {
        applicationScope.launch(mainDispatcher) {
            textureRef = null
            surfaceRef = WeakReference(surfaceView)
            val controller = mediaController ?: return@launch
            if (controller.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                controller.setVideoSurfaceView(surfaceView)
            }
        }
    }

    override fun detach(surfaceView: SurfaceView) {
        applicationScope.launch(mainDispatcher) {
            if (surfaceRef?.get() === surfaceView) {
                surfaceRef = null
            }
            val controller = mediaController ?: return@launch
            if (controller.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                controller.clearVideoSurfaceView(surfaceView)
            }
        }
    }

    override fun attachTexture(textureView: TextureView) {
        applicationScope.launch(mainDispatcher) {
            surfaceRef = null
            textureRef = WeakReference(textureView)
            val controller = mediaController ?: return@launch
            if (controller.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                controller.setVideoTextureView(textureView)
            }
        }
    }

    override fun detachTexture(textureView: TextureView) {
        applicationScope.launch(mainDispatcher) {
            if (textureRef?.get() === textureView) {
                textureRef = null
            }
            val controller = mediaController ?: return@launch
            if (controller.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                controller.clearVideoTextureView(textureView)
            }
        }
    }

    override fun onPlayerSurfaceLeft() {
        applicationScope.launch(mainDispatcher) {
            detachActiveSurface()
            if (!_state.value.isBackgroundPlaybackEnabled) {
                mediaController?.pause()
                mediaController?.let(::syncStateFromPlayer)
            }
        }
    }

    private fun selectTrackFromGroup(
        trackType: Int,
        groupIndex: Int,
        trackIndex: Int,
    ) {
        executeOnController { controller ->
            val group = controller.currentTracks.groups.getOrNull(groupIndex)
                ?: return@executeOnController
            if (group.type != trackType || trackIndex !in 0 until group.length) {
                return@executeOnController
            }
            val updatedParams = controller.trackSelectionParameters
                .buildUpon()
                .setTrackTypeDisabled(trackType, false)
                .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, trackIndex))
                .build()
            controller.trackSelectionParameters = updatedParams
        }
    }

    private fun detachActiveSurface() {
        val activeSurface = surfaceRef?.get()
        val activeTexture = textureRef?.get()
        surfaceRef = null
        textureRef = null
        val controller = mediaController ?: return
        if (!controller.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) return
        if (activeSurface != null) {
            controller.clearVideoSurfaceView(activeSurface)
        }
        if (activeTexture != null) {
            controller.clearVideoTextureView(activeTexture)
        }
    }

    private fun executeOnController(action: (MediaController) -> Unit) {
        applicationScope.launch(mainDispatcher) {
            if (isReleased) {
                isReleased = false
            }
            val controller = mediaController
            if (controller != null) {
                action(controller)
            } else {
                pendingActions += action
                connectOnMain()
            }
        }
    }

    private fun connectOnMain() {
        if (mediaController != null || isConnecting) return
        isReleased = false
        isConnecting = true
        _state.update { it.copy(status = PlaybackStatus.INITIALIZING, error = null) }

        val sessionToken = SessionToken(
            context,
            ComponentName(context, ZyroPlaybackService::class.java),
        )
        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener(
            {
                isConnecting = false
                runCatching { future.get() }
                    .onSuccess { connectedController ->
                        if (isReleased) {
                            MediaController.releaseFuture(future)
                            return@onSuccess
                        }
                        mediaController = connectedController
                        connectedController.addListener(playerListener)
                        surfaceRef?.get()?.let { surface ->
                            if (connectedController.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                                connectedController.setVideoSurfaceView(surface)
                            }
                        } ?: textureRef?.get()?.let { texture ->
                            if (connectedController.isCommandAvailable(Player.COMMAND_SET_VIDEO_SURFACE)) {
                                connectedController.setVideoTextureView(texture)
                            }
                        }
                        val queued = pendingActions.toList()
                        pendingActions.clear()
                        queued.forEach { it(connectedController) }
                        syncStateFromPlayer(connectedController)
                    }
                    .onFailure {
                        pendingActions.clear()
                        currentError = PlaybackError(
                            code = PlaybackErrorCode.PLAYBACK_INIT_FAILED,
                            userMessage = "Unable to connect to the playback service.",
                            diagnosticDetail = "MediaController connection failed",
                        )
                        _state.update { current ->
                            current.copy(
                                status = PlaybackStatus.ERROR,
                                error = currentError,
                            )
                        }
                    }
            },
            ContextCompat.getMainExecutor(context),
        )
    }

    private fun syncStateFromPlayer(player: Player) {
        val existingQueue = _state.value.queue
        val resolvedQueue = List(player.mediaItemCount) { index ->
            val mediaItem = player.getMediaItemAt(index)
            val existing = existingQueue.getOrNull(index)
            if (existing != null && existing.id == mediaItem.mediaId) {
                existing
            } else {
                Media3MediaItemMapper.toPlaybackItem(mediaItem)
            }
        }

        val currentIndex = if (resolvedQueue.isEmpty()) {
            -1
        } else {
            player.currentMediaItemIndex.coerceIn(0, resolvedQueue.lastIndex)
        }

        val engineLifecycle = when (player.playbackState) {
            Player.STATE_BUFFERING -> EngineLifecycle.BUFFERING
            Player.STATE_READY -> EngineLifecycle.READY
            Player.STATE_ENDED -> EngineLifecycle.ENDED
            else -> EngineLifecycle.IDLE
        }

        val resolvedStatus = PlaybackStateMachine.resolveStatus(
            PlaybackSignalSnapshot(
                isReleased = isReleased,
                hasError = currentError != null,
                isInitializing = isConnecting && mediaController == null,
                hasMedia = resolvedQueue.isNotEmpty(),
                engineLifecycle = engineLifecycle,
                isPlaying = player.isPlaying,
                playWhenReady = player.playWhenReady,
                hasStartedPlayback = hasStartedPlayback,
            ),
        )

        val rawDuration = player.duration
        val durationMs = if (rawDuration > 0L && rawDuration != C.TIME_UNSET) {
            rawDuration
        } else {
            resolvedQueue.getOrNull(currentIndex)?.durationMs ?: 0L
        }

        val positionMs = player.currentPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
        val bufferedMs = player.bufferedPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)

        _state.update { current ->
            current.copy(
                status = resolvedStatus,
                queue = resolvedQueue,
                currentIndex = currentIndex,
                positionMs = positionMs,
                bufferedPositionMs = bufferedMs,
                durationMs = durationMs,
                playbackSpeed = player.playbackParameters.speed,
                repeatMode = Media3MediaItemMapper.toDomainRepeatMode(player.repeatMode),
                audioTracks = Media3TrackMapper.mapAudioTracks(player.currentTracks),
                subtitleTracks = Media3TrackMapper.mapSubtitleTracks(player.currentTracks),
                error = currentError,
            )
        }

        if (resolvedStatus == PlaybackStatus.PLAYING) {
            startPositionTicker()
        } else {
            stopPositionTicker()
        }
    }

    private fun startPositionTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = applicationScope.launch(mainDispatcher) {
            while (isActive) {
                val controller = mediaController?.takeIf { it.isPlaying } ?: break
                val position = controller.currentPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
                val buffered = controller.bufferedPosition.coerceAtLeast(DEFAULT_SEEK_MIN_MS)
                val ab = _state.value.abRepeat
                if (ab.isActive) {
                    val pointA = ab.pointAMs ?: 0L
                    val pointB = ab.pointBMs ?: Long.MAX_VALUE
                    if (position >= pointB) {
                        controller.seekTo(pointA)
                    }
                }
                _state.update { current ->
                    current.copy(
                        positionMs = position,
                        bufferedPositionMs = buffered,
                    )
                }
                delay(POSITION_TICK_MS)
            }
        }
    }

    private fun stopPositionTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }
}
