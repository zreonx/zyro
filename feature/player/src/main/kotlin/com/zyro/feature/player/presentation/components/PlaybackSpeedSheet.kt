package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackSpeeds
import kotlin.math.abs

private const val SPEED_EPSILON = 0.01f
private const val CHECK_ICON_SIZE_DP = 18

@Composable
fun PlaybackSpeedSheet(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Playback Speed",
            subtitle = "Adjust video playback tempo",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        LazyColumn(
            contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs),
        ) {
            items(
                items = PlaybackSpeeds.SUPPORTED_SPEEDS,
                key = { it },
            ) { speed ->
                val isSelected = abs(speed - currentSpeed) < SPEED_EPSILON
                ZyroListRow(
                    title = "${speed}x",
                    subtitle = if (abs(speed - PlaybackSpeeds.DEFAULT_SPEED) < SPEED_EPSILON) {
                        "Normal"
                    } else {
                        null
                    },
                    modifier = Modifier.background(
                        if (isSelected) ZyroTheme.colors.accentContainer else Color.Transparent,
                    ),
                    trailing = if (isSelected) {
                        {
                            Icon(
                                imageVector = ZyroIcons.Check,
                                contentDescription = "Selected",
                                tint = ZyroTheme.colors.accent,
                                modifier = Modifier.size(CHECK_ICON_SIZE_DP.dp),
                            )
                        }
                    } else {
                        null
                    },
                    onClick = { onSelectSpeed(speed) },
                )
            }
        }
    }
}
