package com.zyro.playback.implementation

import androidx.media3.common.PlaybackException
import com.zyro.playback.api.PlaybackErrorCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Media3ErrorMapperTest {

    @Test
    fun mapsDecoderInitFailureWithoutRawStackTrace() {
        val mapped = Media3ErrorMapper.mapCode(
            errorCode = PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            errorCodeName = "ERROR_CODE_DECODER_INIT_FAILED",
        )

        assertEquals(PlaybackErrorCode.DECODER_INIT_FAILED, mapped.code)
        assertTrue(mapped.diagnosticDetail?.contains("ERROR_CODE_DECODER_INIT_FAILED") == true)
    }

    @Test
    fun mapsUnsupportedFormatAndMissingFile() {
        assertEquals(
            PlaybackErrorCode.UNSUPPORTED_FORMAT,
            Media3ErrorMapper.mapCode(
                PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
                "ERROR_CODE_DECODING_FORMAT_UNSUPPORTED",
            ).code,
        )
        assertEquals(
            PlaybackErrorCode.MEDIA_UNAVAILABLE,
            Media3ErrorMapper.mapCode(
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
                "ERROR_CODE_IO_FILE_NOT_FOUND",
            ).code,
        )
        assertEquals(
            PlaybackErrorCode.PERMISSION_DENIED,
            Media3ErrorMapper.mapCode(
                PlaybackException.ERROR_CODE_IO_NO_PERMISSION,
                "ERROR_CODE_IO_NO_PERMISSION",
            ).code,
        )
    }
}
