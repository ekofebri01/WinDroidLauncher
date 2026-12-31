package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.GitHubUpdateState
import com.example.model.GitHubUpdateStatus
import com.example.model.LauncherPreferences
import com.example.model.NearbySharingMode
import com.example.model.RingerModeOption
import com.example.model.SystemTelemetry
import com.example.model.Win11SettingsSubPage
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun Win11SystemSubPages(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    githubUpdateState: GitHubUpdateState,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onRingVolumeChange: (Int) -> Unit,
    onAlarmVolumeChange: (Int) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetShowTrayNotificationDot: (Boolean) -> Unit,
    onSetUpdateAlertsEnabled: (Boolean) -> Unit,
    onSetFocusHideNotificationDot: (Boolean) -> Unit,
    onClearUpdateCache: () -> Unit,
    onSetNearbySharingMode: (NearbySharingMode) -> Unit,
    onToggleWifiOrPanel: () -> Unit,
    onSetUserName: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val scrollState = rememberScrollState()

    val pageTitle = when (subPage) {
        Win11SettingsSubPage.SOUND -> "Sound"
        Win11SettingsSubPage.NOTIFICATIONS -> "Notifications"
        Win11SettingsSubPage.FOCUS -> "Focus"
        Win11SettingsSubPage.POWER_BATTERY -> "Power & battery"
        Win11SettingsSubPage.STORAGE -> "Storage"
        Win11SettingsSubPage.NEARBY_CAST -> "Nearby sharing & Cast"
        Win11SettingsSubPage.ABOUT -> "About"
        else -> ""
    }

    LaunchedEffect(subPage) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier
            .padding(horizontal = if (isWide) 20.dp else 14.dp)
            .testTag("settings_system_subpage")
    ) {
        // Breadcrumb heading: System > <SubPage>
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!isWide) {
                IconButton(
                    onClick = onToggleDrawer,
                    modifier = Modifier.testTag("settings_drawer_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Open settings menu",
                        tint = winColors.textPrimary
                    )
                }
            }
            Text(
                text = "System",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (isWide) 22.sp else 18.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = winColors.textSecondary,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onNavigateSubPage(Win11SettingsSubPage.NONE) }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("system_breadcrumb_system")
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = winColors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = pageTitle,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = if (isWide) 22.sp else 18.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("system_breadcrumb_current")
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (subPage) {
                Win11SettingsSubPage.SOUND -> SoundSubPageContent(
                    telemetry = telemetry,
                    onToggleMute = onToggleMute,
                    onMediaVolumeChange = onMediaVolumeChange,
                    onRingVolumeChange = onRingVolumeChange,
                    onAlarmVolumeChange = onAlarmVolumeChange,
                    onRingerModeSelect = onRingerModeSelect
                )
                Win11SettingsSubPage.NOTIFICATIONS -> NotificationsSubPageContent(
                    preferences = preferences,
                    telemetry = telemetry,
                    onSetNotificationsEnabled = onSetNotificationsEnabled,
                    onSetShowTrayNotificationDot = onSetShowTrayNotificationDot,
                    onSetUpdateAlertsEnabled = onSetUpdateAlertsEnabled,
                    onRingerModeSelect = onRingerModeSelect
                )
                Win11SettingsSubPage.FOCUS -> FocusSubPageContent(
                    preferences = preferences,
                    telemetry = telemetry,
                    onSetFocusHideNotificationDot = onSetFocusHideNotificationDot,
                    onSetShowTrayNotificationDot = onSetShowTrayNotificationDot,
                    onRingerModeSelect = onRingerModeSelect
                )
                Win11SettingsSubPage.POWER_BATTERY -> PowerBatterySubPageContent(
                    telemetry = telemetry,
                    preferences = preferences,
                    onBrightnessChange = onBrightnessChange
                )
                Win11SettingsSubPage.STORAGE -> StorageSubPageContent(
                    telemetry = telemetry,
                    onClearUpdateCache = onClearUpdateCache
                )
                Win11SettingsSubPage.NEARBY_CAST -> NearbyCastSubPageContent(
                    preferences = preferences,
                    telemetry = telemetry,
                    onSetNearbySharingMode = onSetNearbySharingMode,
                    onToggleWifiOrPanel = onToggleWifiOrPanel
                )
                Win11SettingsSubPage.ABOUT -> AboutSubPageContent(
                    preferences = preferences,
                    telemetry = telemetry,
                    githubUpdateState = githubUpdateState,
                    onSetUserName = onSetUserName,
                    onShowMessage = onShowMessage
                )
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoundSubPageContent(
    telemetry: SystemTelemetry,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onRingVolumeChange: (Int) -> Unit,
    onAlarmVolumeChange: (Int) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val mediaMax = telemetry.maxMediaVolume.coerceAtLeast(1)
    val ringMax = telemetry.maxRingVolume.coerceAtLeast(1)
    val alarmMax = telemetry.maxAlarmVolume.coerceAtLeast(1)
    val mediaPct = (telemetry.mediaVolume * 100f / mediaMax).roundToInt().coerceIn(0, 100)
    val ringPct = (telemetry.ringVolume * 100f / ringMax).roundToInt().coerceIn(0, 100)
    val alarmPct = (telemetry.alarmVolume * 100f / alarmMax).roundToInt().coerceIn(0, 100)

    SysSectionHeader("Output")
    SysCard(testTag = "sound_output_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                SysIconBadge(
                    icon = if (telemetry.isMuted || telemetry.mediaVolume == 0) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    }
                )
                Column {
                    Text(
                        text = "Speakers (${telemetry.deviceModel})",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (telemetry.isMuted) "Muted" else "Media volume • $mediaPct%",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
            }
            OutlinedButton(
                onClick = onToggleMute,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("sound_mute_button")
            ) {
                Text(if (telemetry.isMuted) "Unmute" else "Mute")
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        SysSliderRow(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            label = "Media volume",
            valueText = "$mediaPct%",
            value = telemetry.mediaVolume.toFloat(),
            valueRange = 0f..mediaMax.toFloat(),
            onValueChange = { onMediaVolumeChange(it.roundToInt()) },
            testTag = "sound_media_slider"
        )
    }

    SysSectionHeader("Volume levels")
    SysCard(testTag = "sound_levels_card") {
        SysSliderRow(
            icon = Icons.Rounded.RingVolume,
            label = "Ringtone",
            valueText = "$ringPct%",
            value = telemetry.ringVolume.toFloat(),
            valueRange = 0f..ringMax.toFloat(),
            onValueChange = { onRingVolumeChange(it.roundToInt()) },
            testTag = "sound_ring_slider"
        )
        HorizontalDivider(color = winColors.subtleBorder, modifier = Modifier.padding(vertical = 6.dp))
        SysSliderRow(
            icon = Icons.Rounded.Alarm,
            label = "Alarms",
            valueText = "$alarmPct%",
            value = telemetry.alarmVolume.toFloat(),
            valueRange = 0f..alarmMax.toFloat(),
            onValueChange = { onAlarmVolumeChange(it.roundToInt()) },
            testTag = "sound_alarm_slider"
        )
    }

    SysSectionHeader("Sound mode")
    SysCard(testTag = "sound_mode_card") {
        Text(
            text = "Choose how calls and alerts behave on this device.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(RingerModeOption.NORMAL, "Normal", Icons.Rounded.NotificationsActive),
                Triple(RingerModeOption.VIBRATE, "Vibrate", Icons.Rounded.Vibration),
                Triple(RingerModeOption.SILENT, "Silent", Icons.Rounded.DoNotDisturbOn)
            ).forEach { (mode, label, icon) ->
                val selected = telemetry.ringerMode == mode
                FilterChip(
                    selected = selected,
                    onClick = { onRingerModeSelect(mode) },
                    label = { Text(label) },
                    leadingIcon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = winColors.accent.copy(alpha = 0.22f),
                        selectedLabelColor = winColors.textPrimary,
                        selectedLeadingIconColor = winColors.accent
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("sound_mode_chip_${mode.name}")
                )
            }
        }
    }
}

@Composable
private fun NotificationsSubPageContent(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onSetNotificationsEnabled: (Boolean) -> Unit,
    onSetShowTrayNotificationDot: (Boolean) -> Unit,
    onSetUpdateAlertsEnabled: (Boolean) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit
) {
    val isDnd = telemetry.ringerMode == RingerModeOption.SILENT

    SysSectionHeader("Notifications")
    SysCard(testTag = "notifications_main_card") {
        SysToggleRow(
            icon = Icons.Rounded.Notifications,
            title = "Notifications",
            subtitle = "Show launcher alerts and status badges",
            checked = preferences.notificationsEnabled,
            onCheckedChange = onSetNotificationsEnabled,
            testTag = "notifications_master_switch"
        )
        SysDivider()
        SysToggleRow(
            icon = Icons.Rounded.NotificationsActive,
            title = "Taskbar notification bell badge",
            subtitle = "Display indicator dot beside the clock when updates arrive",
            checked = preferences.showTrayNotificationDot,
            onCheckedChange = onSetShowTrayNotificationDot,
            testTag = "notifications_tray_dot_switch"
        )
        SysDivider()
        SysToggleRow(
            icon = Icons.Rounded.Info,
            title = "Update alerts",
            subtitle = "Highlight new Win11 Launcher releases in Calendar & Settings",
            checked = preferences.updateAlertsEnabled,
            onCheckedChange = onSetUpdateAlertsEnabled,
            testTag = "notifications_update_alerts_switch"
        )
    }

    SysSectionHeader("Do not disturb")
    SysCard(testTag = "notifications_dnd_card") {
        SysToggleRow(
            icon = Icons.Rounded.DoNotDisturbOn,
            title = "Do not disturb",
            subtitle = if (isDnd) "Device ringer is set to Silent" else "Ringer is currently ${telemetry.ringerMode.label}",
            checked = isDnd,
            onCheckedChange = { silent ->
                onRingerModeSelect(if (silent) RingerModeOption.SILENT else RingerModeOption.NORMAL)
            },
            testTag = "notifications_dnd_switch"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusSubPageContent(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onSetFocusHideNotificationDot: (Boolean) -> Unit,
    onSetShowTrayNotificationDot: (Boolean) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val durations = listOf(15, 25, 45, 60)
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning) {
        while (isRunning && remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds--
        }
        if (isRunning && remainingSeconds <= 0) {
            isRunning = false
        }
    }

    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60
    val timeDisplay = String.format(Locale.US, "%02d:%02d", mm, ss)

    SysSectionHeader("Focus session")
    SysCard(testTag = "focus_session_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SysIconBadge(icon = Icons.Rounded.CenterFocusStrong)
                Column {
                    Text(
                        text = timeDisplay,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = winColors.textPrimary,
                        modifier = Modifier.testTag("focus_timer_display")
                    )
                    Text(
                        text = if (isRunning) "Focus session in progress" else "Ready to focus ($selectedMinutes min)",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            durations.forEach { mins ->
                FilterChip(
                    selected = selectedMinutes == mins,
                    onClick = {
                        selectedMinutes = mins
                        isRunning = false
                        remainingSeconds = mins * 60
                    },
                    label = { Text("$mins min") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("focus_duration_$mins")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val next = !isRunning
                    if (next && remainingSeconds <= 0) {
                        remainingSeconds = selectedMinutes * 60
                    }
                    isRunning = next
                    if (next && preferences.focusHideNotificationDot) {
                        onSetShowTrayNotificationDot(false)
                    }
                },
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accent),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("focus_start_pause_button")
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isRunning) "Pause" else "Start focus")
            }
            OutlinedButton(
                onClick = {
                    isRunning = false
                    remainingSeconds = selectedMinutes * 60
                },
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("focus_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset")
            }
        }
    }

    SysSectionHeader("When focusing")
    SysCard(testTag = "focus_options_card") {
        SysToggleRow(
            icon = Icons.Rounded.Notifications,
            title = "Hide taskbar notification dot",
            subtitle = "Turn off bell indicator badge while starting a focus session",
            checked = preferences.focusHideNotificationDot,
            onCheckedChange = onSetFocusHideNotificationDot,
            testTag = "focus_hide_dot_switch"
        )
        SysDivider()
        SysToggleRow(
            icon = Icons.Rounded.DoNotDisturbOn,
            title = "Keep ringer silent",
            subtitle = "Sync device ringer mode to Silent",
            checked = telemetry.ringerMode == RingerModeOption.SILENT,
            onCheckedChange = { silent ->
                onRingerModeSelect(if (silent) RingerModeOption.SILENT else RingerModeOption.NORMAL)
            },
            testTag = "focus_silent_switch"
        )
    }
}

@Composable
private fun PowerBatterySubPageContent(
    telemetry: SystemTelemetry,
    preferences: LauncherPreferences,
    onBrightnessChange: (Int) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val percent = telemetry.batteryPercent.coerceIn(0, 100)
    val isLow = percent <= 20 && !telemetry.isCharging
    val barColor = when {
        telemetry.isCharging -> Color(0xFF34D399)
        isLow -> Color(0xFFF59E0B)
        else -> winColors.accent
    }
    val fraction by animateFloatAsState(
        targetValue = percent / 100f,
        label = "sys_power_bar"
    )
    val statusLabel = when {
        telemetry.isCharging && telemetry.batteryPlugSource != null -> "Charging (${telemetry.batteryPlugSource})"
        telemetry.isCharging -> "Charging"
        percent >= 100 -> "Fully charged"
        isLow -> "Low battery"
        else -> "On battery"
    }
    val brightnessPct = (telemetry.brightnessLevel * 100f / 255f).roundToInt().coerceIn(0, 100)

    SysSectionHeader("Battery")
    SysCard(testTag = "power_hero_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SysIconBadge(
                icon = when {
                    telemetry.isCharging -> Icons.Rounded.BatteryChargingFull
                    isLow -> Icons.Rounded.BatteryAlert
                    else -> Icons.Rounded.BatteryFull
                },
                tint = barColor
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = winColors.textPrimary,
                    modifier = Modifier.testTag("power_battery_percent")
                )
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = barColor
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        SysProgressBar(fraction = fraction, color = barColor)
    }

    val details = buildList {
        telemetry.batteryPlugSource?.let { add(Triple(Icons.Rounded.Power, "Power source", it)) }
        telemetry.batteryHealth?.let { add(Triple(Icons.Rounded.HealthAndSafety, "Battery health", it)) }
        telemetry.batteryTemperatureC?.let {
            add(Triple(Icons.Rounded.DeviceThermostat, "Temperature", String.format(Locale.US, "%.1f °C", it)))
        }
        telemetry.batteryVoltageMv?.let { add(Triple(Icons.Rounded.Bolt, "Voltage", "$it mV")) }
    }
    if (details.isNotEmpty()) {
        SysSectionHeader("Battery diagnostics")
        SysCard(testTag = "power_diagnostics_card") {
            details.forEachIndexed { idx, (icon, label, value) ->
                SysInfoRow(icon = icon, label = label, value = value)
                if (idx < details.lastIndex) SysDivider()
            }
        }
    }

    SysSectionHeader("Screen & power")
    SysCard(testTag = "power_screen_card") {
        SysSliderRow(
            icon = Icons.Rounded.LightMode,
            label = "Brightness",
            valueText = "$brightnessPct%",
            value = telemetry.brightnessLevel.toFloat(),
            valueRange = 12f..255f,
            onValueChange = { onBrightnessChange(it.roundToInt()) },
            testTag = "power_brightness_slider"
        )
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Info,
            label = "Display orientation",
            value = preferences.displayOrientation.label
        )
    }
}

@Composable
private fun StorageSubPageContent(
    telemetry: SystemTelemetry,
    onClearUpdateCache: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val totalGb = telemetry.totalStorageGb.coerceAtLeast(1f)
    val usedGb = telemetry.usedStorageGb.coerceIn(0f, totalGb)
    val freeGb = (totalGb - usedGb).coerceAtLeast(0f)
    val storageFraction by animateFloatAsState(
        targetValue = usedGb / totalGb,
        label = "sys_storage_bar"
    )

    val totalRam = telemetry.totalRamMb.coerceAtLeast(1L)
    val usedRam = (totalRam - telemetry.availableRamMb).coerceIn(0L, totalRam)
    val ramFraction by animateFloatAsState(
        targetValue = usedRam.toFloat() / totalRam.toFloat(),
        label = "sys_ram_bar"
    )

    SysSectionHeader("Internal storage")
    SysCard(testTag = "storage_hero_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SysIconBadge(icon = Icons.Rounded.Storage)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(Locale.getDefault(), "%.1f GB used of %.0f GB", usedGb, totalGb),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary,
                    modifier = Modifier.testTag("storage_usage_text")
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.1f GB free", freeGb),
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        SysProgressBar(
            fraction = storageFraction,
            color = if (storageFraction > 0.88f) Color(0xFFF59E0B) else winColors.accent
        )
    }

    SysSectionHeader("Memory (RAM)")
    SysCard(testTag = "storage_ram_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SysIconBadge(icon = Icons.Rounded.Memory)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = String.format(
                        Locale.getDefault(),
                        "%.1f GB used of %.1f GB",
                        usedRam / 1024f,
                        totalRam / 1024f
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
                Text(
                    text = String.format(
                        Locale.getDefault(),
                        "%.1f GB available",
                        telemetry.availableRamMb / 1024f
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        SysProgressBar(fraction = ramFraction, color = winColors.accent)
    }

    SysSectionHeader("Cleanup recommendations")
    SysCard(testTag = "storage_cleanup_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(
                    text = "Temporary update cache",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Remove downloaded APK packages left over in launcher cache.",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            OutlinedButton(
                onClick = onClearUpdateCache,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("storage_clean_cache_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.CleaningServices,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clean")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NearbyCastSubPageContent(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onSetNearbySharingMode: (NearbySharingMode) -> Unit,
    onToggleWifiOrPanel: () -> Unit
) {
    val winColors = LocalWin11Colors.current

    SysSectionHeader("Nearby sharing")
    SysCard(testTag = "nearby_sharing_card") {
        Text(
            text = "Share links and files with nearby devices.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            NearbySharingMode.entries.forEach { mode ->
                FilterChip(
                    selected = preferences.nearbySharingMode == mode,
                    onClick = { onSetNearbySharingMode(mode) },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = winColors.accent.copy(alpha = 0.22f),
                        selectedLabelColor = winColors.textPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("nearby_mode_chip_${mode.name}")
                )
            }
        }
    }

    SysSectionHeader("Wireless readiness")
    SysCard(testTag = "nearby_status_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                SysIconBadge(
                    icon = if (telemetry.isWifiConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff
                )
                Column {
                    Text(
                        text = "Wi-Fi",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = telemetry.wifiDetails.ssid ?: telemetry.networkLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            OutlinedButton(
                onClick = onToggleWifiOrPanel,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("nearby_wifi_toggle_button")
            ) {
                Text(if (telemetry.isWifiConnected) "Manage" else "Turn on")
            }
        }
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Bluetooth,
            label = "Bluetooth",
            value = when {
                !telemetry.bluetoothDetails.hasAdapter -> "Unavailable"
                telemetry.isBluetoothEnabled -> "On • ${telemetry.bluetoothDetails.pairedDevices.size} paired"
                else -> "Off"
            }
        )
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Cast,
            label = "Display profile",
            value = telemetry.hdrTypesLabel
        )
    }
}

@Composable
private fun AboutSubPageContent(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    githubUpdateState: GitHubUpdateState,
    onSetUserName: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val winColors = LocalWin11Colors.current
    var isRenaming by remember { mutableStateOf(false) }
    var draftName by remember(preferences.userName) { mutableStateOf(preferences.userName) }

    val specSummary = remember(preferences.userName, telemetry) {
        buildString {
            appendLine("Device name: ${preferences.userName}")
            appendLine("Model: ${telemetry.deviceModel}")
            appendLine("OS: Android ${telemetry.androidVersion} (API ${Build.VERSION.SDK_INT})")
            appendLine(String.format(Locale.US, "Installed RAM: %.1f GB", telemetry.totalRamMb / 1024f))
            appendLine(String.format(Locale.US, "Storage: %.0f GB", telemetry.totalStorageGb))
            append("Win11 Launcher: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
        }
    }

    SysSectionHeader("Device specifications")
    SysCard(testTag = "about_device_card") {
        if (isRenaming) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    singleLine = true,
                    label = { Text("Device / account name") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("about_rename_input")
                )
                Button(
                    onClick = {
                        val cleaned = draftName.trim()
                        if (cleaned.isNotEmpty()) onSetUserName(cleaned)
                        isRenaming = false
                    },
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("about_rename_save")
                ) {
                    Text("Save")
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = preferences.userName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = telemetry.deviceModel,
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
                OutlinedButton(
                    onClick = {
                        draftName = preferences.userName
                        isRenaming = true
                    },
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("about_rename_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rename")
                }
            }
        }
        SysDivider()
        SysInfoRow(icon = Icons.Rounded.Info, label = "Device model", value = telemetry.deviceModel)
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Memory,
            label = "Installed RAM",
            value = String.format(Locale.getDefault(), "%.1f GB", telemetry.totalRamMb / 1024f)
        )
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Storage,
            label = "Internal storage",
            value = String.format(Locale.getDefault(), "%.0f GB", telemetry.totalStorageGb)
        )
        SysDivider()
        SysInfoRow(icon = Icons.Rounded.Cast, label = "HDR capability", value = telemetry.hdrTypesLabel)
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Device specifications", specSummary))
                onShowMessage("Specifications copied")
            },
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("about_copy_specs_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy specifications")
        }
    }

    SysSectionHeader("Windows specifications")
    SysCard(testTag = "about_os_card") {
        SysInfoRow(icon = Icons.Rounded.Info, label = "Edition", value = "Win11 Launcher")
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Info,
            label = "Version",
            value = "v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})"
        )
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Info,
            label = "OS base",
            value = "Android ${telemetry.androidVersion} (API ${Build.VERSION.SDK_INT})"
        )
        SysDivider()
        SysInfoRow(
            icon = Icons.Rounded.Info,
            label = "Update status",
            value = when (githubUpdateState.status) {
                GitHubUpdateStatus.UPDATE_AVAILABLE -> "Update available"
                GitHubUpdateStatus.UP_TO_DATE -> "Up to date"
                GitHubUpdateStatus.CHECKING -> "Checking..."
                else -> "Ready"
            }
        )
    }
}

@Composable
private fun SysSectionHeader(title: String) {
    val winColors = LocalWin11Colors.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold
        ),
        color = winColors.textPrimary,
        modifier = Modifier.padding(top = 6.dp, start = 2.dp)
    )
}

@Composable
private fun SysCard(
    testTag: String,
    content: @Composable () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag)
    ) {
        content()
    }
}

@Composable
private fun SysIconBadge(
    icon: ImageVector,
    tint: Color? = null
) {
    val winColors = LocalWin11Colors.current
    val iconTint = tint ?: winColors.accent
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(iconTint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SysDivider() {
    val winColors = LocalWin11Colors.current
    HorizontalDivider(
        color = winColors.subtleBorder,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
private fun SysInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f, fill = false).padding(end = 12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = winColors.textSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = winColors.textSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SysToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f).padding(end = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = winColors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = winColors.accent
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SysSliderRow(
    icon: ImageVector,
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
            }
            Text(
                text = valueText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = winColors.textSecondary
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = winColors.accent,
                activeTrackColor = winColors.accent,
                inactiveTrackColor = winColors.subtleBorder
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SysProgressBar(
    fraction: Float,
    color: Color
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(winColors.subtleBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction = fraction.coerceIn(0.02f, 1f))
                .clip(RoundedCornerShape(4.dp))
                .background(color)
        )
    }
}
