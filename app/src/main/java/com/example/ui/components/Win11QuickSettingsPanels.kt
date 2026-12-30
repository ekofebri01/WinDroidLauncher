package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SystemRepository
import com.example.model.BluetoothDetails
import com.example.model.BluetoothDeviceItem
import com.example.model.BluetoothScanState
import com.example.model.RingerModeOption
import com.example.model.SystemTelemetry
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

enum class QuickSettingsPage {
    MAIN,
    WIFI,
    BLUETOOTH,
    THEME,
    FLASHLIGHT,
    SOUND,
    HOME
}

@Composable
internal fun QuickSettingsSubPanelHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("qs_subpanel_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Quick Settings",
                tint = winColors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
internal fun QuickSettingsSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = winColors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = winColors.textPrimary),
                cursorBrush = SolidColor(winColors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("${testTag}_clear")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
fun QuickSettingsBluetoothPanel(
    telemetry: SystemTelemetry,
    scanState: BluetoothScanState,
    onBack: () -> Unit,
    onEnableBluetoothClick: () -> Unit,
    onStartDiscovery: () -> Unit,
    onStopDiscovery: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val details: BluetoothDetails = telemetry.bluetoothDetails
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White
    var query by remember { mutableStateOf("") }

    DisposableEffect(Unit) {
        onDispose { onStopDiscovery() }
    }

    val combinedDevices = remember(details.pairedDevices, scanState.discoveredDevices, query) {
        SystemRepository.mergeBluetoothDevices(details.pairedDevices, scanState.discoveredDevices, query)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_bluetooth_panel")
    ) {
        QuickSettingsSubPanelHeader(
            title = "Bluetooth",
            onBack = onBack,
            trailing = {
                StatusBadge(
                    label = if (details.isEnabled) "On" else "Off",
                    active = details.isEnabled
                )
                if (details.isEnabled) {
                    IconButton(
                        onClick = {
                            when {
                                !details.hasScanPermission || !details.hasPermission -> onRequestPermissions()
                                scanState.isScanning -> onStopDiscovery()
                                else -> onStartDiscovery()
                            }
                        },
                        modifier = Modifier.testTag("qs_bluetooth_scan_button")
                    ) {
                        Icon(
                            imageVector = if (scanState.isScanning) Icons.Rounded.Stop else Icons.Rounded.Refresh,
                            contentDescription = if (scanState.isScanning) "Stop scanning" else "Scan nearby Bluetooth devices",
                            tint = if (scanState.isScanning) winColors.accent else winColors.textPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        )
        if (scanState.isScanning) {
            LinearProgressIndicator(
                color = winColors.accent,
                trackColor = winColors.subtleBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
        } else {
            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        }

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when {
                !details.isEnabled -> {
                    EmptyScanCard(
                        icon = Icons.Rounded.BluetoothDisabled,
                        title = "Bluetooth is turned off",
                        subtitle = "Turn on Bluetooth to see paired devices and scan nearby."
                    )
                    Button(
                        onClick = onEnableBluetoothClick,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = winColors.accent,
                            contentColor = activeContentColor
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("qs_bluetooth_turn_on_button")
                    ) {
                        Icon(Icons.Rounded.Bluetooth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Turn on Bluetooth", style = MaterialTheme.typography.labelLarge)
                    }
                }
                !details.hasPermission || !details.hasScanPermission -> {
                    PermissionPromptCard(
                        icon = Icons.Rounded.Bluetooth,
                        title = "Allow Nearby Devices",
                        body = "Grant Bluetooth permission to list paired devices and scan for nearby accessories.",
                        buttonLabel = "Allow Bluetooth",
                        onAction = onRequestPermissions,
                        testTag = "qs_bluetooth_allow_permission"
                    )
                }
                else -> {
                    QuickSettingsSearchField(
                        query = query,
                        placeholder = "Search Bluetooth devices...",
                        onQueryChange = { query = it },
                        testTag = "qs_bluetooth_search_input"
                    )
                    if (combinedDevices.isEmpty()) {
                        EmptyScanCard(
                            icon = Icons.Rounded.Bluetooth,
                            title = if (scanState.isScanning) "Searching nearby..." else "No devices found",
                            subtitle = if (query.isNotBlank()) "Try a different search keyword." else "Tap refresh above to discover nearby devices."
                        )
                    } else {
                        Text(
                            text = "Devices (${combinedDevices.size})",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textSecondary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            combinedDevices.take(6).forEach { device ->
                                BluetoothDeviceRow(device = device, onClick = onOpenBluetoothSettings)
                            }
                        }
                    }
                    if (!scanState.isScanning) {
                        OutlinedButton(
                            onClick = onStartDiscovery,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("qs_bluetooth_discover_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scan nearby devices", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        SubPanelFooterLink(
            icon = Icons.Rounded.Settings,
            label = "More Bluetooth settings",
            onClick = onOpenBluetoothSettings,
            testTag = "qs_bluetooth_more_settings"
        )
    }
}

@Composable
private fun BluetoothDeviceRow(
    device: BluetoothDeviceItem,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val cat = device.categoryLabel.lowercase(Locale.getDefault())
    val deviceIcon = when {
        cat.contains("audio") || cat.contains("headphone") || cat.contains("speaker") -> Icons.Rounded.Headphones
        cat.contains("phone") -> Icons.Rounded.PhoneAndroid
        cat.contains("computer") -> Icons.Rounded.Computer
        cat.contains("wearable") || cat.contains("watch") -> Icons.Rounded.Watch
        cat.contains("keyboard") || cat.contains("mouse") -> Icons.Rounded.Keyboard
        else -> Icons.Rounded.DevicesOther
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = deviceIcon,
            contentDescription = null,
            tint = winColors.textPrimary,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = device.name,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${device.categoryLabel} • ${if (device.isPaired) "Paired" else "Nearby"}",
                style = MaterialTheme.typography.labelSmall,
                color = if (device.isPaired) winColors.accent else winColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = winColors.textSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun QuickSettingsSoundMixerPanel(
    telemetry: SystemTelemetry,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onRingVolumeChange: (Int) -> Unit,
    onAlarmVolumeChange: (Int) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit,
    onOpenSoundSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_sound_mixer_panel")
    ) {
        QuickSettingsSubPanelHeader(
            title = "Volume mixer",
            onBack = onBack
        )
        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)

        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Ringer Mode Switcher (Normal / Vibrate / Silent)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RingerModeOption.entries.forEach { mode ->
                    val selected = telemetry.ringerMode == mode
                    val modeIcon = when (mode) {
                        RingerModeOption.NORMAL -> Icons.Rounded.NotificationsActive
                        RingerModeOption.VIBRATE -> Icons.Rounded.Vibration
                        RingerModeOption.SILENT -> Icons.Rounded.NotificationsOff
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) winColors.accent else winColors.cardSurface)
                            .border(
                                width = 1.dp,
                                color = if (selected) winColors.accent else winColors.subtleBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onRingerModeSelect(mode) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("qs_ringer_${mode.name.lowercase()}"),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = mode.label,
                            tint = if (selected) activeContentColor else winColors.textPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (selected) activeContentColor else winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            MixerSliderRow(
                label = "Media",
                value = telemetry.mediaVolume,
                maxValue = telemetry.maxMediaVolume,
                onValueChange = onMediaVolumeChange,
                testTag = "qs_mixer_media_slider",
                leading = {
                    IconButton(
                        onClick = onToggleMute,
                        modifier = Modifier.testTag("qs_mixer_media_mute")
                    ) {
                        Win11TrayVolumeIcon(
                            volume = telemetry.mediaVolume,
                            maxVolume = telemetry.maxMediaVolume,
                            isMuted = telemetry.isMuted,
                            tint = winColors.textPrimary,
                            size = 18.dp
                        )
                    }
                }
            )
            MixerSliderRow(
                label = "Ring",
                value = telemetry.ringVolume,
                maxValue = telemetry.maxRingVolume,
                onValueChange = onRingVolumeChange,
                testTag = "qs_mixer_ring_slider",
                leading = {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Ring volume",
                            tint = winColors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
            MixerSliderRow(
                label = "Alarm",
                value = telemetry.alarmVolume,
                maxValue = telemetry.maxAlarmVolume,
                onValueChange = onAlarmVolumeChange,
                testTag = "qs_mixer_alarm_slider",
                leading = {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Alarm volume",
                            tint = winColors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            )
        }

        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        SubPanelFooterLink(
            icon = Icons.Rounded.Settings,
            label = "Sound settings",
            onClick = onOpenSoundSettings,
            testTag = "qs_sound_more_settings"
        )
    }
}

@Composable
private fun MixerSliderRow(
    label: String,
    value: Int,
    maxValue: Int,
    onValueChange: (Int) -> Unit,
    testTag: String,
    leading: @Composable () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val safeMax = maxValue.coerceAtLeast(1)
    val clamped = value.coerceIn(0, safeMax)
    val pct = (clamped * 100 / safeMax).coerceIn(0, 100)

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = winColors.textPrimary
            )
            Text(
                text = "$pct%",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = winColors.textSecondary
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading()
            Slider(
                value = clamped.toFloat(),
                onValueChange = { onValueChange(it.toInt()) },
                valueRange = 0f..safeMax.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = winColors.accent,
                    activeTrackColor = winColors.accent,
                    inactiveTrackColor = winColors.border
                ),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .testTag(testTag)
            )
        }
    }
}

@Composable
internal fun PermissionPromptCard(
    icon: ImageVector,
    title: String,
    body: String,
    buttonLabel: String,
    onAction: () -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(22.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.labelSmall,
                    color = winColors.textSecondary
                )
            }
        }
        Button(
            onClick = onAction,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = winColors.accent,
                contentColor = activeContentColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag(testTag)
        ) {
            Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
internal fun EmptyScanCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val winColors = LocalWin11Colors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(10.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = winColors.textSecondary, modifier = Modifier.size(26.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = winColors.textPrimary
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = winColors.textSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
internal fun StatusBadge(
    label: String,
    active: Boolean
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) winColors.accent.copy(alpha = 0.16f) else winColors.cardSurface)
            .border(
                width = 1.dp,
                color = if (active) winColors.accent.copy(alpha = 0.45f) else winColors.subtleBorder,
                shape = RoundedCornerShape(6.dp)
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
            color = if (active) winColors.accent else winColors.textSecondary
        )
    }
}

@Composable
internal fun SubPanelFooterLink(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .background(winColors.cardSurface.copy(alpha = 0.65f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = winColors.textPrimary, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = winColors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = winColors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}
