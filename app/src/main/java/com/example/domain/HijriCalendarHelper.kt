package com.example.domain

import android.icu.util.IslamicCalendar
import java.util.Calendar
import java.util.TimeZone

data class HijriDateInfo(
    val day: Int,
    val monthIndex: Int, // 0..11
    val year: Int,
    val monthNameArabic: String,
    val weekdayArabic: String,
    val formattedArabic: String
) {
    val isRamadan: Boolean get() = monthIndex == 8
}

data class GregorianDateInfo(
    val day: Int,
    val monthIndex: Int, // 0..11
    val year: Int,
    val monthNameArabic: String,
    val weekdayArabic: String,
    val formattedArabic: String
)

object HijriCalendarHelper {

    val hijriMonths = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    val gregorianMonths = listOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    private val weekdaysArabic = mapOf(
        Calendar.SUNDAY to "الأحد",
        Calendar.MONDAY to "الإثنين",
        Calendar.TUESDAY to "الثلاثاء",
        Calendar.WEDNESDAY to "الأربعاء",
        Calendar.THURSDAY to "الخميس",
        Calendar.FRIDAY to "الجمعة",
        Calendar.SATURDAY to "السبت"
    )

    fun getHijriDate(
        timeMillis: Long,
        timeZoneId: String,
        useArabicDigits: Boolean
    ): HijriDateInfo {
        val weekday = getWeekdayArabic(timeMillis, timeZoneId)
        val (year, month, day) = try {
            val tz = android.icu.util.TimeZone.getTimeZone(timeZoneId)
            val islamic = IslamicCalendar(tz).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                timeInMillis = timeMillis
            }
            Triple(
                islamic.get(IslamicCalendar.YEAR),
                islamic.get(IslamicCalendar.MONTH).coerceIn(0, 11),
                islamic.get(IslamicCalendar.DAY_OF_MONTH)
            )
        } catch (_: Throwable) {
            val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
                this.timeInMillis = timeMillis
            }
            val jd = gregorianToJdn(
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
            jdnToHijri(jd)
        }

        val raw = "$day ${hijriMonths[month]} $year هـ"
        return HijriDateInfo(
            day = day,
            monthIndex = month,
            year = year,
            monthNameArabic = hijriMonths[month],
            weekdayArabic = weekday,
            formattedArabic = ArabicFormatting.localizeDigits(raw, useArabicDigits)
        )
    }

    fun getGregorianDateInfo(
        timeMillis: Long,
        timeZoneId: String,
        useArabicDigits: Boolean
    ): GregorianDateInfo {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            this.timeInMillis = timeMillis
        }
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val month = cal.get(Calendar.MONTH).coerceIn(0, 11)
        val year = cal.get(Calendar.YEAR)
        val weekday = weekdaysArabic[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
        val raw = "$day ${gregorianMonths[month]} $year م"
        return GregorianDateInfo(
            day = day,
            monthIndex = month,
            year = year,
            monthNameArabic = gregorianMonths[month],
            weekdayArabic = weekday,
            formattedArabic = ArabicFormatting.localizeDigits(raw, useArabicDigits)
        )
    }

    fun getGregorianArabic(
        timeMillis: Long,
        timeZoneId: String,
        useArabicDigits: Boolean
    ): String = getGregorianDateInfo(timeMillis, timeZoneId, useArabicDigits).formattedArabic

    fun getWeekdayArabic(timeMillis: Long, timeZoneId: String): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            this.timeInMillis = timeMillis
        }
        return weekdaysArabic[cal.get(Calendar.DAY_OF_WEEK)] ?: ""
    }

    fun getGregorianMonthLength(year: Int, monthIndex: Int, timeZoneId: String): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex.coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun getHijriMonthLength(year: Int, monthIndex: Int, timeZoneId: String): Int {
        return try {
            val tz = android.icu.util.TimeZone.getTimeZone(timeZoneId)
            val islamic = IslamicCalendar(tz).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                set(IslamicCalendar.YEAR, year)
                set(IslamicCalendar.MONTH, monthIndex.coerceIn(0, 11))
                set(IslamicCalendar.DAY_OF_MONTH, 1)
            }
            islamic.getActualMaximum(IslamicCalendar.DAY_OF_MONTH)
        } catch (_: Throwable) {
            if (monthIndex % 2 == 0) 30 else 29
        }
    }

    fun convertGregorianToHijri(
        year: Int,
        monthIndex: Int,
        day: Int,
        timeZoneId: String,
        useArabicDigits: Boolean
    ): HijriDateInfo {
        val maxDay = getGregorianMonthLength(year, monthIndex, timeZoneId)
        val safeDay = day.coerceIn(1, maxDay)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthIndex.coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, safeDay)
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return getHijriDate(cal.timeInMillis, timeZoneId, useArabicDigits)
    }

    fun convertHijriToGregorian(
        year: Int,
        monthIndex: Int,
        day: Int,
        timeZoneId: String,
        useArabicDigits: Boolean
    ): GregorianDateInfo {
        val maxDay = getHijriMonthLength(year, monthIndex, timeZoneId)
        val safeDay = day.coerceIn(1, maxDay)
        val millis = try {
            val tz = android.icu.util.TimeZone.getTimeZone(timeZoneId)
            val islamic = IslamicCalendar(tz).apply {
                calculationType = IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                set(IslamicCalendar.YEAR, year)
                set(IslamicCalendar.MONTH, monthIndex.coerceIn(0, 11))
                set(IslamicCalendar.DAY_OF_MONTH, safeDay)
                set(IslamicCalendar.HOUR_OF_DAY, 12)
                set(IslamicCalendar.MINUTE, 0)
                set(IslamicCalendar.SECOND, 0)
                set(IslamicCalendar.MILLISECOND, 0)
            }
            islamic.timeInMillis
        } catch (_: Throwable) {
            val jdn = hijriToJdn(year, monthIndex + 1, safeDay)
            val (gY, gM, gD) = jdnToGregorian(jdn)
            Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
                set(Calendar.YEAR, gY)
                set(Calendar.MONTH, gM - 1)
                set(Calendar.DAY_OF_MONTH, gD)
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        return getGregorianDateInfo(millis, timeZoneId, useArabicDigits)
    }

    private fun gregorianToJdn(year: Int, month1Based: Int, day: Int): Int {
        val a = (14 - month1Based) / 12
        val y = year + 4800 - a
        val m = month1Based + 12 * a - 3
        return day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    private fun jdnToGregorian(jdn: Int): Triple<Int, Int, Int> {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return Triple(year, month, day)
    }

    private fun jdnToHijri(jdn: Int): Triple<Int, Int, Int> {
        val l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month1Based = (24 * l3) / 709
        val day = l3 - (709 * month1Based) / 24
        val year = 30 * n + j - 30
        return Triple(year, (month1Based - 1).coerceIn(0, 11), day)
    }

    private fun hijriToJdn(year: Int, month1Based: Int, day: Int): Int {
        return ((11 * year + 3) / 30) + 354 * year + 30 * month1Based - ((month1Based - 1) / 2) + day + 1948440 - 385
    }
}
