package com.example.data

import com.example.model.CityLocation

object CityDirectory {

    val defaultCity = CityLocation(
        id = "makkah",
        arabicName = "مكة المكرمة",
        countryArabic = "المملكة العربية السعودية",
        latitude = 21.4225,
        longitude = 39.8262,
        timeZoneId = "Asia/Riyadh"
    )

    val cities: List<CityLocation> = listOf(
        defaultCity,
        CityLocation("madinah", "المدينة المنورة", "المملكة العربية السعودية", 24.4672, 39.6112, "Asia/Riyadh"),
        CityLocation("riyadh", "الرياض", "المملكة العربية السعودية", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("jeddah", "جدة", "المملكة العربية السعودية", 21.4858, 39.1925, "Asia/Riyadh"),
        CityLocation("dammam", "الدمام", "المملكة العربية السعودية", 26.4207, 50.0888, "Asia/Riyadh"),
        CityLocation("abha", "أبها", "المملكة العربية السعودية", 18.2164, 42.5053, "Asia/Riyadh"),
        CityLocation("cairo", "القاهرة", "مصر", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("alexandria", "الإسكندرية", "مصر", 31.2001, 29.9187, "Africa/Cairo"),
        CityLocation("dubai", "دبي", "الإمارات العربية المتحدة", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("abudhabi", "أبوظبي", "الإمارات العربية المتحدة", 24.4539, 54.3773, "Asia/Dubai"),
        CityLocation("sharjah", "الشارقة", "الإمارات العربية المتحدة", 25.3463, 55.4209, "Asia/Dubai"),
        CityLocation("doha", "الدوحة", "قطر", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("kuwait", "مدينة الكويت", "الكويت", 29.3759, 47.9774, "Asia/Kuwait"),
        CityLocation("manama", "المنامة", "البحرين", 26.2285, 50.5860, "Asia/Bahrain"),
        CityLocation("muscat", "مسقط", "عُمان", 23.5880, 58.3829, "Asia/Muscat"),
        CityLocation("amman", "عمّان", "الأردن", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("jerusalem", "القدس", "فلسطين", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("baghdad", "بغداد", "العراق", 33.3152, 44.3661, "Asia/Baghdad"),
        CityLocation("erbil", "أربيل", "العراق", 36.1911, 44.0092, "Asia/Baghdad"),
        CityLocation("damascus", "دمشق", "سوريا", 33.5138, 36.2765, "Asia/Damascus"),
        CityLocation("beirut", "بيروت", "لبنان", 33.8938, 35.5018, "Asia/Beirut"),
        CityLocation("sanaa", "صنعاء", "اليمن", 15.3694, 44.1910, "Asia/Aden"),
        CityLocation("khartoum", "الخرطوم", "السودان", 15.5007, 32.5599, "Africa/Khartoum"),
        CityLocation("tripoli", "طرابلس", "ليبيا", 32.8872, 13.1913, "Africa/Tripoli"),
        CityLocation("tunis", "تونس", "تونس", 36.8065, 10.1815, "Africa/Tunis"),
        CityLocation("algiers", "الجزائر", "الجزائر", 36.7538, 3.0588, "Africa/Algiers"),
        CityLocation("rabat", "الرباط", "المغرب", 34.0209, -6.8416, "Africa/Casablanca"),
        CityLocation("casablanca", "الدار البيضاء", "المغرب", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("marrakesh", "مراكش", "المغرب", 31.6295, -7.9811, "Africa/Casablanca"),
        CityLocation("nouakchott", "نواكشوط", "موريتانيا", 18.0735, -15.9582, "Africa/Nouakchott"),
        CityLocation("istanbul", "إسطنبول", "تركيا", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("ankara", "أنقرة", "تركيا", 39.9334, 32.8597, "Europe/Istanbul"),
        CityLocation("kuala_lumpur", "كوالالمبور", "ماليزيا", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("jakarta", "جاكرتا", "إندونيسيا", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("london", "لندن", "المملكة المتحدة", 51.5072, -0.1276, "Europe/London"),
        CityLocation("paris", "باريس", "فرنسا", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("berlin", "برلين", "ألمانيا", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("new_york", "نيويورك", "الولايات المتحدة", 40.7128, -74.0060, "America/New_York"),
        CityLocation("toronto", "تورنتو", "كندا", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("sydney", "سيدني", "أستراليا", -33.8688, 151.2093, "Australia/Sydney")
    )

    fun search(query: String): List<CityLocation> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return cities
        return cities.filter {
            it.arabicName.contains(trimmed, ignoreCase = true) ||
                it.countryArabic.contains(trimmed, ignoreCase = true) ||
                it.id.contains(trimmed, ignoreCase = true)
        }
    }
}
