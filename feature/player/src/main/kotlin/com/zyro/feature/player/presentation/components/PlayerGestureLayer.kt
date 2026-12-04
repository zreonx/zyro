package com.zyro.feature.player.presentation.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.zyro.core.model.GesturePreferences
import com.zyro.feature.player.presentation.PlayerUiEvent
import kotlin.math.abs

private const val EDGE_EXCLUSION_DP = 32
private const val HORIZONTAL_SEEK_SENSITIVITY_MS = 90_000f
private const val VERTICAL_STEP_SENSITIVITY = 1.2f
private const val MIN_ZOOM = 1.0f
private const val MAX_ZOOM = 3.0f
private const val MIN_BRIGHTNESS = 0.05f
private const val ZOOM_EPSILON = 0.01f
private const val TWO_FINGER_TAP_ZOOM_TOLERANCE = 0.08f
private const val POINTER_COUNT_TWO = 2

private enum class DragMode {
    NONE,
    HORIZONTAL_SEEK,
    VERTICAL_BRIGHTNESS,
    VERTICAL_VOLUME,
}

private class GestureSessionState(
    val startPositionMs: Long,
    var brightness: Float,
    var volume: Float,
    var zoomScale: Float,
) {
    var dragMode: DragMode = DragMode.NONE
    var totalDx: Float = 0f
    var totalDy: Float = 0f
    var lastSeekPreview: Long = startPositionMs
    var maxPointerCount: Int = 1
    var totalZoomDelta: Float = 1f
}

private class GestureSnapshot(
    val isLocked: State<Boolean>,
    val gestures: State<GesturePreferences>,
    val positionMs: State<Long>,
    val durationMs: State<Long>,
    val zoomScale: State<Float>,
    val brightness: State<Float>,
    val volume: State<Float>,
)

private class GestureLayerCallbacks(
    val snapshot: GestureSnapshot,
    val onEvent: (PlayerUiEvent) -> Unit,
    val onBrightnessChange: (Float) -> Unit,
    val onVolumeChange: (Float) -> Unit,
) {
    val isLocked: State<Boolean> get() = snapshot.isLocked
    val gestures: State<GesturePreferences> get() = snapshot.gestures
    val positionMs: State<Long> get() = snapshot.positionMs
    val durationMs: State<Long> get() = snapshot.durationMs
    val zoomScale: State<Float> get() = snapshot.zoomScale
    val brightness: State<Float> get() = snapshot.brightness
    val volume: State<Float> get() = snapshot.volume
}

/**
 * Non-conflicting gesture detector for playback controls, seek, brightness, volume, speed boost, and zoom.
 */
@Composable
fun PlayerGestureLayer(
    isLocked: Boolean,
    gestures: GesturePreferences,
    currentPositionMs: Long,
    durationMs: Long,
    currentZoomScale: Float,
    currentBrightness: Float,
    currentVolumeFraction: Float,
    onEvent: (PlayerUiEvent) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val edgePx = with(LocalDensity.current) { EDGE_EXCLUSION_DP.dp.toPx() }
    val snapshot = GestureSnapshot(
        isLocked = rememberUpdatedState(isLocked),
        gestures = rememberUpdatedState(gestures),
        positionMs = rememberUpdatedState(currentPositionMs),
        durationMs = rememberUpdatedState(durationMs),
        zoomScale = rememberUpdatedState(currentZoomScale),
        brightness = rememberUpdatedState(currentBrightness),
        volume = rememberUpdatedState(currentVolumeFraction),
    )
    val callbacks = GestureLayerCallbacks(
        snapshot = snapshot,
        onEvent = onEvent,
        onBrightnessChange = onBrightnessChange,
        onVolumeChange = onVolumeChange,
    )
    var isBoosting by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { callbacks.onEvent(PlayerUiEvent.OnToggleControls) },
                    onDoubleTap = { offset ->
                        handleDoubleTap(offset.x >= size.width / 2f, callbacks)
                    },
                    onLongPress = {
                        if (canUseFeature(callbacks, callbacks.gestures.value.longPressSpeedBoostEnabled)) {
                            isBoosting = true
                            callbacks.onEvent(PlayerUiEvent.OnStartSpeedBoost)
                        }
                    },
                    onPress = {
                        tryAwaitRelease()
                        if (isBoosting) {
                            isBoosting = false
                            callbacks.onEvent(PlayerUiEvent.OnEndSpeedBoost)
                        }
                    },
                )
            }
            .pointerInput(edgePx) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!isInsideEdgeMargin(down.position, size, edgePx)) {
                        runGestureSession(down.position, callbacks)
                    }
                }
            },
    )
}

private fun handleDoubleTap(forward: Boolean, callbacks: GestureLayerCallbacks) {
    if (canUseFeature(callbacks, callbacks.gestures.value.doubleTapSeekEnabled)) {
        callbacks.onEvent(PlayerUiEvent.OnDoubleTapSeek(forward = forward))
    }
}

private fun canUseFeature(callbacks: GestureLayerCallbacks, featureEnabled: Boolean): Boolean =
    !callbacks.isLocked.value && callbacks.gestures.value.gesturesEnabled && featureEnabled

private fun isInsideEdgeMargin(position: Offset, size: IntSize, edgePx: Float): Boolean =
    position.x < edgePx ||
        position.x > size.width - edgePx ||
        position.y < edgePx ||
        position.y > size.height - edgePx

private suspend fun AwaitPointerEventScope.runGestureSession(
    startPos: Offset,
    callbacks: GestureLayerCallbacks,
) {
    val session = GestureSessionState(
        startPositionMs = callbacks.positionMs.value,
        brightness = callbacks.brightness.value,
        volume = callbacks.volume.value,
        zoomScale = callbacks.zoomScale.value,
    )

    var pressed = awaitPointerEvent().also { updateSessionPointers(it, session) }
        .changes.filter { it.pressed }

    while (pressed.isNotEmpty()) {
        val currentEvent = currentEvent
        if (pressed.size >= POINTER_COUNT_TWO) {
            processMultiTouch(currentEvent, pressed, session, callbacks)
        } else if (!callbacks.isLocked.value && callbacks.gestures.value.gesturesEnabled) {
            processSinglePointer(
                change = pressed.first(),
                startX = startPos.x,
                slop = viewConfiguration.touchSlop,
                session = session,
                callbacks = callbacks,
            )
        }
        pressed = awaitPointerEvent().also { updateSessionPointers(it, session) }
            .changes.filter { it.pressed }
    }

    finalizeGestureSession(session, viewConfiguration.touchSlop, callbacks)
}

private fun updateSessionPointers(event: PointerEvent, session: GestureSessionState) {
    session.maxPointerCount = maxOf(session.maxPointerCount, event.changes.size)
}

private fun processMultiTouch(
    event: PointerEvent,
    pressed: List<PointerInputChange>,
    session: GestureSessionState,
    callbacks: GestureLayerCallbacks,
) {
    val zoomChange = event.calculateZoom()
    session.totalZoomDelta *= zoomChange
    val pinchEnabled = canUseFeature(callbacks, callbacks.gestures.value.pinchZoomEnabled)
    if (pinchEnabled && abs(zoomChange - 1f) > ZOOM_EPSILON) {
        session.zoomScale = (session.zoomScale * zoomChange).coerceIn(MIN_ZOOM, MAX_ZOOM)
        callbacks.onEvent(PlayerUiEvent.OnPinchZoomChanged(session.zoomScale))
        pressed.forEach { if (it.positionChanged()) it.consume() }
    }
}

private fun AwaitPointerEventScope.processSinglePointer(
    change: PointerInputChange,
    startX: Float,
    slop: Float,
    session: GestureSessionState,
    callbacks: GestureLayerCallbacks,
) {
    val dx = change.position.x - change.previousPosition.x
    val dy = change.position.y - change.previousPosition.y
    session.totalDx += dx
    session.totalDy += dy

    if (session.dragMode == DragMode.NONE && (abs(session.totalDx) > slop || abs(session.totalDy) > slop)) {
        session.dragMode = resolveDragMode(
            totalDx = session.totalDx,
            totalDy = session.totalDy,
            startX = startX,
            width = size.width.toFloat(),
            gestures = callbacks.gestures.value,
        )
    }

    when (session.dragMode) {
        DragMode.HORIZONTAL_SEEK -> applyHorizontalSeek(change, session, callbacks)
        DragMode.VERTICAL_BRIGHTNESS -> applyBrightnessDrag(change, dy, session, callbacks)
        DragMode.VERTICAL_VOLUME -> applyVolumeDrag(change, dy, session, callbacks)
        DragMode.NONE -> Unit
    }
}

private fun AwaitPointerEventScope.applyHorizontalSeek(
    change: PointerInputChange,
    session: GestureSessionState,
    callbacks: GestureLayerCallbacks,
) {
    val width = size.width.toFloat().coerceAtLeast(1f)
    val deltaMs = ((session.totalDx / width) * HORIZONTAL_SEEK_SENSITIVITY_MS).toLong()
    val maxPos = callbacks.durationMs.value.coerceAtLeast(session.startPositionMs)
    session.lastSeekPreview = (session.startPositionMs + deltaMs).coerceIn(0L, maxPos)
    callbacks.onEvent(PlayerUiEvent.OnGestureSeekPreview(session.lastSeekPreview, deltaMs))
    change.consume()
}

private fun AwaitPointerEventScope.applyBrightnessDrag(
    change: PointerInputChange,
    dy: Float,
    session: GestureSessionState,
    callbacks: GestureLayerCallbacks,
) {
    val height = size.height.toFloat().coerceAtLeast(1f)
    val deltaFraction = (-dy / height) * VERTICAL_STEP_SENSITIVITY
    session.brightness = (session.brightness + deltaFraction).coerceIn(MIN_BRIGHTNESS, 1f)
    callbacks.onBrightnessChange(session.brightness)
    callbacks.onEvent(PlayerUiEvent.OnShowBrightnessHud(session.brightness))
    change.consume()
}

private fun AwaitPointerEventScope.applyVolumeDrag(
    change: PointerInputChange,
    dy: Float,
    session: GestureSessionState,
    callbacks: GestureLayerCallbacks,
) {
    val height = size.height.toFloat().coerceAtLeast(1f)
    val deltaFraction = (-dy / height) * VERTICAL_STEP_SENSITIVITY
    session.volume = (session.volume + deltaFraction).coerceIn(0f, 1f)
    callbacks.onVolumeChange(session.volume)
    callbacks.onEvent(PlayerUiEvent.OnShowVolumeHud(session.volume))
    change.consume()
}

private fun finalizeGestureSession(
    session: GestureSessionState,
    slop: Float,
    callbacks: GestureLayerCallbacks,
) {
    if (session.dragMode == DragMode.HORIZONTAL_SEEK) {
        callbacks.onEvent(PlayerUiEvent.OnGestureSeekCommit(session.lastSeekPreview))
        return
    }
    val minimalDrag = abs(session.totalDx) < slop && abs(session.totalDy) < slop
    val minimalZoom = abs(session.totalZoomDelta - 1f) < TWO_FINGER_TAP_ZOOM_TOLERANCE
    val isTwoFingerTap = session.maxPointerCount == POINTER_COUNT_TWO && minimalDrag && minimalZoom
    val lockAllowed = callbacks.gestures.value.gesturesEnabled && callbacks.gestures.value.twoFingerLockEnabled
    if (isTwoFingerTap && lockAllowed) {
        callbacks.onEvent(PlayerUiEvent.OnToggleLock)
    }
}

private fun resolveDragMode(
    totalDx: Float,
    totalDy: Float,
    startX: Float,
    width: Float,
    gestures: GesturePreferences,
): DragMode = when {
    abs(totalDx) > abs(totalDy) && gestures.horizontalSwipeSeekEnabled ->
        DragMode.HORIZONTAL_SEEK
    abs(totalDy) > abs(totalDx) && startX < width / 2f && gestures.verticalBrightnessEnabled ->
        DragMode.VERTICAL_BRIGHTNESS
    abs(totalDy) > abs(totalDx) && startX >= width / 2f && gestures.verticalVolumeEnabled ->
        DragMode.VERTICAL_VOLUME
    else -> DragMode.NONE
}
