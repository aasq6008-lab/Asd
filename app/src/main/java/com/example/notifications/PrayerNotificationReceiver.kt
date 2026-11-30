package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TITLE) ?: return
        val body = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_BODY) ?: return
        val channelId = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CHANNEL_ID)
            ?: PrayerAlarmScheduler.CHANNEL_CHIME
        val notificationId = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_NOTIFICATION_ID, 1001)

        PrayerAlarmScheduler.postNotificationNow(
            context = context,
            title = title,
            body = body,
            channelId = channelId,
            notificationId = notificationId
        )

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                PrayerAlarmScheduler.rescheduleFromDataStore(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
