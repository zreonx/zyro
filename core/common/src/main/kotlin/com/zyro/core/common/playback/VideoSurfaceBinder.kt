package com.zyro.core.common.playback

import android.view.SurfaceView
import android.view.TextureView

/**
 * Abstraction for attaching and detaching a [SurfaceView] or [TextureView] to the active
 * video player without exposing Media3 types to UI feature modules.
 */
interface VideoSurfaceBinder {
    fun attach(surfaceView: SurfaceView)

    fun detach(surfaceView: SurfaceView)

    fun attachTexture(textureView: TextureView) = Unit

    fun detachTexture(textureView: TextureView) = Unit

    fun onPlayerSurfaceLeft()
}
