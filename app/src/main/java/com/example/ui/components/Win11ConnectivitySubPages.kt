package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.SettingsEnvironmentInfo
import com.example.model.SystemTelemetry
import com.example.model.Win11SettingsSubPage
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

@Composable
fun Win11ConnectivitySubPages(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    telemetry: SystemTelemetry,
    environmentInfo: SettingsEnvironmentInfo,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenInputKeyboardSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onToggleWifiOrPanel: () -> Unit,
    onOpenWifiSettings: () -> Unit,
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
            Win11SettingsSubPage.NET_WIFI -> WifiSubPage(telemetry, onToggleWifiOrPanel, onOpenWifiSettings)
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
    onToggleWifiOrPanel: () -> Unit,
    onOpenWifiSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val wifi = telemetry.wifiDetails
    val freqLabel = when {
        wifi.frequencyMhz == null -> "Unknown"
        wifi.frequencyMhz >= 5925 -> "6 GHz (${wifi.frequencyMhz} MHz)"
        wifi.frequencyMhz >= 4900 -> "5 GHz (${wifi.frequencyMhz} MHz)"
        else -> "2.4 GHz (${wifi.frequencyMhz} MHz)"
    }
    Win11SubPageCard(testTag = "net_wifi_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = wifi.ssid ?: if (wifi.isConnected) "Wi-Fi Connected" else "Wi-Fi",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = when {
                        wifi.isConnected -> "Connected, secured network"
                        wifi.isWifiEnabled -> "Enabled, not connected"
                        else -> "Wi-Fi radio is turned off"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = when {
                    wifi.isConnected -> "Connected"
                    wifi.isWifiEnabled -> "On"
                    else -> "Off"
                },
                isActive = wifi.isConnected || wifi.isWifiEnabled
            )
        }
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Wifi,
            label = "Signal strength",
            value = if (wifi.isConnected) "${wifi.signalLevel}/4 bars" else "—"
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Speed,
            label = "Link speed",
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
        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onToggleWifiOrPanel,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("net_wifi_toggle_button")
            ) {
                Text("Toggle / Wi-Fi Panel")
            }
            OutlinedButton(
                onClick = onOpenWifiSettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("net_wifi_system_button")
            ) {
                Text("Wi-Fi Settings")
            }
        }
    }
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
