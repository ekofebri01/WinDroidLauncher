package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.HorizontalRule
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.LauncherPreferences
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarIconSize
import com.example.model.TaskbarSearchMode
import com.example.model.TaskbarStyle
import com.example.model.Win11SettingsSubPage
import com.example.ui.theme.LocalWin11Colors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Win11TaskbarSubPage(
    isWide: Boolean,
    preferences: LauncherPreferences,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetHideNavBar: (Boolean) -> Unit,
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit,
    onSetTaskbarHeightDp: (Int) -> Unit,
    onSetTaskbarStyle: (TaskbarStyle) -> Unit,
    onSetTaskbarIconSize: (TaskbarIconSize) -> Unit,
    onSetTaskbarOpacity: (Float) -> Unit,
    onSetTaskbarShowDivider: (Boolean) -> Unit,
    onSetTaskbarShowActiveIndicator: (Boolean) -> Unit,
    onSetTaskbarSearchMode: (TaskbarSearchMode) -> Unit,
    onSetShowTaskView: (Boolean) -> Unit,
    onSetShowFileExplorer: (Boolean) -> Unit,
    onSetShowPinnedApps: (Boolean) -> Unit,
    onSetShowHiddenTray: (Boolean) -> Unit,
    onSetShowTrayNetwork: (Boolean) -> Unit,
    onSetShowTrayVolume: (Boolean) -> Unit,
    onSetShowTrayBattery: (Boolean) -> Unit,
    onSetShowTrayBatteryPercent: (Boolean) -> Unit,
    onSetShowTrayClock: (Boolean) -> Unit,
    onSetShowTrayDate: (Boolean) -> Unit,
    onSetShowTrayNotificationDot: (Boolean) -> Unit,
    onSet24HourClock: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onSetShowDesktopButton: (Boolean) -> Unit,
    onResetTaskbarDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = winColors.accent.copy(alpha = 0.20f),
        selectedLabelColor = winColors.accent
    )

    Win11ScrollableSubPageScaffold(
        categoryTitle = "Personalization",
        pageTitle = "Taskbar",
        subPageKey = Win11SettingsSubPage.PERS_TASKBAR,
        isWide = isWide,
        onToggleDrawer = onToggleDrawer,
        onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
        categoryBreadcrumbTag = "pers_breadcrumb_personalization",
        rootTag = "settings_pers_taskbar_subpage",
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("taskbar_panel_settings_content"),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card 1: Overview & Quick Reset
            Win11SubPageCard(testTag = "pers_taskbar_summary_card") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ViewWeek,
                            contentDescription = null,
                            tint = winColors.accent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Taskbar & system tray",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = winColors.textPrimary
                            )
                            Text(
                                text = "Customize taskbar layout, pinned buttons, tray icons, and system bars",
                                style = MaterialTheme.typography.bodySmall,
                                color = winColors.textSecondary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onResetTaskbarDefaults,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("selector_reset_button")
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
                Win11SubPageDivider()
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Win11StatusBadge(
                        text = "${preferences.taskbarStyle.label} • ${preferences.taskbarAlignment.label}",
                        isActive = true
                    )
                    Win11StatusBadge(
                        text = "${preferences.taskbarHeightDp} dp",
                        isActive = true
                    )
                    Win11StatusBadge(
                        text = "Search: ${preferences.taskbarSearchMode.label}",
                        isActive = preferences.taskbarSearchMode != TaskbarSearchMode.HIDDEN
                    )
                    if (preferences.hideSystemNavBar || preferences.hideSystemStatusBar) {
                        Win11StatusBadge(
                            text = "Full-screen active",
                            isActive = true
                        )
                    }
                }
            }

            // Card 2: Taskbar Behaviors & Appearance
            Win11SubPageCard(testTag = "pers_taskbar_appearance_card") {
                Text(
                    text = "Taskbar behaviors & appearance",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Taskbar height",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = "${preferences.taskbarHeightDp} dp",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.accent
                    )
                }
                Slider(
                    value = preferences.taskbarHeightDp.toFloat(),
                    onValueChange = { onSetTaskbarHeightDp(it.roundToInt()) },
                    valueRange = 44f..72f,
                    steps = 13,
                    colors = SliderDefaults.colors(
                        thumbColor = winColors.accent,
                        activeTrackColor = winColors.accent,
                        inactiveTrackColor = winColors.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selector_height_slider")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Compact" to 46, "Standard" to 54, "Tall" to 64).forEach { (label, dpVal) ->
                        FilterChip(
                            selected = preferences.taskbarHeightDp == dpVal,
                            onClick = { onSetTaskbarHeightDp(dpVal) },
                            label = { Text("$label ($dpVal dp)") },
                            colors = chipColors,
                            modifier = Modifier.testTag("selector_height_preset_$dpVal")
                        )
                    }
                }

                Win11SubPageDivider()

                Text(
                    text = "Style & alignment",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskbarStyle.entries.forEach { style ->
                        FilterChip(
                            selected = preferences.taskbarStyle == style,
                            onClick = { onSetTaskbarStyle(style) },
                            label = { Text(style.label) },
                            colors = chipColors,
                            modifier = Modifier.testTag("selector_style_${style.name}")
                        )
                    }
                    TaskbarAlignment.entries.forEach { align ->
                        FilterChip(
                            selected = preferences.taskbarAlignment == align,
                            onClick = { onSetTaskbarAlignment(align) },
                            label = { Text("Align: ${align.label}") },
                            colors = chipColors,
                            modifier = Modifier.testTag("selector_align_${align.name}")
                        )
                    }
                }

                Text(
                    text = "Icon size",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskbarIconSize.entries.forEach { size ->
                        FilterChip(
                            selected = preferences.taskbarIconSize == size,
                            onClick = { onSetTaskbarIconSize(size) },
                            label = { Text(size.label) },
                            colors = chipColors,
                            modifier = Modifier.testTag("selector_icon_size_${size.name}")
                        )
                    }
                }

                Win11SubPageDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Taskbar background opacity",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = "${(preferences.taskbarOpacity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.accent
                    )
                }
                Slider(
                    value = preferences.taskbarOpacity,
                    onValueChange = onSetTaskbarOpacity,
                    valueRange = 0.45f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = winColors.accent,
                        activeTrackColor = winColors.accent,
                        inactiveTrackColor = winColors.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("selector_opacity_slider")
                )

                Win11SubPageDivider()

                Win11SubPageToggleRow(
                    icon = Icons.Rounded.HorizontalRule,
                    title = "Top border divider",
                    subtitle = "Show a hairline border separating the taskbar from the desktop",
                    checked = preferences.taskbarShowDivider,
                    onCheckedChange = onSetTaskbarShowDivider,
                    testTag = "selector_toggle_divider"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Tune,
                    title = "Active window & panel indicator",
                    subtitle = "Highlight open windows and flyouts with a Windows 11 pill",
                    checked = preferences.taskbarShowActiveIndicator,
                    onCheckedChange = onSetTaskbarShowActiveIndicator,
                    testTag = "selector_toggle_indicator"
                )
            }

            // Card 3: Taskbar Items & Search
            Win11SubPageCard(testTag = "pers_taskbar_items_card") {
                Text(
                    text = "Taskbar items & Search",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Search bar display",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TaskbarSearchMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.taskbarSearchMode == mode,
                            onClick = { onSetTaskbarSearchMode(mode) },
                            label = { Text(mode.label) },
                            colors = chipColors,
                            modifier = Modifier.testTag("selector_search_${mode.name}")
                        )
                    }
                }
                Win11SubPageDivider()
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.ViewAgenda,
                    title = "Task View",
                    subtitle = "Switch between virtual desktops and open windows",
                    checked = preferences.showTaskViewInTaskbar,
                    onCheckedChange = onSetShowTaskView,
                    testTag = "selector_toggle_task_view"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Folder,
                    title = "File Explorer shortcut",
                    subtitle = "Keep File Explorer pinned next to Start and Search",
                    checked = preferences.showFileExplorerInTaskbar,
                    onCheckedChange = onSetShowFileExplorer,
                    testTag = "selector_toggle_explorer"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Apps,
                    title = "Pinned apps",
                    subtitle = "Display favorite Android apps on the main taskbar",
                    checked = preferences.showPinnedAppsInTaskbar,
                    onCheckedChange = onSetShowPinnedApps,
                    testTag = "selector_toggle_pinned"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.DesktopWindows,
                    title = "Show Desktop corner button",
                    subtitle = "Minimize or restore all windows from the far-right sliver",
                    checked = preferences.showDesktopButtonInTaskbar,
                    onCheckedChange = onSetShowDesktopButton,
                    testTag = "selector_toggle_show_desktop"
                )
            }

            // Card 4: System Tray Icons
            Win11SubPageCard(testTag = "pers_taskbar_tray_card") {
                Text(
                    text = "System tray icons",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.ExpandLess,
                    title = "Hidden icon menu (^)",
                    subtitle = "Show the chevron overflow button for extra tray utilities",
                    checked = preferences.showHiddenTrayInTaskbar,
                    onCheckedChange = onSetShowHiddenTray,
                    testTag = "selector_toggle_hidden_tray"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Wifi,
                    title = "Wi-Fi & network indicator",
                    subtitle = "Show wireless signal and quick network flyout trigger",
                    checked = preferences.showTrayNetwork,
                    onCheckedChange = onSetShowTrayNetwork,
                    testTag = "selector_toggle_network"
                )
                Win11SubPageToggleRow(
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    title = "Volume icon",
                    subtitle = "Show audio mute state and mixer flyout trigger",
                    checked = preferences.showTrayVolume,
                    onCheckedChange = onSetShowTrayVolume,
                    testTag = "selector_toggle_volume"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.BatteryFull,
                    title = "Battery icon",
                    subtitle = "Display device power status in the system tray",
                    checked = preferences.showTrayBattery,
                    onCheckedChange = onSetShowTrayBattery,
                    testTag = "selector_toggle_battery"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.BatteryStd,
                    title = "Battery percentage (%)",
                    subtitle = "Show numeric battery level alongside the battery icon",
                    checked = preferences.showTrayBatteryPercent,
                    onCheckedChange = onSetShowTrayBatteryPercent,
                    enabled = preferences.showTrayBattery,
                    testTag = "selector_toggle_battery_percent"
                )
                Win11SubPageDivider()
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Schedule,
                    title = "Clock & calendar panel",
                    subtitle = "Display time and notification center button on the right",
                    checked = preferences.showTrayClock,
                    onCheckedChange = onSetShowTrayClock,
                    testTag = "selector_toggle_clock"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.CalendarToday,
                    title = "Show date below clock",
                    subtitle = "Include formatted date under the tray clock",
                    checked = preferences.showTrayDate,
                    onCheckedChange = onSetShowTrayDate,
                    enabled = preferences.showTrayClock,
                    testTag = "selector_toggle_date"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notification dot next to clock",
                    subtitle = "Show alert badge beside the clock when updates are ready",
                    checked = preferences.showTrayNotificationDot,
                    onCheckedChange = onSetShowTrayNotificationDot,
                    enabled = preferences.showTrayClock,
                    testTag = "selector_toggle_dot"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Schedule,
                    title = "24-hour clock format",
                    subtitle = "Display time in 24-hour format instead of AM/PM",
                    checked = preferences.use24HourClock,
                    onCheckedChange = onSet24HourClock,
                    enabled = preferences.showTrayClock,
                    testTag = "selector_toggle_24h"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Schedule,
                    title = "Show seconds in clock",
                    subtitle = "Display live seconds next to hours and minutes",
                    checked = preferences.showSecondsInClock,
                    onCheckedChange = onSetShowSeconds,
                    enabled = preferences.showTrayClock,
                    testTag = "selector_toggle_seconds"
                )
            }

            // Card 5: Android System Bars (Full-Screen)
            Win11SubPageCard(testTag = "pers_taskbar_sysbars_card") {
                Text(
                    text = "Android system bars (Full-screen)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Fullscreen,
                    title = "Hide Android navigation bar",
                    subtitle = "Use immersive bottom edge for uninterrupted desktop space",
                    checked = preferences.hideSystemNavBar,
                    onCheckedChange = onSetHideNavBar,
                    testTag = "selector_toggle_hide_navbar"
                )
                Win11SubPageToggleRow(
                    icon = Icons.Rounded.Fullscreen,
                    title = "Hide Android status bar (Full-screen)",
                    subtitle = "Hide top Android notification bar while using Win11 desktop",
                    checked = preferences.hideSystemStatusBar,
                    onCheckedChange = onSetHideStatusBar,
                    testTag = "selector_toggle_hide_statusbar"
                )
            }
        }
    }
}
