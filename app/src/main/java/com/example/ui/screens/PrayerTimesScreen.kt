package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.ArabicFormatting
import com.example.model.PrayerEntry
import com.example.model.PrayerType
import com.example.ui.MainUiState
import com.example.ui.components.DailyHadithCard
import com.example.ui.components.HijriConverterCard
import com.example.ui.theme.LocalAppFontFamily
import com.example.ui.theme.HeroAsrEnd
import com.example.ui.theme.HeroAsrStart
import com.example.ui.theme.HeroDhuhrEnd
import com.example.ui.theme.HeroDhuhrStart
import com.example.ui.theme.HeroFajrEnd
import com.example.ui.theme.HeroFajrStart
import com.example.ui.theme.HeroGoldAccent
import com.example.ui.theme.HeroIshaEnd
import com.example.ui.theme.HeroIshaStart
import com.example.ui.theme.HeroMaghribEnd
import com.example.ui.theme.HeroMaghribStart

@Composable
fun PrayerTimesScreen(
    state: MainUiState,
    onOpenCityPicker: () -> Unit,
    onRequestGpsLocation: () -> Unit,
    onShiftDay: (Int) -> Unit,
    onResetToToday: () -> Unit,
    onTogglePrayerAlert: (PrayerType) -> Unit,
    modifier: Modifier = Modifier
) {
    val schedule = state.schedule

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideScreen = maxWidth >= 840.dp

        if (isWideScreen && schedule != null) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1120.dp)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LocationHeaderRow(
                        cityName = state.settings.city.arabicName,
                        countryName = state.settings.city.countryArabic,
                        isGps = state.settings.city.isGps,
                        isDetectingGps = state.isDetectingGps,
                        onOpenCityPicker = onOpenCityPicker,
                        onRequestGpsLocation = onRequestGpsLocation
                    )
                    HeroCountdownCard(
                        weekdayArabic = schedule.weekdayArabic,
                        hijriArabic = schedule.hijriArabic,
                        gregorianArabic = schedule.gregorianArabic,
                        nextPrayer = schedule.nextPrayer,
                        countdownText = state.countdownText,
                        progressFraction = state.progressFraction,
                        currentPeriodPrayer = schedule.currentPeriodPrayer,
                        notificationSummary = state.nextNotificationSummary,
                        midnightFormatted = schedule.midnightFormatted,
                        lastThirdFormatted = schedule.lastThirdFormatted,
                        notificationsEnabled = state.settings.alerts.notificationsEnabled,
                        methodName = state.settings.calculationMethod.arabicName
                    )
                    HijriConverterCard(
                        timeZoneId = state.settings.city.timeZoneId,
                        useArabicDigits = state.settings.useArabicDigits
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        DateNavigatorCard(
                            dayOffset = state.dayOffset,
                            weekdayArabic = schedule.weekdayArabic,
                            hijriArabic = schedule.hijriArabic,
                            useArabicDigits = state.settings.useArabicDigits,
                            onPreviousDay = { onShiftDay(-1) },
                            onNextDay = { onShiftDay(1) },
                            onResetToday = onResetToToday
                        )
                    }
                    items(schedule.prayers, key = { it.type.id }) { entry ->
                        PrayerTimeRowCard(
                            entry = entry,
                            notificationsEnabled = state.settings.alerts.notificationsEnabled,
                            onToggleAlert = { onTogglePrayerAlert(entry.type) }
                        )
                    }
                    item {
                        DailyHadithCard(
                            hadith = state.todayHadith,
                            useArabicDigits = state.settings.useArabicDigits
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Location & GPS Bar
                item {
                    LocationHeaderRow(
                        cityName = state.settings.city.arabicName,
                        countryName = state.settings.city.countryArabic,
                        isGps = state.settings.city.isGps,
                        isDetectingGps = state.isDetectingGps,
                        onOpenCityPicker = onOpenCityPicker,
                        onRequestGpsLocation = onRequestGpsLocation
                    )
                }

                // Hero Countdown Card
                if (schedule != null) {
                    item {
                        HeroCountdownCard(
                            weekdayArabic = schedule.weekdayArabic,
                            hijriArabic = schedule.hijriArabic,
                            gregorianArabic = schedule.gregorianArabic,
                            nextPrayer = schedule.nextPrayer,
                            countdownText = state.countdownText,
                            progressFraction = state.progressFraction,
                            currentPeriodPrayer = schedule.currentPeriodPrayer,
                            notificationSummary = state.nextNotificationSummary,
                            midnightFormatted = schedule.midnightFormatted,
                            lastThirdFormatted = schedule.lastThirdFormatted,
                            notificationsEnabled = state.settings.alerts.notificationsEnabled,
                            methodName = state.settings.calculationMethod.arabicName
                        )
                    }

                    // Date Navigation Strip
                    item {
                        DateNavigatorCard(
                            dayOffset = state.dayOffset,
                            weekdayArabic = schedule.weekdayArabic,
                            hijriArabic = schedule.hijriArabic,
                            useArabicDigits = state.settings.useArabicDigits,
                            onPreviousDay = { onShiftDay(-1) },
                            onNextDay = { onShiftDay(1) },
                            onResetToday = onResetToToday
                        )
                    }

                    // Interactive Hijri Calendar Converter
                    item {
                        HijriConverterCard(
                            timeZoneId = state.settings.city.timeZoneId,
                            useArabicDigits = state.settings.useArabicDigits
                        )
                    }

                    // Prayer Schedule List
                    items(schedule.prayers, key = { it.type.id }) { entry ->
                        PrayerTimeRowCard(
                            entry = entry,
                            notificationsEnabled = state.settings.alerts.notificationsEnabled,
                            onToggleAlert = { onTogglePrayerAlert(entry.type) }
                        )
                    }

                    // Daily Sahih al-Bukhari Hadith Card
                    item {
                        DailyHadithCard(
                            hadith = state.todayHadith,
                            useArabicDigits = state.settings.useArabicDigits
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun LocationHeaderRow(
    cityName: String,
    countryName: String,
    isGps: Boolean,
    isDetectingGps: Boolean,
    onOpenCityPicker: () -> Unit,
    onRequestGpsLocation: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onOpenCityPicker,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("city_selector_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = cityName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isGps) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = "GPS",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = countryName,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "تغيير المدينة",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            onClick = onRequestGpsLocation,
            enabled = !isDetectingGps,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
                .size(52.dp)
                .testTag("quick_gps_button")
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isDetectingGps) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "تحديد موقعي تلقائياً",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCountdownCard(
    weekdayArabic: String,
    hijriArabic: String,
    gregorianArabic: String,
    nextPrayer: PrayerType?,
    countdownText: String,
    progressFraction: Float,
    currentPeriodPrayer: PrayerType,
    notificationSummary: String,
    midnightFormatted: String,
    lastThirdFormatted: String,
    notificationsEnabled: Boolean,
    methodName: String
) {
    val (gradStart, gradEnd) = when (currentPeriodPrayer) {
        PrayerType.FAJR -> HeroFajrStart to HeroFajrEnd
        PrayerType.SUNRISE, PrayerType.DHUHR -> HeroDhuhrStart to HeroDhuhrEnd
        PrayerType.ASR -> HeroAsrStart to HeroAsrEnd
        PrayerType.MAGHRIB -> HeroMaghribStart to HeroMaghribEnd
        PrayerType.ISHA -> HeroIshaStart to HeroIshaEnd
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "prayer_progress"
    )

    Card(
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_countdown_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_sanctuary),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // High-contrast atmospheric gradient scrim
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                gradStart.copy(alpha = 0.88f),
                                gradEnd.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Hijri + Gregorian Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$weekdayArabic، $hijriArabic",
                            fontFamily = LocalAppFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                            color = HeroGoldAccent
                        )
                        Text(
                            text = gregorianArabic,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.84f)
                        )
                    }

                    Surface(
                        color = Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = methodName,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Countdown + Circular Progress Ring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (nextPrayer != null) {
                                "المتبقي على ${nextPrayer.arabicName}"
                            } else {
                                "مواقيت اليوم"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = countdownText,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("countdown_timer_text")
                        )
                    }

                    Box(
                        modifier = Modifier.size(76.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeWidth = 6.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.18f),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = HeroGoldAccent,
                                startAngle = -90f,
                                sweepAngle = animatedProgress * 360f,
                                useCenter = false,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                        Icon(
                            imageVector = prayerIcon(nextPrayer ?: PrayerType.FAJR),
                            contentDescription = null,
                            tint = HeroGoldAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Smart Notification Status Pill
                Surface(
                    color = Color.Black.copy(alpha = 0.28f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (notificationsEnabled) {
                                Icons.Default.NotificationsActive
                            } else {
                                Icons.Default.NotificationsOff
                            },
                            contentDescription = null,
                            tint = if (notificationsEnabled) HeroGoldAccent else Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = notificationSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.92f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Night Qiyam Quick Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NightTimeChip(
                        label = "منتصف الليل",
                        time = midnightFormatted,
                        modifier = Modifier.weight(1f)
                    )
                    NightTimeChip(
                        label = "الثلث الأخير",
                        time = lastThirdFormatted,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NightTimeChip(
    label: String,
    time: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = time,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = HeroGoldAccent
            )
        }
    }
}

@Composable
private fun DateNavigatorCard(
    dayOffset: Int,
    weekdayArabic: String,
    hijriArabic: String,
    useArabicDigits: Boolean,
    onPreviousDay: () -> Unit,
    onNextDay: () -> Unit,
    onResetToday: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPreviousDay,
                modifier = Modifier.testTag("prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "اليوم السابق"
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                val badge = when {
                    dayOffset == 0 -> "مواقيت اليوم"
                    dayOffset > 0 -> ArabicFormatting.localizeDigits("بعد $dayOffset يوم", useArabicDigits)
                    else -> ArabicFormatting.localizeDigits("قبل ${-dayOffset} يوم", useArabicDigits)
                }
                Text(
                    text = "$badge • $weekdayArabic",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                AnimatedVisibility(visible = dayOffset != 0) {
                    TextButton(
                        onClick = onResetToday,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = "العودة إلى اليوم",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                if (dayOffset == 0) {
                    Text(
                        text = hijriArabic,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.testTag("next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "اليوم التالي"
                )
            }
        }
    }
}

@Composable
private fun PrayerTimeRowCard(
    entry: PrayerEntry,
    notificationsEnabled: Boolean,
    onToggleAlert: () -> Unit
) {
    val containerColor by animateColorAsState(
        targetValue = when {
            entry.isNext -> MaterialTheme.colorScheme.primaryContainer
            entry.isPassed -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.58f)
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        label = "row_bg"
    )

    val borderStroke = if (entry.isNext) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
    } else {
        BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = if (entry.isNext) 2.dp else 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("prayer_card_${entry.type.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (entry.isNext) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = prayerIcon(entry.type),
                        contentDescription = null,
                        tint = if (entry.isNext) {
                            MaterialTheme.colorScheme.onPrimary
                        } else if (entry.isPassed) {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = entry.type.arabicName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = if (entry.isNext) FontWeight.Bold else FontWeight.SemiBold,
                            color = if (entry.isPassed && !entry.isNext) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                        if (entry.isNext) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.secondary,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "القادمة",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else if (entry.isPassed) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "انقضى وقتها",
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (!entry.type.isFard) {
                        Text(
                            text = "انتهاء وقت الفجر",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = entry.formattedTime,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.isNext) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else if (entry.isPassed) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (entry.periodLabel.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = entry.periodLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onToggleAlert,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_alert_${entry.type.id}")
                ) {
                    val active = notificationsEnabled && entry.alertEnabled
                    Icon(
                        imageVector = when {
                            !notificationsEnabled -> Icons.Default.NotificationsOff
                            entry.alertEnabled -> Icons.Default.NotificationsActive
                            else -> Icons.Default.NotificationsNone
                        },
                        contentDescription = if (active) {
                            "إيقاف تنبيه ${entry.type.arabicName}"
                        } else {
                            "تفعيل تنبيه ${entry.type.arabicName}"
                        },
                        tint = if (active) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        }
                    )
                }
            }
        }
    }
}

private fun prayerIcon(type: PrayerType): ImageVector = when (type) {
    PrayerType.FAJR -> Icons.Default.NightsStay
    PrayerType.SUNRISE -> Icons.Default.WbTwilight
    PrayerType.DHUHR -> Icons.Default.WbSunny
    PrayerType.ASR -> Icons.Default.Flare
    PrayerType.MAGHRIB -> Icons.Default.LightMode
    PrayerType.ISHA -> Icons.Default.Bedtime
}
