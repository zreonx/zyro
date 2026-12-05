package com.zyro.feature.player.presentation.components

import android.graphics.Bitmap
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.RenderEffect
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.SurfaceView
import android.view.TextureView
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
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
import com.zyro.core.model.VisualEnhancerPreferences
import com.zyro.playback.api.VideoDimensions
import kotlin.math.max

private const val RATIO_16_9_VALUE = 16f / 9f
private const val RATIO_4_3_VALUE = 4f / 3f
private const val AUDIO_BADGE_SIZE_DP = 84
private const val AUDIO_ICON_SIZE_DP = 36
private const val NIGHT_AMBER_HEX = 0x26FFB347
private const val CONTRAST_CENTER = 128f
private const val WARMTH_SCALE = 48f
private const val MATRIX_SIZE = 20
private const val IDX_R_SCALE = 0
private const val IDX_R_OFFSET = 4
private const val IDX_G_SCALE = 6
private const val IDX_G_OFFSET = 9
private const val IDX_B_SCALE = 12
private const val IDX_B_OFFSET = 14
private const val IDX_A_SCALE = 18

/**
 * Cinema canvas hosting a native [SurfaceView] (or [TextureView] when mirror/color transforms
 * are active) with configurable aspect ratio, zoom, night comfort overlay, and screenshot hook.
 */
@Composable
fun VideoSurfaceCanvas(
    videoDimensions: VideoDimensions,
    aspectRatioMode: VideoAspectRatioMode,
    zoomScale: Float,
    isPlaying: Boolean,
    isAudioOnlyMode: Boolean,
    mediaTitle: String,
    visualEnhancer: VisualEnhancerPreferences,
    captureTrigger: Int,
    onScreenshotCaptured: (Bitmap?) -> Unit,
    onSurfaceCreated: (SurfaceView) -> Unit,
    onSurfaceDisposed: (SurfaceView) -> Unit,
    onTextureCreated: (TextureView) -> Unit,
    onTextureDisposed: (TextureView) -> Unit,
    modifier: Modifier = Modifier,
) {
    val requiresTexture = visualEnhancer.mirrorHorizontal || visualEnhancer.hasColorAdjustments
    var surfaceViewRef by remember { mutableStateOf<SurfaceView?>(null) }
    var textureViewRef by remember { mutableStateOf<TextureView?>(null) }

    BindSurfaceOrTexture(
        requiresTexture = requiresTexture,
        surfaceViewRef = surfaceViewRef,
        textureViewRef = textureViewRef,
        onSurfaceCreated = onSurfaceCreated,
        onSurfaceDisposed = onSurfaceDisposed,
        onTextureCreated = onTextureCreated,
        onTextureDisposed = onTextureDisposed,
    )

    LaunchedEffect(captureTrigger) {
        if (captureTrigger > 0) {
            captureCurrentFrame(
                textureView = if (requiresTexture) textureViewRef else null,
                surfaceView = if (!requiresTexture) surfaceViewRef else null,
                onCaptured = onScreenshotCaptured,
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clipToBounds(),
        contentAlignment = Alignment.Center,
    ) {
        val containerAspect = if (maxHeight.value > 0f) {
            maxWidth.value / maxHeight.value
        } else {
            RATIO_16_9_VALUE
        }
        val targetAspect = resolveTargetAspectRatio(videoDimensions, aspectRatioMode, containerAspect)
        val fillZoom = computeFillZoomIfNeeded(aspectRatioMode, videoDimensions.aspectRatio, containerAspect)
        val combinedScale = (zoomScale * fillZoom).coerceAtLeast(1f)

        PlayerRenderView(
            requiresTexture = requiresTexture,
            fillContainer = targetAspect == null || aspectRatioMode == VideoAspectRatioMode.FILL,
            targetAspect = targetAspect,
            combinedScale = combinedScale,
            isPlaying = isPlaying,
            visualEnhancer = visualEnhancer,
            onSurfaceRef = { surfaceViewRef = it },
            onTextureRef = { textureViewRef = it },
        )

        if (visualEnhancer.nightModeEnabled && !isAudioOnlyMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(NIGHT_AMBER_HEX)),
            )
        }

        if (isAudioOnlyMode) {
            AudioOnlyBackdrop(title = mediaTitle)
        }
    }
}

@Composable
private fun BindSurfaceOrTexture(
    requiresTexture: Boolean,
    surfaceViewRef: SurfaceView?,
    textureViewRef: TextureView?,
    onSurfaceCreated: (SurfaceView) -> Unit,
    onSurfaceDisposed: (SurfaceView) -> Unit,
    onTextureCreated: (TextureView) -> Unit,
    onTextureDisposed: (TextureView) -> Unit,
) {
    DisposableEffect(requiresTexture, surfaceViewRef) {
        val view = if (!requiresTexture) surfaceViewRef else null
        if (view != null) {
            onSurfaceCreated(view)
        }
        onDispose {
            if (view != null) {
                onSurfaceDisposed(view)
            }
        }
    }

    DisposableEffect(requiresTexture, textureViewRef) {
        val view = if (requiresTexture) textureViewRef else null
        if (view != null) {
            onTextureCreated(view)
        }
        onDispose {
            if (view != null) {
                onTextureDisposed(view)
            }
        }
    }
}

@Composable
private fun PlayerRenderView(
    requiresTexture: Boolean,
    fillContainer: Boolean,
    targetAspect: Float?,
    combinedScale: Float,
    isPlaying: Boolean,
    visualEnhancer: VisualEnhancerPreferences,
    onSurfaceRef: (SurfaceView) -> Unit,
    onTextureRef: (TextureView) -> Unit,
) {
    val mirrorMultiplier = if (visualEnhancer.mirrorHorizontal) -1f else 1f
    val gpuEffect = resolveGpuRenderEffect(visualEnhancer)

    val baseModifier = if (!fillContainer && targetAspect != null) {
        Modifier.aspectRatio(targetAspect)
    } else {
        Modifier.fillMaxSize()
    }.graphicsLayer {
        scaleX = combinedScale * mirrorMultiplier
        scaleY = combinedScale
        if (gpuEffect != null) {
            renderEffect = gpuEffect
        }
    }

    if (requiresTexture) {
        AndroidView(
            factory = { context -> TextureView(context).also(onTextureRef) },
            update = { view -> view.keepScreenOn = isPlaying },
            modifier = baseModifier,
        )
    } else {
        AndroidView(
            factory = { context -> SurfaceView(context).also(onSurfaceRef) },
            update = { view -> view.keepScreenOn = isPlaying },
            modifier = baseModifier,
        )
    }
}

@Composable
private fun resolveGpuRenderEffect(
    visualEnhancer: VisualEnhancerPreferences,
): androidx.compose.ui.graphics.RenderEffect? {
    val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (!supported || !visualEnhancer.hasColorAdjustments) return null
    return remember(
        visualEnhancer.contrast,
        visualEnhancer.saturation,
        visualEnhancer.warmth,
    ) {
        buildColorRenderEffect(visualEnhancer)
    }
}

private fun captureCurrentFrame(
    textureView: TextureView?,
    surfaceView: SurfaceView?,
    onCaptured: (Bitmap?) -> Unit,
) {
    if (textureView != null && textureView.isAvailable) {
        onCaptured(runCatching { textureView.bitmap }.getOrNull())
        return
    }
    if (surfaceView != null && surfaceView.isReadyForPixelCopy()) {
        val bitmap = Bitmap.createBitmap(
            surfaceView.width,
            surfaceView.height,
            Bitmap.Config.ARGB_8888,
        )
        runCatching {
            PixelCopy.request(
                surfaceView,
                bitmap,
                { copyResult ->
                    onCaptured(if (copyResult == PixelCopy.SUCCESS) bitmap else null)
                },
                Handler(Looper.getMainLooper()),
            )
        }.onFailure {
            onCaptured(null)
        }
        return
    }
    onCaptured(null)
}

private fun SurfaceView.isReadyForPixelCopy(): Boolean =
    width > 0 && height > 0 && holder.surface.isValid

@RequiresApi(Build.VERSION_CODES.S)
private fun buildColorRenderEffect(
    prefs: VisualEnhancerPreferences,
): androidx.compose.ui.graphics.RenderEffect {
    val satMatrix = ColorMatrix().apply { setSaturation(prefs.saturation) }
    val c = prefs.contrast
    val t = (1f - c) * CONTRAST_CENTER
    val w = prefs.warmth * WARMTH_SCALE
    val adjustArray = FloatArray(MATRIX_SIZE)
    adjustArray[IDX_R_SCALE] = c
    adjustArray[IDX_G_SCALE] = c
    adjustArray[IDX_B_SCALE] = c
    adjustArray[IDX_A_SCALE] = 1f
    adjustArray[IDX_R_OFFSET] = t + w
    adjustArray[IDX_G_OFFSET] = t
    adjustArray[IDX_B_OFFSET] = t - w
    satMatrix.postConcat(ColorMatrix(adjustArray))
    return RenderEffect.createColorFilterEffect(ColorMatrixColorFilter(satMatrix))
        .asComposeRenderEffect()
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
