package com.oleh11.vatrasmoker.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.oleh11.vatrasmoker.MainActivity
import com.oleh11.vatrasmoker.R
import com.oleh11.vatrasmoker.data.model.SmokerState

/** The one-off alert, with a kitchen-timer ding, shown when the grill gets to the set temperature. */
object TargetReachedNotification {

    private const val CHANNEL_ID = "grill_target_timer"
    private const val NOTIFICATION_ID = 1003

    fun show(context: Context, state: SmokerState) {
        val notifications = context.getSystemService(NotificationManager::class.java)
        notifications.deleteNotificationChannel("grill_target") // earlier test builds
        notifications.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, context.getString(R.string.target_channel_name), NotificationManager.IMPORTANCE_HIGH).apply {
                description = context.getString(R.string.target_channel_desc)
                // Android fixes a channel's sound when it is first created
                setSound(
                    Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/raw/${context.resources.getResourceEntryName(R.raw.timer_alert)}"),
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
            }
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val unit = state.temperatureUnit
        notifications.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_grill)
                .setContentTitle("Grill reached ${unit.format(state.targetChamberTempF)}")
                .setContentText("Grill temperature is now ${unit.format(state.currentChamberTempF)}.")
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .build()
        )
    }
}
