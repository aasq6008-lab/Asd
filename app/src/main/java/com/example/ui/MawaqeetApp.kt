package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Adjust
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.CityPickerSheet
import com.example.ui.screens.AdhkarTasbeehScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TasbeehScreen
import com.example.ui.theme.MawaqeetTheme

@Composable
fun MawaqeetApp(
    viewModel: MainViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentDestination by remember { mutableStateOf(AppDestination.PRAYERS) }
    var showCityPicker by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
        if (granted) {
            viewModel.setNotificationsEnabled(true)
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.detectGpsLocation()
        } else {
            showCityPicker = true
        }
    }

    fun requestGpsWithPermission() {
        val hasLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (hasLocation) {
            viewModel.detectGpsLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Prompt gently for notification permission on Android 13+ on first launch if notifications are enabled
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !hasNotificationPermission &&
            state.settings.alerts.notificationsEnabled
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (currentDestination != AppDestination.PRAYERS && !showCityPicker) {
        BackHandler {
            currentDestination = AppDestination.PRAYERS
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MawaqeetTheme(
            themePreference = state.settings.themePreference,
            fontStyle = state.settings.appFontStyle
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                AppDestination.entries.forEach { dest ->
                                    val selected = currentDestination == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentDestination = dest },
                                        icon = {
                                            Icon(
                                                imageVector = destinationIcon(dest, selected),
                                                contentDescription = dest.arabicLabel
                                            )
                                        },
                                        label = { Text(dest.arabicLabel) },
                                        modifier = Modifier.testTag("nav_tab_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                AppDestination.entries.forEach { dest ->
                                    val selected = currentDestination == dest
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { currentDestination = dest },
                                        icon = {
                                            Icon(
                                                imageVector = destinationIcon(dest, selected),
                                                contentDescription = dest.arabicLabel
                                            )
                                        },
                                        label = { Text(dest.arabicLabel) },
                                        modifier = Modifier.testTag("rail_tab_${dest.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                            Crossfade(
                                targetState = currentDestination,
                                label = "destination_crossfade"
                            ) { dest ->
                                when (dest) {
                                    AppDestination.PRAYERS -> PrayerTimesScreen(
                                        state = state,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onRequestGpsLocation = { requestGpsWithPermission() },
                                        onShiftDay = viewModel::shiftDay,
                                        onResetToToday = viewModel::resetToToday,
                                        onTogglePrayerAlert = { prayer ->
                                            requestNotificationPermissionIfNeeded()
                                            viewModel.togglePrayerAlert(prayer)
                                        }
                                    )

                                    AppDestination.QIBLA -> QiblaScreen(
                                        state = state,
                                        onOpenCityPicker = { showCityPicker = true },
                                        onRequestGpsLocation = { requestGpsWithPermission() }
                                    )

                                    AppDestination.TASBEEH -> TasbeehScreen(
                                        state = state,
                                        onTapTasbeeh = viewModel::tapTasbeeh,
                                        onDecrementTasbeeh = viewModel::decrementTasbeeh,
                                        onResetTasbeeh = viewModel::resetTasbeeh,
                                        onResetTasbeehCumulative = viewModel::resetTasbeehCumulative,
                                        onSelectPhrase = viewModel::selectTasbeehPhrase,
                                        onSetTargetOverride = viewModel::setTasbeehTargetOverride,
                                        onSetCustomText = viewModel::setCustomTasbeehText,
                                        onToggleVibration = viewModel::setTasbeehVibrationEnabled
                                    )

                                    AppDestination.ADHKAR -> AdhkarTasbeehScreen(
                                        state = state,
                                        onTapTasbeeh = viewModel::tapTasbeeh,
                                        onDecrementTasbeeh = viewModel::decrementTasbeeh,
                                        onResetTasbeeh = viewModel::resetTasbeeh,
                                        onResetTasbeehCumulative = viewModel::resetTasbeehCumulative,
                                        onSelectTasbeehPhrase = viewModel::selectTasbeehPhrase,
                                        onSetTasbeehTargetOverride = viewModel::setTasbeehTargetOverride,
                                        onSetCustomTasbeehText = viewModel::setCustomTasbeehText,
                                        onToggleTasbeehVibration = viewModel::setTasbeehVibrationEnabled,
                                        onDecrementDhikr = viewModel::decrementDhikr,
                                        onResetAdhkarCategory = viewModel::resetAdhkarCategory
                                    )

                                    AppDestination.SETTINGS -> SettingsScreen(
                                        state = state,
                                        hasNotificationPermission = hasNotificationPermission,
                                        onRequestNotificationPermission = {
                                            requestNotificationPermissionIfNeeded()
                                        },
                                        onOpenCityPicker = { showCityPicker = true },
                                        onSetNotificationsEnabled = { enabled ->
                                            if (enabled) requestNotificationPermissionIfNeeded()
                                            viewModel.setNotificationsEnabled(enabled)
                                        },
                                        onSetPreReminderMinutes = viewModel::setPreReminderMinutes,
                                        onSetQiyamReminderEnabled = { enabled ->
                                            if (enabled) requestNotificationPermissionIfNeeded()
                                            viewModel.setQiyamReminderEnabled(enabled)
                                        },
                                        onSetAlertMode = viewModel::setAlertMode,
                                        onSendTestNotification = {
                                            requestNotificationPermissionIfNeeded()
                                            viewModel.sendTestNotification()
                                        },
                                        onSetDailyHadithEnabled = { enabled ->
                                            if (enabled) requestNotificationPermissionIfNeeded()
                                            viewModel.setDailyHadithEnabled(enabled)
                                        },
                                        onSetDailyHadithTime = viewModel::setDailyHadithTime,
                                        onSendTestHadithNotification = {
                                            requestNotificationPermissionIfNeeded()
                                            viewModel.sendTestHadithNotification()
                                        },
                                        onSetCalculationMethod = viewModel::setCalculationMethod,
                                        onSetAsrMadhab = viewModel::setAsrMadhab,
                                        onAdjustOffset = viewModel::adjustPrayerOffset,
                                        onResetOffsets = viewModel::resetOffsets,
                                        onSetUse24Hour = viewModel::setUse24Hour,
                                        onSetUseArabicDigits = viewModel::setUseArabicDigits,
                                        onSetThemePreference = viewModel::setThemePreference,
                                        onSetAppFontStyle = viewModel::setAppFontStyle,
                                        onSubmitSuggestion = viewModel::submitFeatureSuggestion,
                                        onDeleteSuggestion = viewModel::deleteFeatureSuggestion,
                                        onShowStatusMessage = viewModel::showStatusMessage
                                    )
                                }
                            }
                        }
                    }
                }

                if (showCityPicker) {
                    CityPickerSheet(
                        selectedCity = state.settings.city,
                        isDetectingGps = state.isDetectingGps,
                        onRequestGpsLocation = {
                            showCityPicker = false
                            requestGpsWithPermission()
                        },
                        onSelectCity = { city ->
                            viewModel.selectCity(city)
                        },
                        onDismiss = { showCityPicker = false }
                    )
                }
            }
        }
    }
}

private fun destinationIcon(dest: AppDestination, selected: Boolean): ImageVector = when (dest) {
    AppDestination.PRAYERS -> if (selected) Icons.Filled.AccessTimeFilled else Icons.Outlined.AccessTime
    AppDestination.QIBLA -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
    AppDestination.TASBEEH -> if (selected) Icons.Filled.Adjust else Icons.Outlined.Adjust
    AppDestination.ADHKAR -> if (selected) Icons.Filled.AutoAwesome else Icons.Outlined.AutoAwesome
    AppDestination.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
}
