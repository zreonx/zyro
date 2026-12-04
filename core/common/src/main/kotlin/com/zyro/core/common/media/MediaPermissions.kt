package com.zyro.core.common.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Shared least-privilege storage permission utilities for local video discovery.
 */
object MediaPermissions {

    fun requiredVideoPermission(): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_VIDEO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    fun hasVideoStoragePermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, requiredVideoPermission()) ==
            PackageManager.PERMISSION_GRANTED
}
