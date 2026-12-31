package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Power
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RingerModeOption
import com.example.model.SystemTelemetry
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

@Composable
fun Win11SoundFlyout(
    telemetry: SystemTelemetry,
    onDismiss: () -> Unit,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onRingVolumeChange: (Int) -> Unit,
    onAlarmVolumeChange: (Int) -> Unit,
    onRingerModeSelect: (RingerModeOption) -> Unit,
    onOpenSoundSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(12.dp)

    Surface(
        modifier = modifier
            .widthIn(max = 376.dp)
            .fillMaxWidth()
            .shadow(24.dp, shape)
            .border(1.dp, winColors.border, shape)
            .testTag("win11_sound_flyout"),
        shape = shape,
        color = winColors.micaSurface
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            QuickSettingsSoundMixerPanel(
                telemetry = telemetry,
                onBack = onDismiss,
                onToggleMute = onToggleMute,
                onMediaVolumeChange = onMediaVolumeChange,
                onRingVolumeChange = onRingVolumeChange,
                onAlarmVolumeChange = onAlarmVolumeChange,
                onRingerModeSelect = onRingerModeSelect,
                onOpenSoundSettings = onOpenSoundSettings
            )
        }
    }
}

@Composable
fun Win11BatteryFlyout(
    telemetry: SystemTelemetry,
    onDismiss: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenQuickSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(12.dp)
    val percent = telemetry.batteryPercent.coerceIn(0, 100)
    val isLow = percent <= 20 && !telemetry.isCharging
    val animatedFraction by animateFloatAsState(
        targetValue = percent / 100f,
        label = "battery_bar_fraction"
    )
    val statusColor = when {
        telemetry.isCharging -> Color(0xFF34D399)
        isLow -> Color(0xFFF59E0B)
        else -> winColors.accent
    }
    val statusText = when {
        telemetry.isCharging && telemetry.batteryPlugSource != null -> "Charging (${telemetry.batteryPlugSource})"
        telemetry.isCharging -> "Charging"
        percent >= 100 -> "Fully charged"
        isLow -> "Low battery"
        else -> "On battery"
    }
    val heroIcon = when {
        telemetry.isCharging -> Icons.Rounded.BatteryChargingFull
        isLow -> Icons.Rounded.BatteryAlert
        else -> Icons.Rounded.BatteryFull
    }

    val detailRows = buildList {
        telemetry.batteryPlugSource?.let {
            add(Triple(Icons.Rounded.Power, "Power source", it))
        }
        telemetry.batteryHealth?.let {
            add(Triple(Icons.Rounded.HealthAndSafety, "Battery health", it))
        }
        telemetry.batteryTemperatureC?.let { temp ->
            add(
                Triple(
                    Icons.Rounded.DeviceThermostat,
                    "Temperature",
                    String.format(Locale.US, "%.1f °C", temp)
                )
            )
        }
        telemetry.batteryVoltageMv?.let { mv ->
            add(Triple(Icons.Rounded.Bolt, "Voltage", "$mv mV"))
        }
    }

    Surface(
        modifier = modifier
            .widthIn(max = 376.dp)
            .fillMaxWidth()
            .shadow(24.dp, shape)
            .border(1.dp, winColors.border, shape)
            .testTag("win11_battery_flyout"),
        shape = shape,
        color = winColors.micaSurface
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            QuickSettingsSubPanelHeader(
                title = "Battery",
                onBack = onDismiss
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Battery Percentage & Progress Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(winColors.cardSurface)
                        .border(1.dp, winColors.subtleBorder, RoundedCornerShape(10.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusColor.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = heroIcon,
                                    contentDescription = statusText,
                                    tint = statusColor,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "$percent%",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = winColors.textPrimary,
                                    modifier = Modifier.testTag("battery_flyout_percent")
                                )
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = statusColor
                                )
                            }
                        }
                    }

                    // Fluent horizontal charge bar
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
                                .fillMaxWidth(fraction = animatedFraction.coerceIn(0.02f, 1f))
                                .clip(RoundedCornerShape(4.dp))
                                .background(statusColor)
                        )
                    }
                }

                // Real Android BatteryManager diagnostics (only shown when reported)
                if (detailRows.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(winColors.cardSurface)
                            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(10.dp))
                    ) {
                        detailRows.forEachIndexed { index, (icon, label, value) ->
                            BatteryDetailRow(icon = icon, label = label, value = value)
                            if (index < detailRows.lastIndex) {
                                HorizontalDivider(
                                    color = winColors.subtleBorder,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }

                // Action Row: Android Battery Settings & Quick Settings shortcut
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenBatterySettings,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = winColors.textPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("battery_flyout_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Battery settings",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenQuickSettings,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = winColors.textPrimary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("battery_flyout_quick_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Open Quick Settings",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BatteryDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = winColors.textSecondary
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum"
            ),
            color = winColors.textPrimary
        )
    }
}
