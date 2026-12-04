package com.zyro.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.domain.media.ObserveHiddenMediaUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.UnhideMediaUseCase
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.UpdateDynamicColorUseCase
import com.zyro.domain.settings.UpdateGesturePreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val STOP_TIMEOUT_MILLIS = 5_000L

@HiltViewModel
@Suppress("LongParameterList")
class SettingsViewModel @Inject constructor(
    observeAppSettings: ObserveAppSettingsUseCase,
    observeHiddenMedia: ObserveHiddenMediaUseCase,
    private val updateThemeMode: UpdateThemeModeUseCase,
    private val updateDynamicColor: UpdateDynamicColorUseCase,
    private val updatePlayerPreferences: UpdatePlayerPreferencesUseCase,
    private val updateGesturePreferences: UpdateGesturePreferencesUseCase,
    private val updateSubtitleStylePreferences: UpdateSubtitleStylePreferencesUseCase,
    private val scanMediaLibrary: ScanMediaLibraryUseCase,
    private val unhideMedia: UnhideMediaUseCase,
    private val thumbnailLoader: VideoThumbnailLoader,
) : ViewModel() {

    private val localState = MutableStateFlow(SettingsLocalState())

    val uiState: StateFlow<SettingsUiState> = combine(
        observeAppSettings(),
        observeHiddenMedia(),
        localState,
    ) { settings, hidden, local ->
        SettingsUiState(
            settings = settings,
            hiddenMedia = hidden,
            isScanningLibrary = local.isScanningLibrary,
            activeSheet = local.activeSheet,
            statusMessage = local.statusMessage,
            isLoaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SettingsUiState(),
    )

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.OnThemeModeSelected -> viewModelScope.launch {
                updateThemeMode(event.themeMode)
            }
            is SettingsUiEvent.OnDynamicColorToggled -> viewModelScope.launch {
                updateDynamicColor(event.enabled)
            }
            is SettingsUiEvent.OnOpenSheet -> localState.update {
                it.copy(activeSheet = event.sheet)
            }
            SettingsUiEvent.OnDismissSheet -> localState.update {
                it.copy(activeSheet = SettingsCategorySheet.NONE)
            }
            is SettingsUiEvent.OnUpdatePlayerPreferences -> viewModelScope.launch {
                updatePlayerPreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateGesturePreferences -> viewModelScope.launch {
                updateGesturePreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateSubtitlePreferences -> viewModelScope.launch {
                updateSubtitleStylePreferences(event.transform)
            }
            SettingsUiEvent.OnRescanLibrary -> rescanLibrary()
            is SettingsUiEvent.OnUnhideMedia -> viewModelScope.launch {
                unhideMedia(event.mediaId)
            }
            SettingsUiEvent.OnClearThumbnailCache -> clearThumbnailCache()
            SettingsUiEvent.OnDismissStatusMessage -> localState.update {
                it.copy(statusMessage = null)
            }
        }
    }

    private fun rescanLibrary() {
        if (localState.value.isScanningLibrary) return
        viewModelScope.launch {
            localState.update { it.copy(isScanningLibrary = true) }
            runCatching { scanMediaLibrary() }
                .onSuccess { result ->
                    localState.update {
                        it.copy(
                            isScanningLibrary = false,
                            statusMessage = "Scanned ${result.totalVideosScanned} video(s)",
                        )
                    }
                }
                .onFailure {
                    localState.update {
                        it.copy(
                            isScanningLibrary = false,
                            statusMessage = "Library scan failed",
                        )
                    }
                }
        }
    }

    private fun clearThumbnailCache() {
        thumbnailLoader.clearCaches()
        localState.update { it.copy(statusMessage = "Thumbnail cache cleared") }
    }

    private data class SettingsLocalState(
        val isScanningLibrary: Boolean = false,
        val activeSheet: SettingsCategorySheet = SettingsCategorySheet.NONE,
        val statusMessage: String? = null,
    )
}
