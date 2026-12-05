package com.zyro.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme

private const val THUMBNAIL_ASPECT_RATIO = 16f / 9f
private const val BADGE_ALPHA = 0.78f
private const val SCRIM_BOTTOM_ALPHA = 0.45f
private const val TRACK_ALPHA = 0.32f
private const val PLACEHOLDER_ICON_SIZE_DP = 20
private const val DURATION_HPAD_DP = 6
private const val SCRIM_HEIGHT_DP = 28
private const val PROGRESS_HEIGHT_DP = 3
private const val DURATION_VPAD_DP = 2

private val ThumbnailBottomScrimBrush = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color.Black.copy(alpha = SCRIM_BOTTOM_ALPHA)),
)
private val ThumbnailBadgeBackground = Color.Black.copy(alpha = BADGE_ALPHA)
private val ThumbnailTrackBackground = Color.Black.copy(alpha = TRACK_ALPHA)

/**
 * Asynchronous 16:9 video thumbnail with synchronous L1 cache reveal,
 * tabular duration badge, subtle bottom scrim, and progress bar.
 */
@Composable
fun ZyroVideoThumbnail(
    uri: String,
    modifiedEpochSec: Long,
    durationMs: Long,
    progressFraction: Float,
    thumbnailLoader: VideoThumbnailLoader?,
    modifier: Modifier = Modifier,
) {
    var imageBitmap by remember(uri, modifiedEpochSec, thumbnailLoader) {
        mutableStateOf(
            thumbnailLoader?.getCachedThumbnail(uri, modifiedEpochSec)?.asImageBitmap(),
        )
    }

    LaunchedEffect(uri, modifiedEpochSec, thumbnailLoader) {
        if (imageBitmap == null && thumbnailLoader != null) {
            thumbnailLoader.loadThumbnail(uri, modifiedEpochSec)?.let { loaded ->
                imageBitmap = loaded.asImageBitmap()
            }
        }
    }

    val durationLabel = remember(durationMs) {
        if (durationMs > 0L) TimeFormatter.formatDuration(durationMs) else ""
    }

    Box(
        modifier = modifier
            .aspectRatio(THUMBNAIL_ASPECT_RATIO)
            .clip(ZyroTheme.shapes.md)
            .background(ZyroTheme.colors.surfaceSubtle)
            .border(
                width = ZyroTheme.dimens.borderHairline,
                color = ZyroTheme.colors.borderSubtle,
                shape = ZyroTheme.shapes.md,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val loadedImage = imageBitmap
        if (loadedImage != null) {
            Image(
                bitmap = loadedImage,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Low,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(SCRIM_HEIGHT_DP.dp)
                    .background(ThumbnailBottomScrimBrush),
            )
        } else {
            Icon(
                imageVector = ZyroIcons.Play,
                contentDescription = null,
                tint = ZyroTheme.colors.textTertiary,
                modifier = Modifier.size(PLACEHOLDER_ICON_SIZE_DP.dp),
            )
        }

        if (durationLabel.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = DURATION_HPAD_DP.dp, vertical = DURATION_HPAD_DP.dp)
                    .background(
                        color = ThumbnailBadgeBackground,
                        shape = ZyroTheme.shapes.sm,
                    )
                    .padding(horizontal = DURATION_HPAD_DP.dp, vertical = DURATION_VPAD_DP.dp),
            ) {
                Text(
                    text = durationLabel,
                    style = ZyroTheme.typography.numeric,
                    color = Color.White,
                )
            }
        }

        if (progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(PROGRESS_HEIGHT_DP.dp)
                    .background(ThumbnailTrackBackground),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .height(PROGRESS_HEIGHT_DP.dp)
                        .background(ZyroTheme.colors.accent),
                )
            }
        }
    }
}
