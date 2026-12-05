package com.zyro.playback.session

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.zyro.core.model.DecoderMode
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import dagger.hilt.android.AndroidEntryPoint
import io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

private const val MIN_BUFFER_MS = 15_000
private const val MAX_BUFFER_MS = 50_000
private const val BUFFER_FOR_PLAYBACK_MS = 500
private const val BUFFER_AFTER_REBUFFER_MS = 1_000
private const val PLAYBACK_NOTIFICATION_CHANNEL_ID = "zyro_playback_channel"

/**
 * Background-capable Media3 [MediaSessionService] owning the high-performance all-format [ExoPlayer],
 * supporting live decoder hot-swapping and automatic FFmpeg fallback for MKV/HEVC/AC3/DTS streams.
 */
@AndroidEntryPoint
class ZyroPlaybackService : MediaSessionService() {

    @Inject
    lateinit var pendingIntentProvider: SessionActivityPendingIntentProvider

    @Inject
    lateinit var audioEffectsEngine: ZyroAudioEffectsEngine

    @Inject
    lateinit var observeAppSettings: ObserveAppSettingsUseCase

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaSession: MediaSession? = null
    private var activeDecoderMode: DecoderMode = DecoderMode.AUTO
    private val softwareFallbackTriedIds = mutableSetOf<String>()

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        activeDecoderMode = runCatching {
            runBlocking { observeAppSettings().first().player.decoderMode }
        }.getOrDefault(DecoderMode.AUTO)

        val player = createExoPlayer(activeDecoderMode)
        audioEffectsEngine.onAudioSessionIdChanged(player.audioSessionId)

        serviceScope.launch {
            observeAppSettings()
                .map { it.equalizer }
                .distinctUntilChanged()
                .collect { eqPrefs ->
                    audioEffectsEngine.applyPreferences(eqPrefs)
                }
        }

        serviceScope.launch {
            observeAppSettings()
                .map { it.player.decoderMode }
                .distinctUntilChanged()
                .collect { nextMode ->
                    if (nextMode != activeDecoderMode && mediaSession != null) {
                        swapPlayer(nextMode = nextMode, forcePlay = false)
                    }
                }
        }

        val notificationProvider = DefaultMediaNotificationProvider.Builder(this)
            .setChannelId(PLAYBACK_NOTIFICATION_CHANNEL_ID)
            .setChannelName(R.string.zyro_playback_notification_channel_name)
            .build()
            .apply {
                setSmallIcon(R.drawable.ic_zyro_notification)
            }
        setMediaNotificationProvider(notificationProvider)

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(pendingIntentProvider.createPlayerPendingIntent())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        val isActivelyPlaying = player != null &&
            player.playWhenReady &&
            player.mediaItemCount > 0 &&
            player.playbackState != Player.STATE_ENDED

        if (!isActivelyPlaying) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        audioEffectsEngine.release()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    @OptIn(UnstableApi::class)
    private fun createExoPlayer(decoderMode: DecoderMode): ExoPlayer {
        val extensionMode = when (decoderMode) {
            DecoderMode.AUTO -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
            DecoderMode.HARDWARE_ONLY -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF
            DecoderMode.SOFTWARE -> DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
        }

        val renderersFactory = NextRenderersFactory(this)
            .setEnableDecoderFallback(true)
            .setExtensionRendererMode(extensionMode)

        val extractorsFactory = DefaultExtractorsFactory()
            .setConstantBitrateSeekingEnabled(true)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                MIN_BUFFER_MS,
                MAX_BUFFER_MS,
                BUFFER_FOR_PLAYBACK_MS,
                BUFFER_AFTER_REBUFFER_MS,
            )
            .build()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()

        return ExoPlayer.Builder(this)
            .setRenderersFactory(renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(this, extractorsFactory))
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()
            .apply {
                setSeekParameters(SeekParameters.CLOSEST_SYNC)
                addListener(createPlayerListener(decoderMode))
            }
    }

    @OptIn(UnstableApi::class)
    private fun createPlayerListener(decoderMode: DecoderMode): Player.Listener =
        object : Player.Listener {
            @OptIn(UnstableApi::class)
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioEffectsEngine.onAudioSessionIdChanged(audioSessionId)
            }

            override fun onPlayerError(error: PlaybackException) {
                if (decoderMode == DecoderMode.SOFTWARE || !isDecoderFailure(error.errorCode)) {
                    return
                }
                val currentPlayer = mediaSession?.player ?: return
                val mediaKey = currentPlayer.currentMediaItem?.mediaId ?: "__none__"
                if (softwareFallbackTriedIds.add(mediaKey)) {
                    swapPlayer(nextMode = DecoderMode.SOFTWARE, forcePlay = true)
                }
            }
        }

    @OptIn(UnstableApi::class)
    private fun swapPlayer(nextMode: DecoderMode, forcePlay: Boolean) {
        val session = mediaSession ?: return
        val oldPlayer = session.player
        val itemCount = oldPlayer.mediaItemCount
        val items = List(itemCount) { index -> oldPlayer.getMediaItemAt(index) }
        val currentIndex = oldPlayer.currentMediaItemIndex
        val positionMs = oldPlayer.currentPosition.coerceAtLeast(0L)
        val shouldPlay = forcePlay || oldPlayer.playWhenReady
        val params = oldPlayer.playbackParameters
        val repeatMode = oldPlayer.repeatMode
        val shuffleEnabled = oldPlayer.shuffleModeEnabled
        val volume = oldPlayer.volume

        activeDecoderMode = nextMode
        val newPlayer = createExoPlayer(nextMode).apply {
            this.playbackParameters = params
            this.repeatMode = repeatMode
            this.shuffleModeEnabled = shuffleEnabled
            this.volume = volume
            if (items.isNotEmpty()) {
                val safeIndex = if (currentIndex in items.indices) currentIndex else 0
                setMediaItems(items, safeIndex, positionMs)
                prepare()
                playWhenReady = shouldPlay
            }
        }

        session.player = newPlayer
        audioEffectsEngine.onAudioSessionIdChanged(newPlayer.audioSessionId)
        oldPlayer.release()
    }
}

private fun isDecoderFailure(errorCode: Int): Boolean = when (errorCode) {
    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FAILED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
    PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED,
    -> true
    else -> false
}
