package com.zyro.playback.api

/**
 * Reported decoded video surface dimensions.
 */
data class VideoDimensions(
    val width: Int = 0,
    val height: Int = 0,
    val pixelWidthHeightRatio: Float = 1f,
) {
    val aspectRatio: Float?
        get() = if (width > 0 && height > 0 && pixelWidthHeightRatio > 0f) {
            (width * pixelWidthHeightRatio) / height.toFloat()
        } else {
            null
        }
}
