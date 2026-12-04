package com.zyro.playback.implementation

import androidx.media3.common.MimeTypes
import org.junit.Assert.assertEquals
import org.junit.Test

class Media3TrackMapperTest {

    @Test
    fun resolvesCommonSubtitleMimeTypesFromFilenameAndFallback() {
        assertEquals(
            MimeTypes.APPLICATION_SUBRIP,
            Media3TrackMapper.resolveSubtitleMimeType("movie.srt", null),
        )
        assertEquals(
            MimeTypes.TEXT_VTT,
            Media3TrackMapper.resolveSubtitleMimeType("movie.vtt", "application/octet-stream"),
        )
        assertEquals(
            MimeTypes.TEXT_SSA,
            Media3TrackMapper.resolveSubtitleMimeType("anime.ass", null),
        )
        assertEquals(
            MimeTypes.APPLICATION_TTML,
            Media3TrackMapper.resolveSubtitleMimeType("captions.ttml", null),
        )
    }
}
