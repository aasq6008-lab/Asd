package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ArabicFormatting
import com.example.model.AppFontStyle
import com.example.model.AsrMadhab
import com.example.model.CalculationMethod
import com.example.model.PrayerAlertMode
import com.example.model.PrayerType
import com.example.model.ThemePreference
import com.example.ui.MainUiState
import com.example.ui.components.SuggestionSectionBlock
import com.example.ui.theme.fontFamilyFor

@Composable
fun SettingsScreen(
    state: MainUiState,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onOpenCityPicker: () -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetPreReminderMinutes: (Int) -> Unit,
    onSetQiyamReminderEnabled: (Boolean) -> Unit,
    onSetAlertMode: (PrayerAlertMode) -> Unit,
    onSendTestNotification: () -> Unit,
    onSetDailyHadithEnabled: (Boolean) -> Unit,
    onSetDailyHadithTime: (Int, Int) -> Unit,
    onSendTestHadithNotification: () -> Unit,
    onSetCalculationMethod: (CalculationMethod) -> Unit,
    onSetAsrMadhab: (AsrMadhab) -> Unit,
    onAdjustOffset: (PrayerType, Int) -> Unit,
    onResetOffsets: () -> Unit,
    onSetUse24Hour: (Boolean) -> Unit,
    onSetUseArabicDigits: (Boolean) -> Unit,
    onSetThemePreference: (ThemePreference) -> Unit,
    onSetAppFontStyle: (AppFontStyle) -> Unit,
    onSubmitSuggestion: (category: String, title: String, details: String) -> Unit,
    onDeleteSuggestion: (String) -> Unit,
    onShowStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMethodDialog by remember { mutableStateOf(false) }
    var showOffsetsDialog by remember { mutableStateOf(false) }
    var showFontDialog by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val settings = state.settings
    val useArabicDigits = settings.useArabicDigits

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Smart Geolocation Notifications Section
            item {
                SettingsSectionHeader(
                    icon = Icons.Default.NotificationsActive,
                    title = "نظام الإشعارات الذكي"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (!hasNotificationPermission) {
                            FilledTonalButton(
                                onClick = onRequestNotificationPermission,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .testTag("grant_notification_permission_button")
                            ) {
                                Text("السماح بإرسال إشعارات مواقيت الصلاة")
                            }
                        }

                        SettingsSwitchRow(
                            title = "تفعيل تنبيهات الصلاة التلقائية",
                            subtitle = "ترسل فور دخول الوقت حسب موقعك (${settings.city.arabicName})",
                            checked = settings.alerts.notificationsEnabled,
                            onCheckedChange = onSetNotificationsEnabled,
                            tag = "master_notifications_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = "نمط التنبيه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrayerAlertMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = settings.alerts.alertMode == mode,
                                    onClick = { onSetAlertMode(mode) },
                                    label = {
                                        Text(
                                            text = when (mode) {
                                                PrayerAlertMode.ADHAN_CHIME -> "صوت هادئ"
                                                PrayerAlertMode.VIBRATE -> "اهتزاز"
                                                PrayerAlertMode.SILENT -> "صامت"
                                            }
                                        )
                                    }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = "التذكير الذكي قبل الأذان",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0, 5, 10, 15).forEach { mins ->
                                val label = if (mins == 0) {
                                    "إيقاف"
                                } else {
                                    ArabicFormatting.localizeDigits("$mins د", useArabicDigits)
                                }
                                FilterChip(
                                    selected = settings.alerts.preReminderMinutes == mins,
                                    onClick = { onSetPreReminderMinutes(mins) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsSwitchRow(
                            title = "تنبيه الثلث الأخير من الليل",
                            subtitle = "إشعار يومي لقيام الليل والدعاء قبل الفجر",
                            checked = settings.alerts.qiyamReminderEnabled,
                            onCheckedChange = onSetQiyamReminderEnabled,
                            tag = "qiyam_reminder_switch"
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onSendTestNotification,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_notification_button")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تجربة إشعار الأذان الآن")
                        }
                    }
                }
            }

            // 1b. Daily Sahih al-Bukhari Hadith Notification Section
            item {
                SettingsSectionHeader(
                    icon = Icons.Default.MenuBook,
                    title = "إشعار الحديث اليومي (صحيح البخاري)"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsSwitchRow(
                            title = "إشعار حديث شريف يومياً",
                            subtitle = "يرسل كل يوم حديثاً صحيحاً من صحيح البخاري",
                            checked = settings.dailyHadithEnabled,
                            onCheckedChange = onSetDailyHadithEnabled,
                            tag = "daily_hadith_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text(
                            text = "موعد الإشعار اليومي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val hadithTimes = listOf(
                            8 to "٨:٠٠ ص",
                            9 to "٩:٠٠ ص",
                            12 to "١٢:٠٠ م",
                            17 to "٥:٠٠ م",
                            20 to "٨:٠٠ م"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hadithTimes.forEach { (hour, label) ->
                                FilterChip(
                                    selected = settings.dailyHadithHour == hour,
                                    onClick = { onSetDailyHadithTime(hour, 0) },
                                    label = {
                                        Text(
                                            text = if (useArabicDigits) label else "$hour:00"
                                        )
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedButton(
                            onClick = onSendTestHadithNotification,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("test_hadith_notification_button")
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تجربة إشعار حديث اليوم الآن")
                        }
                    }
                }
            }

            // 2. Location & Astronomical Calculation
            item {
                SettingsSectionHeader(
                    icon = Icons.Default.Calculate,
                    title = "الموقع وطريقة الحساب"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenCityPicker() }
                                .padding(vertical = 6.dp)
                                .testTag("settings_city_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("المدينة والموقع الجغرافي", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${settings.city.arabicName} • ${settings.city.countryArabic}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "تغيير",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showMethodDialog = true }
                                .padding(vertical = 6.dp)
                                .testTag("calculation_method_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("طريقة الحساب المعتمدة", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = settings.calculationMethod.arabicName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "اختيار",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text("مذهب صلاة العصر", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AsrMadhab.entries.forEach { madhab ->
                                FilterChip(
                                    selected = settings.asrMadhab == madhab,
                                    onClick = { onSetAsrMadhab(madhab) },
                                    label = {
                                        Text(
                                            text = if (madhab == AsrMadhab.SHAFI) "الجمهور" else "الحنفي"
                                        )
                                    }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showOffsetsDialog = true }
                                .padding(vertical = 6.dp)
                                .testTag("offsets_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("تعديل الدقائق يدوياً", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "تقديم أو تأخير كل صلاة حتى ٣٠ دقيقة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "ضبط",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 3. Appearance & Formatting
            item {
                SettingsSectionHeader(
                    icon = Icons.Default.Palette,
                    title = "المظهر والتنسيق"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingsSwitchRow(
                            title = "تنسيق ٢٤ ساعة",
                            subtitle = "عرض الأوقات بنظام ٢٤ ساعة بدلاً من ص / م",
                            checked = settings.use24Hour,
                            onCheckedChange = onSetUse24Hour,
                            tag = "format_24h_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        SettingsSwitchRow(
                            title = "الأرقام العربية (١٢٣)",
                            subtitle = "استخدام الأرقام المشرقية في المواقيت والعداد",
                            checked = settings.useArabicDigits,
                            onCheckedChange = onSetUseArabicDigits,
                            tag = "arabic_digits_switch"
                        )

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Text("مظهر التطبيق", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemePreference.entries.forEach { pref ->
                                FilterChip(
                                    selected = settings.themePreference == pref,
                                    onClick = { onSetThemePreference(pref) },
                                    label = {
                                        Text(
                                            text = when (pref) {
                                                ThemePreference.SYSTEM -> "تلقائي"
                                                ThemePreference.LIGHT -> "نهاري"
                                                ThemePreference.DARK -> "ليلي"
                                            }
                                        )
                                    }
                                )
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFontDialog = true }
                                .padding(vertical = 6.dp)
                                .testTag("font_style_row"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.TextFields,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("خط التطبيق", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = settings.appFontStyle.arabicName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = "تغيير",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // 4. Support Contact (WhatsApp)
            item {
                val supportNumber = stringResource(R.string.support_whatsapp_number)
                val supportTitle = stringResource(R.string.support_section_title)
                val whatsappTitle = stringResource(R.string.support_whatsapp_title)
                val whatsappActionLabel = stringResource(R.string.support_whatsapp_action)
                val copyLabel = stringResource(R.string.support_copy_number)

                SettingsSectionHeader(
                    icon = Icons.Default.SupportAgent,
                    title = supportTitle
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = whatsappTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = supportNumber,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDirection = TextDirection.Ltr
                                    ),
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    val prefill = Uri.encode("السلام عليكم، أحتاج مساعدة بخصوص تطبيق درب النجاة")
                                    val uri = Uri.parse("https://wa.me/963994688489?text=$prefill")
                                    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: ActivityNotFoundException) {
                                        clipboardManager.setText(AnnotatedString(supportNumber))
                                        onShowStatusMessage("تعذر فتح واتساب تلقائياً، تم نسخ رقم الدعم: $supportNumber")
                                    } catch (_: Exception) {
                                        clipboardManager.setText(AnnotatedString(supportNumber))
                                        onShowStatusMessage("تم نسخ رقم الدعم: $supportNumber")
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("support_whatsapp_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(whatsappActionLabel)
                            }

                            OutlinedButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(supportNumber))
                                    onShowStatusMessage("تم نسخ رقم الدعم: $supportNumber")
                                },
                                modifier = Modifier.testTag("support_copy_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(copyLabel)
                            }
                        }
                    }
                }
            }

            // 5. Suggest a New Feature
            item {
                SuggestionSectionBlock(
                    suggestions = settings.featureSuggestions,
                    useArabicDigits = useArabicDigits,
                    onSubmitSuggestion = onSubmitSuggestion,
                    onDeleteSuggestion = onDeleteSuggestion,
                    onShowStatusMessage = onShowStatusMessage
                )
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showMethodDialog) {
        AlertDialog(
            onDismissRequest = { showMethodDialog = false },
            title = { Text("طريقة حساب المواقيت") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalculationMethod.entries.forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetCalculationMethod(method)
                                    showMethodDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.calculationMethod == method,
                                onClick = {
                                    onSetCalculationMethod(method)
                                    showMethodDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(method.arabicName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = method.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMethodDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    if (showOffsetsDialog) {
        AlertDialog(
            onDismissRequest = { showOffsetsDialog = false },
            title = { Text("تعديل الدقائق يدوياً") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrayerType.entries.forEach { prayer ->
                        val offset = settings.offsets.forPrayer(prayer)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(prayer.arabicName, style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { onAdjustOffset(prayer, -1) }) {
                                    Icon(Icons.Default.Remove, contentDescription = "إنقاص دقيقة")
                                }
                                Text(
                                    text = ArabicFormatting.localizeDigits(
                                        if (offset > 0) "+$offset" else "$offset",
                                        useArabicDigits
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { onAdjustOffset(prayer, 1) }) {
                                    Icon(Icons.Default.Add, contentDescription = "زيادة دقيقة")
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onResetOffsets) {
                    Text("تصفير الكل")
                }
            },
            confirmButton = {
                TextButton(onClick = { showOffsetsDialog = false }) {
                    Text("تم")
                }
            }
        )
    }

    if (showFontDialog) {
        AlertDialog(
            onDismissRequest = { showFontDialog = false },
            title = { Text("اختيار خط التطبيق") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppFontStyle.entries.forEach { fontStyle ->
                        val previewFamily = fontFamilyFor(fontStyle)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetAppFontStyle(fontStyle)
                                    showFontDialog = false
                                }
                                .padding(vertical = 6.dp)
                                .testTag("font_option_${fontStyle.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.appFontStyle == fontStyle,
                                onClick = {
                                    onSetAppFontStyle(fontStyle)
                                    showFontDialog = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fontStyle.arabicName,
                                    fontFamily = previewFamily,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "سبحان الله وبحمده • ${fontStyle.description}",
                                    fontFamily = previewFamily,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
