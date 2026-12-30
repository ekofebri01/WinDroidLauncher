package com.example.ui.components

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Sos
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.HomeLauncherStatus
import com.example.model.InstalledApp
import com.example.model.SystemTelemetry
import com.example.model.WallpaperOption
import com.example.ui.theme.LocalWin11Colors
import kotlin.math.roundToInt

@Composable
fun QuickSettingsThemePanel(
    isDarkTheme: Boolean,
    selectedWallpaper: WallpaperOption,
    onSetDarkTheme: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onOpenPersonalize: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_theme_panel")
    ) {
        QuickSettingsSubPanelHeader(
            title = "Theme & Wallpaper",
            onBack = onBack
        )
        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Appearance mode",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = winColors.textSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeChoiceChip(
                    label = "Light",
                    icon = Icons.Rounded.LightMode,
                    selected = !isDarkTheme,
                    activeContentColor = activeContentColor,
                    onClick = { onSetDarkTheme(false) },
                    testTag = "qs_theme_light",
                    modifier = Modifier.weight(1f)
                )
                ModeChoiceChip(
                    label = "Dark",
                    icon = Icons.Rounded.DarkMode,
                    selected = isDarkTheme,
                    activeContentColor = activeContentColor,
                    onClick = { onSetDarkTheme(true) },
                    testTag = "qs_theme_dark",
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "Quick wallpaper",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = winColors.textSecondary
            )
            val builtIn = listOf(
                Triple(WallpaperOption.BLOOM_DARK, "Bloom Dark", R.drawable.img_win11_bloom_dark),
                Triple(WallpaperOption.BLOOM_LIGHT, "Bloom Light", R.drawable.img_win11_bloom_light),
                Triple(WallpaperOption.CAPTURED_FLOW, "Flow", R.drawable.img_win11_captured_flow)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                builtIn.forEach { (option, label, resId) ->
                    val isSelected = selectedWallpaper == option
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) winColors.accent else winColors.subtleBorder,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectWallpaper(option) }
                            .testTag("qs_wallpaper_${option.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        )
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) winColors.accent else winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 5.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        SubPanelFooterLink(
            icon = Icons.Rounded.Palette,
            label = "More personalization settings",
            onClick = onOpenPersonalize,
            testTag = "qs_theme_more_settings"
        )
    }
}

@Composable
private fun ModeChoiceChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    activeContentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) winColors.accent else winColors.cardSurface)
            .border(
                width = 1.dp,
                color = if (selected) winColors.accent else winColors.subtleBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) activeContentColor else winColors.textPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) activeContentColor else winColors.textPrimary
        )
    }
}

@Composable
fun QuickSettingsFlashlightPanel(
    telemetry: SystemTelemetry,
    onToggleFlashlight: () -> Unit,
    onSetTorchStrength: (Int) -> Unit,
    onToggleSos: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_flashlight_panel")
    ) {
        QuickSettingsSubPanelHeader(
            title = "Flashlight",
            onBack = onBack,
            trailing = {
                StatusBadge(
                    label = when {
                        !telemetry.hasTorch -> "No flash"
                        telemetry.isTorchSosActive -> "SOS"
                        telemetry.isFlashlightOn -> "On"
                        else -> "Off"
                    },
                    active = telemetry.isFlashlightOn || telemetry.isTorchSosActive
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        )
        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!telemetry.hasTorch) {
                EmptyScanCard(
                    icon = Icons.Rounded.FlashlightOff,
                    title = "Camera flash unavailable",
                    subtitle = "This device does not expose a flashlight LED."
                )
            } else {
                Button(
                    onClick = onToggleFlashlight,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (telemetry.isFlashlightOn) winColors.accent else winColors.cardSurface,
                        contentColor = if (telemetry.isFlashlightOn) activeContentColor else winColors.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("qs_flashlight_power_button")
                ) {
                    Icon(
                        imageVector = if (telemetry.isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (telemetry.isFlashlightOn) "Turn off Flashlight" else "Turn on Flashlight",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (telemetry.torchMaxStrength > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Torch brightness",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                                color = winColors.textPrimary
                            )
                            Text(
                                text = "Level ${telemetry.torchStrength} / ${telemetry.torchMaxStrength}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = winColors.textSecondary
                            )
                        }
                        Slider(
                            value = telemetry.torchStrength.toFloat(),
                            onValueChange = { onSetTorchStrength(it.roundToInt()) },
                            valueRange = 1f..telemetry.torchMaxStrength.toFloat(),
                            steps = (telemetry.torchMaxStrength - 2).coerceAtLeast(0),
                            colors = SliderDefaults.colors(
                                thumbColor = winColors.accent,
                                activeTrackColor = winColors.accent,
                                inactiveTrackColor = winColors.border
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qs_flashlight_strength_slider")
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleSos,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (telemetry.isTorchSosActive) Color(0xFFDC2626).copy(alpha = 0.16f) else Color.Transparent,
                        contentColor = if (telemetry.isTorchSosActive) Color(0xFFEF4444) else winColors.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("qs_flashlight_sos_button")
                ) {
                    Icon(Icons.Rounded.Sos, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (telemetry.isTorchSosActive) "Stop SOS Beacon" else "Start SOS Beacon",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun QuickSettingsHomePanel(
    homeStatus: HomeLauncherStatus,
    safeHomeGuardEnabled: Boolean,
    onToggleSafeHomeGuard: (Boolean) -> Unit,
    onRequestSetDefault: () -> Unit,
    onSwitchLauncher: (InstalledApp) -> Unit,
    onOpenHomeSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val activeContentColor = if (winColors.isDark) Color(0xFF001C32) else Color.White

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("qs_home_panel")
    ) {
        QuickSettingsSubPanelHeader(
            title = "Default Home",
            onBack = onBack,
            trailing = {
                StatusBadge(
                    label = if (homeStatus.isDefaultHome) "Active" else "Not default",
                    active = homeStatus.isDefaultHome
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        )
        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Current Default Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(winColors.cardSurface)
                    .border(
                        width = 1.dp,
                        color = if (homeStatus.isDefaultHome) winColors.accent.copy(alpha = 0.45f) else winColors.subtleBorder,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (homeStatus.isDefaultHome) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                    contentDescription = null,
                    tint = if (homeStatus.isDefaultHome) winColors.accent else winColors.textPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Current default",
                        style = MaterialTheme.typography.labelSmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        text = homeStatus.currentDefaultHomeLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!homeStatus.isDefaultHome) {
                Button(
                    onClick = onRequestSetDefault,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = winColors.accent,
                        contentColor = activeContentColor
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("qs_home_set_default_button")
                ) {
                    Text("Set Win11 as Default Home", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Safe Home Guard Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(winColors.cardSurface)
                    .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                    .clickable { onToggleSafeHomeGuard(!safeHomeGuardEnabled) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("qs_home_safe_guard_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = winColors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Safe Home Guard",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = "Show chooser before switching Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = winColors.textSecondary
                    )
                }
                Switch(
                    checked = safeHomeGuardEnabled,
                    onCheckedChange = onToggleSafeHomeGuard
                )
            }

            if (homeStatus.otherHomeLaunchers.isNotEmpty()) {
                Text(
                    text = "Other launchers (${homeStatus.otherHomeLaunchers.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textSecondary
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    homeStatus.otherHomeLaunchers.take(4).forEach { launcher ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(winColors.cardSurface)
                                .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                                .clickable { onSwitchLauncher(launcher) }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppIconImage(app = launcher, size = 26.dp)
                            Text(
                                text = launcher.label,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = winColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Switch",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = winColors.accent
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
        SubPanelFooterLink(
            icon = Icons.Rounded.Settings,
            label = "System Home app settings",
            onClick = onOpenHomeSettings,
            testTag = "qs_home_more_settings"
        )
    }
}
