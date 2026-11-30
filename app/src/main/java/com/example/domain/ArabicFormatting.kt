package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.abs

object ArabicFormatting {

    private val arabicIndicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun localizeDigits(input: String, useArabicDigits: Boolean): String {
        if (!useArabicDigits) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(arabicIndicDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatTime(
        timeMillis: Long,
        timeZoneId: String,
        use24Hour: Boolean,
        useArabicDigits: Boolean
    ): Pair<String, String> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = timeMillis
        }
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return if (use24Hour) {
            val raw = "%02d:%02d".format(hour24, minute)
            localizeDigits(raw, useArabicDigits) to ""
        } else {
            val isPm = hour24 >= 12
            val hour12 = when {
                hour24 == 0 -> 12
                hour24 > 12 -> hour24 - 12
                else -> hour24
            }
            val raw = "%d:%02d".format(hour12, minute)
            val period = if (isPm) "م" else "ص"
            localizeDigits(raw, useArabicDigits) to period
        }
    }

    fun formatCountdown(remainingMillis: Long, useArabicDigits: Boolean): String {
        val totalSeconds = (remainingMillis.coerceAtLeast(0L) / 1000L)
        val hours = totalSeconds / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        val raw = "%02d:%02d:%02d".format(hours, minutes, seconds)
        return localizeDigits(raw, useArabicDigits)
    }

    fun formatDegree(degrees: Double, useArabicDigits: Boolean): String {
        val rounded = kotlin.math.round(degrees).toInt()
        return localizeDigits("${rounded}°", useArabicDigits)
    }

    fun formatDistanceKm(km: Double, useArabicDigits: Boolean): String {
        val rounded = abs(kotlin.math.round(km)).toInt()
        val formatted = "%,d".format(rounded)
        return localizeDigits("$formatted كم", useArabicDigits)
    }
}
