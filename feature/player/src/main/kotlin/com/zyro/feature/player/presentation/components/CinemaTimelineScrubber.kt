package com.zyro.feature.player.presentation.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.zyro.core.common.playback.TimeFormatter
import com.zyro.core.designsystem.theme.ZyroTheme
import com.zyro.core.designsystem.theme.rememberReducedMotion
import com.zyro.playback.api.AbRepeatRange
import kotlin.math.roundToInt

private const val TRACK_REST_DP = 4
private const val TRACK_ACTIVE_DP = 6
private const val THUMB_REST_DP = 6
private const val THUMB_ACTIVE_DP = 8
private const val THUMB_HALO_EXTRA_DP = 5
private const val TOUCH_HEIGHT_DP = 32
private const val INACTIVE_TRACK_ALPHA = 0.24f
private const val BUFFER_TRACK_ALPHA = 0.42f
private const val HALO_ALPHA = 0.28f
private const val AB_MARKER_ALPHA = 0.72f
private const val PILL_BG_ALPHA = 0.88f
private const val PILL_BORDER_ALPHA = 0.20f
private const val PILL_HORIZONTAL_MARGIN_PX = 40
private const val PILL_OFFSET_Y_DP = -34

/**
 * Precision cinema timeline scrubber with buffered progress, A-B repeat markers,
 * live floating preview pill, and tappable total/remaining duration.
 */
@Composable
fun CinemaTimelineScrubber(
    positionMs: Long,
    bufferedPositionMs: Long,
    durationMs: Long,
    abRepeat: AbRepeatRange,
    onScrubChanged: (Long) -> Unit,
    onScrubFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = durationMs > 0L
    val safeDuration = durationMs.coerceAtLeast(1L)
    val clampedPos = positionMs.coerceIn(0L, safeDuration)
    val progressFraction = if (enabled) clampedPos.toFloat() / safeDuration.toFloat() else 0f
    val bufferedFraction = computeBufferedFraction(enabled, bufferedPositionMs, safeDuration)

    var isScrubbing by remember { mutableStateOf(false) }
    var showRemaining by remember { mutableStateOf(false) }
    val reducedMotion = rememberReducedMotion()
    val animDuration = if (reducedMotion) 0 else ZyroTheme.motion.fastMs
    val haptics = LocalHapticFeedback.current

    val trackHeight by animateDpAsState(
        targetValue = if (isScrubbing) TRACK_ACTIVE_DP.dp else TRACK_REST_DP.dp,
        animationSpec = tween(durationMillis = animDuration),
        label = "scrubber_track_height",
    )
    val thumbRadius by animateDpAsState(
        targetValue = if (isScrubbing) THUMB_ACTIVE_DP.dp else THUMB_REST_DP.dp,
        animationSpec = tween(durationMillis = animDuration),
        label = "scrubber_thumb_radius",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(ZyroTheme.spacing.xs),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(TOUCH_HEIGHT_DP.dp)
                .semantics { contentDescription = "Playback timeline" }
                .pointerInput(safeDuration, enabled) {
                    if (!enabled) return@pointerInput
                    detectTapGestures { offset ->
                        val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onScrubChanged((fraction * safeDuration).toLong())
                        onScrubFinished()
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
                .pointerInput(safeDuration, enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onScrubChanged((fraction * safeDuration).toLong())
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onDragEnd = {
                            isScrubbing = false
                            onScrubFinished()
                        },
                        onDragCancel = {
                            isScrubbing = false
                            onScrubFinished()
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onScrubChanged((fraction * safeDuration).toLong())
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val offsetYPx = with(LocalDensity.current) { PILL_OFFSET_Y_DP.dp.roundToPx() }
            val maxPillX = (widthPx.roundToInt() - PILL_HORIZONTAL_MARGIN_PX)
                .coerceAtLeast(PILL_HORIZONTAL_MARGIN_PX)
            val pillX = (progressFraction * widthPx)
                .roundToInt()
                .coerceIn(PILL_HORIZONTAL_MARGIN_PX, maxPillX)

            ScrubberTrackCanvas(
                progressFraction = progressFraction,
                bufferedFraction = bufferedFraction,
                safeDuration = safeDuration,
                enabled = enabled,
                isScrubbing = isScrubbing,
                abRepeat = abRepeat,
                trackHeight = trackHeight,
                thumbRadius = thumbRadius,
            )

            ScrubTimePreviewPill(
                visible = isScrubbing && enabled,
                positionMs = clampedPos,
                animDuration = animDuration,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(pillX - PILL_HORIZONTAL_MARGIN_PX, offsetYPx) },
            )
        }

        ScrubberTimeRow(
            clampedPos = clampedPos,
            durationMs = durationMs,
            safeDuration = safeDuration,
            enabled = enabled,
            showRemaining = showRemaining,
            onToggleRemaining = { showRemaining = !showRemaining },
        )
    }
}

private fun computeBufferedFraction(
    enabled: Boolean,
    bufferedPositionMs: Long,
    safeDuration: Long,
): Float {
    if (!enabled) return 0f
    return bufferedPositionMs.coerceIn(0L, safeDuration).toFloat() / safeDuration.toFloat()
}

@Composable
private fun ScrubberTrackCanvas(
    progressFraction: Float,
    bufferedFraction: Float,
    safeDuration: Long,
    enabled: Boolean,
    isScrubbing: Boolean,
    abRepeat: AbRepeatRange,
    trackHeight: Dp,
    thumbRadius: Dp,
) {
    val accentColor = ZyroTheme.colors.accent
    val warningColor = ZyroTheme.colors.warning

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(TOUCH_HEIGHT_DP.dp),
    ) {
        val trackH = trackHeight.toPx()
        val centerY = size.height / 2f
        val trackTop = centerY - trackH / 2f
        val corner = CornerRadius(trackH / 2f, trackH / 2f)

        drawRoundRect(
            color = Color.White.copy(alpha = INACTIVE_TRACK_ALPHA),
            topLeft = Offset(0f, trackTop),
            size = Size(size.width, trackH),
            cornerRadius = corner,
        )

        if (bufferedFraction > 0f) {
            drawRoundRect(
                color = Color.White.copy(alpha = BUFFER_TRACK_ALPHA),
                topLeft = Offset(0f, trackTop),
                size = Size(size.width * bufferedFraction, trackH),
                cornerRadius = corner,
            )
        }

        if (progressFraction > 0f) {
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(0f, trackTop),
                size = Size(size.width * progressFraction, trackH),
                cornerRadius = corner,
            )
        }

        if (enabled) {
            drawAbRepeatOverlay(
                abRepeat = abRepeat,
                safeDuration = safeDuration,
                warningColor = warningColor,
                trackTop = trackTop,
                trackH = trackH,
                centerY = centerY,
                corner = corner,
            )
        }

        val thumbX = (size.width * progressFraction).coerceIn(0f, size.width)
        val thumbR = thumbRadius.toPx()
        if (isScrubbing) {
            drawCircle(
                color = accentColor.copy(alpha = HALO_ALPHA),
                radius = thumbR + THUMB_HALO_EXTRA_DP.dp.toPx(),
                center = Offset(thumbX, centerY),
            )
        }
        drawCircle(
            color = Color.White,
            radius = thumbR,
            center = Offset(thumbX, centerY),
        )
    }
}

private fun DrawScope.drawAbRepeatOverlay(
    abRepeat: AbRepeatRange,
    safeDuration: Long,
    warningColor: Color,
    trackTop: Float,
    trackH: Float,
    centerY: Float,
    corner: CornerRadius,
) {
    val pointAMs = abRepeat.pointAMs ?: return
    val fracA = pointAMs.coerceIn(0L, safeDuration).toFloat() / safeDuration
    val xA = size.width * fracA
    val pointBMs = abRepeat.pointBMs
    if (pointBMs != null && pointBMs > pointAMs) {
        val fracB = pointBMs.coerceIn(0L, safeDuration).toFloat() / safeDuration
        val xB = size.width * fracB
        drawRoundRect(
            color = warningColor.copy(alpha = AB_MARKER_ALPHA),
            topLeft = Offset(xA, trackTop),
            size = Size((xB - xA).coerceAtLeast(2f), trackH),
            cornerRadius = corner,
        )
        drawCircle(color = warningColor, radius = trackH, center = Offset(xB, centerY))
    }
    drawCircle(color = warningColor, radius = trackH, center = Offset(xA, centerY))
}

@Composable
private fun ScrubTimePreviewPill(
    visible: Boolean,
    positionMs: Long,
    animDuration: Int,
    modifier: Modifier = Modifier,
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = animDuration)),
        exit = fadeOut(animationSpec = tween(durationMillis = animDuration)),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = PILL_BG_ALPHA),
                    shape = ZyroTheme.shapes.full,
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = PILL_BORDER_ALPHA),
                    shape = ZyroTheme.shapes.full,
                )
                .padding(horizontal = ZyroTheme.spacing.md, vertical = ZyroTheme.spacing.xs),
        ) {
            Text(
                text = TimeFormatter.formatDuration(positionMs),
                style = ZyroTheme.typography.numeric,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun ScrubberTimeRow(
    clampedPos: Long,
    durationMs: Long,
    safeDuration: Long,
    enabled: Boolean,
    showRemaining: Boolean,
    onToggleRemaining: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = TimeFormatter.formatDuration(clampedPos),
            style = ZyroTheme.typography.numeric,
            color = Color.White,
        )

        val trailingTime = if (showRemaining && enabled) {
            "-${TimeFormatter.formatDuration((safeDuration - clampedPos).coerceAtLeast(0L))}"
        } else {
            TimeFormatter.formatDuration(durationMs)
        }
        Text(
            text = trailingTime,
            style = ZyroTheme.typography.numeric,
            color = Color.White.copy(alpha = AB_MARKER_ALPHA),
            modifier = Modifier
                .clickable(enabled = enabled, onClick = onToggleRemaining)
                .padding(horizontal = ZyroTheme.spacing.xs, vertical = 2.dp),
        )
    }
}
