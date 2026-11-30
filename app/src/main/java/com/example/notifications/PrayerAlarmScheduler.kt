package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.BukhariHadithCatalog
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.domain.ArabicFormatting
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerTimeCalculator
import com.example.model.PrayerAlertMode
import com.example.model.PrayerType
import java.util.Calendar
import java.util.TimeZone

object PrayerAlarmScheduler {

    const val CHANNEL_CHIME = "prayer_alerts_chime"
    const val CHANNEL_VIBRATE = "prayer_alerts_vibrate"
    const val CHANNEL_SILENT = "prayer_alerts_silent"
    const val CHANNEL_PRE_REMINDER = "prayer_pre_reminders"
    const val CHANNEL_DAILY_HADITH = "daily_bukhari_hadith"

    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_CHANNEL_ID = "extra_channel_id"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    private const val MAX_REQUEST_CODE = 4000

    fun ensureNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val chimeUri = Uri.parse("android.resource://${context.packageName}/${R.raw.adhan_chime}")
        val audioAttrs = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()

        val chimeChannel = NotificationChannel(
            CHANNEL_CHIME,
            "تنبيهات الأذان بالصوت",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات دخول وقت الصلاة مع صوت التنبيه الهادئ"
            setSound(chimeUri, audioAttrs)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 300, 150, 300)
        }

        val vibrateChannel = NotificationChannel(
            CHANNEL_VIBRATE,
            "تنبيهات الصلاة بالاهتزاز",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "إشعارات دخول وقت الصلاة بالاهتزاز فقط"
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 350, 200, 350)
        }

        val silentChannel = NotificationChannel(
            CHANNEL_SILENT,
            "إشعارات الصلاة الصامتة",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "إشعارات صامتة لدخول وقت الصلاة"
            setSound(null, null)
            enableVibration(false)
        }

        val preReminderChannel = NotificationChannel(
            CHANNEL_PRE_REMINDER,
            "تذكيرات ما قبل الصلاة والقيام",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "تذكير ذكي قبل موعد الأذان بوقت محدد وفي الثلث الأخير من الليل"
            enableVibration(true)
        }

        val hadithChannel = NotificationChannel(
            CHANNEL_DAILY_HADITH,
            "حديث اليوم من صحيح البخاري",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "إشعار يومي يتضمن حديثاً شريفاً من صحيح البخاري"
            enableVibration(true)
        }

        nm.createNotificationChannels(
            listOf(chimeChannel, vibrateChannel, silentChannel, preReminderChannel, hadithChannel)
        )
    }

    suspend fun rescheduleFromDataStore(context: Context) {
        val settings = UserPreferencesRepository(context).getCurrentSettings()
        scheduleUpcomingAlarms(context, settings)
    }

    fun scheduleUpcomingAlarms(context: Context, settings: UserSettings) {
        ensureNotificationChannels(context)
        cancelAllScheduledAlarms(context)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()
        val tz = TimeZone.getTimeZone(settings.city.timeZoneId)

        if (settings.dailyHadithEnabled) {
            scheduleDailyBukhariHadith(context, alarmManager, settings, tz, now)
        }

        if (!settings.alerts.notificationsEnabled) return

        val channelId = when (settings.alerts.alertMode) {
            PrayerAlertMode.ADHAN_CHIME -> CHANNEL_CHIME
            PrayerAlertMode.VIBRATE -> CHANNEL_VIBRATE
            PrayerAlertMode.SILENT -> CHANNEL_SILENT
        }

        // Schedule for today (0) and tomorrow (1) to bridge midnight seamlessly
        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = now
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val hijri = HijriCalendarHelper.getHijriDate(
                cal.timeInMillis,
                settings.city.timeZoneId,
                settings.useArabicDigits
            )
            val raw = PrayerTimeCalculator.computeRawTimes(
                year = cal.get(Calendar.YEAR),
                month = cal.get(Calendar.MONTH) + 1,
                day = cal.get(Calendar.DAY_OF_MONTH),
                latitude = settings.city.latitude,
                longitude = settings.city.longitude,
                timeZone = tz,
                method = settings.calculationMethod,
                madhab = settings.asrMadhab,
                offsets = settings.offsets,
                isRamadan = hijri.isRamadan
            )

            PrayerType.entries.forEach { prayer ->
                if (settings.alerts.isEnabled(prayer)) {
                    val triggerAt = raw.millisFor(prayer)
                    if (triggerAt > now + 5_000L) {
                        val (timeStr, period) = ArabicFormatting.formatTime(
                            triggerAt,
                            settings.city.timeZoneId,
                            settings.use24Hour,
                            settings.useArabicDigits
                        )
                        val fullTime = if (period.isEmpty()) timeStr else "$timeStr $period"
                        val title = if (prayer == PrayerType.SUNRISE) {
                            "أشرقت الشمس • ${settings.city.arabicName}"
                        } else {
                            "حان الآن موعد صلاة ${prayer.arabicName}"
                        }
                        val body = if (prayer == PrayerType.SUNRISE) {
                            "وقت الشروق ($fullTime) حسب توقيت ${settings.city.arabicName}."
                        } else {
                            "أذان ${prayer.arabicName} الساعة $fullTime حسب توقيت ${settings.city.arabicName}."
                        }
                        val reqCode = 1000 + dayOffset * 10 + prayer.ordinal
                        scheduleSingleAlarm(
                            context = context,
                            alarmManager = alarmManager,
                            requestCode = reqCode,
                            triggerAtMillis = triggerAt,
                            title = title,
                            body = body,
                            channelId = channelId
                        )
                    }

                    // Pre-prayer smart reminder for the 5 obligatory prayers
                    val preMin = settings.alerts.preReminderMinutes
                    if (prayer.isFard && preMin > 0) {
                        val preTriggerAt = raw.millisFor(prayer) - preMin * 60_000L
                        if (preTriggerAt > now + 5_000L) {
                            val preStr = ArabicFormatting.localizeDigits(
                                preMin.toString(),
                                settings.useArabicDigits
                            )
                            val reqCode = 2000 + dayOffset * 10 + prayer.ordinal
                            scheduleSingleAlarm(
                                context = context,
                                alarmManager = alarmManager,
                                requestCode = reqCode,
                                triggerAtMillis = preTriggerAt,
                                title = "اقترب وقت صلاة ${prayer.arabicName}",
                                body = "متبقي $preStr دقائق على أذان ${prayer.arabicName} في ${settings.city.arabicName}.",
                                channelId = CHANNEL_PRE_REMINDER
                            )
                        }
                    }
                }
            }

            // Optional Qiyam (Last Third of Night) smart reminder
            if (settings.alerts.qiyamReminderEnabled && raw.lastThirdMillis > now + 5_000L) {
                val (qiyamStr, qPeriod) = ArabicFormatting.formatTime(
                    raw.lastThirdMillis,
                    settings.city.timeZoneId,
                    settings.use24Hour,
                    settings.useArabicDigits
                )
                val fullQiyam = if (qPeriod.isEmpty()) qiyamStr else "$qiyamStr $qPeriod"
                scheduleSingleAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = 3000 + dayOffset,
                    triggerAtMillis = raw.lastThirdMillis,
                    title = "دخل الثلث الأخير من الليل",
                    body = "وقت قيام الليل والدعاء المستجاب ($fullQiyam) في ${settings.city.arabicName}.",
                    channelId = CHANNEL_PRE_REMINDER
                )
            }
        }
    }

    private fun scheduleDailyBukhariHadith(
        context: Context,
        alarmManager: AlarmManager,
        settings: UserSettings,
        tz: TimeZone,
        nowMillis: Long
    ) {
        for (dayOffset in 0..2) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, dayOffset)
                set(Calendar.HOUR_OF_DAY, settings.dailyHadithHour)
                set(Calendar.MINUTE, settings.dailyHadithMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis > nowMillis + 5_000L) {
                val hadith = BukhariHadithCatalog.hadithForTimeMillis(
                    cal.timeInMillis,
                    settings.city.timeZoneId
                )
                val numStr = ArabicFormatting.localizeDigits(
                    hadith.hadithNumber.toString(),
                    settings.useArabicDigits
                )
                scheduleSingleAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = 3500 + dayOffset,
                    triggerAtMillis = cal.timeInMillis,
                    title = "حديث اليوم • صحيح البخاري ($numStr)",
                    body = "${hadith.narrator}: ${hadith.text}",
                    channelId = CHANNEL_DAILY_HADITH
                )
            }
        }
    }

    fun cancelAllScheduledAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (dayOffset in 0..2) {
            if (dayOffset <= 1) {
                PrayerType.entries.forEach { prayer ->
                    cancelAlarm(context, alarmManager, 1000 + dayOffset * 10 + prayer.ordinal)
                    cancelAlarm(context, alarmManager, 2000 + dayOffset * 10 + prayer.ordinal)
                }
                cancelAlarm(context, alarmManager, 3000 + dayOffset)
            }
            cancelAlarm(context, alarmManager, 3500 + dayOffset)
        }
    }

    private fun cancelAlarm(context: Context, alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, PrayerNotificationReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        channelId: String
    ) {
        val intent = Intent(context, PrayerNotificationReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_CHANNEL_ID, channelId)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode % MAX_REQUEST_CODE)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    fun postNotificationNow(
        context: Context,
        title: String,
        body: String,
        channelId: String,
        notificationId: Int
    ) {
        ensureNotificationChannels(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_mosque)
            .setColor(0xFF1D4ED8.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted on Android 13+
        }
    }

    fun sendTestNotification(context: Context, settings: UserSettings) {
        val channelId = when (settings.alerts.alertMode) {
            PrayerAlertMode.ADHAN_CHIME -> CHANNEL_CHIME
            PrayerAlertMode.VIBRATE -> CHANNEL_VIBRATE
            PrayerAlertMode.SILENT -> CHANNEL_SILENT
        }
        postNotificationNow(
            context = context,
            title = "تنبيه تجريبي • درب النجاة",
            body = "نظام الإشعارات الذكي مفعّل حسب موقعك: ${settings.city.arabicName} (${settings.calculationMethod.arabicName}).",
            channelId = channelId,
            notificationId = 9999
        )
    }

    fun sendTestHadithNotification(context: Context, settings: UserSettings) {
        val hadith = BukhariHadithCatalog.hadithForTimeMillis(
            System.currentTimeMillis(),
            settings.city.timeZoneId
        )
        val numStr = ArabicFormatting.localizeDigits(
            hadith.hadithNumber.toString(),
            settings.useArabicDigits
        )
        postNotificationNow(
            context = context,
            title = "حديث اليوم • صحيح البخاري ($numStr)",
            body = "${hadith.narrator}: ${hadith.text}",
            channelId = CHANNEL_DAILY_HADITH,
            notificationId = 9998
        )
    }
}
