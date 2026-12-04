package com.zyro.core.media

import android.content.Context
import com.zyro.core.common.media.MediaPermissions

/**
 * Version-aware runtime permission helper using least-privilege media permissions.
 */
object StoragePermissionHelper {

    fun requiredVideoPermission(): String = MediaPermissions.requiredVideoPermission()

    fun hasVideoStoragePermission(context: Context): Boolean =
        MediaPermissions.hasVideoStoragePermission(context)
}
