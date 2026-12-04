package com.zyro.core.common.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun formatsZeroAndNegativeDurationsAsZeroMinutesZeroSeconds() {
        assertEquals("00:00", TimeFormatter.formatDuration(0L))
        assertEquals("00:00", TimeFormatter.formatDuration(-5_000L))
    }

    @Test
    fun formatsSubHourDurationsAsMmSs() {
        assertEquals("00:45", TimeFormatter.formatDuration(45_000L))
        assertEquals("12:09", TimeFormatter.formatDuration(729_000L))
    }

    @Test
    fun formatsHourPlusDurationsAsHmmSs() {
        assertEquals("1:00:00", TimeFormatter.formatDuration(3_600_000L))
        assertEquals("2:05:09", TimeFormatter.formatDuration(7_509_000L))
    }
}
