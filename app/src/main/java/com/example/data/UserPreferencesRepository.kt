package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppFontStyle
import com.example.model.AsrMadhab
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.FeatureSuggestion
import com.example.model.PrayerAlertMode
import com.example.model.PrayerAlerts
import com.example.model.PrayerOffsets
import com.example.model.PrayerType
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mawaqeet_prefs")

data class UserSettings(
    val city: CityLocation = CityDirectory.defaultCity,
    val calculationMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMadhab: AsrMadhab = AsrMadhab.SHAFI,
    val offsets: PrayerOffsets = PrayerOffsets(),
    val alerts: PrayerAlerts = PrayerAlerts(),
    val use24Hour: Boolean = false,
    val useArabicDigits: Boolean = true,
    val themePreference: ThemePreference = ThemePreference.SYSTEM,
    val appFontStyle: AppFontStyle = AppFontStyle.THULUTH,
    val dailyHadithEnabled: Boolean = true,
    val dailyHadithHour: Int = 9,
    val dailyHadithMinute: Int = 0,
    val tasbeehPhraseId: String = "subhanallah",
    val tasbeehCount: Int = 0,
    val tasbeehTotalAllTime: Int = 0,
    val tasbeehTargetOverride: Int = 0, // 0 = phrase default, -1 = unlimited, >0 = custom target
    val customTasbeehText: String = "أستغفر الله العظيم الذي لا إله إلا هو الحي القيوم وأتوب إليه",
    val tasbeehVibrationEnabled: Boolean = true,
    val tasbeehCountsByPhrase: Map<String, Int> = emptyMap(),
    val featureSuggestions: List<FeatureSuggestion> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val CITY_NAME = stringPreferencesKey("city_name")
        val COUNTRY_NAME = stringPreferencesKey("country_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val IS_GPS = booleanPreferencesKey("is_gps")

        val METHOD = stringPreferencesKey("calculation_method")
        val MADHAB = stringPreferencesKey("asr_madhab")

        val OFFSET_FAJR = intPreferencesKey("offset_fajr")
        val OFFSET_SUNRISE = intPreferencesKey("offset_sunrise")
        val OFFSET_DHUHR = intPreferencesKey("offset_dhuhr")
        val OFFSET_ASR = intPreferencesKey("offset_asr")
        val OFFSET_MAGHRIB = intPreferencesKey("offset_maghrib")
        val OFFSET_ISHA = intPreferencesKey("offset_isha")

        val ALERT_FAJR = booleanPreferencesKey("alert_fajr")
        val ALERT_SUNRISE = booleanPreferencesKey("alert_sunrise")
        val ALERT_DHUHR = booleanPreferencesKey("alert_dhuhr")
        val ALERT_ASR = booleanPreferencesKey("alert_asr")
        val ALERT_MAGHRIB = booleanPreferencesKey("alert_maghrib")
        val ALERT_ISHA = booleanPreferencesKey("alert_isha")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PRE_REMINDER_MINUTES = intPreferencesKey("pre_reminder_minutes")
        val QIYAM_REMINDER_ENABLED = booleanPreferencesKey("qiyam_reminder_enabled")
        val ALERT_MODE = stringPreferencesKey("alert_mode")

        val USE_24_HOUR = booleanPreferencesKey("use_24_hour")
        val USE_ARABIC_DIGITS = booleanPreferencesKey("use_arabic_digits")
        val THEME_PREFERENCE = stringPreferencesKey("theme_preference")
        val APP_FONT_STYLE = stringPreferencesKey("app_font_style")
        val DAILY_HADITH_ENABLED = booleanPreferencesKey("daily_hadith_enabled")
        val DAILY_HADITH_HOUR = intPreferencesKey("daily_hadith_hour")
        val DAILY_HADITH_MINUTE = intPreferencesKey("daily_hadith_minute")

        val TASBEEH_PHRASE_ID = stringPreferencesKey("tasbeeh_phrase_id")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_TOTAL = intPreferencesKey("tasbeeh_total")
        val TASBEEH_TARGET_OVERRIDE = intPreferencesKey("tasbeeh_target_override")
        val CUSTOM_TASBEEH_TEXT = stringPreferencesKey("custom_tasbeeh_text")
        val TASBEEH_VIBRATION = booleanPreferencesKey("tasbeeh_vibration")
        val TASBEEH_HISTORY_MAP = stringPreferencesKey("tasbeeh_history_map")
        val FEATURE_SUGGESTIONS_JSON = stringPreferencesKey("feature_suggestions_json")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val defaultCity = CityDirectory.defaultCity
        val city = CityLocation(
            id = prefs[Keys.CITY_ID] ?: defaultCity.id,
            arabicName = prefs[Keys.CITY_NAME] ?: defaultCity.arabicName,
            countryArabic = prefs[Keys.COUNTRY_NAME] ?: defaultCity.countryArabic,
            latitude = prefs[Keys.LATITUDE] ?: defaultCity.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultCity.longitude,
            timeZoneId = prefs[Keys.TIMEZONE_ID] ?: defaultCity.timeZoneId,
            isGps = prefs[Keys.IS_GPS] ?: false
        )

        UserSettings(
            city = city,
            calculationMethod = CalculationMethod.fromId(prefs[Keys.METHOD]),
            asrMadhab = AsrMadhab.fromId(prefs[Keys.MADHAB]),
            offsets = PrayerOffsets(
                fajr = prefs[Keys.OFFSET_FAJR] ?: 0,
                sunrise = prefs[Keys.OFFSET_SUNRISE] ?: 0,
                dhuhr = prefs[Keys.OFFSET_DHUHR] ?: 0,
                asr = prefs[Keys.OFFSET_ASR] ?: 0,
                maghrib = prefs[Keys.OFFSET_MAGHRIB] ?: 0,
                isha = prefs[Keys.OFFSET_ISHA] ?: 0
            ),
            alerts = PrayerAlerts(
                fajr = prefs[Keys.ALERT_FAJR] ?: true,
                sunrise = prefs[Keys.ALERT_SUNRISE] ?: false,
                dhuhr = prefs[Keys.ALERT_DHUHR] ?: true,
                asr = prefs[Keys.ALERT_ASR] ?: true,
                maghrib = prefs[Keys.ALERT_MAGHRIB] ?: true,
                isha = prefs[Keys.ALERT_ISHA] ?: true,
                notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
                preReminderMinutes = prefs[Keys.PRE_REMINDER_MINUTES] ?: 10,
                qiyamReminderEnabled = prefs[Keys.QIYAM_REMINDER_ENABLED] ?: false,
                alertMode = PrayerAlertMode.fromId(prefs[Keys.ALERT_MODE])
            ),
            use24Hour = prefs[Keys.USE_24_HOUR] ?: false,
            useArabicDigits = prefs[Keys.USE_ARABIC_DIGITS] ?: true,
            themePreference = ThemePreference.fromId(prefs[Keys.THEME_PREFERENCE]),
            appFontStyle = AppFontStyle.fromId(prefs[Keys.APP_FONT_STYLE]),
            dailyHadithEnabled = prefs[Keys.DAILY_HADITH_ENABLED] ?: true,
            dailyHadithHour = prefs[Keys.DAILY_HADITH_HOUR] ?: 9,
            dailyHadithMinute = prefs[Keys.DAILY_HADITH_MINUTE] ?: 0,
            tasbeehPhraseId = prefs[Keys.TASBEEH_PHRASE_ID] ?: "subhanallah",
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTotalAllTime = prefs[Keys.TASBEEH_TOTAL] ?: 0,
            tasbeehTargetOverride = prefs[Keys.TASBEEH_TARGET_OVERRIDE] ?: 0,
            customTasbeehText = prefs[Keys.CUSTOM_TASBEEH_TEXT]
                ?: "أستغفر الله العظيم الذي لا إله إلا هو الحي القيوم وأتوب إليه",
            tasbeehVibrationEnabled = prefs[Keys.TASBEEH_VIBRATION] ?: true,
            tasbeehCountsByPhrase = decodePhraseCounts(prefs[Keys.TASBEEH_HISTORY_MAP]),
            featureSuggestions = decodeSuggestions(prefs[Keys.FEATURE_SUGGESTIONS_JSON])
        )
    }

    suspend fun getCurrentSettings(): UserSettings = settingsFlow.first()

    suspend fun setCity(city: CityLocation) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_ID] = city.id
            prefs[Keys.CITY_NAME] = city.arabicName
            prefs[Keys.COUNTRY_NAME] = city.countryArabic
            prefs[Keys.LATITUDE] = city.latitude
            prefs[Keys.LONGITUDE] = city.longitude
            prefs[Keys.TIMEZONE_ID] = city.timeZoneId
            prefs[Keys.IS_GPS] = city.isGps
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.dataStore.edit { it[Keys.METHOD] = method.id }
    }

    suspend fun setAsrMadhab(madhab: AsrMadhab) {
        context.dataStore.edit { it[Keys.MADHAB] = madhab.id }
    }

    suspend fun setPrayerOffset(type: PrayerType, offsetMinutes: Int) {
        val clamped = offsetMinutes.coerceIn(-30, 30)
        context.dataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.OFFSET_FAJR] = clamped
                PrayerType.SUNRISE -> prefs[Keys.OFFSET_SUNRISE] = clamped
                PrayerType.DHUHR -> prefs[Keys.OFFSET_DHUHR] = clamped
                PrayerType.ASR -> prefs[Keys.OFFSET_ASR] = clamped
                PrayerType.MAGHRIB -> prefs[Keys.OFFSET_MAGHRIB] = clamped
                PrayerType.ISHA -> prefs[Keys.OFFSET_ISHA] = clamped
            }
        }
    }

    suspend fun resetOffsets() {
        context.dataStore.edit { prefs ->
            prefs[Keys.OFFSET_FAJR] = 0
            prefs[Keys.OFFSET_SUNRISE] = 0
            prefs[Keys.OFFSET_DHUHR] = 0
            prefs[Keys.OFFSET_ASR] = 0
            prefs[Keys.OFFSET_MAGHRIB] = 0
            prefs[Keys.OFFSET_ISHA] = 0
        }
    }

    suspend fun togglePrayerAlert(type: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (type) {
                PrayerType.FAJR -> prefs[Keys.ALERT_FAJR] = enabled
                PrayerType.SUNRISE -> prefs[Keys.ALERT_SUNRISE] = enabled
                PrayerType.DHUHR -> prefs[Keys.ALERT_DHUHR] = enabled
                PrayerType.ASR -> prefs[Keys.ALERT_ASR] = enabled
                PrayerType.MAGHRIB -> prefs[Keys.ALERT_MAGHRIB] = enabled
                PrayerType.ISHA -> prefs[Keys.ALERT_ISHA] = enabled
            }
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPreReminderMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.PRE_REMINDER_MINUTES] = minutes }
    }

    suspend fun setQiyamReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.QIYAM_REMINDER_ENABLED] = enabled }
    }

    suspend fun setAlertMode(mode: PrayerAlertMode) {
        context.dataStore.edit { it[Keys.ALERT_MODE] = mode.id }
    }

    suspend fun setUse24Hour(use24Hour: Boolean) {
        context.dataStore.edit { it[Keys.USE_24_HOUR] = use24Hour }
    }

    suspend fun setUseArabicDigits(useArabic: Boolean) {
        context.dataStore.edit { it[Keys.USE_ARABIC_DIGITS] = useArabic }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME_PREFERENCE] = theme.id }
    }

    suspend fun setAppFontStyle(fontStyle: AppFontStyle) {
        context.dataStore.edit { it[Keys.APP_FONT_STYLE] = fontStyle.id }
    }

    suspend fun setDailyHadithEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_HADITH_ENABLED] = enabled }
    }

    suspend fun setDailyHadithTime(hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_HADITH_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DAILY_HADITH_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun incrementTasbeeh(phraseId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_COUNT] = (prefs[Keys.TASBEEH_COUNT] ?: 0) + 1
            prefs[Keys.TASBEEH_TOTAL] = (prefs[Keys.TASBEEH_TOTAL] ?: 0) + 1
            val currentMap = decodePhraseCounts(prefs[Keys.TASBEEH_HISTORY_MAP]).toMutableMap()
            currentMap[phraseId] = (currentMap[phraseId] ?: 0) + 1
            prefs[Keys.TASBEEH_HISTORY_MAP] = encodePhraseCounts(currentMap)
        }
    }

    suspend fun decrementTasbeeh(phraseId: String) {
        context.dataStore.edit { prefs ->
            val currentCount = prefs[Keys.TASBEEH_COUNT] ?: 0
            if (currentCount > 0) {
                prefs[Keys.TASBEEH_COUNT] = currentCount - 1
                val total = prefs[Keys.TASBEEH_TOTAL] ?: 0
                if (total > 0) {
                    prefs[Keys.TASBEEH_TOTAL] = total - 1
                }
                val currentMap = decodePhraseCounts(prefs[Keys.TASBEEH_HISTORY_MAP]).toMutableMap()
                val phraseTotal = currentMap[phraseId] ?: 0
                if (phraseTotal > 0) {
                    currentMap[phraseId] = phraseTotal - 1
                    prefs[Keys.TASBEEH_HISTORY_MAP] = encodePhraseCounts(currentMap)
                }
            }
        }
    }

    suspend fun resetTasbeehCurrent() {
        context.dataStore.edit { it[Keys.TASBEEH_COUNT] = 0 }
    }

    suspend fun resetTasbeehCumulative() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_COUNT] = 0
            prefs[Keys.TASBEEH_TOTAL] = 0
            prefs[Keys.TASBEEH_HISTORY_MAP] = ""
        }
    }

    suspend fun selectTasbeehPhrase(phraseId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_PHRASE_ID] = phraseId
            prefs[Keys.TASBEEH_COUNT] = 0
            prefs[Keys.TASBEEH_TARGET_OVERRIDE] = 0
        }
    }

    suspend fun setTasbeehTargetOverride(target: Int) {
        context.dataStore.edit { it[Keys.TASBEEH_TARGET_OVERRIDE] = target }
    }

    suspend fun setCustomTasbeehText(text: String) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_TASBEEH_TEXT] = cleaned
            prefs[Keys.TASBEEH_PHRASE_ID] = "custom"
            prefs[Keys.TASBEEH_COUNT] = 0
        }
    }

    suspend fun setTasbeehVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.TASBEEH_VIBRATION] = enabled }
    }

    private fun decodePhraseCounts(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return raw.split(';')
            .mapNotNull { entry ->
                val idx = entry.indexOf('=')
                if (idx <= 0) return@mapNotNull null
                val key = entry.substring(0, idx)
                val value = entry.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
                key to value
            }
            .toMap()
    }

    private fun encodePhraseCounts(map: Map<String, Int>): String =
        map.entries
            .filter { it.value > 0 }
            .joinToString(";") { "${it.key}=${it.value}" }

    suspend fun addFeatureSuggestion(category: String, title: String, details: String) {
        val cleanTitle = title.trim()
        val cleanDetails = details.trim()
        if (cleanTitle.isEmpty() && cleanDetails.isEmpty()) return
        context.dataStore.edit { prefs ->
            val current = decodeSuggestions(prefs[Keys.FEATURE_SUGGESTIONS_JSON]).toMutableList()
            val item = FeatureSuggestion(
                id = UUID.randomUUID().toString(),
                category = category,
                title = cleanTitle.ifEmpty { cleanDetails.take(40) },
                details = cleanDetails,
                createdAtMillis = System.currentTimeMillis()
            )
            current.add(0, item)
            prefs[Keys.FEATURE_SUGGESTIONS_JSON] = encodeSuggestions(current.take(30))
        }
    }

    suspend fun deleteFeatureSuggestion(id: String) {
        context.dataStore.edit { prefs ->
            val current = decodeSuggestions(prefs[Keys.FEATURE_SUGGESTIONS_JSON])
                .filterNot { it.id == id }
            prefs[Keys.FEATURE_SUGGESTIONS_JSON] = encodeSuggestions(current)
        }
    }

    private fun decodeSuggestions(raw: String?): List<FeatureSuggestion> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        FeatureSuggestion(
                            id = obj.optString("id"),
                            category = obj.optString("category"),
                            title = obj.optString("title"),
                            details = obj.optString("details"),
                            createdAtMillis = obj.optLong("createdAtMillis", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun encodeSuggestions(list: List<FeatureSuggestion>): String {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("category", item.category)
            obj.put("title", item.title)
            obj.put("details", item.details)
            obj.put("createdAtMillis", item.createdAtMillis)
            array.put(obj)
        }
        return array.toString()
    }
}
