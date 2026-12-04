package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.SubtitleStylePreferences

private const val SHADOW_OFFSET_PX = 1.5f
private const val SHADOW_BLUR_RADIUS = 4f
private const val LINE_HEIGHT_MULTIPLIER = 1.35f

/**
 * Renders active subtitle cues in Compose using the user's [SubtitleStylePreferences].
 */
@Composable
fun SubtitleOverlay(
    cues: List<String>,
    subtitlesEnabled: Boolean,
    style: SubtitleStylePreferences,
    modifier: Modifier = Modifier,
) {
    if (!subtitlesEnabled || cues.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(
                start = ZyroTheme.spacing.xl,
                end = ZyroTheme.spacing.xl,
                bottom = style.bottomPaddingDp.dp,
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            cues.forEach { line ->
                val textColor = Color(style.textColorArgb.toInt())
                val shadow = if (style.outlineEnabled) {
                    Shadow(
                        color = Color.Black,
                        offset = Offset(SHADOW_OFFSET_PX, SHADOW_OFFSET_PX),
                        blurRadius = SHADOW_BLUR_RADIUS,
                    )
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .background(
                            color = Color.Black.copy(alpha = style.backgroundAlpha.coerceIn(0f, 1f)),
                            shape = ZyroTheme.shapes.sm,
                        )
                        .padding(
                            horizontal = ZyroTheme.spacing.md,
                            vertical = ZyroTheme.spacing.xs,
                        ),
                ) {
                    Text(
                        text = line,
                        color = textColor,
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = style.fontSizeSp.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = (style.fontSizeSp * LINE_HEIGHT_MULTIPLIER).sp,
                            shadow = shadow,
                        ),
                    )
                }
            }
        }
    }
}
