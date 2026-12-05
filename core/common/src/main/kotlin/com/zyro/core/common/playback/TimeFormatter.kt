package com.zyro.core.common.playback

private const val MILLIS_PER_SECOND = 1_000L
private const val SECONDS_PER_MINUTE = 60L
private const val MINUTES_PER_HOUR = 60L
private const val TWO_DIGIT_THRESHOLD = 10L
private const val FORMAT_BUFFER_CAPACITY = 8

/**
 * Formats playback durations cleanly for player timelines and media badges.
 */
object TimeFormatter {

    fun formatDuration(durationMs: Long): String {
        val safeMillis = durationMs.coerceAtLeast(0L)
        val totalSeconds = safeMillis / MILLIS_PER_SECOND
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        val totalMinutes = totalSeconds / SECONDS_PER_MINUTE
        val minutes = totalMinutes % MINUTES_PER_HOUR
        val hours = totalMinutes / MINUTES_PER_HOUR

        return buildString(FORMAT_BUFFER_CAPACITY) {
            if (hours > 0L) {
                append(hours)
                append(':')
            }
            appendTwoDigits(minutes)
            append(':')
            appendTwoDigits(seconds)
        }
    }

    private fun StringBuilder.appendTwoDigits(value: Long) {
        if (value < TWO_DIGIT_THRESHOLD) {
            append('0')
        }
        append(value)
    }
}
