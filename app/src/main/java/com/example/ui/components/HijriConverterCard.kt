package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ArabicFormatting
import com.example.domain.HijriCalendarHelper
import com.example.ui.theme.LocalAppFontFamily

@Composable
fun HijriConverterCard(
    timeZoneId: String,
    useArabicDigits: Boolean,
    modifier: Modifier = Modifier
) {
    val todayMillis = remember(timeZoneId) { System.currentTimeMillis() }
    val todayGregorian = remember(todayMillis, timeZoneId, useArabicDigits) {
        HijriCalendarHelper.getGregorianDateInfo(todayMillis, timeZoneId, useArabicDigits)
    }
    val todayHijri = remember(todayMillis, timeZoneId, useArabicDigits) {
        HijriCalendarHelper.getHijriDate(todayMillis, timeZoneId, useArabicDigits)
    }

    var expanded by remember { mutableStateOf(false) }
    var isGregorianToHijri by remember { mutableStateOf(true) }

    var gYear by remember { mutableIntStateOf(todayGregorian.year) }
    var gMonth by remember { mutableIntStateOf(todayGregorian.monthIndex) }
    var gDay by remember { mutableIntStateOf(todayGregorian.day) }

    var hYear by remember { mutableIntStateOf(todayHijri.year) }
    var hMonth by remember { mutableIntStateOf(todayHijri.monthIndex) }
    var hDay by remember { mutableIntStateOf(todayHijri.day) }

    fun resetToCurrentDate() {
        val now = System.currentTimeMillis()
        val g = HijriCalendarHelper.getGregorianDateInfo(now, timeZoneId, useArabicDigits)
        val h = HijriCalendarHelper.getHijriDate(now, timeZoneId, useArabicDigits)
        gYear = g.year
        gMonth = g.monthIndex
        gDay = g.day
        hYear = h.year
        hMonth = h.monthIndex
        hDay = h.day
    }

    val convertedHijri = remember(gYear, gMonth, gDay, timeZoneId, useArabicDigits) {
        HijriCalendarHelper.convertGregorianToHijri(gYear, gMonth, gDay, timeZoneId, useArabicDigits)
    }
    val convertedGregorian = remember(hYear, hMonth, hDay, timeZoneId, useArabicDigits) {
        HijriCalendarHelper.convertHijriToGregorian(hYear, hMonth, hDay, timeZoneId, useArabicDigits)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hijri_converter_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Always-visible current Gregorian -> Hijri conversion header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "محول التقويم الهجري",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${todayGregorian.formattedArabic}  ←  ${todayHijri.formattedArabic}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.testTag("hijri_converter_live_summary")
                        )
                    }
                }

                TextButton(
                    onClick = { expanded = !expanded },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("hijri_converter_toggle_button")
                ) {
                    Text(
                        text = if (expanded) "إخفاء" else "تحويل تاريخ",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (expanded) "إخفاء المحول" else "فتح المحول",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(12.dp))

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hijri_converter_mode_switch")
                    ) {
                        SegmentedButton(
                            selected = isGregorianToHijri,
                            onClick = { isGregorianToHijri = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("ميلادي ← هجري")
                        }
                        SegmentedButton(
                            selected = !isGregorianToHijri,
                            onClick = { isGregorianToHijri = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("هجري ← ميلادي")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isGregorianToHijri) {
                        val maxDays = remember(gYear, gMonth, timeZoneId) {
                            HijriCalendarHelper.getGregorianMonthLength(gYear, gMonth, timeZoneId)
                        }
                        val safeDay = gDay.coerceIn(1, maxDays)
                        if (safeDay != gDay) gDay = safeDay

                        DateWheelRow(
                            dayLabel = ArabicFormatting.localizeDigits(safeDay.toString(), useArabicDigits),
                            monthLabel = HijriCalendarHelper.gregorianMonths[gMonth],
                            yearLabel = ArabicFormatting.localizeDigits(gYear.toString(), useArabicDigits),
                            onPrevDay = { gDay = if (gDay <= 1) maxDays else gDay - 1 },
                            onNextDay = { gDay = if (gDay >= maxDays) 1 else gDay + 1 },
                            onPrevMonth = { gMonth = if (gMonth <= 0) 11 else gMonth - 1 },
                            onNextMonth = { gMonth = if (gMonth >= 11) 0 else gMonth + 1 },
                            onPrevYear = { gYear = (gYear - 1).coerceAtLeast(1900) },
                            onNextYear = { gYear = (gYear + 1).coerceAtMost(2150) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ConvertedResultBanner(
                            directionLabel = "التاريخ الهجري الموافق (تقويم أم القرى)",
                            weekday = convertedHijri.weekdayArabic,
                            resultText = convertedHijri.formattedArabic,
                            onResetToday = ::resetToCurrentDate
                        )
                    } else {
                        val maxDays = remember(hYear, hMonth, timeZoneId) {
                            HijriCalendarHelper.getHijriMonthLength(hYear, hMonth, timeZoneId)
                        }
                        val safeDay = hDay.coerceIn(1, maxDays)
                        if (safeDay != hDay) hDay = safeDay

                        DateWheelRow(
                            dayLabel = ArabicFormatting.localizeDigits(safeDay.toString(), useArabicDigits),
                            monthLabel = HijriCalendarHelper.hijriMonths[hMonth],
                            yearLabel = ArabicFormatting.localizeDigits(hYear.toString(), useArabicDigits),
                            onPrevDay = { hDay = if (hDay <= 1) maxDays else hDay - 1 },
                            onNextDay = { hDay = if (hDay >= maxDays) 1 else hDay + 1 },
                            onPrevMonth = { hMonth = if (hMonth <= 0) 11 else hMonth - 1 },
                            onNextMonth = { hMonth = if (hMonth >= 11) 0 else hMonth + 1 },
                            onPrevYear = { hYear = (hYear - 1).coerceAtLeast(1300) },
                            onNextYear = { hYear = (hYear + 1).coerceAtMost(1550) }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        ConvertedResultBanner(
                            directionLabel = "التاريخ الميلادي الموافق",
                            weekday = convertedGregorian.weekdayArabic,
                            resultText = convertedGregorian.formattedArabic,
                            onResetToday = ::resetToCurrentDate
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateWheelRow(
    dayLabel: String,
    monthLabel: String,
    yearLabel: String,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onPrevYear: () -> Unit,
    onNextYear: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StepperBox(
            title = "اليوم",
            value = dayLabel,
            onDecrease = onPrevDay,
            onIncrease = onNextDay,
            modifier = Modifier.weight(0.9f)
        )
        StepperBox(
            title = "الشهر",
            value = monthLabel,
            onDecrease = onPrevMonth,
            onIncrease = onNextMonth,
            modifier = Modifier.weight(1.3f)
        )
        StepperBox(
            title = "السنة",
            value = yearLabel,
            onDecrease = onPrevYear,
            onIncrease = onNextYear,
            modifier = Modifier.weight(1.0f)
        )
    }
}

@Composable
private fun StepperBox(
    title: String,
    value: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.KeyboardArrowUp,
                    contentDescription = "زيادة",
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            IconButton(
                onClick = onDecrease,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.KeyboardArrowDown,
                    contentDescription = "إنقاص",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ConvertedResultBanner(
    directionLabel: String,
    weekday: String,
    resultText: String,
    onResetToday: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = directionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                TextButton(
                    onClick = onResetToday,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("اليوم", style = MaterialTheme.typography.labelMedium)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "$weekday، $resultText",
                fontFamily = LocalAppFontFamily.current,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("hijri_converter_result_text")
            )
        }
    }
}
