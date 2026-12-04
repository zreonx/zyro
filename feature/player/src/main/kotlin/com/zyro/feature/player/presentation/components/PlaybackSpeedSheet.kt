package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackSpeeds
import kotlin.math.abs

private const val SPEED_EPSILON = 0.01f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackSpeedSheet(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ZyroTheme.colors.surface,
        contentColor = ZyroTheme.colors.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = ZyroTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
        ) {
            Text(
                text = "Playback Speed",
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.lg),
            )
            ZyroDivider()
            LazyColumn(
                contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md),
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
                        trailing = if (isSelected) {
                            {
                                Icon(
                                    imageVector = ZyroIcons.Check,
                                    contentDescription = "Selected",
                                    tint = ZyroTheme.colors.accent,
                                    modifier = Modifier.size(18.dp),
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
}
