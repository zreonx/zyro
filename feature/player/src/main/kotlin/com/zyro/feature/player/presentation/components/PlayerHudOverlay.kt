package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.feature.player.presentation.PlayerHudFeedback
import kotlin.math.roundToInt

private const val HUD_BG_HEX = 0xCC0D1017
private const val HUD_BORDER_ALPHA = 0.16f
private const val METER_TRACK_ALPHA = 0.22f
private const val PERCENT_MULTIPLIER = 100
private const val MILLIS_PER_SECOND = 1_000L
private const val HUD_ICON_SIZE_DP = 16
private const val METER_WIDTH_DP = 84
private const val METER_HEIGHT_DP = 4

/**
 * Dark frosted floating HUD indicator for seek preview, brightness, volume, speed boost, and status alerts.
 */
@Composable
fun PlayerHudBanner(
    feedback: PlayerHudFeedback,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(
                color = Color(HUD_BG_HEX),
                shape = ZyroTheme.shapes.full,
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = HUD_BORDER_ALPHA),
                shape = ZyroTheme.shapes.full,
            )
            .padding(horizontal = ZyroTheme.spacing.lg, vertical = ZyroTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        when (feedback) {
            is PlayerHudFeedback.SeekPreview -> {
                val icon = if (feedback.deltaMs >= 0L) ZyroIcons.Forward10 else ZyroIcons.Replay10
                val sign = if (feedback.deltaMs >= 0L) "+" else "-"
                val absSec = kotlin.math.abs(feedback.deltaMs / MILLIS_PER_SECOND)
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ZyroTheme.colors.accent,
                    modifier = Modifier.size(HUD_ICON_SIZE_DP.dp),
                )
                Text(
                    text = TimeFormatter.formatDuration(feedback.positionMs),
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
                )
                Text(
                    text = "($sign${absSec}s)",
                    style = ZyroTheme.typography.caption,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }
            is PlayerHudFeedback.Brightness -> {
                Icon(
                    imageVector = ZyroIcons.Sun,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(HUD_ICON_SIZE_DP.dp),
                )
                HudLevelMeter(fraction = feedback.fraction)
                Text(
                    text = "${(feedback.fraction * PERCENT_MULTIPLIER).roundToInt()}%",
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
                )
            }
            is PlayerHudFeedback.Volume -> {
                Icon(
                    imageVector = ZyroIcons.Volume,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(HUD_ICON_SIZE_DP.dp),
                )
                HudLevelMeter(fraction = feedback.fraction)
                Text(
                    text = "${(feedback.fraction * PERCENT_MULTIPLIER).roundToInt()}%",
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
                )
            }
            is PlayerHudFeedback.SpeedBoost -> {
                Icon(
                    imageVector = ZyroIcons.Speed,
                    contentDescription = null,
                    tint = ZyroTheme.colors.accent,
                    modifier = Modifier.size(HUD_ICON_SIZE_DP.dp),
                )
                Text(
                    text = "${feedback.speed}x Speed",
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
                )
            }
            is PlayerHudFeedback.Message -> {
                Text(
                    text = feedback.text,
                    style = ZyroTheme.typography.label,
                    color = Color.White,
                )
            }
        }
    }
}

@Composable
private fun HudLevelMeter(fraction: Float) {
    Box(
        modifier = Modifier
            .width(METER_WIDTH_DP.dp)
            .height(METER_HEIGHT_DP.dp)
            .clip(ZyroTheme.shapes.full)
            .background(Color.White.copy(alpha = METER_TRACK_ALPHA)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(ZyroTheme.colors.accent),
        )
    }
}
