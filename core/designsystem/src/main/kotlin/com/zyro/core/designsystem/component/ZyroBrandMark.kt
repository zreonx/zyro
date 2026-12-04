@file:Suppress("MagicNumber")

package com.zyro.core.designsystem.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.theme.ZyroTheme

private val BrandBadgeBackground = Color(0xFF0A0C12)
private val BrandGlyphIvory = Color(0xFFF8FAFF)
private val BrandAccentIndigo = Color(0xFF6E7BFF)

/**
 * ZYRO geometric Z-Play prism brand mark matching the adaptive launcher identity.
 */
@Composable
fun ZyroBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    showBadgeContainer: Boolean = true,
    badgeColor: Color = BrandBadgeBackground,
    glyphColor: Color = if (showBadgeContainer) BrandGlyphIvory else ZyroTheme.colors.textPrimary,
    accentColor: Color = if (showBadgeContainer) BrandAccentIndigo else ZyroTheme.colors.accent,
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (showBadgeContainer) {
                    Modifier
                        .clip(shape)
                        .background(badgeColor)
                        .border(
                            width = 1.dp,
                            color = ZyroTheme.colors.borderSubtle,
                            shape = shape,
                        )
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize(if (showBadgeContainer) 0.68f else 0.92f)) {
            val scaleX = this.size.width / 49f
            val scaleY = this.size.height / 49f

            fun x(v: Float) = v * scaleX
            fun y(v: Float) = v * scaleY

            val zPath = Path().apply {
                moveTo(x(2.0f), y(4.5f))
                lineTo(x(31.5f), y(4.5f))
                lineTo(x(31.5f), y(10.3f))
                lineTo(x(9.5f), y(38.0f))
                lineTo(x(31.5f), y(38.0f))
                lineTo(x(31.5f), y(44.5f))
                lineTo(x(2.0f), y(44.5f))
                lineTo(x(2.0f), y(38.7f))
                lineTo(x(24.0f), y(11.0f))
                lineTo(x(2.0f), y(11.0f))
                close()
            }
            drawPath(path = zPath, color = glyphColor)

            val playPath = Path().apply {
                moveTo(x(31.5f), y(16.0f))
                lineTo(x(47.5f), y(24.5f))
                lineTo(x(31.5f), y(33.0f))
                close()
            }
            drawPath(path = playPath, color = accentColor)
        }
    }
}
