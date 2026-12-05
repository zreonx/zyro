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
 * Minimal ZYRO dark emblem with a centered, slightly smaller rounded blue play triangle.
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
        Canvas(modifier = Modifier.fillMaxSize(if (showBadgeContainer) 0.68f else 0.88f)) {
            val scaleX = this.size.width / 48f
            val scaleY = this.size.height / 48f

            fun x(v: Float) = v * scaleX
            fun y(v: Float) = v * scaleY

            val playPath = Path().apply {
                moveTo(x(11.5f), y(14.1f))
                quadraticTo(x(11.5f), y(7.5f), x(17.21f), y(10.81f))
                lineTo(x(34.29f), y(20.69f))
                quadraticTo(x(40.0f), y(24.0f), x(34.29f), y(27.31f))
                lineTo(x(17.21f), y(37.19f))
                quadraticTo(x(11.5f), y(40.5f), x(11.5f), y(33.9f))
                close()
            }
            drawPath(path = playPath, color = accentColor)
        }
    }
}
