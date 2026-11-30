package com.example.model

enum class PrayerType(
    val id: String,
    val arabicName: String,
    val isFard: Boolean
) {
    FAJR("fajr", "الفجر", true),
    SUNRISE("sunrise", "الشروق", false),
    DHUHR("dhuhr", "الظهر", true),
    ASR("asr", "العصر", true),
    MAGHRIB("maghrib", "المغرب", true),
    ISHA("isha", "العشاء", true)
}

enum class PrayerAlertMode(
    val id: String,
    val arabicName: String
) {
    ADHAN_CHIME("chime", "إشعار مع صوت التنبيه"),
    VIBRATE("vibrate", "اهتزاز وإشعار فقط"),
    SILENT("silent", "إشعار صامت");

    companion object {
        fun fromId(id: String?): PrayerAlertMode =
            entries.firstOrNull { it.id == id } ?: ADHAN_CHIME
    }
}

enum class CalculationMethod(
    val id: String,
    val arabicName: String,
    val subtitle: String,
    val fajrAngle: Double,
    val ishaAngle: Double?,
    val ishaIntervalMinutes: Int?,
    val ramadanIshaIntervalMinutes: Int? = null
) {
    UMM_AL_QURA(
        id = "umm_al_qura",
        arabicName = "أم القرى - مكة المكرمة",
        subtitle = "الفجر ١٨.٥° • العشاء ٩٠ دقيقة بعد المغرب",
        fajrAngle = 18.5,
        ishaAngle = null,
        ishaIntervalMinutes = 90,
        ramadanIshaIntervalMinutes = 120
    ),
    MWL(
        id = "mwl",
        arabicName = "رابطة العالم الإسلامي",
        subtitle = "الفجر ١٨° • العشاء ١٧°",
        fajrAngle = 18.0,
        ishaAngle = 17.0,
        ishaIntervalMinutes = null
    ),
    EGYPTIAN(
        id = "egyptian",
        arabicName = "الهيئة المصرية العامة للمساحة",
        subtitle = "الفجر ١٩.٥° • العشاء ١٧.٥°",
        fajrAngle = 19.5,
        ishaAngle = 17.5,
        ishaIntervalMinutes = null
    ),
    GULF(
        id = "gulf",
        arabicName = "دبي والخليج العربي",
        subtitle = "الفجر ١٨.٢° • العشاء ١٨.٢°",
        fajrAngle = 18.2,
        ishaAngle = 18.2,
        ishaIntervalMinutes = null
    ),
    KARACHI(
        id = "karachi",
        arabicName = "جامعة العلوم الإسلامية - كراتشي",
        subtitle = "الفجر ١٨° • العشاء ١٨°",
        fajrAngle = 18.0,
        ishaAngle = 18.0,
        ishaIntervalMinutes = null
    ),
    ISNA(
        id = "isna",
        arabicName = "الجمعية الإسلامية لأمريكا الشمالية",
        subtitle = "الفجر ١٥° • العشاء ١٥°",
        fajrAngle = 15.0,
        ishaAngle = 15.0,
        ishaIntervalMinutes = null
    );

    companion object {
        fun fromId(id: String?): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: UMM_AL_QURA
    }
}

enum class AsrMadhab(
    val id: String,
    val arabicName: String,
    val shadowFactor: Int
) {
    SHAFI("shafi", "الجمهور (الشافعي والمالكي والحنبلي)", 1),
    HANAFI("hanafi", "الحنفي", 2);

    companion object {
        fun fromId(id: String?): AsrMadhab =
            entries.firstOrNull { it.id == id } ?: SHAFI
    }
}

enum class ThemePreference(
    val id: String,
    val arabicName: String
) {
    SYSTEM("system", "تلقائي (حسب النظام)"),
    LIGHT("light", "الوضع النهاري"),
    DARK("dark", "الوضع الليلي");

    companion object {
        fun fromId(id: String?): ThemePreference =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class AppFontStyle(
    val id: String,
    val arabicName: String,
    val description: String
) {
    THULUTH("thuluth", "خط الثلث", "الخط الافتراضي الكلاسيكي الأصيل"),
    NASKH("naskh", "خط النسخ (الأميري)", "خط تقليدي واضح ومريح للقراءة"),
    RUQAA("ruqaa", "خط الرقعة", "خط عربي يدوي أنيق"),
    KUFI("kufi", "الخط الكوفي", "خط هندسي حديث"),
    CAIRO("cairo", "خط القاهرة", "خط عصري متوازن"),
    TAJAWAL("tajawal", "خط تجوّل", "خط مبسط وواضح");

    companion object {
        fun fromId(id: String?): AppFontStyle =
            entries.firstOrNull { it.id == id } ?: THULUTH
    }
}

data class CityLocation(
    val id: String,
    val arabicName: String,
    val countryArabic: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val isGps: Boolean = false
)

data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun forPrayer(type: PrayerType): Int = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }
}

data class PrayerAlerts(
    val fajr: Boolean = true,
    val sunrise: Boolean = false,
    val dhuhr: Boolean = true,
    val asr: Boolean = true,
    val maghrib: Boolean = true,
    val isha: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val preReminderMinutes: Int = 10,
    val qiyamReminderEnabled: Boolean = false,
    val alertMode: PrayerAlertMode = PrayerAlertMode.ADHAN_CHIME
) {
    fun isEnabled(type: PrayerType): Boolean = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }
}

data class PrayerEntry(
    val type: PrayerType,
    val timeMillis: Long,
    val formattedTime: String,
    val periodLabel: String,
    val isPassed: Boolean,
    val isNext: Boolean,
    val alertEnabled: Boolean
)

data class DailyPrayerSchedule(
    val dayOffset: Int,
    val gregorianArabic: String,
    val hijriArabic: String,
    val weekdayArabic: String,
    val prayers: List<PrayerEntry>,
    val midnightFormatted: String,
    val lastThirdFormatted: String,
    val nextPrayer: PrayerType?,
    val nextPrayerTimeMillis: Long?,
    val previousPrayerTimeMillis: Long?,
    val currentPeriodPrayer: PrayerType
)

enum class AdhkarCategory(val arabicTitle: String) {
    MORNING("أذكار الصباح"),
    EVENING("أذكار المساء"),
    AFTER_PRAYER("بعد الصلاة"),
    SLEEP("أذكار النوم"),
    ADHAN("عند الأذان")
}

data class DhikrItem(
    val id: String,
    val category: AdhkarCategory,
    val text: String,
    val reference: String,
    val repeatCount: Int
)

data class TasbeehPhrase(
    val id: String,
    val text: String,
    val target: Int
)

enum class SuggestionCategory(val arabicTitle: String) {
    NEW_FEATURE("ميزة جديدة"),
    UI_DESIGN("تحسين التصميم"),
    NOTIFICATIONS("تطوير الإشعارات"),
    CONTENT("الأذكار والأحاديث"),
    OTHER("اقتراح آخر")
}

data class FeatureSuggestion(
    val id: String,
    val category: String,
    val title: String,
    val details: String,
    val createdAtMillis: Long
)
