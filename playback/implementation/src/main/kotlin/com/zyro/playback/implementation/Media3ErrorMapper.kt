package com.zyro.playback.implementation

import androidx.media3.common.PlaybackException
import com.zyro.playback.api.PlaybackError
import com.zyro.playback.api.PlaybackErrorCode

/**
 * Translates Media3 [PlaybackException] codes into user-safe [PlaybackError] models.
 */
object Media3ErrorMapper {

    fun map(exception: PlaybackException): PlaybackError = mapCode(
        errorCode = exception.errorCode,
        errorCodeName = exception.errorCodeName,
    )

    fun mapCode(
        errorCode: Int,
        errorCodeName: String,
    ): PlaybackError {
        val (code, message) = when (errorCode) {
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES,
            PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED,
            -> PlaybackErrorCode.DECODER_INIT_FAILED to
                "Hardware or system decoder could not initialize for this video."

            PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED,
            PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
            -> PlaybackErrorCode.UNSUPPORTED_FORMAT to
                "This video format or codec is not supported on this device."

            PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                PlaybackErrorCode.MEDIA_UNAVAILABLE to
                    "The selected video file is no longer available."

            PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
                PlaybackErrorCode.PERMISSION_DENIED to
                    "Permission to access this video file was denied or revoked."

            PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
            PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE,
            PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
            -> PlaybackErrorCode.IO_ERROR to
                "Unable to read media data from the selected source."

            PlaybackException.ERROR_CODE_FAILED_RUNTIME_CHECK,
            PlaybackException.ERROR_CODE_TIMEOUT,
            -> PlaybackErrorCode.PLAYBACK_INIT_FAILED to
                "Playback initialization failed. Please try again."

            else -> PlaybackErrorCode.UNKNOWN to
                "Playback stopped due to an unexpected player error."
        }

        return PlaybackError(
            code = code,
            userMessage = message,
            diagnosticDetail = "$errorCodeName ($errorCode)",
        )
    }
}
