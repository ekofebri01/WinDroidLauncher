package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SystemRepository
import com.example.model.SettingsEnvironmentInfo
import com.example.model.SystemTelemetry
import com.example.model.WifiScanState
import com.example.model.Win11SettingsSubPage
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

@Composable
fun Win11ConnectivitySubPages(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    telemetry: SystemTelemetry,
    environmentInfo: SettingsEnvironmentInfo,
    wifiScanState: WifiScanState = WifiScanState(),
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenInputKeyboardSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onToggleWifiOrPanel: () -> Unit,
    onOpenWifiPanel: () -> Unit = {},
    onOpenWifiSettings: () -> Unit,
    onStartWifiScan: () -> Unit = {},
    onStopWifiScan: () -> Unit = {},
    onRequestLocationPermission: () -> Unit = {},
    onOpenLocationSettings: () -> Unit = {},
    onOpenCellularNetworkSettings: () -> Unit,
    onOpenAirplaneModeSettings: () -> Unit,
    onOpenHotspotTetheringSettings: () -> Unit,
    onOpenVpnSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBluetoothCategory = subPage == Win11SettingsSubPage.BT_DEVICES ||
        subPage == Win11SettingsSubPage.BT_DISPLAYS ||
        subPage == Win11SettingsSubPage.BT_INPUT ||
        subPage == Win11SettingsSubPage.BT_HARDWARE

    val categoryTitle = if (isBluetoothCategory) "Bluetooth & devices" else "Network & internet"
    val categoryTag = if (isBluetoothCategory) "bt_breadcrumb_category" else "net_breadcrumb_category"
    val pageTitle = when (subPage) {
        Win11SettingsSubPage.BT_DEVICES -> "Bluetooth"
        Win11SettingsSubPage.BT_DISPLAYS -> "Displays & wireless screens"
        Win11SettingsSubPage.BT_INPUT -> "Typing & input devices"
        Win11SettingsSubPage.BT_HARDWARE -> "Device hardware"
        Win11SettingsSubPage.NET_WIFI -> "Wi-Fi"
        Win11SettingsSubPage.NET_CELLULAR -> "Cellular & mobile network"
        Win11SettingsSubPage.NET_AIRPLANE -> "Airplane mode"
        Win11SettingsSubPage.NET_HOTSPOT -> "Mobile hotspot & tethering"
        Win11SettingsSubPage.NET_VPN -> "VPN"
        else -> ""
    }

    Win11ScrollableSubPageScaffold(
        categoryTitle = categoryTitle,
        pageTitle = pageTitle,
        subPageKey = subPage,
        isWide = isWide,
        onToggleDrawer = onToggleDrawer,
        onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
        categoryBreadcrumbTag = categoryTag,
        rootTag = "settings_connectivity_subpage",
        modifier = modifier
    ) {
        when (subPage) {
            Win11SettingsSubPage.BT_DEVICES -> BluetoothSubPage(telemetry, onOpenBluetoothSettings)
            Win11SettingsSubPage.BT_DISPLAYS -> WirelessDisplaysSubPage(telemetry, onOpenCastSettings, onNavigateSubPage)
            Win11SettingsSubPage.BT_INPUT -> InputDevicesSubPage(environmentInfo, onOpenInputKeyboardSettings)
            Win11SettingsSubPage.BT_HARDWARE -> HardwareOverviewSubPage(telemetry, onOpenSystemSettings)
            Win11SettingsSubPage.NET_WIFI -> WifiSubPage(
                telemetry = telemetry,
                wifiScanState = wifiScanState,
                onToggleWifiOrPanel = onToggleWifiOrPanel,
                onOpenWifiPanel = onOpenWifiPanel,
                onOpenWifiSettings = onOpenWifiSettings,
                onStartWifiScan = onStartWifiScan,
                onStopWifiScan = onStopWifiScan,
                onRequestLocationPermission = onRequestLocationPermission,
                onOpenLocationSettings = onOpenLocationSettings
            )
            Win11SettingsSubPage.NET_CELLULAR -> CellularSubPage(telemetry, onOpenCellularNetworkSettings)
            Win11SettingsSubPage.NET_AIRPLANE -> AirplaneModeSubPage(environmentInfo, onOpenAirplaneModeSettings)
            Win11SettingsSubPage.NET_HOTSPOT -> HotspotSubPage(onOpenHotspotTetheringSettings)
            Win11SettingsSubPage.NET_VPN -> VpnSubPage(onOpenVpnSettings)
            else -> Unit
        }
    }
}

@Composable
private fun BluetoothSubPage(
    telemetry: SystemTelemetry,
    onOpenBluetoothSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val bt = telemetry.bluetoothDetails
    Win11SubPageCard(testTag = "bt_status_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Bluetooth radio",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = when {
                        !bt.hasAdapter -> "No Bluetooth hardware adapter detected"
                        bt.isEnabled -> "Enabled • ${bt.pairedDevices.size} paired devices"
                        else -> "Currently turned off"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = when {
                    !bt.hasAdapter -> "Unavailable"
                    bt.isEnabled -> "On"
                    else -> "Off"
                },
                isActive = bt.hasAdapter && bt.isEnabled
            )
        }
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Bluetooth,
            label = "Nearby devices permission",
            value = if (bt.hasPermission) "Granted" else "Requires Android permission"
        )
        Button(
            onClick = onOpenBluetoothSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("bt_open_system_button")
        ) {
            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Pair or Manage in Android Bluetooth")
        }
    }

    Win11SubPageCard(testTag = "bt_paired_devices_card") {
        Text(
            text = "Paired devices",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        if (!bt.hasPermission) {
            Text(
                text = "Grant Nearby devices permission from Quick Settings or Android Settings to list bonded peripherals.",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        } else if (bt.pairedDevices.isEmpty()) {
            Text(
                text = "No paired Bluetooth devices found.",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        } else {
            bt.pairedDevices.forEach { dev ->
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Devices,
                    label = dev.name,
                    value = dev.categoryLabel
                )
            }
        }
    }
}

@Composable
private fun WirelessDisplaysSubPage(
    telemetry: SystemTelemetry,
    onOpenCastSettings: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "bt_displays_card") {
        Text(
            text = "Wireless & external displays",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Devices,
            label = "Connected displays",
            value = "${telemetry.connectedDisplaysCount} active"
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Speed,
            label = "Primary resolution & rate",
            value = "${telemetry.screenWidthPx} × ${telemetry.screenHeightPx} (${telemetry.refreshRateHz} Hz)"
        )
        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenCastSettings,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("bt_displays_cast_button")
            ) {
                Icon(Icons.Rounded.Cast, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cast Display")
            }
            OutlinedButton(
                onClick = { onNavigateSubPage(Win11SettingsSubPage.DISPLAY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bt_displays_open_display_button")
            ) {
                Text("System > Display")
            }
        }
    }
}

@Composable
private fun InputDevicesSubPage(
    environmentInfo: SettingsEnvironmentInfo,
    onOpenInputKeyboardSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "bt_input_card") {
        Text(
            text = "Keyboards & input methods",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        if (environmentInfo.enabledInputMethods.isEmpty()) {
            Text(
                text = "Default Android keyboard active",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        } else {
            environmentInfo.enabledInputMethods.forEach { imeName ->
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Keyboard,
                    label = "Enabled IME",
                    value = imeName
                )
            }
        }
        Win11SubPageDivider()
        Button(
            onClick = onOpenInputKeyboardSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("bt_input_system_button")
        ) {
            Icon(Icons.Rounded.Keyboard, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Manage On-Screen & Physical Keyboards")
        }
    }
}

@Composable
private fun HardwareOverviewSubPage(
    telemetry: SystemTelemetry,
    onOpenSystemSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "bt_hardware_card") {
        Text(
            text = "Hardware & peripheral capabilities",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Win11SubPageInfoRow(icon = Icons.Rounded.Computer, label = "Device model", value = telemetry.deviceModel)
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Memory,
            label = "Memory (RAM)",
            value = "${telemetry.availableRamMb} MB free / ${telemetry.totalRamMb} MB"
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Storage,
            label = "Internal storage",
            value = String.format(
                Locale.getDefault(),
                "%.1f / %.0f GB",
                telemetry.usedStorageGb,
                telemetry.totalStorageGb
            )
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.FlashlightOn,
            label = "Camera torch",
            value = if (telemetry.hasTorch) "Available (${telemetry.torchMaxStrength} levels)" else "Unavailable"
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenSystemSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("bt_hardware_system_button")
        ) {
            Text("Open Android Hardware Settings")
        }
    }
}

@Composable
private fun WifiSubPage(
    telemetry: SystemTelemetry,
    wifiScanState: WifiScanState,
    onToggleWifiOrPanel: () -> Unit,
    onOpenWifiPanel: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onStartWifiScan: () -> Unit,
    onStopWifiScan: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val wifi = telemetry.wifiDetails
    val isWifiOn = telemetry.isWifiConnected || wifi.isWifiEnabled
    val freqLabel = when {
        wifi.frequencyMhz == null -> "Unknown"
        wifi.frequencyMhz >= 5925 -> "6 GHz (${wifi.frequencyMhz} MHz)"
        wifi.frequencyMhz >= 4900 -> "5 GHz (${wifi.frequencyMhz} MHz)"
        else -> "2.4 GHz (${wifi.frequencyMhz} MHz)"
    }

    var availableExpanded by remember { mutableStateOf(true) }
    var hardwareExpanded by remember { mutableStateOf(true) }

    LaunchedEffect(availableExpanded, wifiScanState.hasLocationPermission, wifiScanState.isLocationEnabled, isWifiOn) {
        if (availableExpanded && isWifiOn && wifiScanState.hasLocationPermission && wifiScanState.isLocationEnabled) {
            onStartWifiScan()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopWifiScan() }
    }

    val nearbyNetworks = remember(wifiScanState.networks, wifi.isConnected, wifi.ssid, wifi.bssid) {
        val all = SystemRepository.dedupeAndSortWifiNetworks(wifiScanState.networks)
        if (wifi.isConnected) {
            all.filterNot { item ->
                item.isConnected ||
                    (!wifi.ssid.isNullOrBlank() && item.ssid == wifi.ssid) ||
                    (!wifi.bssid.isNullOrBlank() && item.bssid.equals(wifi.bssid, ignoreCase = true))
            }
        } else all
    }

    // 1. Primary Windows 11 Wi-Fi Master Toggle & Active Network Card
    Win11SubPageCard(testTag = "net_wifi_card") {
        Win11SubPageToggleRow(
            icon = if (isWifiOn) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
            title = "Wi-Fi",
            subtitle = when {
                wifi.isConnected && !wifi.ssid.isNullOrBlank() -> "Connected to ${wifi.ssid}"
                wifi.isConnected -> "Connected, secured network"
                isWifiOn -> "On, not connected"
                else -> "Wi-Fi radio is turned off"
            },
            checked = isWifiOn,
            onCheckedChange = { onToggleWifiOrPanel() },
            testTag = "net_wifi_master_switch"
        )

        if (wifi.isConnected) {
            val activeStripShape = RoundedCornerShape(8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(activeStripShape)
                    .background(winColors.explorerNavActive.copy(alpha = 0.55f))
                    .border(1.dp, winColors.accent.copy(alpha = 0.35f), activeStripShape)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("net_wifi_connected_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Wifi,
                    contentDescription = null,
                    tint = winColors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = wifi.ssid ?: "Connected Wi-Fi",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val summaryLine = buildList {
                        add(wifi.securitySummary ?: "Connected, secured")
                        wifi.linkSpeedMbps?.let { add("$it Mbps") }
                    }.joinToString("  •  ")
                    Text(
                        text = summaryLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Win11StatusBadge(text = "Connected", isActive = true)
            }
        }

        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenWifiPanel,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("net_wifi_toggle_button")
            ) {
                Text(if (wifi.isConnected) "Switch / Disconnect" else "Connect Wi-Fi")
            }
            OutlinedButton(
                onClick = onOpenWifiSettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("net_wifi_system_button")
            ) {
                Text("System Wi-Fi")
            }
        }
    }

    // 2. Show available networks (Windows 11 expandable network list)
    Win11SubPageCard(testTag = "net_wifi_available_networks_card") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { availableExpanded = !availableExpanded }
                .testTag("net_wifi_available_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = null,
                tint = winColors.accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Show available networks",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
                Text(
                    text = when {
                        !isWifiOn -> "Turn on Wi-Fi to scan nearby access points"
                        wifiScanState.isScanning -> "Scanning nearby networks..."
                        nearbyNetworks.isNotEmpty() -> "${nearbyNetworks.size} nearby network(s) found"
                        else -> "Tap refresh to scan nearby networks"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            if (isWifiOn && wifiScanState.hasLocationPermission && wifiScanState.isLocationEnabled) {
                IconButton(
                    onClick = onStartWifiScan,
                    modifier = Modifier.testTag("net_wifi_scan_refresh")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh nearby Wi-Fi",
                        tint = winColors.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Icon(
                imageVector = if (availableExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (availableExpanded) "Collapse available networks" else "Expand available networks",
                tint = winColors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = availableExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (wifiScanState.isScanning) {
                    LinearProgressIndicator(
                        color = winColors.accent,
                        trackColor = Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                    )
                } else {
                    Win11SubPageDivider()
                }

                if (!wifiScanState.hasLocationPermission) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(winColors.explorerNavActive.copy(alpha = 0.45f))
                            .clickable(onClick = onRequestLocationPermission)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("net_wifi_allow_location"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Wifi, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Allow Location permission to list nearby Wi-Fi networks",
                            style = MaterialTheme.typography.bodySmall,
                            color = winColors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Win11StatusBadge(text = "Allow", isActive = true)
                    }
                } else if (!wifiScanState.isLocationEnabled) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(winColors.explorerNavActive.copy(alpha = 0.45f))
                            .clickable(onClick = onOpenLocationSettings)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("net_wifi_enable_location"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.LocationOff, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Turn on Android Location for nearby Wi-Fi scan",
                            style = MaterialTheme.typography.bodySmall,
                            color = winColors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Win11StatusBadge(text = "Enable", isActive = true)
                    }
                } else if (!isWifiOn) {
                    Text(
                        text = "Wi-Fi is currently turned off.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else if (nearbyNetworks.isEmpty()) {
                    Text(
                        text = if (wifiScanState.isScanning) "Searching for nearby Wi-Fi networks..." else "No other nearby Wi-Fi networks detected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    nearbyNetworks.take(15).forEach { net ->
                        val bandTag = net.frequencyMhz?.let { if (it >= 4900) "5 GHz" else "2.4 GHz" }
                        val meta = buildList {
                            add(if (net.isSecured) "Secured" else "Open")
                            bandTag?.let { add(it) }
                            add("${net.signalLevel}/4 bars")
                        }.joinToString(" • ")

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(winColors.micaSurface.copy(alpha = 0.55f))
                                .clickable(onClick = onOpenWifiPanel)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                .testTag("net_wifi_nearby_${net.ssid}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                tint = winColors.textPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = net.ssid,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp
                                    ),
                                    color = winColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = meta,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = winColors.textSecondary,
                                    maxLines = 1
                                )
                            }
                            if (net.isSecured) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Secured",
                                    tint = winColors.textSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = "Connect",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = winColors.accent
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. Hardware & Connection Properties Card
    Win11SubPageCard(testTag = "net_wifi_hardware_card") {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { hardwareExpanded = !hardwareExpanded }
                .testTag("net_wifi_hardware_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Router,
                contentDescription = null,
                tint = winColors.accent,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (wifi.isConnected && !wifi.ssid.isNullOrBlank()) {
                        "${wifi.ssid} & hardware properties"
                    } else {
                        "Hardware properties"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "IPv4 address, DNS servers, band, link speed, and adapter info",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Icon(
                imageVector = if (hardwareExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (hardwareExpanded) "Collapse properties" else "Expand properties",
                tint = winColors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(visible = hardwareExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Win11SubPageDivider()
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Wifi,
                    label = "Signal strength",
                    value = if (wifi.isConnected) "${wifi.signalLevel}/4 bars" else "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Lock,
                    label = "Security type",
                    value = wifi.securitySummary
                        ?.removePrefix("Connected, ")
                        ?.replaceFirstChar { it.uppercase() }
                        ?: if (wifi.isConnected) "Secured" else "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Memory,
                    label = "Protocol",
                    value = wifi.wifiStandardLabel ?: "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Speed,
                    label = "Link speed (Receive/Transmit)",
                    value = wifi.linkSpeedMbps?.let { "$it Mbps" } ?: "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Router,
                    label = "Network band",
                    value = if (wifi.isConnected) freqLabel else "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Info,
                    label = "IPv4 address",
                    value = wifi.ipAddress ?: "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Router,
                    label = "IPv4 default gateway",
                    value = wifi.gatewayAddress ?: "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Info,
                    label = "IPv4 DNS servers",
                    value = wifi.dnsServersLabel ?: "—"
                )
                Win11SubPageInfoRow(
                    icon = Icons.Rounded.Memory,
                    label = "Access point BSSID",
                    value = wifi.bssid ?: "—"
                )
            }
        }
    }

    // 4. Known Networks & Android System Shortcuts
    Win11SubPageActionRow(
        icon = Icons.Rounded.Wifi,
        title = "Manage known networks",
        subtitle = "Edit saved Wi-Fi passwords, auto-join, and forgotten networks in Android",
        onClick = onOpenWifiSettings,
        testTag = "net_wifi_known_networks_row"
    )
    Win11SubPageActionRow(
        icon = Icons.AutoMirrored.Rounded.OpenInNew,
        title = "Open Android Wi-Fi quick switcher",
        subtitle = "Switch network or disconnect via the native Android connectivity sheet",
        onClick = onOpenWifiPanel,
        testTag = "net_wifi_panel_shortcut_row"
    )
}

@Composable
private fun CellularSubPage(
    telemetry: SystemTelemetry,
    onOpenCellularNetworkSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "net_cellular_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mobile data & SIM",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = if (telemetry.isCellularConnected) "Cellular transport active" else telemetry.networkLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = if (telemetry.isCellularConnected) "Active" else "Standby",
                isActive = telemetry.isCellularConnected
            )
        }
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.SignalCellularAlt,
            label = "Active network route",
            value = telemetry.networkLabel
        )
        Button(
            onClick = onOpenCellularNetworkSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("net_cellular_system_button")
        ) {
            Text("SIM, Data & Roaming Settings")
        }
    }
}

@Composable
private fun AirplaneModeSubPage(
    environmentInfo: SettingsEnvironmentInfo,
    onOpenAirplaneModeSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "net_airplane_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Airplane mode",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Stops all cellular, Wi-Fi, and Bluetooth wireless radios",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = if (environmentInfo.isAirplaneModeOn) "On" else "Off",
                isActive = environmentInfo.isAirplaneModeOn
            )
        }
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.AirplanemodeActive,
            label = "Current radio state",
            value = if (environmentInfo.isAirplaneModeOn) "Airplane mode enabled" else "Radios normal"
        )
        Button(
            onClick = onOpenAirplaneModeSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("net_airplane_system_button")
        ) {
            Text("Open Android Airplane Mode")
        }
    }
}

@Composable
private fun HotspotSubPage(
    onOpenHotspotTetheringSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "net_hotspot_card") {
        Text(
            text = "Mobile hotspot & tethering",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Text(
            text = "Share your cellular or Wi-Fi internet connection over Wi-Fi hotspot, USB, or Bluetooth tethering.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenHotspotTetheringSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("net_hotspot_system_button")
        ) {
            Icon(Icons.Rounded.WifiTethering, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Configure Hotspot & Tethering")
        }
    }
}

@Composable
private fun VpnSubPage(
    onOpenVpnSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "net_vpn_card") {
        Text(
            text = "Virtual Private Network (VPN)",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Text(
            text = "Connect, add, or inspect active VPN profiles managed by Android.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenVpnSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("net_vpn_system_button")
        ) {
            Icon(Icons.Rounded.VpnKey, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Manage VPN Profiles")
        }
    }
}
