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
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.HdrOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopIconSize
import com.example.model.DisplayOrientationMode
import com.example.model.LauncherPreferences
import com.example.model.SystemTelemetry
import com.example.model.Win11SettingsSubPage
import com.example.ui.theme.LocalWin11Colors
import kotlin.math.roundToInt

@Composable
fun Win11DisplaySettingsSubPage(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onSetNightLightWarmth: (Float) -> Unit,
    onSetDesktopIconSize: (DesktopIconSize) -> Unit,
    onSetDisplayOrientation: (DisplayOrientationMode) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetHideNavBar: (Boolean) -> Unit,
    onOpenWriteSettingsPermission: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenBatteryOptimizationSettings: () -> Unit,
    onOpenAllAppsSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val scrollState = rememberScrollState()

    LaunchedEffect(subPage) {
        scrollState.scrollTo(0)
    }

    Column(
        modifier = modifier
            .padding(horizontal = if (isWide) 20.dp else 14.dp)
            .testTag("settings_display_subpage")
    ) {
        // Breadcrumb heading: System > Display (> Advanced display / Graphics)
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
                    .testTag("display_breadcrumb_system")
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = winColors.textSecondary,
                modifier = Modifier.size(20.dp)
            )
            if (subPage == Win11SettingsSubPage.DISPLAY) {
                Text(
                    text = "Display",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = if (isWide) 22.sp else 18.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("display_breadcrumb_current")
                )
            } else {
                Text(
                    text = "Display",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = if (isWide) 20.sp else 16.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = winColors.textSecondary,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onNavigateSubPage(Win11SettingsSubPage.DISPLAY) }
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                        .testTag("display_breadcrumb_display")
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (subPage == Win11SettingsSubPage.ADVANCED_DISPLAY) "Advanced display" else "Graphics",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = if (isWide) 20.sp else 16.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("display_breadcrumb_current")
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when (subPage) {
                Win11SettingsSubPage.DISPLAY -> DisplayMainSubPageContent(
                    isWide = isWide,
                    preferences = preferences,
                    telemetry = telemetry,
                    onBrightnessChange = onBrightnessChange,
                    onSetNightLightEnabled = onSetNightLightEnabled,
                    onSetNightLightWarmth = onSetNightLightWarmth,
                    onSetDesktopIconSize = onSetDesktopIconSize,
                    onSetDisplayOrientation = onSetDisplayOrientation,
                    onSetHideStatusBar = onSetHideStatusBar,
                    onSetHideNavBar = onSetHideNavBar,
                    onOpenWriteSettingsPermission = onOpenWriteSettingsPermission,
                    onOpenDisplaySettings = onOpenDisplaySettings,
                    onOpenCastSettings = onOpenCastSettings,
                    onNavigateSubPage = onNavigateSubPage
                )
                Win11SettingsSubPage.ADVANCED_DISPLAY -> AdvancedDisplaySubPageContent(
                    telemetry = telemetry,
                    onOpenDisplaySettings = onOpenDisplaySettings,
                    onOpenCastSettings = onOpenCastSettings
                )
                Win11SettingsSubPage.GRAPHICS -> GraphicsSubPageContent(
                    preferences = preferences,
                    telemetry = telemetry,
                    onOpenBatteryOptimizationSettings = onOpenBatteryOptimizationSettings,
                    onOpenDisplaySettings = onOpenDisplaySettings,
                    onOpenAllAppsSettings = onOpenAllAppsSettings
                )
                Win11SettingsSubPage.NONE -> Unit
            }
        }
    }
}

@Composable
private fun DisplayMainSubPageContent(
    isWide: Boolean,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onBrightnessChange: (Int) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onSetNightLightWarmth: (Float) -> Unit,
    onSetDesktopIconSize: (DesktopIconSize) -> Unit,
    onSetDisplayOrientation: (DisplayOrientationMode) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetHideNavBar: (Boolean) -> Unit,
    onOpenWriteSettingsPermission: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit
) {
    val winColors = LocalWin11Colors.current

    var brightnessExpanded by remember { mutableStateOf(false) }
    var brightnessSlider by remember(telemetry.brightnessLevel) {
        mutableFloatStateOf(telemetry.brightnessLevel.toFloat().coerceIn(12f, 255f))
    }
    var nightLightExpanded by remember { mutableStateOf(preferences.nightLightEnabled) }
    var hdrExpanded by remember { mutableStateOf(false) }
    var multipleDisplaysExpanded by remember { mutableStateOf(false) }

    var showScaleMenu by remember { mutableStateOf(false) }
    var showResolutionMenu by remember { mutableStateOf(false) }
    var showOrientationMenu by remember { mutableStateOf(false) }

    // 1. Brightness & color
    DisplaySectionHeader("Brightness & color")

    val brightnessPercent = ((brightnessSlider / 255f) * 100f).roundToInt().coerceIn(5, 100)
    DisplayExpandableCard(
        icon = Icons.Rounded.LightMode,
        title = "Brightness",
        subtitle = "Adjust the brightness of the built-in display",
        expanded = brightnessExpanded,
        onToggleExpand = { brightnessExpanded = !brightnessExpanded },
        cardTestTag = "display_brightness_card",
        expandButtonTestTag = "display_brightness_expand",
        trailingContent = {
            if (isWide) {
                Slider(
                    value = brightnessSlider,
                    onValueChange = {
                        brightnessSlider = it
                        onBrightnessChange(it.roundToInt())
                    },
                    valueRange = 12f..255f,
                    colors = SliderDefaults.colors(
                        thumbColor = winColors.accent,
                        activeTrackColor = winColors.accent,
                        inactiveTrackColor = winColors.border
                    ),
                    modifier = Modifier
                        .width(152.dp)
                        .testTag("display_brightness_slider")
                )
            } else {
                Text(
                    text = "$brightnessPercent%",
                    style = MaterialTheme.typography.labelMedium,
                    color = winColors.textSecondary
                )
            }
        }
    ) {
        if (!isWide) {
            Slider(
                value = brightnessSlider,
                onValueChange = {
                    brightnessSlider = it
                    onBrightnessChange(it.roundToInt())
                },
                valueRange = 12f..255f,
                colors = SliderDefaults.colors(
                    thumbColor = winColors.accent,
                    activeTrackColor = winColors.accent,
                    inactiveTrackColor = winColors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("display_brightness_slider")
            )
        }
        if (brightnessExpanded) {
            HorizontalDivider(color = winColors.subtleBorder, modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = if (telemetry.canWriteBrightness) {
                    "Current level: $brightnessPercent% • Synced with Android system brightness"
                } else {
                    "Current level: $brightnessPercent% • Window brightness active (grant permission for system-wide)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!telemetry.canWriteBrightness) {
                    OutlinedButton(onClick = onOpenWriteSettingsPermission) {
                        Text("Allow system brightness")
                    }
                }
                TextButton(onClick = onOpenDisplaySettings) {
                    Text("Android Display", color = winColors.accent)
                }
            }
        }
    }

    DisplayExpandableCard(
        icon = Icons.Rounded.DarkMode,
        title = "Night light",
        subtitle = "Use warmer colors to help block blue light",
        expanded = nightLightExpanded,
        onToggleExpand = { nightLightExpanded = !nightLightExpanded },
        cardTestTag = "display_night_light_card",
        expandButtonTestTag = "display_night_light_expand",
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (preferences.nightLightEnabled) "On" else "Off",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
                Switch(
                    checked = preferences.nightLightEnabled,
                    onCheckedChange = { enabled ->
                        onSetNightLightEnabled(enabled)
                        if (enabled) nightLightExpanded = true
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = winColors.micaSurface,
                        checkedTrackColor = winColors.accent
                    ),
                    modifier = Modifier.testTag("display_night_light_switch")
                )
            }
        }
    ) {
        if (nightLightExpanded) {
            HorizontalDivider(color = winColors.subtleBorder, modifier = Modifier.padding(vertical = 6.dp))
            val strengthPct = (preferences.nightLightWarmth * 100f).roundToInt()
            Text(
                text = "Strength ($strengthPct%)",
                style = MaterialTheme.typography.labelMedium,
                color = winColors.textPrimary
            )
            Slider(
                value = preferences.nightLightWarmth,
                onValueChange = onSetNightLightWarmth,
                valueRange = 0.10f..0.75f,
                colors = SliderDefaults.colors(
                    thumbColor = winColors.accent,
                    activeTrackColor = winColors.accent,
                    inactiveTrackColor = winColors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("display_night_light_warmth")
            )
            Text(
                text = "Applies a warm amber tint across the launcher desktop and windows.",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        }
    }

    DisplayExpandableCard(
        icon = Icons.Rounded.HdrOn,
        title = "HDR",
        subtitle = "More about HDR",
        subtitleIsAccent = true,
        expanded = hdrExpanded,
        onToggleExpand = { hdrExpanded = !hdrExpanded },
        cardTestTag = "display_hdr_card",
        expandButtonTestTag = "display_hdr_expand",
        trailingContent = {
            Text(
                text = if (telemetry.isHdrSupported) "Supported" else "SDR",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        }
    ) {
        if (hdrExpanded) {
            HorizontalDivider(color = winColors.subtleBorder, modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = "Panel capability: ${telemetry.hdrTypesLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "HDR playback and color profiles are managed by your Android display pipeline.",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            TextButton(onClick = onOpenDisplaySettings) {
                Text("Open Android Display settings", color = winColors.accent)
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    // 2. Scale & layout
    DisplaySectionHeader("Scale & layout")

    DisplayDropdownCard(
        icon = Icons.Rounded.AspectRatio,
        title = "Scale",
        subtitle = "Change the size of text, apps, and other items",
        selectedText = scaleDropdownLabel(preferences.desktopIconSize),
        expanded = showScaleMenu,
        onOpenMenu = { showScaleMenu = true },
        onDismissMenu = { showScaleMenu = false },
        cardTestTag = "display_scale_card",
        dropdownTestTag = "display_scale_dropdown"
    ) {
        DesktopIconSize.entries.forEach { sizeOption ->
            DropdownMenuItem(
                text = { Text(scaleDropdownLabel(sizeOption)) },
                trailingIcon = if (preferences.desktopIconSize == sizeOption) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
                onClick = {
                    onSetDesktopIconSize(sizeOption)
                    showScaleMenu = false
                }
            )
        }
        HorizontalDivider(color = winColors.subtleBorder)
        DropdownMenuItem(
            text = { Text("Android display size...") },
            trailingIcon = {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            onClick = {
                showScaleMenu = false
                onOpenDisplaySettings()
            }
        )
    }

    val isFullScreenEdgeToEdge = preferences.hideSystemStatusBar && preferences.hideSystemNavBar
    val resChipLabel = "${telemetry.screenWidthPx} × ${telemetry.screenHeightPx}" +
        if (isFullScreenEdgeToEdge) " (Full)" else " (Recommended)"

    DisplayDropdownCard(
        icon = Icons.Rounded.DesktopWindows,
        title = "Display resolution",
        subtitle = "Adjust the resolution to fit your connected display",
        selectedText = resChipLabel,
        expanded = showResolutionMenu,
        onOpenMenu = { showResolutionMenu = true },
        onDismissMenu = { showResolutionMenu = false },
        cardTestTag = "display_resolution_card",
        dropdownTestTag = "display_resolution_dropdown"
    ) {
        DropdownMenuItem(
            text = { Text("${telemetry.screenWidthPx} × ${telemetry.screenHeightPx} (Standard bars)") },
            trailingIcon = if (!isFullScreenEdgeToEdge) {
                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            onClick = {
                onSetHideStatusBar(false)
                onSetHideNavBar(false)
                showResolutionMenu = false
            }
        )
        DropdownMenuItem(
            text = { Text("Full-screen edge-to-edge") },
            trailingIcon = if (isFullScreenEdgeToEdge) {
                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
            } else null,
            onClick = {
                onSetHideStatusBar(true)
                onSetHideNavBar(true)
                showResolutionMenu = false
            }
        )
        HorizontalDivider(color = winColors.subtleBorder)
        DropdownMenuItem(
            text = { Text("Android display settings...") },
            trailingIcon = {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
            },
            onClick = {
                showResolutionMenu = false
                onOpenDisplaySettings()
            }
        )
    }

    DisplayDropdownCard(
        icon = Icons.Rounded.ScreenRotation,
        title = "Display orientation",
        subtitle = "Lock desktop orientation or follow system rotation",
        selectedText = preferences.displayOrientation.label,
        expanded = showOrientationMenu,
        onOpenMenu = { showOrientationMenu = true },
        onDismissMenu = { showOrientationMenu = false },
        cardTestTag = "display_orientation_card",
        dropdownTestTag = "display_orientation_dropdown"
    ) {
        DisplayOrientationMode.entries.forEach { mode ->
            DropdownMenuItem(
                text = { Text(mode.label) },
                trailingIcon = if (preferences.displayOrientation == mode) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
                onClick = {
                    onSetDisplayOrientation(mode)
                    showOrientationMenu = false
                }
            )
        }
    }

    DisplayExpandableCard(
        icon = Icons.Rounded.Cast,
        title = "Multiple displays",
        subtitle = "Choose the presentation mode for your displays",
        expanded = multipleDisplaysExpanded,
        onToggleExpand = { multipleDisplaysExpanded = !multipleDisplaysExpanded },
        cardTestTag = "display_multiple_card",
        expandButtonTestTag = "display_multiple_expand",
        trailingContent = {
            Text(
                text = "${telemetry.connectedDisplaysCount} active",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        }
    ) {
        if (multipleDisplaysExpanded) {
            HorizontalDivider(color = winColors.subtleBorder, modifier = Modifier.padding(vertical = 6.dp))
            Text(
                text = "Connected displays detected: ${telemetry.connectedDisplaysCount}",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenCastSettings) {
                    Text("Connect to wireless display")
                }
                TextButton(onClick = onOpenDisplaySettings) {
                    Text("Android Display", color = winColors.accent)
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))

    // 3. Related settings (omits Related support per user preference)
    DisplaySectionHeader("Related settings")

    DisplayNavRowCard(
        icon = Icons.Rounded.DisplaySettings,
        title = "Advanced display",
        subtitle = "Display information, refresh rate",
        testTag = "display_related_advanced",
        onClick = { onNavigateSubPage(Win11SettingsSubPage.ADVANCED_DISPLAY) }
    )

    DisplayNavRowCard(
        icon = Icons.Rounded.Memory,
        title = "Graphics",
        subtitle = "GPU & app graphics preferences",
        testTag = "display_related_graphics",
        onClick = { onNavigateSubPage(Win11SettingsSubPage.GRAPHICS) }
    )
}

@Composable
private fun AdvancedDisplaySubPageContent(
    telemetry: SystemTelemetry,
    onOpenDisplaySettings: () -> Unit,
    onOpenCastSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)

    DisplaySectionHeader("Display information")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .padding(14.dp)
            .testTag("display_advanced_info_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Display 1: Built-in display (${telemetry.deviceModel})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        HorizontalDivider(color = winColors.subtleBorder)
        DisplaySpecRow("Desktop resolution", "${telemetry.screenWidthPx} × ${telemetry.screenHeightPx}")
        DisplaySpecRow("Refresh rate", "${telemetry.refreshRateHz} Hz")
        DisplaySpecRow("Display density", "${telemetry.densityDpi} dpi")
        DisplaySpecRow("HDR certification", telemetry.hdrTypesLabel)
        DisplaySpecRow("Active displays", "${telemetry.connectedDisplaysCount}")
    }

    Spacer(modifier = Modifier.height(4.dp))
    DisplaySectionHeader("Device controls")

    DisplayNavRowCard(
        icon = Icons.Rounded.Tune,
        title = "Android refresh rate & display settings",
        subtitle = "Configure system smoothness, color mode, and screen timeout",
        testTag = "display_advanced_android_link",
        onClick = onOpenDisplaySettings
    )
    DisplayNavRowCard(
        icon = Icons.Rounded.Cast,
        title = "Wireless & external display (Cast)",
        subtitle = "Manage mirrored or secondary screens",
        testTag = "display_advanced_cast_link",
        onClick = onOpenCastSettings
    )
}

@Composable
private fun GraphicsSubPageContent(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    onOpenBatteryOptimizationSettings: () -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenAllAppsSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)

    DisplaySectionHeader("Default settings")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .padding(14.dp)
            .testTag("display_graphics_info_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Hardware-accelerated GPU rendering",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        HorizontalDivider(color = winColors.subtleBorder)
        DisplaySpecRow("Render mode", "Hardware Vulkan / OpenGL ES")
        DisplaySpecRow("Window theme", if (preferences.isDarkTheme) "Dark Mica" else "Light Mica")
        DisplaySpecRow("Target refresh rate", "${telemetry.refreshRateHz} Hz")
    }

    Spacer(modifier = Modifier.height(4.dp))
    DisplaySectionHeader("Custom options for apps")

    DisplayNavRowCard(
        icon = Icons.Rounded.BatteryChargingFull,
        title = "High performance & battery optimization",
        subtitle = "Allow launcher and games unrestricted background & GPU scheduling",
        testTag = "display_graphics_battery_link",
        onClick = onOpenBatteryOptimizationSettings
    )
    DisplayNavRowCard(
        icon = Icons.Rounded.DisplaySettings,
        title = "Android display & color settings",
        subtitle = "Adjust system color space and visual quality",
        testTag = "display_graphics_display_link",
        onClick = onOpenDisplaySettings
    )
    DisplayNavRowCard(
        icon = Icons.Rounded.Memory,
        title = "App graphics & permissions",
        subtitle = "Inspect installed apps on your device",
        testTag = "display_graphics_apps_link",
        onClick = onOpenAllAppsSettings
    )
}

@Composable
private fun DisplaySectionHeader(text: String) {
    val winColors = LocalWin11Colors.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        ),
        color = winColors.textPrimary,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp, start = 2.dp)
    )
}

@Composable
private fun DisplayExpandableCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    subtitleIsAccent: Boolean = false,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    cardTestTag: String,
    expandButtonTestTag: String,
    trailingContent: @Composable () -> Unit,
    expandedBody: @Composable ColumnScope.() -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(cardTestTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = winColors.textPrimary.copy(alpha = 0.88f),
                modifier = Modifier.size(20.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = if (subtitleIsAccent) winColors.accent else winColors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            trailingContent()
            IconButton(
                onClick = onToggleExpand,
                modifier = Modifier.testTag(expandButtonTestTag)
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse $title" else "Expand $title",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        expandedBody()
    }
}

@Composable
private fun DisplayDropdownCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selectedText: String,
    expanded: Boolean,
    onOpenMenu: () -> Unit,
    onDismissMenu: () -> Unit,
    cardTestTag: String,
    dropdownTestTag: String,
    menuContent: @Composable ColumnScope.() -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(cardTestTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = winColors.textPrimary.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = winColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Box {
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .widthIn(min = 112.dp, max = 188.dp)
                    .heightIn(min = 36.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(winColors.micaSurface)
                    .border(1.dp, winColors.border, RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenMenu)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag(dropdownTestTag),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = selectedText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Select $title",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = onDismissMenu,
                content = menuContent
            )
        }
    }
}

@Composable
private fun DisplayNavRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = winColors.textPrimary.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = winColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = winColors.textSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun DisplaySpecRow(label: String, value: String) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = winColors.textPrimary
        )
    }
}

private fun scaleDropdownLabel(size: DesktopIconSize): String = when (size) {
    DesktopIconSize.SMALL -> "85% (Small)"
    DesktopIconSize.MEDIUM -> "100% (Recommended)"
    DesktopIconSize.LARGE -> "125% (Large)"
}
