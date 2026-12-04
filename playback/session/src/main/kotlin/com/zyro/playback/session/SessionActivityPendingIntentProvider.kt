package com.zyro.playback.session

import android.app.PendingIntent

/**
 * Provides a [PendingIntent] that opens ZYRO's active player screen from media notifications.
 */
interface SessionActivityPendingIntentProvider {
    fun createPlayerPendingIntent(): PendingIntent
}
