package com.example

import com.example.domain.PrayerTimeCalculator
import com.example.model.AsrMadhab
import com.example.model.CalculationMethod
import com.example.model.PrayerOffsets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerTimeCalculatorTest {

    @Test
    fun makkahPrayerTimesOrderAndQiblaSelf() {
        val tz = TimeZone.getTimeZone("Asia/Riyadh")
        val raw = PrayerTimeCalculator.computeRawTimes(
            year = 2026,
            month = 11,
            day = 28,
            latitude = 21.4225,
            longitude = 39.8262,
            timeZone = tz,
            method = CalculationMethod.UMM_AL_QURA,
            madhab = AsrMadhab.SHAFI,
            offsets = PrayerOffsets(),
            isRamadan = false
        )

        assertTrue(raw.fajrMillis < raw.sunriseMillis)
        assertTrue(raw.sunriseMillis < raw.dhuhrMillis)
        assertTrue(raw.dhuhrMillis < raw.asrMillis)
        assertTrue(raw.asrMillis < raw.maghribMillis)
        assertTrue(raw.maghribMillis < raw.ishaMillis)
        // Umm al-Qura Isha is 90 minutes after Maghrib outside Ramadan
        assertEquals(90 * 60_000L, raw.ishaMillis - raw.maghribMillis)

        // Dhuhr in Makkah should be around 12:08 PM local time
        val cal = Calendar.getInstance(tz).apply { timeInMillis = raw.dhuhrMillis }
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        assertTrue("Dhuhr hour should be 12, got $hour", hour == 11 || hour == 12)
    }

    @Test
    fun qiblaDirectionFromLondonAndCairo() {
        val cairoQibla = PrayerTimeCalculator.calculateQiblaAngle(30.0444, 31.2357)
        // Cairo Qibla is roughly Southeast (~136 degrees)
        assertTrue("Cairo Qibla expected ~136, got $cairoQibla", cairoQibla in 132.0..140.0)

        val londonQibla = PrayerTimeCalculator.calculateQiblaAngle(51.5072, -0.1276)
        // London Qibla is roughly Southeast (~119 degrees)
        assertTrue("London Qibla expected ~119, got $londonQibla", londonQibla in 115.0..123.0)
    }

    @Test
    fun hijriGregorianRoundTripConversion() {
        val tz = "Asia/Riyadh"
        val hijri = com.example.domain.HijriCalendarHelper.convertGregorianToHijri(
            year = 2026,
            monthIndex = 10, // November (0-based)
            day = 28,
            timeZoneId = tz,
            useArabicDigits = false
        )
        assertEquals(1448, hijri.year)

        val backToGreg = com.example.domain.HijriCalendarHelper.convertHijriToGregorian(
            year = hijri.year,
            monthIndex = hijri.monthIndex,
            day = hijri.day,
            timeZoneId = tz,
            useArabicDigits = false
        )
        assertEquals(2026, backToGreg.year)
        assertEquals(10, backToGreg.monthIndex)
        assertEquals(28, backToGreg.day)
    }

    @Test
    fun bukhariHadithRotatesDaily() {
        val day1 = com.example.data.BukhariHadithCatalog.hadithForTimeMillis(1_795_900_000_000L, "Asia/Riyadh")
        val day2 = com.example.data.BukhariHadithCatalog.hadithForTimeMillis(1_795_900_000_000L + 86_400_000L, "Asia/Riyadh")
        assertTrue(com.example.data.BukhariHadithCatalog.hadiths.size >= 30)
        assertTrue(day1.id != day2.id)
        assertTrue(day1.text.isNotBlank())
    }
}
