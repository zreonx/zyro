package com.zyro.playback.api

import com.zyro.core.model.EqualizerPreferences
import kotlinx.coroutines.flow.StateFlow

/**
 * Hardware/framework audio DSP controller (5-band Equalizer, BassBoost, LoudnessEnhancer).
 */
interface AudioEffectsController {
    val isHardwareEffectsAvailable: StateFlow<Boolean>

    fun onAudioSessionIdChanged(audioSessionId: Int)

    fun applyPreferences(preferences: EqualizerPreferences)

    fun release()
}
