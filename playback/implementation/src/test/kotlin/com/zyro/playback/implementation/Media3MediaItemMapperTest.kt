package com.zyro.playback.implementation

import android.net.Uri
import androidx.media3.common.Player
import com.zyro.playback.api.PlaybackMediaItem
import com.zyro.playback.api.RepeatMode
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class Media3MediaItemMapperTest {

    @Test
    fun mapsPlaybackMediaItemToMedia3ItemAndBack() {
        val uriString = "content://media/external/video/media/42"
        mockkStatic(Uri::class)
        try {
            val mockUri = mockk<Uri> {
                every { this@mockk.toString() } returns uriString
            }
            every { Uri.parse(uriString) } returns mockUri

            val domainItem = PlaybackMediaItem(
                id = "video-1",
                uri = uriString,
                title = "Sample Clip.mp4",
                mimeType = "video/mp4",
                durationMs = 15_000L,
            )

            val media3Item = Media3MediaItemMapper.toMedia3Item(domainItem)
            val roundTripped = Media3MediaItemMapper.toPlaybackItem(
                mediaItem = media3Item,
                fallbackDurationMs = 15_000L,
            )

            assertEquals(domainItem, roundTripped)
        } finally {
            unmockkStatic(Uri::class)
        }
    }

    @Test
    fun mapsRepeatModesBidirectionally() {
        assertEquals(Player.REPEAT_MODE_OFF, Media3MediaItemMapper.toMedia3RepeatMode(RepeatMode.OFF))
        assertEquals(Player.REPEAT_MODE_ONE, Media3MediaItemMapper.toMedia3RepeatMode(RepeatMode.ONE))
        assertEquals(Player.REPEAT_MODE_ALL, Media3MediaItemMapper.toMedia3RepeatMode(RepeatMode.ALL))

        assertEquals(RepeatMode.OFF, Media3MediaItemMapper.toDomainRepeatMode(Player.REPEAT_MODE_OFF))
        assertEquals(RepeatMode.ONE, Media3MediaItemMapper.toDomainRepeatMode(Player.REPEAT_MODE_ONE))
        assertEquals(RepeatMode.ALL, Media3MediaItemMapper.toDomainRepeatMode(Player.REPEAT_MODE_ALL))
    }

    @Test
    fun omitsAmbiguousMatroskaAndWildcardMimeTypesForExtractorSniffing() {
        assertNull(Media3MediaItemMapper.sanitizeMimeType("video/x-matroska"))
        assertNull(Media3MediaItemMapper.sanitizeMimeType("application/x-matroska"))
        assertNull(Media3MediaItemMapper.sanitizeMimeType("application/octet-stream"))
        assertEquals("video/mp4", Media3MediaItemMapper.sanitizeMimeType("VIDEO/MP4"))
    }
}
