package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdhkarCatalog
import com.example.data.BukhariHadith
import com.example.data.BukhariHadithCatalog
import com.example.data.CityDirectory
import com.example.data.GpsLocationHelper
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.domain.ArabicFormatting
import com.example.domain.PrayerTimeCalculator
import com.example.model.AppFontStyle
import com.example.model.AsrMadhab
import com.example.model.CalculationMethod
import com.example.model.CityLocation
import com.example.model.DailyPrayerSchedule
import com.example.model.PrayerAlertMode
import com.example.model.PrayerType
import com.example.model.ThemePreference
import com.example.notifications.PrayerAlarmScheduler
import com.example.sensors.CompassReading
import com.example.sensors.QiblaSensorManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val arabicLabel: String) {
    PRAYERS("المواقيت"),
    QIBLA("القبلة"),
    TASBEEH("السبحة"),
    ADHKAR("الأذكار"),
    SETTINGS("الإعدادات")
}

data class MainUiState(
    val settings: UserSettings = UserSettings(),
    val dayOffset: Int = 0,
    val schedule: DailyPrayerSchedule? = null,
    val countdownText: String = "00:00:00",
    val progressFraction: Float = 0f,
    val nextNotificationSummary: String = "",
    val qiblaAngleDegrees: Double = 0.0,
    val distanceToKaabaKm: Double = 0.0,
    val compassReading: CompassReading = CompassReading(),
    val isDetectingGps: Boolean = false,
    val statusMessage: String? = null,
    val todayHadith: BukhariHadith = BukhariHadithCatalog.hadiths.first(),
    val adhkarRemainingCounts: Map<String, Int> = AdhkarCatalog.adhkarItems.associate { it.id to it.repeatCount }
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UserPreferencesRepository(application)
    private val sensorManager = QiblaSensorManager(application)

    private val dayOffsetFlow = MutableStateFlow(0)
    private val isDetectingGpsFlow = MutableStateFlow(false)
    private val statusMessageFlow = MutableStateFlow<String?>(null)
    private val adhkarCountsFlow = MutableStateFlow(
        AdhkarCatalog.adhkarItems.associate { it.id to it.repeatCount }
    )

    private val tickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    private val compassFlow = repository.settingsFlow
        .map { it.city.latitude to it.city.longitude }
        .distinctUntilChanged()
        .flatMapLatest { (lat, lon) ->
            sensorManager.observeHeading(lat, lon)
        }

    private data class AuxiliaryState(
        val dayOffset: Int,
        val isDetectingGps: Boolean,
        val statusMessage: String?,
        val adhkarCounts: Map<String, Int>,
        val compass: CompassReading
    )

    private val auxiliaryFlow = combine(
        dayOffsetFlow,
        isDetectingGpsFlow,
        statusMessageFlow,
        adhkarCountsFlow,
        compassFlow
    ) { dayOffset, gpsLoading, message, adhkarCounts, compass ->
        AuxiliaryState(dayOffset, gpsLoading, message, adhkarCounts, compass)
    }

    val uiState: StateFlow<MainUiState> = combine(
        repository.settingsFlow,
        tickerFlow,
        auxiliaryFlow
    ) { settings, nowMillis, aux ->
        val schedule = PrayerTimeCalculator.calculateDaySchedule(
            nowMillis = nowMillis,
            dayOffset = aux.dayOffset,
            city = settings.city,
            method = settings.calculationMethod,
            madhab = settings.asrMadhab,
            offsets = settings.offsets,
            alerts = settings.alerts,
            use24Hour = settings.use24Hour,
            useArabicDigits = settings.useArabicDigits
        )

        // Always compute today's countdown even if user inspects another day
        val todaySchedule = if (aux.dayOffset == 0) {
            schedule
        } else {
            PrayerTimeCalculator.calculateDaySchedule(
                nowMillis = nowMillis,
                dayOffset = 0,
                city = settings.city,
                method = settings.calculationMethod,
                madhab = settings.asrMadhab,
                offsets = settings.offsets,
                alerts = settings.alerts,
                use24Hour = settings.use24Hour,
                useArabicDigits = settings.useArabicDigits
            )
        }

        val nextMillis = todaySchedule.nextPrayerTimeMillis
        val prevMillis = todaySchedule.previousPrayerTimeMillis
        val remainingMillis = if (nextMillis != null) (nextMillis - nowMillis).coerceAtLeast(0L) else 0L
        val countdown = ArabicFormatting.formatCountdown(remainingMillis, settings.useArabicDigits)

        val progress = if (nextMillis != null && prevMillis != null && nextMillis > prevMillis) {
            ((nowMillis - prevMillis).toFloat() / (nextMillis - prevMillis).toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        val nextPrayer = todaySchedule.nextPrayer
        val notifSummary = buildNotificationSummary(settings, nextPrayer, nextMillis, nowMillis)

        val qiblaAngle = PrayerTimeCalculator.calculateQiblaAngle(
            settings.city.latitude,
            settings.city.longitude
        )
        val distanceKm = PrayerTimeCalculator.calculateDistanceToKaabaKm(
            settings.city.latitude,
            settings.city.longitude
        )

        val todayHadith = BukhariHadithCatalog.hadithForTimeMillis(
            nowMillis,
            settings.city.timeZoneId
        )

        MainUiState(
            settings = settings,
            dayOffset = aux.dayOffset,
            schedule = schedule,
            countdownText = countdown,
            progressFraction = progress,
            nextNotificationSummary = notifSummary,
            qiblaAngleDegrees = qiblaAngle,
            distanceToKaabaKm = distanceKm,
            compassReading = aux.compass,
            isDetectingGps = aux.isDetectingGps,
            statusMessage = aux.statusMessage,
            todayHadith = todayHadith,
            adhkarRemainingCounts = aux.adhkarCounts
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        // Automatically reschedule geolocation-driven prayer alarms whenever location, method, offsets, or alerts change
        viewModelScope.launch {
            repository.settingsFlow
                .distinctUntilChanged { old, new ->
                    old.city == new.city &&
                        old.calculationMethod == new.calculationMethod &&
                        old.asrMadhab == new.asrMadhab &&
                        old.offsets == new.offsets &&
                        old.alerts == new.alerts &&
                        old.use24Hour == new.use24Hour &&
                        old.useArabicDigits == new.useArabicDigits &&
                        old.dailyHadithEnabled == new.dailyHadithEnabled &&
                        old.dailyHadithHour == new.dailyHadithHour &&
                        old.dailyHadithMinute == new.dailyHadithMinute
                }
                .collect { settings ->
                    PrayerAlarmScheduler.scheduleUpcomingAlarms(getApplication(), settings)
                }
        }
    }

    private fun buildNotificationSummary(
        settings: UserSettings,
        nextPrayer: PrayerType?,
        nextMillis: Long?,
        nowMillis: Long
    ): String {
        if (!settings.alerts.notificationsEnabled) {
            return "الإشعارات الذكية متوقفة حالياً"
        }
        if (nextPrayer == null || nextMillis == null) {
            return "التنبيهات مفعّلة حسب موقع ${settings.city.arabicName}"
        }
        val isPrayerAlertOn = settings.alerts.isEnabled(nextPrayer)
        if (!isPrayerAlertOn) {
            return "تنبيه ${nextPrayer.arabicName} صامت • يمكنك تفعيله من أيقونة الجرس"
        }
        val preMin = settings.alerts.preReminderMinutes
        val preMillis = nextMillis - preMin * 60_000L
        return if (nextPrayer.isFard && preMin > 0 && preMillis > nowMillis) {
            val preStr = ArabicFormatting.localizeDigits(preMin.toString(), settings.useArabicDigits)
            "تذكير قبل ${nextPrayer.arabicName} بـ $preStr د ثم أذان ${nextPrayer.arabicName}"
        } else {
            val (t, p) = ArabicFormatting.formatTime(
                nextMillis,
                settings.city.timeZoneId,
                settings.use24Hour,
                settings.useArabicDigits
            )
            val full = if (p.isEmpty()) t else "$t $p"
            "التنبيه القادم: ${nextPrayer.arabicName} الساعة $full"
        }
    }

    fun shiftDay(delta: Int) {
        dayOffsetFlow.update { (it + delta).coerceIn(-30, 30) }
    }

    fun resetToToday() {
        dayOffsetFlow.value = 0
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            repository.setCity(city)
            statusMessageFlow.value = "تم تحديث المواقيت والتنبيهات لموقع ${city.arabicName}"
        }
    }

    fun detectGpsLocation() {
        if (isDetectingGpsFlow.value) return
        viewModelScope.launch {
            isDetectingGpsFlow.value = true
            val result = GpsLocationHelper.detectCurrentLocation(getApplication())
            isDetectingGpsFlow.value = false
            result.onSuccess { detectedCity ->
                repository.setCity(detectedCity)
                statusMessageFlow.value = "تم تحديد موقعك (${detectedCity.arabicName}) وتحديث التنبيهات"
            }.onFailure { err ->
                statusMessageFlow.value = err.message ?: "تعذر تحديد الموقع الحالي، يمكنك اختيار المدينة يدوياً"
            }
        }
    }

    fun togglePrayerAlert(type: PrayerType) {
        viewModelScope.launch {
            val current = uiState.value.settings.alerts.isEnabled(type)
            repository.togglePrayerAlert(type, !current)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setPreReminderMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.setPreReminderMinutes(minutes)
        }
    }

    fun setQiyamReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setQiyamReminderEnabled(enabled)
        }
    }

    fun setAlertMode(mode: PrayerAlertMode) {
        viewModelScope.launch {
            repository.setAlertMode(mode)
        }
    }

    fun sendTestNotification() {
        PrayerAlarmScheduler.sendTestNotification(getApplication(), uiState.value.settings)
        statusMessageFlow.value = "تم إرسال إشعار تجريبي للتأكد من الصوت والتنبيه"
    }

    fun setDailyHadithEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDailyHadithEnabled(enabled)
        }
    }

    fun setDailyHadithTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            repository.setDailyHadithTime(hour, minute)
        }
    }

    fun sendTestHadithNotification() {
        PrayerAlarmScheduler.sendTestHadithNotification(getApplication(), uiState.value.settings)
        statusMessageFlow.value = "تم إرسال إشعار حديث اليوم من صحيح البخاري"
    }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            repository.setCalculationMethod(method)
        }
    }

    fun setAsrMadhab(madhab: AsrMadhab) {
        viewModelScope.launch {
            repository.setAsrMadhab(madhab)
        }
    }

    fun adjustPrayerOffset(type: PrayerType, delta: Int) {
        viewModelScope.launch {
            val current = uiState.value.settings.offsets.forPrayer(type)
            repository.setPrayerOffset(type, current + delta)
        }
    }

    fun resetOffsets() {
        viewModelScope.launch {
            repository.resetOffsets()
        }
    }

    fun setUse24Hour(use24Hour: Boolean) {
        viewModelScope.launch {
            repository.setUse24Hour(use24Hour)
        }
    }

    fun setUseArabicDigits(useArabic: Boolean) {
        viewModelScope.launch {
            repository.setUseArabicDigits(useArabic)
        }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch {
            repository.setThemePreference(theme)
        }
    }

    fun setAppFontStyle(fontStyle: AppFontStyle) {
        viewModelScope.launch {
            repository.setAppFontStyle(fontStyle)
        }
    }

    fun tapTasbeeh() {
        val phraseId = uiState.value.settings.tasbeehPhraseId
        viewModelScope.launch {
            repository.incrementTasbeeh(phraseId)
        }
    }

    fun decrementTasbeeh() {
        val phraseId = uiState.value.settings.tasbeehPhraseId
        viewModelScope.launch {
            repository.decrementTasbeeh(phraseId)
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch {
            repository.resetTasbeehCurrent()
            statusMessageFlow.value = "تم إعادة تعيين عداد الجلسة مع بقاء العدد التراكمي محفوظاً"
        }
    }

    fun resetTasbeehCumulative() {
        viewModelScope.launch {
            repository.resetTasbeehCumulative()
            statusMessageFlow.value = "تم تصفير العدد التراكمي"
        }
    }

    fun selectTasbeehPhrase(phraseId: String) {
        viewModelScope.launch {
            repository.selectTasbeehPhrase(phraseId)
        }
    }

    fun setTasbeehTargetOverride(target: Int) {
        viewModelScope.launch {
            repository.setTasbeehTargetOverride(target)
        }
    }

    fun setCustomTasbeehText(text: String) {
        viewModelScope.launch {
            repository.setCustomTasbeehText(text)
        }
    }

    fun setTasbeehVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setTasbeehVibrationEnabled(enabled)
        }
    }

    fun decrementDhikr(id: String) {
        adhkarCountsFlow.update { map ->
            val current = map[id] ?: 0
            if (current > 0) map + (id to (current - 1)) else map
        }
    }

    fun resetAdhkarCategory(ids: List<String>) {
        adhkarCountsFlow.update { map ->
            val updated = map.toMutableMap()
            ids.forEach { id ->
                val defaultCount = AdhkarCatalog.adhkarItems.firstOrNull { it.id == id }?.repeatCount ?: 1
                updated[id] = defaultCount
            }
            updated
        }
    }

    fun submitFeatureSuggestion(category: String, title: String, details: String) {
        viewModelScope.launch {
            repository.addFeatureSuggestion(category, title, details)
            statusMessageFlow.value = "تم حفظ اقتراحك بنجاح، شكراً لمساهمتك في تطوير درب النجاة"
        }
    }

    fun deleteFeatureSuggestion(id: String) {
        viewModelScope.launch {
            repository.deleteFeatureSuggestion(id)
            statusMessageFlow.value = "تم حذف الاقتراح"
        }
    }

    fun showStatusMessage(message: String) {
        statusMessageFlow.value = message
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }

    fun searchCities(query: String): List<CityLocation> = CityDirectory.search(query)
}
