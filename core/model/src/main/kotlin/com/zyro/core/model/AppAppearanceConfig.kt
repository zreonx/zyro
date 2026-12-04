package com.zyro.core.model

/**
 * Immutable appearance configuration consumed by the application shell and settings.
 */
data class AppAppearanceConfig(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
)
