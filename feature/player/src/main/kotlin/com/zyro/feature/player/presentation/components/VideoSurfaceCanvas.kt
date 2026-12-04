package com.zyro.feature.player.presentation.components

import android.view.SurfaceView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.zyro.core.designsystem.component.ZyroBadge
import com.zyro.core.designsystem.component.ZyroIconBadge
import com.zyro.core.designsystem.icon.ZyroIcons
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.model.VideoAspectRatioMode
import com.zyro.playback.api.VideoDimensions
import kotlin.math.max

private const val RATIO_16_9_VALUE = 16f / 9f
private const val RATIO_4_3_VALUE = 4f / 3f
private const val AUDIO_BADGE_SIZE_DP = 84
private const val AUDIO_ICON_SIZE_DP = 36

/**
 * Cinema canvas hosting a native [SurfaceView] with configurable aspect ratio, zoom, and audio-only UI.
 */
@Composable
fun VideoSurfaceCanvas(
    videoDimensions: VideoDimensions,
    aspectRatioMode: VideoAspectRatioMode,
    zoomScale: Float,
    isPlaying: Boolean,
    isAudioOnlyMode: Boolean,
    mediaTitle: String,
    onSurfaceCreated: (SurfaceView) -> Unit,
    onSurfaceDisposed: (SurfaceView) -> Unit,
    modifier: Modifier = Modifier,
) {
    var surfaceViewRef by remember { mutableStateOf<SurfaceView?>(null) }

    DisposableEffect(surfaceViewRef) {
        val currentView = surfaceViewRef
        if (currentView != null) {
            onSurfaceCreated(currentView)
        }
        onDispose {
            if (currentView != null) {
                onSurfaceDisposed(currentView)
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        val containerAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else RATIO_16_9_VALUE
        val targetAspect = resolveTargetAspectRatio(videoDimensions, aspectRatioMode, containerAspect)
        val fillZoom = computeFillZoomIfNeeded(aspectRatioMode, videoDimensions.aspectRatio, containerAspect)
        val combinedScale = (zoomScale * fillZoom).coerceAtLeast(1f)

        val videoModifier = if (targetAspect != null && aspectRatioMode != VideoAspectRatioMode.FILL) {
            Modifier.aspectRatio(targetAspect)
        } else {
            Modifier.fillMaxSize()
        }

        AndroidView(
            factory = { context ->
                SurfaceView(context).also { view ->
                    surfaceViewRef = view
                }
            },
            update = { view ->
                view.keepScreenOn = isPlaying
            },
            modifier = videoModifier.graphicsLayer {
                scaleX = combinedScale
                scaleY = combinedScale
            },
        )

        if (isAudioOnlyMode) {
            AudioOnlyBackdrop(title = mediaTitle)
        }
    }
}

@Composable
private fun AudioOnlyBackdrop(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ZyroTheme.colors.background),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(ZyroTheme.spacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.md),
        ) {
            ZyroIconBadge(
                icon = ZyroIcons.Headphones,
                size = AUDIO_BADGE_SIZE_DP.dp,
                iconSize = AUDIO_ICON_SIZE_DP.dp,
                containerColor = ZyroTheme.colors.accentContainer,
                iconTint = ZyroTheme.colors.accent,
                borderColor = ZyroTheme.colors.border,
            )
            ZyroBadge(text = "Audio-Only Mode")
            Text(
                text = title,
                style = ZyroTheme.typography.title,
                color = ZyroTheme.colors.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun resolveTargetAspectRatio(
    dimensions: VideoDimensions,
    mode: VideoAspectRatioMode,
    containerAspect: Float,
): Float? = when (mode) {
    VideoAspectRatioMode.FIT,
    VideoAspectRatioMode.ZOOM,
    VideoAspectRatioMode.ORIGINAL,
    -> dimensions.aspectRatio
    VideoAspectRatioMode.RATIO_16_9 -> RATIO_16_9_VALUE
    VideoAspectRatioMode.RATIO_4_3 -> RATIO_4_3_VALUE
    VideoAspectRatioMode.FILL -> containerAspect
}

private fun computeFillZoomIfNeeded(
    mode: VideoAspectRatioMode,
    videoAspect: Float?,
    containerAspect: Float,
): Float {
    if (mode != VideoAspectRatioMode.ZOOM || videoAspect == null || videoAspect <= 0f) {
        return 1f
    }
    return max(containerAspect / videoAspect, videoAspect / containerAspect)
}
