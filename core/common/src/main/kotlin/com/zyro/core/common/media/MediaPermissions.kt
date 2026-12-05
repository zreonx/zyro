package com.zyro.core.common.media

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Shared least-privilege storage and notification permission utilities.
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

    fun notificationPermission(): String? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        }

    fun hasNotificationPermission(context: Context): Boolean {
        val permission = notificationPermission() ?: return true
        return ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }

    fun missingStartupPermissions(context: Context): Array<String> = buildList {
        if (!hasVideoStoragePermission(context)) {
            add(requiredVideoPermission())
        }
        val notification = notificationPermission()
        if (notification != null && !hasNotificationPermission(context)) {
            add(notification)
        }
    }.toTypedArray()
}
