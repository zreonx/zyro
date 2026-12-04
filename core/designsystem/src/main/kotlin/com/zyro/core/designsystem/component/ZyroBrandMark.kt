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
private val BrandPlayBlue = Color(0xFF4D6BFF)

/**
 * Minimal ZYRO dark emblem with a generously rounded blue play triangle matching the launcher icon.
 */
@Composable
fun ZyroBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    showBadgeContainer: Boolean = true,
    badgeColor: Color = BrandBadgeBackground,
    accentColor: Color = if (showBadgeContainer) BrandPlayBlue else ZyroTheme.colors.accent,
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
        Canvas(modifier = Modifier.fillMaxSize(if (showBadgeContainer) 0.72f else 0.92f)) {
            val scaleX = this.size.width / 48f
            val scaleY = this.size.height / 48f

            fun x(v: Float) = v * scaleX
            fun y(v: Float) = v * scaleY

            val playPath = Path().apply {
                moveTo(x(8.0f), y(11.5f))
                quadraticTo(x(8.0f), y(3.0f), x(15.39f), y(7.2f))
                lineTo(x(37.61f), y(19.8f))
                quadraticTo(x(45.0f), y(24.0f), x(37.61f), y(28.2f))
                lineTo(x(15.39f), y(40.8f))
                quadraticTo(x(8.0f), y(45.0f), x(8.0f), y(36.5f))
                close()
            }
            drawPath(path = playPath, color = accentColor)
        }
    }
}
