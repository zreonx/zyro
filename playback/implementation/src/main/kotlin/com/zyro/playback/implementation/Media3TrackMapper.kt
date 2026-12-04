package com.zyro.playback.implementation

import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.MimeTypes
import androidx.media3.common.Tracks
import com.zyro.playback.api.AudioTrackInfo
import com.zyro.playback.api.SubtitleTrackInfo
import java.util.Locale

/**
 * Maps Media3 [Tracks] and subtitle filenames/MIME types into domain track info models.
 */
object Media3TrackMapper {

    fun mapAudioTracks(tracks: Tracks): List<AudioTrackInfo> {
        val result = mutableListOf<AudioTrackInfo>()
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type == C.TRACK_TYPE_AUDIO) {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    result.add(
                        AudioTrackInfo(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            label = buildAudioLabel(format, result.size + 1),
                            language = format.language,
                            channelCount = format.channelCount.coerceAtLeast(0),
                            isSelected = group.isTrackSelected(trackIndex),
                        ),
                    )
                }
            }
        }
        return result
    }

    fun mapSubtitleTracks(tracks: Tracks): List<SubtitleTrackInfo> {
        val result = mutableListOf<SubtitleTrackInfo>()
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type == C.TRACK_TYPE_TEXT) {
                for (trackIndex in 0 until group.length) {
                    val format = group.getTrackFormat(trackIndex)
                    val label = buildSubtitleLabel(format, result.size + 1)
                    result.add(
                        SubtitleTrackInfo(
                            groupIndex = groupIndex,
                            trackIndex = trackIndex,
                            label = label,
                            language = format.language,
                            mimeType = format.sampleMimeType,
                            isExternal = format.id?.startsWith("ext_") == true,
                            isSelected = group.isTrackSelected(trackIndex),
                        ),
                    )
                }
            }
        }
        return result
    }

    fun resolveSubtitleMimeType(uriOrName: String, rawMimeType: String?): String {
        val lower = uriOrName.lowercase(Locale.US)
        return when {
            lower.endsWith(".vtt") -> MimeTypes.TEXT_VTT
            lower.endsWith(".ass") || lower.endsWith(".ssa") -> MimeTypes.TEXT_SSA
            lower.endsWith(".ttml") || lower.endsWith(".xml") -> MimeTypes.APPLICATION_TTML
            lower.endsWith(".srt") -> MimeTypes.APPLICATION_SUBRIP
            !rawMimeType.isNullOrBlank() && rawMimeType != "application/octet-stream" -> rawMimeType
            else -> MimeTypes.APPLICATION_SUBRIP
        }
    }

    private fun buildAudioLabel(format: Format, fallbackNumber: Int): String {
        val parts = listOfNotNull(
            format.label?.takeIf { it.isNotBlank() },
            format.language?.takeIf { it.isNotBlank() }?.uppercase(Locale.US),
            format.channelCount.takeIf { it > 0 }?.let { "${it}ch" },
        )
        return if (parts.isNotEmpty()) parts.joinToString(" • ") else "Audio Track $fallbackNumber"
    }

    private fun buildSubtitleLabel(format: Format, fallbackNumber: Int): String {
        val parts = listOfNotNull(
            format.label?.takeIf { it.isNotBlank() },
            format.language?.takeIf { it.isNotBlank() }?.uppercase(Locale.US),
        )
        return if (parts.isNotEmpty()) parts.joinToString(" • ") else "Subtitle $fallbackNumber"
    }
}
