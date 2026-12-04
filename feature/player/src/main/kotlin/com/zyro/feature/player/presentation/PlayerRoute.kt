package com.zyro.feature.player.presentation

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.roundToInt

private const val DEFAULT_BRIGHTNESS = 0.5f
private const val MIN_BRIGHTNESS = 0.05f
private const val FALLBACK_MAX_VOLUME = 15
private const val FALLBACK_CUR_VOLUME = 7

@Composable
fun PlayerRoute(
    onBack: () -> Unit,
    isInPipMode: Boolean = false,
    onEnterPip: () -> Unit = {},
    viewModel: PlayerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    var brightnessFraction by remember {
        val initial = activity?.window?.attributes?.screenBrightness
            ?.takeIf { it in 0f..1f } ?: DEFAULT_BRIGHTNESS
        mutableFloatStateOf(initial)
    }
    var volumeFraction by remember {
        val max = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            ?.coerceAtLeast(1) ?: FALLBACK_MAX_VOLUME
        val cur = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: FALLBACK_CUR_VOLUME
        mutableFloatStateOf(cur.toFloat() / max.toFloat())
    }

    val subtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val name = queryFileName(context, uri) ?: uri.lastPathSegment ?: "subtitle.srt"
            val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()
            viewModel.onEvent(
                PlayerUiEvent.OnAttachExternalSubtitle(
                    uri = uri.toString(),
                    mimeType = mime,
                    label = name,
                ),
            )
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (!isInPipMode) {
            viewModel.onPlayerSurfaceLeft()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onPlayerSurfaceLeft()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    PlayerScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onBack = onBack,
        onSurfaceCreated = viewModel.videoSurfaceBinder::attach,
        onSurfaceDisposed = viewModel.videoSurfaceBinder::detach,
        isInPipMode = isInPipMode,
        currentBrightness = brightnessFraction,
        currentVolumeFraction = volumeFraction,
        onBrightnessChange = { fraction ->
            brightnessFraction = fraction
            activity?.window?.let { window ->
                val params = window.attributes
                params.screenBrightness = fraction.coerceIn(MIN_BRIGHTNESS, 1f)
                window.attributes = params
            }
        },
        onVolumeChange = { fraction ->
            volumeFraction = fraction
            audioManager?.let { manager ->
                val max = manager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                val target = (fraction.coerceIn(0f, 1f) * max).roundToInt()
                manager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
            }
        },
        onPickExternalSubtitle = { subtitlePicker.launch(arrayOf("*/*")) },
        onRotateScreen = {
            activity?.let { act ->
                val current = act.requestedOrientation
                act.requestedOrientation = if (current == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                    ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
            }
        },
        onEnterPip = onEnterPip,
    )
}

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

private fun queryFileName(context: Context, uri: android.net.Uri): String? = runCatching {
    context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    )?.use { cursor ->
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
    }
}.getOrNull()
