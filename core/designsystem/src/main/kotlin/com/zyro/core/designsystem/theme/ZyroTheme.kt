package com.zyro.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

private val DefaultZyroSpacing = ZyroSpacing()
private val DefaultZyroShapes = ZyroShapes()
private val DefaultZyroMotion = ZyroMotion()
private val DefaultZyroDimens = ZyroDimens()

private val DefaultMaterialTypography = Typography(
    displaySmall = ZyroDefaultTypography.display,
    headlineMedium = ZyroDefaultTypography.heading,
    titleMedium = ZyroDefaultTypography.title,
    bodyLarge = ZyroDefaultTypography.bodyLarge,
    bodyMedium = ZyroDefaultTypography.body,
    labelLarge = ZyroDefaultTypography.label,
    bodySmall = ZyroDefaultTypography.caption,
)

private val DefaultMaterialShapes = Shapes(
    small = DefaultZyroShapes.sm,
    medium = DefaultZyroShapes.md,
    large = DefaultZyroShapes.lg,
    extraLarge = DefaultZyroShapes.xl,
)

/**
 * Entry point for accessing ZYRO design tokens inside Compose.
 */
object ZyroTheme {
    val colors: ZyroColors
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroColors.current

    val typography: ZyroTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroTypography.current

    val spacing: ZyroSpacing
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroSpacing.current

    val shapes: ZyroShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroShapes.current

    val motion: ZyroMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroMotion.current

    val dimens: ZyroDimens
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroDimens.current

    val strings: ZyroStrings
        @Composable
        @ReadOnlyComposable
        get() = LocalZyroStrings.current
}

@Composable
fun ZyroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    languageCode: String = "system",
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val reducedMotion = remember(context) { readSystemReducedMotion(context) }
    val strings = remember(languageCode) { resolveZyroStrings(languageCode) }
    val resolvedColors = remember(darkTheme, dynamicColor, context) {
        resolveThemeColors(context, darkTheme, dynamicColor)
    }
    val materialColorScheme = remember(resolvedColors) {
        buildMaterialColorScheme(resolvedColors)
    }

    CompositionLocalProvider(
        LocalZyroColors provides resolvedColors,
        LocalZyroTypography provides ZyroDefaultTypography,
        LocalZyroSpacing provides DefaultZyroSpacing,
        LocalZyroShapes provides DefaultZyroShapes,
        LocalZyroMotion provides DefaultZyroMotion,
        LocalZyroDimens provides DefaultZyroDimens,
        LocalReducedMotion provides reducedMotion,
        LocalZyroStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = DefaultMaterialTypography,
            shapes = DefaultMaterialShapes,
            content = content,
        )
    }
}

private fun resolveThemeColors(
    context: android.content.Context,
    darkTheme: Boolean,
    dynamicColor: Boolean,
): ZyroColors {
    val baseColors = if (darkTheme) ZyroDarkColors else ZyroLightColors
    if (!dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return baseColors
    }
    val dynamicScheme = if (darkTheme) {
        dynamicDarkColorScheme(context)
    } else {
        dynamicLightColorScheme(context)
    }
    // Adapt accent tokens to Android dynamic color while preserving ZYRO's neutral surfaces.
    return baseColors.copy(
        accent = dynamicScheme.primary,
        onAccent = dynamicScheme.onPrimary,
        accentContainer = dynamicScheme.primaryContainer,
        onAccentContainer = dynamicScheme.onPrimaryContainer,
    )
}

private fun buildMaterialColorScheme(resolvedColors: ZyroColors): ColorScheme =
    if (resolvedColors.isDark) {
        darkColorScheme(
            primary = resolvedColors.accent,
            onPrimary = resolvedColors.onAccent,
            primaryContainer = resolvedColors.accentContainer,
            onPrimaryContainer = resolvedColors.onAccentContainer,
            background = resolvedColors.background,
            onBackground = resolvedColors.textPrimary,
            surface = resolvedColors.surface,
            onSurface = resolvedColors.textPrimary,
            surfaceVariant = resolvedColors.surfaceSubtle,
            onSurfaceVariant = resolvedColors.textSecondary,
            outline = resolvedColors.border,
            outlineVariant = resolvedColors.borderSubtle,
            error = resolvedColors.error,
        )
    } else {
        lightColorScheme(
            primary = resolvedColors.accent,
            onPrimary = resolvedColors.onAccent,
            primaryContainer = resolvedColors.accentContainer,
            onPrimaryContainer = resolvedColors.onAccentContainer,
            background = resolvedColors.background,
            onBackground = resolvedColors.textPrimary,
            surface = resolvedColors.surface,
            onSurface = resolvedColors.textPrimary,
            surfaceVariant = resolvedColors.surfaceSubtle,
            onSurfaceVariant = resolvedColors.textSecondary,
            outline = resolvedColors.border,
            outlineVariant = resolvedColors.borderSubtle,
            error = resolvedColors.error,
        )
    }
