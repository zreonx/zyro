package com.zyro.core.common.playback

import android.view.SurfaceView

/**
 * Abstraction for attaching and detaching an Android [SurfaceView] to the active video player
 * without exposing Media3 types to UI feature modules.
 */
interface VideoSurfaceBinder {
    fun attach(surfaceView: SurfaceView)

    fun detach(surfaceView: SurfaceView)

    fun onPlayerSurfaceLeft()
}
