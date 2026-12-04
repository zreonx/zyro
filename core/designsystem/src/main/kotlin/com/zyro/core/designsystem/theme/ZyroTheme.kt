package com.zyro.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.platform.LocalContext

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
}

@Composable
fun ZyroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val baseColors = if (darkTheme) ZyroDarkColors else ZyroLightColors
    val resolvedColors = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        val dynamicScheme = if (darkTheme) {
            dynamicDarkColorScheme(context)
        } else {
            dynamicLightColorScheme(context)
        }
        // Adapt accent tokens to Android dynamic color while preserving ZYRO's neutral surfaces.
        baseColors.copy(
            accent = dynamicScheme.primary,
            onAccent = dynamicScheme.onPrimary,
            accentContainer = dynamicScheme.primaryContainer,
            onAccentContainer = dynamicScheme.onPrimaryContainer,
        )
    } else {
        baseColors
    }

    val typography = ZyroDefaultTypography
    val spacing = ZyroSpacing()
    val shapes = ZyroShapes()
    val motion = ZyroMotion()
    val dimens = ZyroDimens()

    val materialColorScheme = if (resolvedColors.isDark) {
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

    val materialTypography = Typography(
        displaySmall = typography.display,
        headlineMedium = typography.heading,
        titleMedium = typography.title,
        bodyLarge = typography.bodyLarge,
        bodyMedium = typography.body,
        labelLarge = typography.label,
        bodySmall = typography.caption,
    )

    val materialShapes = Shapes(
        small = shapes.sm,
        medium = shapes.md,
        large = shapes.lg,
        extraLarge = shapes.xl,
    )

    CompositionLocalProvider(
        LocalZyroColors provides resolvedColors,
        LocalZyroTypography provides typography,
        LocalZyroSpacing provides spacing,
        LocalZyroShapes provides shapes,
        LocalZyroMotion provides motion,
        LocalZyroDimens provides dimens,
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = materialTypography,
            shapes = materialShapes,
            content = content,
        )
    }
}
