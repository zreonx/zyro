package com.zyro.feature.home.presentation.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.FileSizeFormatter
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.designsystem.component.ZyroCard
import com.zyro.core.designsystem.component.ZyroVideoThumbnail
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.domain.media.VideoMedia

private const val CONTINUE_CARD_WIDTH_DP = 208
private const val LIST_THUMBNAIL_WIDTH_DP = 124
private const val SELECTION_INDICATOR_SIZE_DP = 22
private const val SELECTION_CHECK_SIZE_DP = 13
private const val GRID_MORE_BUTTON_SIZE_DP = 32
private const val GRID_MORE_ICON_SIZE_DP = 18

@Composable
fun ContinueWatchingCard(
    video: VideoMedia,
    thumbnailLoader: VideoThumbnailLoader?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ZyroCard(
        onClick = onClick,
        contentPadding = PaddingValues(ZyroTheme.spacing.sm),
        modifier = modifier.width(CONTINUE_CARD_WIDTH_DP.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm)) {
            ZyroVideoThumbnail(
                uri = video.uri,
                modifiedEpochSec = video.dateModifiedEpochSec,
                durationMs = video.durationMs,
                progressFraction = video.progressFraction,
                thumbnailLoader = thumbnailLoader,
                modifier = Modifier.fillMaxWidth(),
            )
            Column(
                modifier = Modifier.padding(horizontal = ZyroTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = video.title,
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = video.folderName,
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeVideoListItem(
    video: VideoMedia,
    thumbnailLoader: VideoThumbnailLoader?,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (isSelected) ZyroTheme.colors.accentContainer else Color.Transparent
    val metadataText = remember(video.folderName, video.sizeBytes) {
        "${video.folderName} • ${FileSizeFormatter.formatBytes(video.sizeBytes)}"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ZyroTheme.shapes.lg)
            .background(bgColor)
            .then(
                if (isSelected) {
                    Modifier.border(
                        width = ZyroTheme.dimens.borderHairline,
                        color = ZyroTheme.colors.accent,
                        shape = ZyroTheme.shapes.lg,
                    )
                } else {
                    Modifier
                },
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(
                horizontal = ZyroTheme.spacing.sm,
                vertical = ZyroTheme.spacing.md,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
    ) {
        ZyroVideoThumbnail(
            uri = video.uri,
            modifiedEpochSec = video.dateModifiedEpochSec,
            durationMs = video.durationMs,
            progressFraction = video.progressFraction,
            thumbnailLoader = thumbnailLoader,
            modifier = Modifier.width(LIST_THUMBNAIL_WIDTH_DP.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
        ) {
            Text(
                text = video.title,
                style = ZyroTheme.typography.bodyLarge,
                color = ZyroTheme.colors.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = metadataText,
                style = ZyroTheme.typography.caption,
                color = ZyroTheme.colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (isSelectionMode) {
            SelectionIndicator(selected = isSelected)
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (video.isFavorite) ZyroIcons.HeartFilled else ZyroIcons.Heart,
                        contentDescription = if (video.isFavorite) "Remove favorite" else "Favorite",
                        tint = if (video.isFavorite) {
                            ZyroTheme.colors.accent
                        } else {
                            ZyroTheme.colors.textTertiary
                        },
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
                IconButton(onClick = onOpenDetails) {
                    Icon(
                        imageVector = ZyroIcons.MoreVert,
                        contentDescription = "Media details",
                        tint = ZyroTheme.colors.textSecondary,
                        modifier = Modifier.size(ZyroTheme.dimens.iconMd),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeVideoGridItem(
    video: VideoMedia,
    thumbnailLoader: VideoThumbnailLoader?,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor = if (isSelected) ZyroTheme.colors.accent else ZyroTheme.colors.borderSubtle
    val bgColor = if (isSelected) ZyroTheme.colors.accentContainer else ZyroTheme.colors.surface
    val metadataText = remember(video.folderName, video.sizeBytes) {
        "${video.folderName} • ${FileSizeFormatter.formatBytes(video.sizeBytes)}"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ZyroTheme.shapes.lg)
            .background(bgColor)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = borderColor,
                shape = ZyroTheme.shapes.lg,
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(ZyroTheme.spacing.sm),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.sm),
    ) {
        ZyroVideoThumbnail(
            uri = video.uri,
            modifiedEpochSec = video.dateModifiedEpochSec,
            durationMs = video.durationMs,
            progressFraction = video.progressFraction,
            thumbnailLoader = thumbnailLoader,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ZyroTheme.spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = video.title,
                    style = ZyroTheme.typography.label,
                    color = ZyroTheme.colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = metadataText,
                    style = ZyroTheme.typography.caption,
                    color = ZyroTheme.colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onOpenDetails,
                modifier = Modifier.size(GRID_MORE_BUTTON_SIZE_DP.dp),
            ) {
                Icon(
                    imageVector = ZyroIcons.MoreVert,
                    contentDescription = "Media details",
                    tint = ZyroTheme.colors.textSecondary,
                    modifier = Modifier.size(GRID_MORE_ICON_SIZE_DP.dp),
                )
            }
        }
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    val bg = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.surfaceSubtle
    val border = if (selected) ZyroTheme.colors.accent else ZyroTheme.colors.border
    Box(
        modifier = Modifier
            .size(SELECTION_INDICATOR_SIZE_DP.dp)
            .clip(ZyroTheme.shapes.full)
            .background(bg)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = border,
                shape = ZyroTheme.shapes.full,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = ZyroIcons.Check,
                contentDescription = "Selected",
                tint = ZyroTheme.colors.onAccent,
                modifier = Modifier.size(SELECTION_CHECK_SIZE_DP.dp),
            )
        }
    }
}
