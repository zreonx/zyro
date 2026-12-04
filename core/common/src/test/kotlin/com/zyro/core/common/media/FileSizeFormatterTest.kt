package com.zyro.core.common.media

import org.junit.Assert.assertEquals
import org.junit.Test

class FileSizeFormatterTest {

    @Test
    fun formatsBytesKilobytesMegabytesAndGigabytes() {
        assertEquals("0 B", FileSizeFormatter.formatBytes(-50L))
        assertEquals("512 B", FileSizeFormatter.formatBytes(512L))
        assertEquals("2 KB", FileSizeFormatter.formatBytes(2_048L))
        assertEquals("1.5 MB", FileSizeFormatter.formatBytes(1_572_864L))
        assertEquals("1.50 GB", FileSizeFormatter.formatBytes(1_610_612_736L))
    }
}
