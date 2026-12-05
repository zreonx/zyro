@file:Suppress("MagicNumber", "LargeClass")

package com.zyro.core.designsystem.icon

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Lightweight, custom-stroked vector icons for ZYRO to avoid pulling
 * large icon-pack dependencies into the APK.
 */
object ZyroIcons {

    val Home: ImageVector by lazy {
        strokedIcon("ZyroHome") {
            moveTo(3f, 10.5f)
            lineTo(12f, 3f)
            lineTo(21f, 10.5f)
            moveTo(5f, 9f)
            verticalLineTo(20f)
            horizontalLineTo(19f)
            verticalLineTo(9f)
            moveTo(9.5f, 20f)
            verticalLineTo(14f)
            horizontalLineTo(14.5f)
            verticalLineTo(20f)
        }
    }

    val Folder: ImageVector by lazy {
        strokedIcon("ZyroFolder") {
            moveTo(3f, 6.5f)
            curveTo(3f, 5.4f, 3.9f, 4.5f, 5f, 4.5f)
            horizontalLineTo(9.5f)
            lineTo(11.5f, 7f)
            horizontalLineTo(19f)
            curveTo(20.1f, 7f, 21f, 7.9f, 21f, 9f)
            verticalLineTo(17.5f)
            curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
            horizontalLineTo(5f)
            curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f)
            close()
        }
    }

    val Playlist: ImageVector by lazy {
        strokedIcon("ZyroPlaylist") {
            moveTo(4f, 6f)
            horizontalLineTo(16f)
            moveTo(4f, 11f)
            horizontalLineTo(16f)
            moveTo(4f, 16f)
            horizontalLineTo(11f)
            moveTo(15f, 15f)
            lineTo(20f, 18f)
            lineTo(15f, 21f)
            close()
        }
    }

    val Settings: ImageVector by lazy {
        strokedIcon("ZyroSettings") {
            moveTo(12f, 8.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 8.5f)
            close()
            moveTo(12f, 3f)
            verticalLineTo(5f)
            moveTo(12f, 19f)
            verticalLineTo(21f)
            moveTo(3f, 12f)
            horizontalLineTo(5f)
            moveTo(19f, 12f)
            horizontalLineTo(21f)
            moveTo(5.6f, 5.6f)
            lineTo(7.1f, 7.1f)
            moveTo(16.9f, 16.9f)
            lineTo(18.4f, 18.4f)
            moveTo(18.4f, 5.6f)
            lineTo(16.9f, 7.1f)
            moveTo(7.1f, 16.9f)
            lineTo(5.6f, 18.4f)
        }
    }

    val Search: ImageVector by lazy {
        strokedIcon("ZyroSearch") {
            moveTo(10.5f, 4f)
            arcTo(6.5f, 6.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.49f, 4f)
            close()
            moveTo(15.5f, 15.5f)
            lineTo(20f, 20f)
        }
    }

    val Palette: ImageVector by lazy {
        strokedIcon("ZyroPalette") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = false, 21f, 12f)
            curveTo(21f, 13.4f, 19.9f, 14.5f, 18.5f, 14.5f)
            horizontalLineTo(16f)
            curveTo(14.9f, 14.5f, 14f, 15.4f, 14f, 16.5f)
            curveTo(14f, 17.6f, 14.9f, 18.5f, 14.9f, 19.6f)
            curveTo(14.9f, 20.4f, 13.7f, 21f, 12f, 21f)
        }
    }

    val Shield: ImageVector by lazy {
        strokedIcon("ZyroShield") {
            moveTo(12f, 3f)
            lineTo(19f, 6f)
            verticalLineTo(11.5f)
            curveTo(19f, 16f, 16f, 19.4f, 12f, 21f)
            curveTo(8f, 19.4f, 5f, 16f, 5f, 11.5f)
            verticalLineTo(6f)
            close()
        }
    }

    val Sliders: ImageVector by lazy {
        strokedIcon("ZyroSliders") {
            moveTo(4f, 7f)
            horizontalLineTo(20f)
            moveTo(4f, 12f)
            horizontalLineTo(20f)
            moveTo(4f, 17f)
            horizontalLineTo(20f)
            moveTo(8f, 5f)
            verticalLineTo(9f)
            moveTo(15f, 10f)
            verticalLineTo(14f)
            moveTo(10f, 15f)
            verticalLineTo(19f)
        }
    }

    val Play: ImageVector by lazy {
        strokedIcon("ZyroPlay") {
            moveTo(7f, 5f)
            lineTo(19f, 12f)
            lineTo(7f, 19f)
            close()
        }
    }

    val Subtitles: ImageVector by lazy {
        strokedIcon("ZyroSubtitles") {
            moveTo(3f, 6f)
            horizontalLineTo(21f)
            verticalLineTo(18f)
            horizontalLineTo(3f)
            close()
            moveTo(6.5f, 11f)
            horizontalLineTo(11.5f)
            moveTo(13.5f, 11f)
            horizontalLineTo(17.5f)
            moveTo(6.5f, 14.5f)
            horizontalLineTo(14.5f)
        }
    }

    val Storage: ImageVector by lazy {
        strokedIcon("ZyroStorage") {
            moveTo(4f, 5f)
            horizontalLineTo(20f)
            verticalLineTo(10f)
            horizontalLineTo(4f)
            close()
            moveTo(4f, 14f)
            horizontalLineTo(20f)
            verticalLineTo(19f)
            horizontalLineTo(4f)
            close()
            moveTo(7.5f, 7.5f)
            horizontalLineTo(8.5f)
            moveTo(7.5f, 16.5f)
            horizontalLineTo(8.5f)
        }
    }

    val Info: ImageVector by lazy {
        strokedIcon("ZyroInfo") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
            close()
            moveTo(12f, 11f)
            verticalLineTo(16.5f)
            moveTo(12f, 7.5f)
            verticalLineTo(8.2f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        strokedIcon("ZyroChevronRight") {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    val Check: ImageVector by lazy {
        strokedIcon("ZyroCheck") {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    val Pause: ImageVector by lazy {
        strokedIcon("ZyroPause") {
            moveTo(7.5f, 5f)
            verticalLineTo(19f)
            moveTo(16.5f, 5f)
            verticalLineTo(19f)
        }
    }

    val SkipNext: ImageVector by lazy {
        strokedIcon("ZyroSkipNext") {
            moveTo(5.5f, 6f)
            lineTo(14.5f, 12f)
            lineTo(5.5f, 18f)
            close()
            moveTo(18.5f, 6f)
            verticalLineTo(18f)
        }
    }

    val SkipPrevious: ImageVector by lazy {
        strokedIcon("ZyroSkipPrevious") {
            moveTo(18.5f, 6f)
            lineTo(9.5f, 12f)
            lineTo(18.5f, 18f)
            close()
            moveTo(5.5f, 6f)
            verticalLineTo(18f)
        }
    }

    val Replay10: ImageVector by lazy {
        strokedIcon("ZyroReplay10") {
            moveTo(9f, 6f)
            lineTo(5f, 9f)
            lineTo(9f, 12f)
            moveTo(6f, 9f)
            horizontalLineTo(14f)
            curveTo(17.3f, 9f, 19.5f, 11.2f, 19.5f, 14f)
            curveTo(19.5f, 16.8f, 17.3f, 19f, 14f, 19f)
            horizontalLineTo(8f)
        }
    }

    val Forward10: ImageVector by lazy {
        strokedIcon("ZyroForward10") {
            moveTo(15f, 6f)
            lineTo(19f, 9f)
            lineTo(15f, 12f)
            moveTo(18f, 9f)
            horizontalLineTo(10f)
            curveTo(6.7f, 9f, 4.5f, 11.2f, 4.5f, 14f)
            curveTo(4.5f, 16.8f, 6.7f, 19f, 10f, 19f)
            horizontalLineTo(16f)
        }
    }

    val Repeat: ImageVector by lazy {
        strokedIcon("ZyroRepeat") {
            moveTo(17f, 4f)
            lineTo(20f, 7f)
            lineTo(17f, 10f)
            moveTo(4f, 11f)
            verticalLineTo(9f)
            curveTo(4f, 7.9f, 4.9f, 7f, 6f, 7f)
            horizontalLineTo(20f)
            moveTo(7f, 20f)
            lineTo(4f, 17f)
            lineTo(7f, 14f)
            moveTo(20f, 13f)
            verticalLineTo(15f)
            curveTo(20f, 16.1f, 19.1f, 17f, 18f, 17f)
            horizontalLineTo(4f)
        }
    }

    val RepeatOne: ImageVector by lazy {
        strokedIcon("ZyroRepeatOne") {
            moveTo(17f, 4f)
            lineTo(20f, 7f)
            lineTo(17f, 10f)
            moveTo(4f, 11f)
            verticalLineTo(9f)
            curveTo(4f, 7.9f, 4.9f, 7f, 6f, 7f)
            horizontalLineTo(20f)
            moveTo(7f, 20f)
            lineTo(4f, 17f)
            lineTo(7f, 14f)
            moveTo(20f, 13f)
            verticalLineTo(15f)
            curveTo(20f, 16.1f, 19.1f, 17f, 18f, 17f)
            horizontalLineTo(4f)
            moveTo(12f, 10f)
            verticalLineTo(14.5f)
        }
    }

    val Speed: ImageVector by lazy {
        strokedIcon("ZyroSpeed") {
            moveTo(12f, 4f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = false, 19.5f, 15f)
            moveTo(12f, 12f)
            lineTo(17f, 7f)
            moveTo(12f, 12f)
            horizontalLineTo(12.2f)
        }
    }

    val QueueList: ImageVector by lazy {
        strokedIcon("ZyroQueueList") {
            moveTo(4f, 6f)
            horizontalLineTo(20f)
            moveTo(4f, 12f)
            horizontalLineTo(16f)
            moveTo(4f, 18f)
            horizontalLineTo(12f)
        }
    }

    val ArrowBack: ImageVector by lazy {
        strokedIcon("ZyroArrowBack") {
            moveTo(19f, 12f)
            horizontalLineTo(5f)
            moveTo(11f, 6f)
            lineTo(5f, 12f)
            lineTo(11f, 18f)
        }
    }

    val Close: ImageVector by lazy {
        strokedIcon("ZyroClose") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Headphones: ImageVector by lazy {
        strokedIcon("ZyroHeadphones") {
            moveTo(4f, 14f)
            verticalLineTo(12f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 20f, 12f)
            verticalLineTo(14f)
            moveTo(4f, 14f)
            horizontalLineTo(7f)
            verticalLineTo(19f)
            horizontalLineTo(4f)
            close()
            moveTo(17f, 14f)
            horizontalLineTo(20f)
            verticalLineTo(19f)
            horizontalLineTo(17f)
            close()
        }
    }

    val AlertCircle: ImageVector by lazy {
        strokedIcon("ZyroAlertCircle") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
            close()
            moveTo(12f, 8f)
            verticalLineTo(13f)
            moveTo(12f, 16.5f)
            verticalLineTo(17.2f)
        }
    }

    val FolderOpen: ImageVector by lazy {
        strokedIcon("ZyroFolderOpen") {
            moveTo(3f, 7f)
            curveTo(3f, 5.9f, 3.9f, 5f, 5f, 5f)
            horizontalLineTo(9.5f)
            lineTo(11.5f, 7.5f)
            horizontalLineTo(19f)
            curveTo(20.1f, 7.5f, 21f, 8.4f, 21f, 9.5f)
            verticalLineTo(11f)
            moveTo(3f, 11f)
            horizontalLineTo(21f)
            lineTo(19f, 19f)
            horizontalLineTo(5f)
            close()
        }
    }

    val GridView: ImageVector by lazy {
        strokedIcon("ZyroGridView") {
            moveTo(4f, 4f)
            horizontalLineTo(10f)
            verticalLineTo(10f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(10f)
            horizontalLineTo(14f)
            close()
            moveTo(4f, 14f)
            horizontalLineTo(10f)
            verticalLineTo(20f)
            horizontalLineTo(4f)
            close()
            moveTo(14f, 14f)
            horizontalLineTo(20f)
            verticalLineTo(20f)
            horizontalLineTo(14f)
            close()
        }
    }

    val ListView: ImageVector by lazy {
        strokedIcon("ZyroListView") {
            moveTo(4f, 6f)
            horizontalLineTo(6f)
            moveTo(9f, 6f)
            horizontalLineTo(20f)
            moveTo(4f, 12f)
            horizontalLineTo(6f)
            moveTo(9f, 12f)
            horizontalLineTo(20f)
            moveTo(4f, 18f)
            horizontalLineTo(6f)
            moveTo(9f, 18f)
            horizontalLineTo(20f)
        }
    }

    val Sort: ImageVector by lazy {
        strokedIcon("ZyroSort") {
            moveTo(4f, 6f)
            horizontalLineTo(20f)
            moveTo(7f, 12f)
            horizontalLineTo(17f)
            moveTo(10f, 18f)
            horizontalLineTo(14f)
        }
    }

    val Heart: ImageVector by lazy {
        strokedIcon("ZyroHeart") {
            moveTo(12f, 20f)
            lineTo(4.8f, 12.9f)
            curveTo(3f, 11.1f, 3f, 8.1f, 4.9f, 6.4f)
            curveTo(6.6f, 4.9f, 9.2f, 5.1f, 10.8f, 6.8f)
            lineTo(12f, 8f)
            lineTo(13.2f, 6.8f)
            curveTo(14.8f, 5.1f, 17.4f, 4.9f, 19.1f, 6.4f)
            curveTo(21f, 8.1f, 21f, 11.1f, 19.2f, 12.9f)
            close()
        }
    }

    val HeartFilled: ImageVector by lazy {
        filledIcon("ZyroHeartFilled") {
            moveTo(12f, 20f)
            lineTo(4.8f, 12.9f)
            curveTo(3f, 11.1f, 3f, 8.1f, 4.9f, 6.4f)
            curveTo(6.6f, 4.9f, 9.2f, 5.1f, 10.8f, 6.8f)
            lineTo(12f, 8f)
            lineTo(13.2f, 6.8f)
            curveTo(14.8f, 5.1f, 17.4f, 4.9f, 19.1f, 6.4f)
            curveTo(21f, 8.1f, 21f, 11.1f, 19.2f, 12.9f)
            close()
        }
    }

    val Refresh: ImageVector by lazy {
        strokedIcon("ZyroRefresh") {
            moveTo(20f, 12f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 17.5f, 6.3f)
            moveTo(20f, 4f)
            verticalLineTo(8.5f)
            horizontalLineTo(15.5f)
        }
    }

    val History: ImageVector by lazy {
        strokedIcon("ZyroHistory") {
            moveTo(3.5f, 12f)
            arcTo(8.5f, 8.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 6f, 6f)
            moveTo(3.5f, 4.5f)
            verticalLineTo(8.5f)
            horizontalLineTo(7.5f)
            moveTo(12f, 7.5f)
            verticalLineTo(12f)
            lineTo(15f, 14f)
        }
    }

    val EyeOff: ImageVector by lazy {
        strokedIcon("ZyroEyeOff") {
            moveTo(3f, 3f)
            lineTo(21f, 21f)
            moveTo(10.6f, 10.6f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 13.4f, 13.4f)
            moveTo(4f, 12f)
            curveTo(6.3f, 8.2f, 9f, 6.5f, 12f, 6.5f)
            curveTo(13.5f, 6.5f, 14.9f, 7f, 16.2f, 7.9f)
            moveTo(19.9f, 12f)
            curveTo(17.7f, 15.8f, 15f, 17.5f, 12f, 17.5f)
            curveTo(10.4f, 17.5f, 9f, 17f, 7.7f, 16.1f)
        }
    }

    val Plus: ImageVector by lazy {
        strokedIcon("ZyroPlus") {
            moveTo(12f, 5f)
            verticalLineTo(19f)
            moveTo(5f, 12f)
            horizontalLineTo(19f)
        }
    }

    val Trash: ImageVector by lazy {
        strokedIcon("ZyroTrash") {
            moveTo(4f, 7f)
            horizontalLineTo(20f)
            moveTo(9f, 7f)
            verticalLineTo(4.5f)
            horizontalLineTo(15f)
            verticalLineTo(7f)
            moveTo(6f, 7f)
            lineTo(7f, 19.5f)
            horizontalLineTo(17f)
            lineTo(18f, 7f)
        }
    }

    val Lock: ImageVector by lazy {
        strokedIcon("ZyroLock") {
            moveTo(6f, 11f)
            horizontalLineTo(18f)
            verticalLineTo(20f)
            horizontalLineTo(6f)
            close()
            moveTo(8.5f, 11f)
            verticalLineTo(8f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.5f, 8f)
            verticalLineTo(11f)
        }
    }

    val Unlock: ImageVector by lazy {
        strokedIcon("ZyroUnlock") {
            moveTo(6f, 11f)
            horizontalLineTo(18f)
            verticalLineTo(20f)
            horizontalLineTo(6f)
            close()
            moveTo(8.5f, 11f)
            verticalLineTo(8f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.2f, 6.7f)
        }
    }

    val AspectRatio: ImageVector by lazy {
        strokedIcon("ZyroAspectRatio") {
            moveTo(3f, 6f)
            horizontalLineTo(21f)
            verticalLineTo(18f)
            horizontalLineTo(3f)
            close()
            moveTo(7f, 10f)
            verticalLineTo(8.5f)
            horizontalLineTo(9.5f)
            moveTo(17f, 14f)
            verticalLineTo(15.5f)
            horizontalLineTo(14.5f)
        }
    }

    val Pip: ImageVector by lazy {
        strokedIcon("ZyroPip") {
            moveTo(3f, 5f)
            horizontalLineTo(21f)
            verticalLineTo(19f)
            horizontalLineTo(3f)
            close()
            moveTo(12f, 12f)
            horizontalLineTo(18.5f)
            verticalLineTo(16.5f)
            horizontalLineTo(12f)
            close()
        }
    }

    val Timer: ImageVector by lazy {
        strokedIcon("ZyroTimer") {
            moveTo(9.5f, 3f)
            horizontalLineTo(14.5f)
            moveTo(12f, 5.5f)
            arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 5.5f)
            close()
            moveTo(12f, 9f)
            verticalLineTo(13f)
            lineTo(15f, 14.5f)
        }
    }

    val RepeatAB: ImageVector by lazy {
        strokedIcon("ZyroRepeatAB") {
            moveTo(5f, 8f)
            horizontalLineTo(19f)
            moveTo(16f, 5f)
            lineTo(19f, 8f)
            lineTo(16f, 11f)
            moveTo(19f, 16f)
            horizontalLineTo(5f)
            moveTo(8f, 13f)
            lineTo(5f, 16f)
            lineTo(8f, 19f)
        }
    }

    val Sun: ImageVector by lazy {
        strokedIcon("ZyroSun") {
            moveTo(12f, 8f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 8f)
            close()
            moveTo(12f, 3f)
            verticalLineTo(5f)
            moveTo(12f, 19f)
            verticalLineTo(21f)
            moveTo(3f, 12f)
            horizontalLineTo(5f)
            moveTo(19f, 12f)
            horizontalLineTo(21f)
        }
    }

    val Volume: ImageVector by lazy {
        strokedIcon("ZyroVolume") {
            moveTo(4f, 9.5f)
            horizontalLineTo(8f)
            lineTo(13f, 5.5f)
            verticalLineTo(18.5f)
            lineTo(8f, 14.5f)
            horizontalLineTo(4f)
            close()
            moveTo(16.5f, 9f)
            curveTo(17.8f, 10.5f, 17.8f, 13.5f, 16.5f, 15f)
            moveTo(19f, 6.5f)
            curveTo(21f, 9.5f, 21f, 14.5f, 19f, 17.5f)
        }
    }

    val AudioTrack: ImageVector by lazy {
        strokedIcon("ZyroAudioTrack") {
            moveTo(9f, 17.5f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 8.99f, 17.5f)
            close()
            moveTo(11.5f, 17.5f)
            verticalLineTo(5.5f)
            lineTo(19f, 4f)
            verticalLineTo(15.5f)
            moveTo(16.5f, 15.5f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 16.49f, 15.5f)
            close()
        }
    }

    val RotateScreen: ImageVector by lazy {
        strokedIcon("ZyroRotateScreen") {
            moveTo(17f, 4f)
            horizontalLineTo(20f)
            verticalLineTo(7f)
            moveTo(20f, 4f)
            lineTo(16.5f, 7.5f)
            moveTo(5f, 9f)
            horizontalLineTo(15f)
            verticalLineTo(19f)
            horizontalLineTo(5f)
            close()
        }
    }

    val MoreVert: ImageVector by lazy {
        filledIcon("ZyroMoreVert") {
            moveTo(12f, 5.5f)
            arcTo(1.25f, 1.25f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 5.5f)
            close()
            moveTo(12f, 11f)
            arcTo(1.25f, 1.25f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 11f)
            close()
            moveTo(12f, 16.5f)
            arcTo(1.25f, 1.25f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 16.5f)
            close()
        }
    }

    val HomeFilled: ImageVector by lazy {
        filledIcon("ZyroHomeFilled") {
            moveTo(12f, 3.2f)
            lineTo(3.5f, 10.2f)
            lineTo(4.8f, 11.7f)
            horizontalLineTo(5.5f)
            verticalLineTo(20f)
            curveTo(5.5f, 20.55f, 5.95f, 21f, 6.5f, 21f)
            horizontalLineTo(10f)
            verticalLineTo(14.5f)
            horizontalLineTo(14f)
            verticalLineTo(21f)
            horizontalLineTo(17.5f)
            curveTo(18.05f, 21f, 18.5f, 20.55f, 18.5f, 20f)
            verticalLineTo(11.7f)
            horizontalLineTo(19.2f)
            lineTo(20.5f, 10.2f)
            close()
        }
    }

    val FolderFilled: ImageVector by lazy {
        filledIcon("ZyroFolderFilled") {
            moveTo(3f, 6.5f)
            curveTo(3f, 5.4f, 3.9f, 4.5f, 5f, 4.5f)
            horizontalLineTo(9.5f)
            lineTo(11.5f, 7f)
            horizontalLineTo(19f)
            curveTo(20.1f, 7f, 21f, 7.9f, 21f, 9f)
            verticalLineTo(17.5f)
            curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
            horizontalLineTo(5f)
            curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f)
            close()
        }
    }

    val PlaylistFilled: ImageVector by lazy {
        strokedAndFilledPlaylist()
    }

    val SettingsFilled: ImageVector by lazy {
        filledIcon("ZyroSettingsFilled") {
            moveTo(12f, 8.5f)
            arcTo(3.5f, 3.5f, 0f, isMoreThanHalf = true, isPositiveArc = false, 12.01f, 8.5f)
            close()
            moveTo(10.7f, 3f)
            horizontalLineTo(13.3f)
            lineTo(14f, 5.4f)
            lineTo(16.2f, 6.3f)
            lineTo(18.3f, 5f)
            lineTo(20f, 6.7f)
            lineTo(18.7f, 8.8f)
            lineTo(19.6f, 11f)
            lineTo(21.5f, 11.7f)
            verticalLineTo(14.3f)
            lineTo(19.1f, 15f)
            lineTo(18.2f, 17.2f)
            lineTo(19.5f, 19.3f)
            lineTo(17.8f, 21f)
            lineTo(15.7f, 19.7f)
            lineTo(13.5f, 20.6f)
            lineTo(12.8f, 22f)
            horizontalLineTo(10.2f)
            lineTo(9.5f, 19.6f)
            lineTo(7.3f, 18.7f)
            lineTo(5.2f, 20f)
            lineTo(3.5f, 18.3f)
            lineTo(4.8f, 16.2f)
            lineTo(3.9f, 14f)
            lineTo(2.5f, 13.3f)
            verticalLineTo(10.7f)
            lineTo(4.9f, 10f)
            lineTo(5.8f, 7.8f)
            lineTo(4.5f, 5.7f)
            lineTo(6.2f, 4f)
            lineTo(8.3f, 5.3f)
            lineTo(10.5f, 4.4f)
            close()
        }
    }

    val ArrowUp: ImageVector by lazy {
        strokedIcon("ZyroArrowUp") {
            moveTo(12f, 19f)
            verticalLineTo(5f)
            moveTo(6.5f, 10.5f)
            lineTo(12f, 5f)
            lineTo(17.5f, 10.5f)
        }
    }

    val ArrowDown: ImageVector by lazy {
        strokedIcon("ZyroArrowDown") {
            moveTo(12f, 5f)
            verticalLineTo(19f)
            moveTo(6.5f, 13.5f)
            lineTo(12f, 19f)
            lineTo(17.5f, 13.5f)
        }
    }

    val Edit: ImageVector by lazy {
        strokedIcon("ZyroEdit") {
            moveTo(4f, 20f)
            horizontalLineTo(8.2f)
            lineTo(18.6f, 9.6f)
            curveTo(19.4f, 8.8f, 19.4f, 7.6f, 18.6f, 6.8f)
            lineTo(17.2f, 5.4f)
            curveTo(16.4f, 4.6f, 15.2f, 4.6f, 14.4f, 5.4f)
            lineTo(4f, 15.8f)
            close()
        }
    }

    val Cast: ImageVector by lazy {
        strokedIcon("ZyroCast") {
            moveTo(3f, 7.5f)
            verticalLineTo(6f)
            curveTo(3f, 4.9f, 3.9f, 4f, 5f, 4f)
            horizontalLineTo(19f)
            curveTo(20.1f, 4f, 21f, 4.9f, 21f, 6f)
            verticalLineTo(17f)
            curveTo(21f, 18.1f, 20.1f, 19f, 19f, 19f)
            horizontalLineTo(14.5f)
            moveTo(3f, 19.5f)
            horizontalLineTo(3.5f)
            moveTo(3f, 15.5f)
            curveTo(5.2f, 15.5f, 7f, 17.3f, 7f, 19.5f)
            moveTo(3f, 11.5f)
            curveTo(7.4f, 11.5f, 11f, 15.1f, 11f, 19.5f)
        }
    }

    val Equalizer: ImageVector by lazy {
        strokedIcon("ZyroEqualizer") {
            moveTo(6f, 19f)
            verticalLineTo(13f)
            moveTo(6f, 9f)
            verticalLineTo(5f)
            moveTo(4f, 11f)
            horizontalLineTo(8f)
            moveTo(12f, 19f)
            verticalLineTo(15f)
            moveTo(12f, 11f)
            verticalLineTo(5f)
            moveTo(10f, 13f)
            horizontalLineTo(14f)
            moveTo(18f, 19f)
            verticalLineTo(11f)
            moveTo(18f, 7f)
            verticalLineTo(5f)
            moveTo(16f, 9f)
            horizontalLineTo(20f)
        }
    }

    val Sparkles: ImageVector by lazy {
        strokedIcon("ZyroSparkles") {
            moveTo(12f, 3f)
            lineTo(13.8f, 8.2f)
            lineTo(19f, 10f)
            lineTo(13.8f, 11.8f)
            lineTo(12f, 17f)
            lineTo(10.2f, 11.8f)
            lineTo(5f, 10f)
            lineTo(10.2f, 8.2f)
            close()
            moveTo(18.5f, 15f)
            verticalLineTo(19f)
            moveTo(16.5f, 17f)
            horizontalLineTo(20.5f)
        }
    }

    val Moon: ImageVector by lazy {
        strokedIcon("ZyroMoon") {
            moveTo(19.5f, 14.5f)
            arcTo(7.5f, 7.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 10.5f, 4.5f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = false, 19.5f, 14.5f)
            close()
        }
    }

    val FlipHorizontal: ImageVector by lazy {
        strokedIcon("ZyroFlipHorizontal") {
            moveTo(12f, 4f)
            verticalLineTo(20f)
            moveTo(8f, 7f)
            lineTo(3.5f, 12f)
            lineTo(8f, 17f)
            close()
            moveTo(16f, 7f)
            lineTo(20.5f, 12f)
            lineTo(16f, 17f)
            close()
        }
    }

    val Camera: ImageVector by lazy {
        strokedIcon("ZyroCamera") {
            moveTo(4f, 8f)
            horizontalLineTo(7.5f)
            lineTo(9.2f, 5.5f)
            horizontalLineTo(14.8f)
            lineTo(16.5f, 8f)
            horizontalLineTo(20f)
            verticalLineTo(18.5f)
            horizontalLineTo(4f)
            close()
            moveTo(12f, 9.8f)
            arcTo(3.2f, 3.2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 9.8f)
            close()
        }
    }

    val VolumeOff: ImageVector by lazy {
        strokedIcon("ZyroVolumeOff") {
            moveTo(4f, 9.5f)
            horizontalLineTo(8f)
            lineTo(13f, 5.5f)
            verticalLineTo(18.5f)
            lineTo(8f, 14.5f)
            horizontalLineTo(4f)
            close()
            moveTo(16.5f, 9.5f)
            lineTo(20.5f, 14.5f)
            moveTo(20.5f, 9.5f)
            lineTo(16.5f, 14.5f)
        }
    }

    val Vault: ImageVector by lazy {
        strokedIcon("ZyroVault") {
            moveTo(12f, 3f)
            lineTo(19f, 6f)
            verticalLineTo(11.5f)
            curveTo(19f, 16f, 16f, 19.4f, 12f, 21f)
            curveTo(8f, 19.4f, 5f, 16f, 5f, 11.5f)
            verticalLineTo(6f)
            close()
            moveTo(12f, 9.5f)
            arcTo(1.7f, 1.7f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 9.5f)
            close()
            moveTo(12f, 13f)
            verticalLineTo(15.8f)
        }
    }

    val Globe: ImageVector by lazy {
        strokedIcon("ZyroGlobe") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
            close()
            moveTo(3.5f, 12f)
            horizontalLineTo(20.5f)
            moveTo(12f, 3f)
            curveTo(14.8f, 6f, 14.8f, 18f, 12f, 21f)
            moveTo(12f, 3f)
            curveTo(9.2f, 6f, 9.2f, 18f, 12f, 21f)
        }
    }

    val HelpCircle: ImageVector by lazy {
        strokedIcon("ZyroHelpCircle") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.99f, 3f)
            close()
            moveTo(9.5f, 9.2f)
            curveTo(9.5f, 7.8f, 10.6f, 7f, 12f, 7f)
            curveTo(13.4f, 7f, 14.5f, 7.9f, 14.5f, 9.2f)
            curveTo(14.5f, 10.6f, 12f, 11.1f, 12f, 13f)
            moveTo(12f, 16.5f)
            verticalLineTo(17.2f)
        }
    }

    val FileText: ImageVector by lazy {
        strokedIcon("ZyroFileText") {
            moveTo(6f, 3.5f)
            horizontalLineTo(14.5f)
            lineTo(18f, 7f)
            verticalLineTo(20.5f)
            horizontalLineTo(6f)
            close()
            moveTo(14.5f, 3.5f)
            verticalLineTo(7f)
            horizontalLineTo(18f)
            moveTo(9f, 11.5f)
            horizontalLineTo(15f)
            moveTo(9f, 15.5f)
            horizontalLineTo(15f)
        }
    }

    private fun strokedAndFilledPlaylist(): ImageVector = ImageVector.Builder(
        name = "ZyroPlaylistFilled",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 6f)
            horizontalLineTo(16f)
            moveTo(4f, 11f)
            horizontalLineTo(16f)
            moveTo(4f, 16f)
            horizontalLineTo(11f)
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(15f, 14.5f)
            lineTo(20.5f, 18f)
            lineTo(15f, 21.5f)
            close()
        }
    }.build()

    private fun strokedIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.65f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    private fun filledIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            pathBuilder = block,
        )
    }.build()
}
