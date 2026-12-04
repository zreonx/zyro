package com.zyro.core.designsystem.component

import android.graphics.Bitmap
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme

private const val THUMBNAIL_ASPECT_RATIO = 16f / 9f
private const val BADGE_ALPHA = 0.72f

/**
 * Asynchronous 16:9 video thumbnail with duration badge and playback progress bar.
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
    val bitmap by produceState<Bitmap?>(initialValue = null, uri, modifiedEpochSec, thumbnailLoader) {
        value = thumbnailLoader?.loadThumbnail(uri, modifiedEpochSec)
    }

    Box(
        modifier = modifier
            .aspectRatio(THUMBNAIL_ASPECT_RATIO)
            .clip(ZyroTheme.shapes.md)
            .background(ZyroTheme.colors.surfaceSubtle)
            .border(
                width = 1.dp,
                color = ZyroTheme.colors.borderSubtle,
                shape = ZyroTheme.shapes.md,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val loadedBitmap = bitmap
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = ZyroIcons.Play,
                contentDescription = null,
                tint = ZyroTheme.colors.textTertiary,
                modifier = Modifier.size(22.dp),
            )
        }

        if (durationMs > 0L) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(ZyroTheme.spacing.xs)
                    .background(
                        color = Color.Black.copy(alpha = BADGE_ALPHA),
                        shape = ZyroTheme.shapes.sm,
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = TimeFormatter.formatDuration(durationMs),
                    style = ZyroTheme.typography.caption,
                    color = Color.White,
                )
            }
        }

        if (progressFraction > 0f) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.Black.copy(alpha = 0.35f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(ZyroTheme.colors.accent),
                )
            }
        }
    }
}
