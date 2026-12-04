package com.zyro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.feature.player.presentation.PlayerScreen
import com.zyro.feature.player.presentation.PlayerSheet
import com.zyro.feature.player.presentation.PlayerUiEvent
import com.zyro.feature.player.presentation.PlayerUiState
import com.zyro.playback.api.PlaybackError
import com.zyro.playback.api.PlaybackErrorCode
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.PlaybackState
import com.zyro.playback.api.PlaybackStatus
import org.junit.Rule
import org.junit.Test

class PlayerControlsUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun playPauseSpeedAndQueueSheetsUpdateControls() {
        composeRule.setContent {
            var uiState by remember {
                mutableStateOf(
                    PlayerUiState(
                        playbackState = PlaybackState(
                            status = PlaybackStatus.PAUSED,
                            queue = listOf(
                                PlaybackMediaItem("1", "content://1", "Demo Clip.mp4"),
                                PlaybackMediaItem("2", "content://2", "Second Clip.mp4"),
                            ),
                            currentIndex = 0,
                            durationMs = 120_000L,
                        ),
                        areControlsVisible = true,
                    ),
                )
            }

            ZyroTheme {
                PlayerScreen(
                    uiState = uiState,
                    onEvent = { event ->
                        when (event) {
                            PlayerUiEvent.OnPlayPauseClicked -> {
                                val nextStatus = if (uiState.playbackState.isPlaying) {
                                    PlaybackStatus.PAUSED
                                } else {
                                    PlaybackStatus.PLAYING
                                }
                                uiState = uiState.copy(
                                    playbackState = uiState.playbackState.copy(status = nextStatus),
                                )
                            }
                            is PlayerUiEvent.OnOpenSheet -> {
                                uiState = uiState.copy(activeSheet = event.sheet)
                            }
                            is PlayerUiEvent.OnSelectSpeed -> {
                                uiState = uiState.copy(
                                    playbackState = uiState.playbackState.copy(
                                        playbackSpeed = event.speed,
                                    ),
                                    activeSheet = PlayerSheet.NONE,
                                )
                            }
                            PlayerUiEvent.OnDismissSheet -> {
                                uiState = uiState.copy(activeSheet = PlayerSheet.NONE)
                            }
                            else -> Unit
                        }
                    },
                    onBack = {},
                    onSurfaceCreated = {},
                    onSurfaceDisposed = {},
                )
            }
        }

        composeRule.onNodeWithText("Demo Clip.mp4").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Play").performClick()
        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()

        composeRule.onNodeWithText("1x").performClick()
        composeRule.onNodeWithText("Playback Speed").assertIsDisplayed()
        composeRule.onNodeWithText("1.5x").performClick()
        composeRule.onNodeWithText("1.5x").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Open playback queue").performClick()
        composeRule.onNodeWithText("Playback Queue").assertIsDisplayed()
        composeRule.onNodeWithText("Second Clip.mp4").assertIsDisplayed()
    }

    @Test
    fun errorOverlayDisplaysMessageAndRetryButton() {
        composeRule.setContent {
            ZyroTheme {
                PlayerScreen(
                    uiState = PlayerUiState(
                        playbackState = PlaybackState(
                            status = PlaybackStatus.ERROR,
                            error = PlaybackError(
                                code = PlaybackErrorCode.UNSUPPORTED_FORMAT,
                                userMessage = "This video format or codec is not supported on this device.",
                                diagnosticDetail = "ERROR_CODE_DECODING_FORMAT_UNSUPPORTED (4003)",
                            ),
                        ),
                    ),
                    onEvent = {},
                    onBack = {},
                    onSurfaceCreated = {},
                    onSurfaceDisposed = {},
                )
            }
        }

        composeRule.onNodeWithText("Playback Error").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()
    }
}
