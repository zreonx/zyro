package com.zyro.core.designsystem.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ZyroStringsTest {

    @Test
    fun resolvesDistinctStringsForSupportedLanguageCodes() {
        val en = resolveZyroStrings("en")
        val es = resolveZyroStrings("es")
        val fr = resolveZyroStrings("fr")
        val de = resolveZyroStrings("de")
        val ja = resolveZyroStrings("ja")
        val ko = resolveZyroStrings("ko")
        val zh = resolveZyroStrings("zh")
        val fallback = resolveZyroStrings("pt")

        assertEquals("Settings", en.navSettings)
        assertEquals("Ajustes", es.navSettings)
        assertEquals("Paramètres", fr.navSettings)
        assertEquals("Einstell.", de.navSettings)
        assertEquals("設定", ja.navSettings)
        assertEquals("설정", ko.navSettings)
        assertEquals("设置", zh.navSettings)
        assertEquals(en, fallback)
        assertNotEquals(en.allVideos, zh.allVideos)
    }
}
