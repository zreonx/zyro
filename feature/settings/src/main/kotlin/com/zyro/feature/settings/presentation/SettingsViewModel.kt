package com.zyro.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.security.VaultPinCrypto
import com.zyro.core.model.VaultPreferences
import com.zyro.domain.media.ObserveHiddenMediaUseCase
import com.zyro.domain.media.ScanMediaLibraryUseCase
import com.zyro.domain.media.UnhideMediaUseCase
import com.zyro.domain.media.VideoMedia
import com.zyro.domain.settings.ObserveAppSettingsUseCase
import com.zyro.domain.settings.UpdateDynamicColorUseCase
import com.zyro.domain.settings.UpdateEqualizerPreferencesUseCase
import com.zyro.domain.settings.UpdateGeneralPreferencesUseCase
import com.zyro.domain.settings.UpdateGesturePreferencesUseCase
import com.zyro.domain.settings.UpdatePlayerPreferencesUseCase
import com.zyro.domain.settings.UpdateSubtitleStylePreferencesUseCase
import com.zyro.domain.settings.UpdateThemeModeUseCase
import com.zyro.domain.settings.UpdateVaultPreferencesUseCase
import com.zyro.domain.settings.UpdateVisualEnhancerPreferencesUseCase
import com.zyro.playback.api.PlaybackController
import com.zyro.playback.api.PlaybackMediaItem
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
@Suppress("LongParameterList", "TooManyFunctions")
class SettingsViewModel @Inject constructor(
    observeAppSettings: ObserveAppSettingsUseCase,
    observeHiddenMedia: ObserveHiddenMediaUseCase,
    private val updateThemeMode: UpdateThemeModeUseCase,
    private val updateDynamicColor: UpdateDynamicColorUseCase,
    private val updatePlayerPreferences: UpdatePlayerPreferencesUseCase,
    private val updateEqualizerPreferences: UpdateEqualizerPreferencesUseCase,
    private val updateVisualEnhancerPreferences: UpdateVisualEnhancerPreferencesUseCase,
    private val updateGesturePreferences: UpdateGesturePreferencesUseCase,
    private val updateSubtitleStylePreferences: UpdateSubtitleStylePreferencesUseCase,
    private val updateGeneralPreferences: UpdateGeneralPreferencesUseCase,
    private val updateVaultPreferences: UpdateVaultPreferencesUseCase,
    private val scanMediaLibrary: ScanMediaLibraryUseCase,
    private val unhideMedia: UnhideMediaUseCase,
    private val playbackController: PlaybackController,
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
            isVaultUnlocked = local.isVaultUnlocked,
            vaultError = local.vaultError,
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
                it.copy(
                    activeSheet = event.sheet,
                    isVaultUnlocked = false,
                    vaultError = null,
                )
            }
            SettingsUiEvent.OnDismissSheet -> localState.update {
                it.copy(
                    activeSheet = SettingsCategorySheet.NONE,
                    isVaultUnlocked = false,
                    vaultError = null,
                )
            }
            else -> handlePreferencesOrVaultEvent(event)
        }
    }

    private fun handlePreferencesOrVaultEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.OnUpdatePlayerPreferences -> viewModelScope.launch {
                updatePlayerPreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateEqualizerPreferences -> viewModelScope.launch {
                updateEqualizerPreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateVisualEnhancerPreferences -> viewModelScope.launch {
                updateVisualEnhancerPreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateGesturePreferences -> viewModelScope.launch {
                updateGesturePreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateSubtitlePreferences -> viewModelScope.launch {
                updateSubtitleStylePreferences(event.transform)
            }
            is SettingsUiEvent.OnUpdateGeneralPreferences -> viewModelScope.launch {
                updateGeneralPreferences(event.transform)
            }
            else -> handleVaultOrLibraryEvent(event)
        }
    }

    private fun handleVaultOrLibraryEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.OnSetupVaultPin -> setupVaultPin(event.pin)
            is SettingsUiEvent.OnUnlockVault -> unlockVault(event.pin)
            SettingsUiEvent.OnClearVaultPin -> clearVaultPin()
            SettingsUiEvent.OnClearVaultError -> localState.update { it.copy(vaultError = null) }
            is SettingsUiEvent.OnPlayVaultVideo -> playVaultVideo(event.video)
            SettingsUiEvent.OnRescanLibrary -> rescanLibrary()
            is SettingsUiEvent.OnUnhideMedia -> viewModelScope.launch {
                unhideMedia(event.mediaId)
            }
            SettingsUiEvent.OnClearThumbnailCache -> clearThumbnailCache()
            SettingsUiEvent.OnDismissStatusMessage -> localState.update {
                it.copy(statusMessage = null)
            }
            else -> Unit
        }
    }

    private fun setupVaultPin(pin: String) {
        viewModelScope.launch {
            val salt = VaultPinCrypto.generateSaltHex()
            val hash = VaultPinCrypto.hashPin(pin, salt)
            updateVaultPreferences {
                VaultPreferences(isPinEnabled = true, pinHash = hash, pinSalt = salt)
            }
            localState.update {
                it.copy(
                    isVaultUnlocked = true,
                    vaultError = null,
                    statusMessage = "Private Vault PIN configured",
                )
            }
        }
    }

    private fun unlockVault(pin: String) {
        val vaultPrefs = uiState.value.settings.vault
        val valid = VaultPinCrypto.verifyPin(
            pin = pin,
            expectedHashHex = vaultPrefs.pinHash,
            saltHex = vaultPrefs.pinSalt,
        )
        if (valid) {
            localState.update { it.copy(isVaultUnlocked = true, vaultError = null) }
        } else {
            localState.update { it.copy(vaultError = "Incorrect PIN. Try again.") }
        }
    }

    private fun clearVaultPin() {
        viewModelScope.launch {
            updateVaultPreferences { VaultPreferences() }
            localState.update {
                it.copy(
                    isVaultUnlocked = false,
                    vaultError = null,
                    activeSheet = SettingsCategorySheet.NONE,
                    statusMessage = "Private Vault PIN removed",
                )
            }
        }
    }

    private fun playVaultVideo(video: VideoMedia) {
        playbackController.setQueue(
            items = listOf(
                PlaybackMediaItem(
                    id = video.id,
                    uri = video.uri,
                    title = video.title,
                    mimeType = video.mimeType,
                    durationMs = video.durationMs,
                ),
            ),
            startIndex = 0,
            startPositionMs = if (video.completed) 0L else video.progressPositionMs,
            autoPlay = true,
        )
        localState.update {
            it.copy(
                activeSheet = SettingsCategorySheet.NONE,
                isVaultUnlocked = false,
            )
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
        val isVaultUnlocked: Boolean = false,
        val vaultError: String? = null,
        val statusMessage: String? = null,
    )
}
