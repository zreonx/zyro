package com.zyro

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.ThemeMode
import com.zyro.ui.ZyroApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()
    private var shouldOpenPlayer by mutableStateOf(false)
    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val darkTheme = shouldUseDarkTheme(uiState)

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        Color.TRANSPARENT,
                        Color.TRANSPARENT,
                    ) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        LIGHT_SCRIM,
                        DARK_SCRIM,
                    ) { darkTheme },
                )
                onDispose {}
            }

            ZyroTheme(
                darkTheme = darkTheme,
                dynamicColor = false,
                languageCode = resolveLanguageCode(uiState),
            ) {
                ZyroApp(
                    playbackStateFlow = viewModel.playbackState,
                    thumbnailLoader = viewModel.thumbnailLoader,
                    onTogglePlayPause = viewModel::toggleMiniPlayback,
                    onSkipNext = viewModel::skipNextMiniPlayback,
                    shouldOpenPlayer = shouldOpenPlayer,
                    onPlayerOpened = { shouldOpenPlayer = false },
                    isInPipMode = isInPipMode,
                    onEnterPip = ::enterPipMode,
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    private fun enterPipMode() {
        val dims = viewModel.playbackState.value.videoDimensions
        val aspect = if (dims.width > 0 && dims.height > 0) {
            Rational(dims.width, dims.height)
        } else {
            Rational(DEFAULT_PIP_WIDTH, DEFAULT_PIP_HEIGHT)
        }
        val params = PictureInPictureParams.Builder()
            .setAspectRatio(aspect)
            .build()
        enterPictureInPictureMode(params)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.getBooleanExtra(EXTRA_OPEN_PLAYER, false)) {
            shouldOpenPlayer = true
            return
        }
        if (intent.action == Intent.ACTION_VIEW) {
            val uri = intent.data ?: return
            val title = resolveTitle(uri)
            val mimeType = intent.type ?: runCatching { contentResolver.getType(uri) }.getOrNull()
            viewModel.playExternalMedia(
                uri = uri.toString(),
                title = title,
                mimeType = mimeType,
            )
            shouldOpenPlayer = true
        }
    }

    private fun resolveTitle(uri: Uri): String {
        val queried = runCatching {
            contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    cursor.getString(idx)?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
            }
        }.getOrNull()

        return queried ?: uri.lastPathSegment?.substringAfterLast('/') ?: "Video"
    }

    companion object {
        const val EXTRA_OPEN_PLAYER = "com.zyro.extra.OPEN_PLAYER"
        private const val DEFAULT_PIP_WIDTH = 16
        private const val DEFAULT_PIP_HEIGHT = 9
        private val LIGHT_SCRIM = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
        private val DARK_SCRIM = Color.argb(0x80, 0x1B, 0x1B, 0x1B)
    }
}

@Composable
private fun shouldUseDarkTheme(uiState: MainActivityUiState): Boolean = when (uiState) {
    MainActivityUiState.Loading -> isSystemInDarkTheme()
    is MainActivityUiState.Success -> when (uiState.appearanceConfig.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
}

private fun resolveLanguageCode(uiState: MainActivityUiState): String = when (uiState) {
    MainActivityUiState.Loading -> "system"
    is MainActivityUiState.Success -> uiState.languageCode
}
