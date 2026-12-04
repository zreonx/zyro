package com.zyro.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ThemeModeTest {

    @Test
    fun themeModeContainsSystemLightAndDark() {
        assertEquals(
            listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK),
            ThemeMode.entries,
        )
    }

    @Test
    fun appAppearanceConfigDefaultsToSystemAndDynamicColorDisabled() {
        val config = AppAppearanceConfig()

        assertEquals(ThemeMode.SYSTEM, config.themeMode)
        assertFalse(config.dynamicColorEnabled)
    }
}
