package com.zyro.playback.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateMachineTest {

    @Test
    fun releasedOverridesAllOtherSignals() {
        val status = PlaybackStateMachine.resolveStatus(
            PlaybackSignalSnapshot(
                isReleased = true,
                hasError = true,
                isInitializing = true,
                hasMedia = true,
                engineLifecycle = EngineLifecycle.READY,
                isPlaying = true,
            ),
        )
        assertEquals(PlaybackStatus.RELEASED, status)
    }

    @Test
    fun errorTakesPriorityOverActivePlayback() {
        val status = PlaybackStateMachine.resolveStatus(
            PlaybackSignalSnapshot(
                hasError = true,
                hasMedia = true,
                engineLifecycle = EngineLifecycle.READY,
                isPlaying = true,
            ),
        )
        assertEquals(PlaybackStatus.ERROR, status)
    }

    @Test
    fun bufferingDistinguishesInitialLoadingFromMidPlaybackBuffering() {
        val initialLoading = PlaybackStateMachine.resolveStatus(
            PlaybackSignalSnapshot(
                hasMedia = true,
                engineLifecycle = EngineLifecycle.BUFFERING,
                hasStartedPlayback = false,
            ),
        )
        val rebuffering = PlaybackStateMachine.resolveStatus(
            PlaybackSignalSnapshot(
                hasMedia = true,
                engineLifecycle = EngineLifecycle.BUFFERING,
                hasStartedPlayback = true,
            ),
        )

        assertEquals(PlaybackStatus.LOADING, initialLoading)
        assertEquals(PlaybackStatus.BUFFERING, rebuffering)
    }

    @Test
    fun readyPlayingPausedAndEndedResolveDeterministically() {
        assertEquals(
            PlaybackStatus.READY,
            PlaybackStateMachine.resolveStatus(
                PlaybackSignalSnapshot(
                    hasMedia = true,
                    engineLifecycle = EngineLifecycle.READY,
                ),
            ),
        )
        assertEquals(
            PlaybackStatus.PLAYING,
            PlaybackStateMachine.resolveStatus(
                PlaybackSignalSnapshot(
                    hasMedia = true,
                    engineLifecycle = EngineLifecycle.READY,
                    isPlaying = true,
                    playWhenReady = true,
                    hasStartedPlayback = true,
                ),
            ),
        )
        assertEquals(
            PlaybackStatus.PAUSED,
            PlaybackStateMachine.resolveStatus(
                PlaybackSignalSnapshot(
                    hasMedia = true,
                    engineLifecycle = EngineLifecycle.READY,
                    isPlaying = false,
                    hasStartedPlayback = true,
                ),
            ),
        )
        assertEquals(
            PlaybackStatus.ENDED,
            PlaybackStateMachine.resolveStatus(
                PlaybackSignalSnapshot(
                    hasMedia = true,
                    engineLifecycle = EngineLifecycle.ENDED,
                ),
            ),
        )
    }

    @Test
    fun transitionValidationPreventsIllegalJumpsFromReleasedAndIdle() {
        assertFalse(
            PlaybackStateMachine.isValidTransition(PlaybackStatus.RELEASED, PlaybackStatus.PLAYING),
        )
        assertTrue(
            PlaybackStateMachine.isValidTransition(
                PlaybackStatus.RELEASED,
                PlaybackStatus.INITIALIZING,
            ),
        )
        assertFalse(
            PlaybackStateMachine.isValidTransition(PlaybackStatus.IDLE, PlaybackStatus.PLAYING),
        )
        assertTrue(
            PlaybackStateMachine.isValidTransition(PlaybackStatus.IDLE, PlaybackStatus.LOADING),
        )
    }
}
