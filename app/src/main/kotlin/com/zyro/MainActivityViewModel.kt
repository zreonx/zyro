package com.zyro

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.model.AppAppearanceConfig
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.ObserveAppearanceConfigUseCase
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@Immutable
sealed interface MainActivityUiState {
    data object Loading : MainActivityUiState
    data class Success(
        val appearanceConfig: AppAppearanceConfig,
        val languageCode: String = "system",
    ) : MainActivityUiState
}

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    observeAppearanceConfig: ObserveAppearanceConfigUseCase,
    observeAppSettings: ObserveAppSettingsUseCase,
    private val playbackController: PlaybackController,
    val thumbnailLoader: VideoThumbnailLoader,
) : ViewModel() {

    val uiState: StateFlow<MainActivityUiState> = combine(
        observeAppearanceConfig(),
        observeAppSettings().map { it.general.language.code }.distinctUntilChanged(),
    ) { config, languageCode ->
        MainActivityUiState.Success(
            appearanceConfig = config,
            languageCode = languageCode,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = MainActivityUiState.Loading,
    )

    val playbackState: StateFlow<PlaybackState> = playbackController.state

    fun playExternalMedia(
        uri: String,
        title: String,
        mimeType: String?,
    ) {
        playbackController.setQueue(
            items = listOf(
                PlaybackMediaItem(
                    id = uri,
                    uri = uri,
                    title = title,
                    mimeType = mimeType,
                ),
            ),
            startIndex = 0,
            autoPlay = true,
        )
    }

    fun toggleMiniPlayback() {
        playbackController.togglePlayPause()
    }

    fun skipNextMiniPlayback() {
        playbackController.skipToNext()
    }
}
