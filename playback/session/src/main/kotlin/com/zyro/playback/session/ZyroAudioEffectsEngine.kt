package com.zyro.playback.session

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import com.zyro.core.model.EqualizerPreferences
import com.zyro.playback.api.AudioEffectsController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

private const val MILLIBELS_PER_DB = 100f
private const val LOUDNESS_GAIN_FACTOR = 10
private const val MAX_BASS_STRENGTH = 1000
private const val MAX_VOLUME_BOOST_PERCENT = 100
private const val AUDIO_SESSION_UNSET = 0

/**
 * Hardware/framework audio DSP engine driving [Equalizer], [BassBoost], and [LoudnessEnhancer]
 * attached to the active Media3 audio session.
 */
@Singleton
class ZyroAudioEffectsEngine @Inject constructor() : AudioEffectsController {

    private val _isHardwareEffectsAvailable = MutableStateFlow(false)
    override val isHardwareEffectsAvailable: StateFlow<Boolean> =
        _isHardwareEffectsAvailable.asStateFlow()

    private var currentSessionId: Int = AUDIO_SESSION_UNSET
    private var lastPreferences: EqualizerPreferences = EqualizerPreferences()
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    @Synchronized
    override fun onAudioSessionIdChanged(audioSessionId: Int) {
        if (audioSessionId <= 0 || audioSessionId == currentSessionId) return
        releaseEffectsOnly()
        currentSessionId = audioSessionId
        initEffectsForSession(audioSessionId)
        applyPreferencesLocked(lastPreferences)
    }

    @Synchronized
    override fun applyPreferences(preferences: EqualizerPreferences) {
        lastPreferences = preferences
        applyPreferencesLocked(preferences)
    }

    @Synchronized
    override fun release() {
        releaseEffectsOnly()
        currentSessionId = AUDIO_SESSION_UNSET
        _isHardwareEffectsAvailable.value = false
    }

    private fun initEffectsForSession(sessionId: Int) {
        equalizer = runCatching { Equalizer(0, sessionId) }.getOrNull()
        bassBoost = runCatching { BassBoost(0, sessionId) }.getOrNull()
        loudnessEnhancer = runCatching { LoudnessEnhancer(sessionId) }.getOrNull()
        _isHardwareEffectsAvailable.value =
            equalizer != null || bassBoost != null || loudnessEnhancer != null
    }

    private fun applyPreferencesLocked(preferences: EqualizerPreferences) {
        val enabled = preferences.enabled
        applyEqualizerBands(enabled, preferences.bandLevelsDb)
        applyBassBoost(enabled, preferences.bassBoostStrength)
        applyLoudnessBoost(enabled, preferences.volumeBoostPercent)
    }

    private fun applyEqualizerBands(enabled: Boolean, bandLevelsDb: List<Float>) {
        val eq = equalizer ?: return
        runCatching {
            eq.enabled = enabled
            if (!enabled || bandLevelsDb.isEmpty()) return@runCatching
            val count = eq.numberOfBands.toInt().coerceAtLeast(1)
            val range = eq.bandLevelRange
            val minLevel = range.getOrElse(0) { 0 }.toInt()
            val maxLevel = range.getOrElse(1) { 0 }.toInt()

            for (band in 0 until count) {
                val sourceIdx = if (count == 1) {
                    0
                } else {
                    (band * (bandLevelsDb.size - 1)) / (count - 1)
                }
                val db = bandLevelsDb.getOrElse(sourceIdx) { 0f }
                val targetMb = (db * MILLIBELS_PER_DB).roundToInt().coerceIn(minLevel, maxLevel)
                eq.setBandLevel(band.toShort(), targetMb.toShort())
            }
        }
    }

    private fun applyBassBoost(enabled: Boolean, strength: Int) {
        val bass = bassBoost ?: return
        runCatching {
            val clamped = strength.coerceIn(0, MAX_BASS_STRENGTH)
            bass.enabled = enabled && clamped > 0
            if (bass.strengthSupported) {
                bass.setStrength(clamped.toShort())
            }
        }
    }

    private fun applyLoudnessBoost(enabled: Boolean, boostPercent: Int) {
        val enhancer = loudnessEnhancer ?: return
        runCatching {
            val clampedPercent = boostPercent.coerceIn(0, MAX_VOLUME_BOOST_PERCENT)
            val gainMb = clampedPercent * LOUDNESS_GAIN_FACTOR
            enhancer.enabled = enabled && gainMb > 0
            enhancer.setTargetGain(if (enabled) gainMb else 0)
        }
    }

    private fun releaseEffectsOnly() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        loudnessEnhancer = null
    }
}
