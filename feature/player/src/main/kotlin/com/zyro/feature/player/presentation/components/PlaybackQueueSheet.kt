package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroDivider
import com.zyro.core.designsystem.component.ZyroListRow
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.playback.api.PlaybackMediaItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackQueueSheet(
    queue: List<PlaybackMediaItem>,
    currentIndex: Int,
    onSelectItem: (Int) -> Unit,
    onRemoveItem: (Int) -> Unit,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ZyroTheme.spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Playback Queue",
                    style = ZyroTheme.typography.title,
                    color = ZyroTheme.colors.textPrimary,
                )
                Text(
                    text = "${queue.size} items",
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                )
            }
            ZyroDivider()
            if (queue.isEmpty()) {
                Text(
                    text = "No videos in the current queue.",
                    style = ZyroTheme.typography.body,
                    color = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.padding(ZyroTheme.spacing.lg),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = ZyroTheme.spacing.md),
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
                            leadingIcon = if (isCurrent) ZyroIcons.Play else null,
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
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            },
                            onClick = { onSelectItem(index) },
                        )
                        if (index < queue.lastIndex) {
                            ZyroDivider()
                        }
                    }
                }
            }
        }
    }
}
