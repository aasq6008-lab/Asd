package com.example.domain

import com.example.model.AsrMadhab
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerAlerts
import com.example.model.PrayerEntry
import com.example.model.PrayerOffsets
import com.example.model.PrayerType
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private const val KAABA_LAT = 21.422487
    private const val KAABA_LON = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    data class RawDayTimes(
        val fajrMillis: Long,
        val sunriseMillis: Long,
        val dhuhrMillis: Long,
        val asrMillis: Long,
        val maghribMillis: Long,
        val ishaMillis: Long,
        val midnightMillis: Long,
        val lastThirdMillis: Long
    ) {
        fun millisFor(type: PrayerType): Long = when (type) {
            PrayerType.FAJR -> fajrMillis
            PrayerType.SUNRISE -> sunriseMillis
            PrayerType.DHUHR -> dhuhrMillis
            PrayerType.ASR -> asrMillis
            PrayerType.MAGHRIB -> maghribMillis
            PrayerType.ISHA -> ishaMillis
        }
    }

    fun calculateDaySchedule(
        nowMillis: Long,
        dayOffset: Int,
        city: CityLocation,
        method: CalculationMethod,
        madhab: AsrMadhab,
        offsets: PrayerOffsets,
        alerts: PrayerAlerts,
        use24Hour: Boolean,
        useArabicDigits: Boolean
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val targetCal = Calendar.getInstance(tz).apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        val year = targetCal.get(Calendar.YEAR)
        val month = targetCal.get(Calendar.MONTH) + 1
        val day = targetCal.get(Calendar.DAY_OF_MONTH)

        val hijri = HijriCalendarHelper.getHijriDate(targetCal.timeInMillis, city.timeZoneId, useArabicDigits)
        val gregorian = HijriCalendarHelper.getGregorianArabic(targetCal.timeInMillis, city.timeZoneId, useArabicDigits)
        val weekday = HijriCalendarHelper.getWeekdayArabic(targetCal.timeInMillis, city.timeZoneId)

        val rawToday = computeRawTimes(
            year = year,
            month = month,
            day = day,
            latitude = city.latitude,
            longitude = city.longitude,
            timeZone = tz,
            method = method,
            madhab = madhab,
            offsets = offsets,
            isRamadan = hijri.isRamadan
        )

        // Determine next prayer and previous prayer for progress bar & countdown (when dayOffset == 0)
        var nextPrayer: PrayerType? = null
        var nextPrayerTimeMillis: Long? = null
        var previousPrayerTimeMillis: Long? = null
        var currentPeriodPrayer: PrayerType = PrayerType.ISHA

        if (dayOffset == 0) {
            val ordered = PrayerType.entries
            val firstUpcoming = ordered.firstOrNull { rawToday.millisFor(it) > nowMillis }
            if (firstUpcoming != null) {
                nextPrayer = firstUpcoming
                nextPrayerTimeMillis = rawToday.millisFor(firstUpcoming)
                val idx = ordered.indexOf(firstUpcoming)
                if (idx > 0) {
                    val prev = ordered[idx - 1]
                    previousPrayerTimeMillis = rawToday.millisFor(prev)
                    currentPeriodPrayer = prev
                } else {
                    // Before Fajr: previous was yesterday's Isha
                    val yestCal = (targetCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
                    val yestHijri = HijriCalendarHelper.getHijriDate(yestCal.timeInMillis, city.timeZoneId, useArabicDigits)
                    val rawYesterday = computeRawTimes(
                        year = yestCal.get(Calendar.YEAR),
                        month = yestCal.get(Calendar.MONTH) + 1,
                        day = yestCal.get(Calendar.DAY_OF_MONTH),
                        latitude = city.latitude,
                        longitude = city.longitude,
                        timeZone = tz,
                        method = method,
                        madhab = madhab,
                        offsets = offsets,
                        isRamadan = yestHijri.isRamadan
                    )
                    previousPrayerTimeMillis = rawYesterday.ishaMillis
                    currentPeriodPrayer = PrayerType.ISHA
                }
            } else {
                // After Isha: next prayer is tomorrow's Fajr
                val tomCal = (targetCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val tomHijri = HijriCalendarHelper.getHijriDate(tomCal.timeInMillis, city.timeZoneId, useArabicDigits)
                val rawTomorrow = computeRawTimes(
                    year = tomCal.get(Calendar.YEAR),
                    month = tomCal.get(Calendar.MONTH) + 1,
                    day = tomCal.get(Calendar.DAY_OF_MONTH),
                    latitude = city.latitude,
                    longitude = city.longitude,
                    timeZone = tz,
                    method = method,
                    madhab = madhab,
                    offsets = offsets,
                    isRamadan = tomHijri.isRamadan
                )
                nextPrayer = PrayerType.FAJR
                nextPrayerTimeMillis = rawTomorrow.fajrMillis
                previousPrayerTimeMillis = rawToday.ishaMillis
                currentPeriodPrayer = PrayerType.ISHA
            }
        }

        val entries = PrayerType.entries.map { type ->
            val tMillis = rawToday.millisFor(type)
            val (formatted, period) = ArabicFormatting.formatTime(
                timeMillis = tMillis,
                timeZoneId = city.timeZoneId,
                use24Hour = use24Hour,
                useArabicDigits = useArabicDigits
            )
            val passed = when {
                dayOffset < 0 -> true
                dayOffset > 0 -> false
                else -> tMillis <= nowMillis
            }
            val isNextToday = dayOffset == 0 && nextPrayer == type && nextPrayerTimeMillis == tMillis
            PrayerEntry(
                type = type,
                timeMillis = tMillis,
                formattedTime = formatted,
                periodLabel = period,
                isPassed = passed,
                isNext = isNextToday,
                alertEnabled = alerts.isEnabled(type)
            )
        }

        val (midTime, midPeriod) = ArabicFormatting.formatTime(
            rawToday.midnightMillis, city.timeZoneId, use24Hour, useArabicDigits
        )
        val (thirdTime, thirdPeriod) = ArabicFormatting.formatTime(
            rawToday.lastThirdMillis, city.timeZoneId, use24Hour, useArabicDigits
        )

        return DailyPrayerSchedule(
            dayOffset = dayOffset,
            gregorianArabic = gregorian,
            hijriArabic = hijri.formattedArabic,
            weekdayArabic = weekday,
            prayers = entries,
            midnightFormatted = if (midPeriod.isEmpty()) midTime else "$midTime $midPeriod",
            lastThirdFormatted = if (thirdPeriod.isEmpty()) thirdTime else "$thirdTime $thirdPeriod",
            nextPrayer = nextPrayer,
            nextPrayerTimeMillis = nextPrayerTimeMillis,
            previousPrayerTimeMillis = previousPrayerTimeMillis,
            currentPeriodPrayer = currentPeriodPrayer
        )
    }

    fun computeRawTimes(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: TimeZone,
        method: CalculationMethod,
        madhab: AsrMadhab,
        offsets: PrayerOffsets,
        isRamadan: Boolean
    ): RawDayTimes {
        val dayStartCal = Calendar.getInstance(timeZone).apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = timeZone.getOffset(dayStartCal.timeInMillis) / 3_600_000.0
        val jd = julianDay(year, month, day) - longitude / (15.0 * 24.0)

        // Initial approximations in day-fraction
        val noonHours = computeMidDay(jd + 0.5, tzOffsetHours, longitude)
        val sunriseHours = computeSunAngleTime(jd + 0.25, latitude, longitude, tzOffsetHours, 0.833, ccw = true)
        val sunsetHours = computeSunAngleTime(jd + 0.75, latitude, longitude, tzOffsetHours, 0.833, ccw = false)

        val dhuhrHours = noonHours
        val asrHours = computeAsrTime(jd + 0.55, latitude, longitude, tzOffsetHours, madhab.shadowFactor)

        // Night length for high-latitude fallback
        val nightHours = (sunriseHours + 24.0 - sunsetHours).let { if (it > 24.0) it - 24.0 else it }

        var fajrHours = computeSunAngleTime(jd + 0.2, latitude, longitude, tzOffsetHours, method.fajrAngle, ccw = true)
        if (fajrHours.isNaN() || (sunriseHours - fajrHours) > nightHours * (method.fajrAngle / 60.0)) {
            // Night-portion safeguard for extreme latitudes
            fajrHours = sunriseHours - nightHours * (method.fajrAngle / 60.0)
        }

        val intervalMin = if (isRamadan && method.ramadanIshaIntervalMinutes != null) {
            method.ramadanIshaIntervalMinutes
        } else {
            method.ishaIntervalMinutes
        }

        var ishaHours = if (intervalMin != null) {
            sunsetHours + (intervalMin / 60.0)
        } else {
            val angle = method.ishaAngle ?: 17.0
            val rawIsha = computeSunAngleTime(jd + 0.8, latitude, longitude, tzOffsetHours, angle, ccw = false)
            if (rawIsha.isNaN() || (rawIsha - sunsetHours) > nightHours * (angle / 60.0)) {
                sunsetHours + nightHours * (angle / 60.0)
            } else {
                rawIsha
            }
        }

        // Next day's sunrise/fajr for Midnight and Last Third of Night
        val nextFajrHours = run {
            val rawNext = computeSunAngleTime(jd + 1.2, latitude, longitude, tzOffsetHours, method.fajrAngle, ccw = true)
            if (rawNext.isNaN()) fajrHours + 24.0 else rawNext + 24.0
        }

        fun toMillis(hours: Double, extraOffsetMin: Int): Long {
            val totalMinutes = (hours * 60.0).roundToLong() + extraOffsetMin
            return dayStartCal.timeInMillis + totalMinutes * 60_000L
        }

        val fajrMillis = toMillis(fajrHours, offsets.fajr)
        val sunriseMillis = toMillis(sunriseHours, offsets.sunrise)
        val dhuhrMillis = toMillis(dhuhrHours, offsets.dhuhr)
        val asrMillis = toMillis(asrHours, offsets.asr)
        val maghribMillis = toMillis(sunsetHours, offsets.maghrib)
        val ishaMillis = toMillis(ishaHours, offsets.isha)

        val nextFajrMillis = toMillis(nextFajrHours, offsets.fajr)
        val nightDurationMillis = (nextFajrMillis - maghribMillis).coerceAtLeast(1L)
        val midnightMillis = maghribMillis + nightDurationMillis / 2L
        val lastThirdMillis = nextFajrMillis - nightDurationMillis / 3L

        return RawDayTimes(
            fajrMillis = fajrMillis,
            sunriseMillis = sunriseMillis,
            dhuhrMillis = dhuhrMillis,
            asrMillis = asrMillis,
            maghribMillis = maghribMillis,
            ishaMillis = ishaMillis,
            midnightMillis = midnightMillis,
            lastThirdMillis = lastThirdMillis
        )
    }

    fun calculateQiblaAngle(latitude: Double, longitude: Double): Double {
        val phiK = Math.toRadians(KAABA_LAT)
        val lambdaK = Math.toRadians(KAABA_LON)
        val phi = Math.toRadians(latitude)
        val lambda = Math.toRadians(longitude)

        val y = sin(lambdaK - lambda)
        val x = cos(phi) * tan(phiK) - sin(phi) * cos(lambdaK - lambda)
        val angle = Math.toDegrees(atan2(y, x))
        return (angle + 360.0) % 360.0
    }

    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Double {
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return EARTH_RADIUS_KM * c
    }

    private fun julianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        return decl to eqt
    }

    private fun computeMidDay(jd: Double, tzOffset: Double, longitude: Double): Double {
        val (_, eqt) = sunPosition(jd)
        return fixHour(12.0 - eqt) + tzOffset - longitude / 15.0
    }

    private fun computeSunAngleTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffset: Double,
        angle: Double,
        ccw: Boolean
    ): Double {
        val (decl, _) = sunPosition(jd)
        val noon = computeMidDay(jd, tzOffset, longitude)
        val num = -sinDeg(angle) - sinDeg(decl) * sinDeg(latitude)
        val den = cosDeg(decl) * cosDeg(latitude)
        val cosH = num / den
        if (cosH < -1.0 || cosH > 1.0) return Double.NaN
        val t = (1.0 / 15.0) * acosDeg(cosH)
        return noon + if (ccw) -t else t
    }

    private fun computeAsrTime(
        jd: Double,
        latitude: Double,
        longitude: Double,
        tzOffset: Double,
        shadowFactor: Int
    ): Double {
        val (decl, _) = sunPosition(jd)
        val angle = -acotDeg(shadowFactor + tanDeg(kotlin.math.abs(latitude - decl)))
        return computeSunAngleTime(jd, latitude, longitude, tzOffset, angle, ccw = false)
    }

    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun acotDeg(x: Double) = atan(1.0 / x) * 180.0 / PI

    private fun fixAngle(a: Double): Double {
        var r = a - 360.0 * floor(a / 360.0)
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(a: Double): Double {
        var r = a - 24.0 * floor(a / 24.0)
        if (r < 0) r += 24.0
        return r
    }
}
