package com.zyro.core.designsystem.component

import android.graphics.Bitmap
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.zyro.core.common.media.VideoThumbnailLoader
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion

private const val THUMBNAIL_ASPECT_RATIO = 16f / 9f
private const val BADGE_ALPHA = 0.78f
private const val SCRIM_BOTTOM_ALPHA = 0.45f
private const val TRACK_ALPHA = 0.32f
private const val PLACEHOLDER_ICON_SIZE_DP = 20
private const val DURATION_HPAD_DP = 6

/**
 * Asynchronous 16:9 video thumbnail with fade-in frame reveal, tabular duration badge,
 * subtle bottom scrim, and progress bar.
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
    val reducedMotion = rememberReducedMotion()
    val revealAlpha by animateFloatAsState(
        targetValue = if (bitmap != null) 1f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else ZyroTheme.motion.fastMs),
        label = "thumbnail_reveal",
    )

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
        val loadedBitmap = bitmap
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = revealAlpha },
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(28.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = SCRIM_BOTTOM_ALPHA),
                            ),
                        ),
                    ),
            )
        } else {
            Icon(
                imageVector = ZyroIcons.Play,
                contentDescription = null,
                tint = ZyroTheme.colors.textTertiary,
                modifier = Modifier.size(PLACEHOLDER_ICON_SIZE_DP.dp),
            )
        }

        if (durationMs > 0L) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = DURATION_HPAD_DP.dp, vertical = DURATION_HPAD_DP.dp)
                    .background(
                        color = Color.Black.copy(alpha = BADGE_ALPHA),
                        shape = ZyroTheme.shapes.sm,
                    )
                    .padding(horizontal = DURATION_HPAD_DP.dp, vertical = 2.dp),
            ) {
                Text(
                    text = TimeFormatter.formatDuration(durationMs),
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
                    .height(3.dp)
                    .background(Color.Black.copy(alpha = TRACK_ALPHA)),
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
