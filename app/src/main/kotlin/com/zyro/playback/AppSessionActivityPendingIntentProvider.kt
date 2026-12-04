package com.zyro.playback

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.zyro.MainActivity
import com.zyro.playback.session.SessionActivityPendingIntentProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Creates a [PendingIntent] targeting [MainActivity] with [MainActivity.EXTRA_OPEN_PLAYER].
 */
class AppSessionActivityPendingIntentProvider @Inject constructor(
    @ApplicationContext private val context: Context,
) : SessionActivityPendingIntentProvider {

    override fun createPlayerPendingIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_PLAYER, true)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_CODE_PLAYER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private companion object {
        const val REQUEST_CODE_PLAYER = 1001
    }
}
