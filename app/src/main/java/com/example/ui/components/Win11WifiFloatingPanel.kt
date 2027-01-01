package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.SystemRepository
import com.example.model.SystemTelemetry
import com.example.model.WifiNetworkItem
import com.example.model.WifiScanState
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

private const val CONNECTED_ROW_KEY = "__connected__"

@Composable
fun Win11WifiFloatingPanel(
    telemetry: SystemTelemetry,
    wifiScanState: WifiScanState,
    onBack: () -> Unit,
    onToggleWifi: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenWifiPanel: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White
    val isWifiOn = telemetry.isWifiConnected || telemetry.wifiDetails.isWifiEnabled

    var expandedKey by remember(telemetry.isWifiConnected) {
        mutableStateOf(if (telemetry.isWifiConnected) CONNECTED_ROW_KEY else null)
    }
    var showConnectedInfo by remember { mutableStateOf(false) }
    var hasAutoRequestedPermission by remember { mutableStateOf(false) }

    LaunchedEffect(wifiScanState.hasLocationPermission, wifiScanState.isLocationEnabled) {
        if (!wifiScanState.hasLocationPermission && !hasAutoRequestedPermission) {
            hasAutoRequestedPermission = true
            onRequestLocationPermission()
        } else if (wifiScanState.hasLocationPermission && wifiScanState.isLocationEnabled) {
            onStartScan()
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopScan() }
    }

    val connectedDetails = telemetry.wifiDetails
    val nearbyNetworks = remember(
        wifiScanState.networks,
        telemetry.isWifiConnected,
        connectedDetails.ssid,
        connectedDetails.bssid
    ) {
        val all = SystemRepository.dedupeAndSortWifiNetworks(wifiScanState.networks)
        when {
            telemetry.isWifiConnected -> all.filterNot { item ->
                item.isConnected ||
                    (!connectedDetails.ssid.isNullOrBlank() && item.ssid == connectedDetails.ssid) ||
                    (!connectedDetails.bssid.isNullOrBlank() && item.bssid.equals(connectedDetails.bssid, ignoreCase = true))
            }
            else -> all
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_wifi_panel")
    ) {
        // 1. Minimal Windows 11 Header: Back + Wi-Fi + Pill Switch
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 2.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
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
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = "Wi-Fi",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Normal),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Switch(
                checked = isWifiOn,
                onCheckedChange = { onToggleWifi() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = activeContentColor,
                    checkedTrackColor = winColors.accent,
                    uncheckedThumbColor = winColors.textSecondary,
                    uncheckedTrackColor = winColors.cardSurface,
                    uncheckedBorderColor = winColors.border
                ),
                modifier = Modifier
                    .scale(0.86f)
                    .testTag("qs_wifi_header_switch")
            )
        }

        if (wifiScanState.isScanning) {
            LinearProgressIndicator(
                color = winColors.accent,
                trackColor = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
        } else {
            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        }

        // 2. Slim Inline Notice Row (only when Location permission or toggle is needed)
        if (!wifiScanState.hasLocationPermission) {
            CompactWifiNoticeRow(
                icon = Icons.Rounded.Wifi,
                message = "Allow Location to scan nearby Wi-Fi",
                actionLabel = "Allow",
                onAction = onRequestLocationPermission,
                testTag = "qs_wifi_allow_location"
            )
        } else if (!wifiScanState.isLocationEnabled) {
            CompactWifiNoticeRow(
                icon = Icons.Rounded.LocationOff,
                message = "Turn on Location for nearby Wi-Fi",
                actionLabel = "Enable",
                onAction = onOpenLocationSettings,
                testTag = "qs_wifi_enable_location"
            )
        }

        // 3. Clean Scrollable Network List (Windows 11 proportions)
        if (!isWifiOn && !telemetry.isWifiConnected) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Wi-Fi is turned off",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Turn on the switch above to see networks.",
                    style = MaterialTheme.typography.labelSmall,
                    color = winColors.textSecondary
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 310.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (telemetry.isWifiConnected) {
                    val isExpanded = expandedKey == CONNECTED_ROW_KEY
                    Win11ConnectedWifiCard(
                        ssid = connectedDetails.ssid ?: "Connected Wi-Fi",
                        securityLabel = connectedDetails.securitySummary ?: "Connected, secured",
                        signalLevel = connectedDetails.signalLevel.coerceIn(1, 4),
                        linkSpeedMbps = connectedDetails.linkSpeedMbps,
                        frequencyMhz = connectedDetails.frequencyMhz,
                        ipAddress = connectedDetails.ipAddress,
                        isExpanded = isExpanded,
                        showInfo = showConnectedInfo,
                        onToggleExpand = {
                            expandedKey = if (isExpanded) null else CONNECTED_ROW_KEY
                        },
                        onToggleInfo = { showConnectedInfo = !showConnectedInfo },
                        onDisconnectClick = onOpenWifiPanel
                    )
                }

                if (nearbyNetworks.isEmpty() && !telemetry.isWifiConnected) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (wifiScanState.isScanning) "Searching for networks..." else "No nearby networks found",
                            style = MaterialTheme.typography.bodySmall,
                            color = winColors.textSecondary
                        )
                    }
                } else {
                    nearbyNetworks.take(15).forEach { network ->
                        val rowKey = "${network.ssid}_${network.bssid}"
                        val isExpanded = expandedKey == rowKey
                        key(rowKey) {
                            Win11NearbyWifiRow(
                                network = network,
                                isExpanded = isExpanded,
                                onToggleExpand = {
                                    expandedKey = if (isExpanded) null else rowKey
                                },
                                onConnectClick = onOpenWifiPanel
                            )
                        }
                    }
                }
            }
        }

        // 4. Minimal Footer: Only "More Wi-Fi settings"
        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .background(winColors.cardSurface.copy(alpha = 0.55f))
                .clickable(onClick = onOpenWifiSettings)
                .padding(horizontal = 16.dp)
                .testTag("qs_wifi_more_settings"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "More Wi-Fi settings",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Normal),
                color = winColors.textPrimary
            )
        }
    }
}

@Composable
private fun Win11ConnectedWifiCard(
    ssid: String,
    securityLabel: String,
    signalLevel: Int,
    linkSpeedMbps: Int?,
    frequencyMhz: Int?,
    ipAddress: String?,
    isExpanded: Boolean,
    showInfo: Boolean,
    onToggleExpand: () -> Unit,
    onToggleInfo: () -> Unit,
    onDisconnectClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val cardShape = RoundedCornerShape(6.dp)
    val cardBg = winColors.cardSurface.copy(alpha = 0.88f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isExpanded) cardBg else Color.Transparent)
            .border(
                width = if (isExpanded) 1.dp else 0.dp,
                color = if (isExpanded) winColors.subtleBorder else Color.Transparent,
                shape = cardShape
            )
    ) {
        // Windows 11 left vertical accent bar
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 1.dp, top = 12.dp, bottom = 12.dp)
                    .width(3.dp)
                    .height(if (showInfo) 92.dp else 72.dp)
                    .clip(CircleShape)
                    .background(winColors.accent)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggleExpand)
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 2.dp)
                    .testTag("qs_wifi_connected_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WifiLockIcon(
                    signalLevel = signalLevel,
                    isSecured = true,
                    badgeBackground = if (isExpanded) cardBg else winColors.micaSurface
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ssid,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = securityLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
                IconButton(
                    onClick = onToggleInfo,
                    modifier = Modifier.testTag("qs_wifi_info_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Network properties",
                        tint = winColors.accent,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded && showInfo,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val props = buildList {
                    linkSpeedMbps?.let { add("$it Mbps") }
                    frequencyMhz?.let {
                        add(String.format(Locale.getDefault(), "%.1f GHz", it / 1000f))
                    }
                    ipAddress?.let { add("IPv4 $it") }
                }.joinToString("  •  ")
                if (props.isNotBlank()) {
                    Text(
                        text = props,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(start = 48.dp, end = 14.dp, top = 2.dp, bottom = 4.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, end = 14.dp, top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    NeutralWin11ActionButton(
                        label = "Disconnect",
                        onClick = onDisconnectClick,
                        testTag = "qs_wifi_disconnect_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun Win11NearbyWifiRow(
    network: WifiNetworkItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onConnectClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val cardShape = RoundedCornerShape(6.dp)
    val cardBg = winColors.cardSurface.copy(alpha = 0.88f)
    val bandLabel = network.frequencyMhz?.let { if (it >= 4900) "5 GHz" else "2.4 GHz" }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (isExpanded) cardBg else Color.Transparent)
            .border(
                width = if (isExpanded) 1.dp else 0.dp,
                color = if (isExpanded) winColors.subtleBorder else Color.Transparent,
                shape = cardShape
            )
    ) {
        if (isExpanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 1.dp, top = 10.dp, bottom = 10.dp)
                    .width(3.dp)
                    .height(60.dp)
                    .clip(CircleShape)
                    .background(winColors.accent)
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WifiLockIcon(
                    signalLevel = network.signalLevel,
                    isSecured = network.isSecured,
                    badgeBackground = if (isExpanded) cardBg else winColors.micaSurface
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = network.ssid,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (isExpanded) {
                        val subtitle = buildList {
                            if (network.isSecured) add("Secured") else add("Open")
                            bandLabel?.let { add(it) }
                            add(wifiSignalWord(network.signalLevel))
                        }.joinToString(" • ")
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = winColors.textSecondary
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 48.dp, end = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    NeutralWin11ActionButton(
                        label = "Connect",
                        onClick = onConnectClick,
                        testTag = "qs_wifi_connect_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun NeutralWin11ActionButton(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(5.dp)
    // Visual button stays sleek like Windows 11 (~34.dp) while preserving 48.dp touch target
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(min = 136.dp)
                .height(34.dp)
                .clip(shape)
                .background(winColors.textPrimary.copy(alpha = 0.09f))
                .border(1.dp, winColors.border.copy(alpha = 0.65f), shape)
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = winColors.textPrimary
            )
        }
    }
}

@Composable
private fun WifiLockIcon(
    signalLevel: Int,
    isSecured: Boolean,
    badgeBackground: Color
) {
    val winColors = LocalWin11Colors.current
    val signalAlpha = when (signalLevel.coerceIn(0, 4)) {
        4 -> 1f
        3 -> 0.85f
        2 -> 0.62f
        else -> 0.42f
    }
    Box(
        modifier = Modifier.size(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Wifi,
            contentDescription = "Signal level $signalLevel",
            tint = winColors.textPrimary.copy(alpha = signalAlpha),
            modifier = Modifier.size(20.dp)
        )
        if (isSecured) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 1.dp)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(badgeBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Secured network",
                    tint = winColors.textPrimary.copy(alpha = signalAlpha.coerceAtLeast(0.6f)),
                    modifier = Modifier.size(8.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactWifiNoticeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(winColors.accent.copy(alpha = 0.08f))
            .padding(start = 14.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = winColors.accent,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.labelSmall,
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        TextButton(
            onClick = onAction,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag(testTag)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = winColors.accent
            )
        }
    }
    HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
}

private fun wifiSignalWord(level: Int): String = when (level.coerceIn(0, 4)) {
    4 -> "Excellent"
    3 -> "Good"
    2 -> "Fair"
    1 -> "Weak"
    else -> "Very weak"
}
