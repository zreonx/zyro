package com.zyro.feature.player.presentation

import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.Display
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyro.core.common.media.MediaPermissions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private const val DEFAULT_BRIGHTNESS = 0.5f
private const val MIN_BRIGHTNESS = 0.05f
private const val FALLBACK_MAX_VOLUME = 15
private const val FALLBACK_CUR_VOLUME = 7
private const val SCREENSHOT_QUALITY = 95

private object NotificationPromptTracker {
    var prompted: Boolean = false
}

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
    val coroutineScope = rememberCoroutineScope()
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val externalDisplays = remember(context) {
        detectExternalDisplays(context)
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

    NotificationPermissionPromptEffect(context = context)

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
        onTextureCreated = viewModel.videoSurfaceBinder::attachTexture,
        onTextureDisposed = viewModel.videoSurfaceBinder::detachTexture,
        onScreenshotCaptured = { bitmap ->
            if (bitmap == null) {
                viewModel.onEvent(PlayerUiEvent.OnScreenshotResult(false))
            } else {
                coroutineScope.launch {
                    val saved = saveScreenshotToGallery(context, bitmap)
                    viewModel.onEvent(PlayerUiEvent.OnScreenshotResult(saved))
                }
            }
        },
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
        externalDisplays = externalDisplays,
        onOpenSystemCast = { openSystemCastSettings(context) },
    )
}

private fun detectExternalDisplays(context: Context): List<String> = runCatching {
    val manager = context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        ?: return emptyList()
    manager.displays
        .filter { it.displayId != Display.DEFAULT_DISPLAY }
        .map { display -> display.name.ifBlank { "External Display ${display.displayId}" } }
}.getOrDefault(emptyList())

private fun openSystemCastSettings(context: Context) {
    val castIntent = Intent(Settings.ACTION_CAST_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(castIntent) }
        .onFailure {
            val fallback = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(fallback) }
        }
}

private suspend fun saveScreenshotToGallery(
    context: Context,
    bitmap: Bitmap,
): Boolean = withContext(Dispatchers.IO) {
    val resolver = context.contentResolver
    val name = "ZYRO_${System.currentTimeMillis()}.png"
    val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, name)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/ZYRO",
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
    }
    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        ?: return@withContext false
    val saved = runCatching {
        resolver.openOutputStream(uri)?.use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, SCREENSHOT_QUALITY, stream)
        } ?: false
    }.getOrDefault(false)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val clearPending = ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }
        runCatching { resolver.update(uri, clearPending, null, null) }
    }
    saved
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

@Composable
private fun NotificationPermissionPromptEffect(context: Context) {
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ -> }

    LaunchedEffect(Unit) {
        val notificationPermission = MediaPermissions.notificationPermission()
        if (
            notificationPermission != null &&
            !MediaPermissions.hasNotificationPermission(context) &&
            !NotificationPromptTracker.prompted
        ) {
            NotificationPromptTracker.prompted = true
            notificationPermissionLauncher.launch(notificationPermission)
        }
    }
}
