package com.zyro.playback.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackStateTest {

    @Test
    fun speedClampingEnforcesSupportedRange() {
        assertEquals(PlaybackSpeeds.MIN_SPEED, PlaybackSpeeds.clamp(0.1f))
        assertEquals(PlaybackSpeeds.MAX_SPEED, PlaybackSpeeds.clamp(8.0f))
        assertEquals(1.5f, PlaybackSpeeds.clamp(1.5f))
    }

    @Test
    fun derivedQueuePropertiesReflectIndexAndRepeatMode() {
        val items = listOf(
            PlaybackMediaItem(id = "1", uri = "content://1", title = "One"),
            PlaybackMediaItem(id = "2", uri = "content://2", title = "Two"),
        )
        val first = PlaybackState(
            status = PlaybackStatus.PLAYING,
            queue = items,
            currentIndex = 0,
            repeatMode = RepeatMode.OFF,
        )
        assertEquals("One", first.currentItem?.title)
        assertFalse(first.hasPrevious)
        assertTrue(first.hasNext)
        assertTrue(first.hasActiveMedia)

        val lastWithRepeatAll = first.copy(currentIndex = 1, repeatMode = RepeatMode.ALL)
        assertTrue(lastWithRepeatAll.hasPrevious)
        assertTrue(lastWithRepeatAll.hasNext)
    }

    @Test
    fun videoDimensionsComputesAspectRatioOnlyForPositiveDimensions() {
        assertNull(VideoDimensions().aspectRatio)
        val ratio = VideoDimensions(width = 1920, height = 1080).aspectRatio
        assertEquals(16f / 9f, ratio!!, 0.001f)
    }
}
