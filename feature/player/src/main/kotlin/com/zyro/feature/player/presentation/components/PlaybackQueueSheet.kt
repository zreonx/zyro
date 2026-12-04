package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.component.ZyroModalBottomSheet
import com.zyro.core.designsystem.component.ZyroSheetHeader
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackMediaItem

private const val QUEUE_BADGE_SIZE_DP = 32
private const val QUEUE_ICON_SIZE_DP = 16
private const val REMOVE_ICON_SIZE_DP = 18

@Composable
fun PlaybackQueueSheet(
    queue: List<PlaybackMediaItem>,
    currentIndex: Int,
    onSelectItem: (Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ZyroModalBottomSheet(onDismissRequest = onDismiss) {
        ZyroSheetHeader(
            title = "Playback Queue",
            subtitle = "${queue.size} items",
        )
        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
        if (queue.isEmpty()) {
            Text(
                text = "No videos in the current queue.",
                style = ZyroTheme.typography.body,
                color = ZyroTheme.colors.textSecondary,
                modifier = Modifier.padding(ZyroTheme.spacing.xl),
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(vertical = ZyroTheme.spacing.xs),
            ) {
                itemsIndexed(
                    items = queue,
                    key = { index, item -> "${item.id}_$index" },
                ) { index, item ->
                    val isCurrent = index == currentIndex
                    val subtitle = buildString {
                        append("#${index + 1}")
                        if (item.durationMs > 0L) {
                            append(" • ")
                            append(TimeFormatter.formatDuration(item.durationMs))
                        }
                    }
                    ZyroListRow(
                        title = item.title,
                        subtitle = subtitle,
                        modifier = Modifier.background(
                            if (isCurrent) ZyroTheme.colors.accentContainer else Color.Transparent,
                        ),
                        leadingContent = if (isCurrent) {
                            {
                                ZyroIconBadge(
                                    icon = ZyroIcons.Play,
                                    size = QUEUE_BADGE_SIZE_DP.dp,
                                    iconSize = QUEUE_ICON_SIZE_DP.dp,
                                    containerColor = ZyroTheme.colors.accent,
                                    iconTint = ZyroTheme.colors.onAccent,
                                    borderColor = ZyroTheme.colors.accent,
                                )
                            }
                        } else {
                            null
                        },
                        trailing = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
                            ) {
                                if (isCurrent) {
                                    ZyroBadge(text = "Playing")
                                }
                                IconButton(
                                    onClick = { onRemoveItem(index) },
                                    modifier = Modifier.semantics {
                                        contentDescription = "Remove ${item.title}"
                                    },
                                ) {
                                    Icon(
                                        imageVector = ZyroIcons.Close,
                                        contentDescription = null,
                                        tint = ZyroTheme.colors.textSecondary,
                                        modifier = Modifier.size(REMOVE_ICON_SIZE_DP.dp),
                                    )
                                }
                            }
                        },
                        onClick = { onSelectItem(index) },
                    )
                    if (index < queue.lastIndex) {
                        ZyroDivider(color = ZyroTheme.colors.borderSubtle)
                    }
                }
            }
        }
    }
}
