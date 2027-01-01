package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DesktopIconSize
import com.example.model.DisplayOrientationMode
import com.example.model.GitHubUpdateState
import com.example.model.GitHubUpdateStatus
import com.example.model.HomeLauncherStatus
import com.example.model.InstalledApp
import com.example.model.LauncherPreferences
import com.example.model.NearbySharingMode
import com.example.model.RingerModeOption
import com.example.model.SettingsEnvironmentInfo
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarIconSize
import com.example.model.TaskbarSearchMode
import com.example.model.TaskbarStyle
import com.example.model.WallpaperOption
import com.example.model.WifiScanState
import com.example.model.Win11SettingsSection
import com.example.model.Win11SettingsSubPage
import com.example.model.WorkProfileStatus
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

data class Win11SettingsEntry(
    val id: String,
    val section: Win11SettingsSection,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val keywords: String = "",
    val badge: String? = null,
    val searchOnly: Boolean = false,
    val onClick: () -> Unit = {}
)

fun filterWin11SettingsEntries(
    entries: List<Win11SettingsEntry>,
    query: String
): List<Win11SettingsEntry> {
    val trimmed = query.trim().lowercase(Locale.getDefault())
    if (trimmed.isEmpty()) return entries
    return entries.filter { entry ->
        entry.title.lowercase(Locale.getDefault()).contains(trimmed) ||
            entry.subtitle.lowercase(Locale.getDefault()).contains(trimmed) ||
            entry.section.label.lowercase(Locale.getDefault()).contains(trimmed) ||
            entry.keywords.lowercase(Locale.getDefault()).contains(trimmed)
    }
}

private fun sectionIcon(section: Win11SettingsSection): ImageVector {
    return when (section) {
        Win11SettingsSection.SYSTEM -> Icons.Rounded.Computer
        Win11SettingsSection.BLUETOOTH -> Icons.Rounded.Bluetooth
        Win11SettingsSection.NETWORK -> Icons.Rounded.Wifi
        Win11SettingsSection.PERSONALIZATION -> Icons.Rounded.Brush
        Win11SettingsSection.APPS -> Icons.Rounded.Apps
        Win11SettingsSection.ACCOUNTS -> Icons.Rounded.Person
        Win11SettingsSection.TIME_LANGUAGE -> Icons.Rounded.Schedule
        Win11SettingsSection.GAMING -> Icons.Rounded.SportsEsports
        Win11SettingsSection.ACCESSIBILITY -> Icons.Rounded.AccessibilityNew
        Win11SettingsSection.PRIVACY_SECURITY -> Icons.Rounded.Security
        Win11SettingsSection.WINDOWS_UPDATE -> Icons.Rounded.Update
    }
}

@Composable
fun Win11SettingsTitleBar(
    canNavigateBack: Boolean,
    onNavigateBack: () -> Unit,
    dragModifier: Modifier,
    captionButtons: @Composable () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(winColors.micaSurface)
            .then(dragModifier)
            .padding(start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onNavigateBack,
            enabled = canNavigateBack,
            modifier = Modifier.testTag("settings_title_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = if (canNavigateBack) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = "Settings",
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
            ),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        captionButtons()
    }
}

@Composable
fun Win11SettingsWindow(
    activeSection: Win11SettingsSection,
    activeSubPage: Win11SettingsSubPage,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    homeLauncherStatus: HomeLauncherStatus,
    githubUpdateState: GitHubUpdateState,
    installedApps: List<InstalledApp> = emptyList(),
    workProfileStatus: WorkProfileStatus = WorkProfileStatus(),
    environmentInfo: SettingsEnvironmentInfo = SettingsEnvironmentInfo(),
    wifiScanState: WifiScanState = WifiScanState(),
    currentTimeMillis: Long = System.currentTimeMillis(),
    onSelectSection: (Win11SettingsSection) -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onBrightnessChange: (Int) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onSetNightLightWarmth: (Float) -> Unit,
    onSetDesktopIconSize: (DesktopIconSize) -> Unit,
    onSetDisplayOrientation: (DisplayOrientationMode) -> Unit,
    onSetHideStatusBar: (Boolean) -> Unit,
    onSetHideNavBar: (Boolean) -> Unit,
    onOpenWriteSettingsPermission: () -> Unit,
    onSetUserName: (String) -> Unit,
    onPickUserAvatar: () -> Unit,
    onClearUserAvatar: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onOpenDesktopLayout: () -> Unit,
    onRestoreDefaults: () -> Unit,
    onRequestSafeHomeSwitch: () -> Unit,
    onSetSafeHomeGuard: (Boolean) -> Unit,
    onSet24HourClock: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onCheckGitHubUpdates: () -> Unit,
    onStartInAppUpdate: () -> Unit,
    onOpenGitHubRelease: (Boolean) -> Unit,
    onSetAutoCheckUpdates: (Boolean) -> Unit,
    onSaveAndCheckGitHubRepo: (String) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onOpenSoundSettings: () -> Unit,
    onOpenNotificationsSettings: () -> Unit,
    onOpenFocusDndSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenStorageSettings: () -> Unit,
    onOpenCastSettings: () -> Unit,
    onOpenAboutDeviceSettings: () -> Unit,
    onOpenBluetoothSettings: () -> Unit,
    onOpenInputKeyboardSettings: () -> Unit,
    onOpenWifiSettings: () -> Unit,
    onOpenCellularNetworkSettings: () -> Unit,
    onOpenAirplaneModeSettings: () -> Unit,
    onOpenHotspotTetheringSettings: () -> Unit,
    onOpenVpnSettings: () -> Unit,
    onOpenAllAppsSettings: () -> Unit,
    onOpenDefaultAppsSettings: () -> Unit,
    onOpenAndroidAccountsSettings: () -> Unit,
    onOpenDateTimeSettings: () -> Unit,
    onOpenLanguageRegionSettings: () -> Unit,
    onOpenBatteryOptimizationSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenCaptioningSettings: () -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenSystemUpdateSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit = {},
    onToggleDesktopApp: (String) -> Unit = {},
    onTogglePinStart: (String) -> Unit = {},
    onTogglePinTaskbar: (String) -> Unit = {},
    onOpenAppInfo: (InstalledApp) -> Unit = {},
    onOpenAppInfoByPackage: (String) -> Unit = {},
    onOpenHomeLauncherSettings: () -> Unit = {},
    onOpenFallbackLauncher: (InstalledApp) -> Unit = {},
    onToggleWorkProfilePaused: () -> Unit = {},
    onSignOutUser: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onMediaVolumeChange: (Int) -> Unit = {},
    onRingVolumeChange: (Int) -> Unit = {},
    onAlarmVolumeChange: (Int) -> Unit = {},
    onRingerModeSelect: (RingerModeOption) -> Unit = {},
    onSetNotificationsEnabled: (Boolean) -> Unit = {},
    onSetShowTrayNotificationDot: (Boolean) -> Unit = {},
    onSetUpdateAlertsEnabled: (Boolean) -> Unit = {},
    onSetFocusHideNotificationDot: (Boolean) -> Unit = {},
    onClearUpdateCache: () -> Unit = {},
    onSetNearbySharingMode: (NearbySharingMode) -> Unit = {},
    onToggleWifiOrPanel: () -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    onSetTaskbarAlignment: (TaskbarAlignment) -> Unit = {},
    onSetTaskbarHeightDp: (Int) -> Unit = {},
    onSetTaskbarStyle: (TaskbarStyle) -> Unit = {},
    onSetTaskbarIconSize: (TaskbarIconSize) -> Unit = {},
    onSetTaskbarOpacity: (Float) -> Unit = {},
    onSetTaskbarShowDivider: (Boolean) -> Unit = {},
    onSetTaskbarShowActiveIndicator: (Boolean) -> Unit = {},
    onSetTaskbarSearchMode: (TaskbarSearchMode) -> Unit = {},
    onSetShowTaskView: (Boolean) -> Unit = {},
    onSetShowFileExplorer: (Boolean) -> Unit = {},
    onSetShowPinnedApps: (Boolean) -> Unit = {},
    onSetShowHiddenTray: (Boolean) -> Unit = {},
    onSetShowTrayNetwork: (Boolean) -> Unit = {},
    onSetShowTrayVolume: (Boolean) -> Unit = {},
    onSetShowTrayBattery: (Boolean) -> Unit = {},
    onSetShowTrayBatteryPercent: (Boolean) -> Unit = {},
    onSetShowTrayClock: (Boolean) -> Unit = {},
    onSetShowTrayDate: (Boolean) -> Unit = {},
    onSetShowDesktopButton: (Boolean) -> Unit = {},
    onResetTaskbarDefaults: () -> Unit = {},
    onOpenWifiPanel: () -> Unit = {},
    onStartWifiScan: () -> Unit = {},
    onStopWifiScan: () -> Unit = {},
    onRequestLocationPermission: () -> Unit = {}
) {
    val winColors = LocalWin11Colors.current
    var searchQuery by remember { mutableStateOf("") }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var isRenamingHero by remember { mutableStateOf(false) }
    var showGitHubRepoDialog by remember { mutableStateOf(false) }

    val goToSubPage: (Win11SettingsSubPage) -> Unit = { subPage ->
        searchQuery = ""
        onNavigateSubPage(subPage)
    }

    val wifiSubtitle = when {
        telemetry.wifiDetails.isConnected && !telemetry.wifiDetails.ssid.isNullOrBlank() ->
            "Connected to ${telemetry.wifiDetails.ssid}"
        telemetry.wifiDetails.isWifiEnabled -> "On, not connected"
        else -> "Off"
    }
    val btSubtitle = when {
        !telemetry.bluetoothDetails.hasAdapter -> "Adapter unavailable"
        telemetry.bluetoothDetails.isEnabled ->
            "On • ${telemetry.bluetoothDetails.pairedDevices.size} paired devices"
        else -> "Off"
    }
    val updateBadge = when (githubUpdateState.status) {
        GitHubUpdateStatus.UPDATE_AVAILABLE -> "Update ${githubUpdateState.latestTag ?: ""}".trim()
        GitHubUpdateStatus.CHECKING -> "Checking..."
        GitHubUpdateStatus.UP_TO_DATE -> "Up to date"
        else -> "v${githubUpdateState.currentVersion}"
    }

    val entries = remember(
        preferences,
        telemetry,
        homeLauncherStatus,
        githubUpdateState,
        installedApps.size,
        environmentInfo,
        wifiSubtitle,
        btSubtitle,
        updateBadge
    ) {
        buildList {
            // SYSTEM
            add(
                Win11SettingsEntry(
                    id = "sys_display",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Display",
                    subtitle = "Monitors, brightness, night light, display profile",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "screen brightness resolution adaptive refresh",
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_brightness",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Brightness",
                    subtitle = "System > Display • Adjust the brightness of the built-in display",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "brightness backlight dimmer screen",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_night_light",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Night light",
                    subtitle = "System > Display • Use warmer colors to help block blue light",
                    icon = Icons.Rounded.DarkMode,
                    keywords = "night light warm amber blue light eye comfort",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_hdr",
                    section = Win11SettingsSection.SYSTEM,
                    title = "HDR",
                    subtitle = "System > Display • ${telemetry.hdrTypesLabel}",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "hdr high dynamic range color",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_scale",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Scale & layout",
                    subtitle = "System > Display • Change the size of text, apps, and other items",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "scale dpi zoom text size resolution orientation multiple displays",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_advanced",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Advanced display",
                    subtitle = "System > Display • Display information, refresh rate",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "advanced display refresh rate hz resolution dpi",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.ADVANCED_DISPLAY)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_display_graphics",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Graphics",
                    subtitle = "System > Display • GPU & app graphics preferences",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "graphics gpu vulkan hardware acceleration performance",
                    searchOnly = true,
                    onClick = {
                        searchQuery = ""
                        onNavigateSubPage(Win11SettingsSubPage.GRAPHICS)
                    }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_sound",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Sound",
                    subtitle = "Volume levels, output, input, sound devices",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    keywords = "audio speaker volume ringtone media",
                    onClick = { goToSubPage(Win11SettingsSubPage.SOUND) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_notifications",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Notifications",
                    subtitle = "Alerts from apps and system, do not disturb",
                    icon = Icons.Rounded.Notifications,
                    keywords = "alerts banners badges app notifications",
                    onClick = { goToSubPage(Win11SettingsSubPage.NOTIFICATIONS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_focus",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Focus",
                    subtitle = "Reduce distractions, Do Not Disturb access",
                    icon = Icons.Rounded.CenterFocusStrong,
                    keywords = "dnd do not disturb silent focus",
                    onClick = { goToSubPage(Win11SettingsSubPage.FOCUS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_power",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Power & battery",
                    subtitle = "Battery usage (${telemetry.batteryPercent}%), power saver",
                    icon = Icons.Rounded.BatteryChargingFull,
                    keywords = "battery charging power saver usage",
                    onClick = { goToSubPage(Win11SettingsSubPage.POWER_BATTERY) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_storage",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Storage",
                    subtitle = String.format(
                        Locale.getDefault(),
                        "%.1f GB used of %.0f GB internal storage",
                        telemetry.usedStorageGb,
                        telemetry.totalStorageGb
                    ),
                    icon = Icons.Rounded.Storage,
                    keywords = "disk space files cleanup memory",
                    onClick = { goToSubPage(Win11SettingsSubPage.STORAGE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_cast",
                    section = Win11SettingsSection.SYSTEM,
                    title = "Nearby sharing & Cast",
                    subtitle = "Project to wireless displays & shared screens",
                    icon = Icons.Rounded.Cast,
                    keywords = "cast wireless display mirror screen",
                    onClick = { goToSubPage(Win11SettingsSubPage.NEARBY_CAST) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "sys_about",
                    section = Win11SettingsSection.SYSTEM,
                    title = "About",
                    subtitle = "${telemetry.deviceModel}, ${telemetry.androidVersion}",
                    icon = Icons.Rounded.Info,
                    keywords = "device specifications os version build model",
                    onClick = { goToSubPage(Win11SettingsSubPage.ABOUT) }
                )
            )

            // BLUETOOTH & DEVICES
            add(
                Win11SettingsEntry(
                    id = "bt_devices",
                    section = Win11SettingsSection.BLUETOOTH,
                    title = "Bluetooth",
                    subtitle = "$btSubtitle • Pair headphones, speakers & peripherals",
                    icon = Icons.Rounded.Bluetooth,
                    keywords = "bluetooth audio headphones earbuds pair",
                    badge = if (telemetry.bluetoothDetails.isEnabled) "On" else "Off",
                    onClick = { goToSubPage(Win11SettingsSubPage.BT_DEVICES) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "bt_cast",
                    section = Win11SettingsSection.BLUETOOTH,
                    title = "Displays & wireless screens",
                    subtitle = "External monitors and Android Cast devices",
                    icon = Icons.Rounded.Devices,
                    keywords = "cast monitor tv screen",
                    onClick = { goToSubPage(Win11SettingsSubPage.BT_DISPLAYS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "bt_keyboard",
                    section = Win11SettingsSection.BLUETOOTH,
                    title = "Typing & input devices",
                    subtitle = "On-screen and physical keyboard settings",
                    icon = Icons.Rounded.Keyboard,
                    keywords = "keyboard mouse ime input typing",
                    onClick = { goToSubPage(Win11SettingsSubPage.BT_INPUT) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "bt_system",
                    section = Win11SettingsSection.BLUETOOTH,
                    title = "All device hardware settings",
                    subtitle = "Hardware diagnostics & Android device settings",
                    icon = Icons.Rounded.Settings,
                    keywords = "usb nfc hardware peripherals",
                    onClick = { goToSubPage(Win11SettingsSubPage.BT_HARDWARE) }
                )
            )

            // NETWORK & INTERNET
            add(
                Win11SettingsEntry(
                    id = "net_wifi",
                    section = Win11SettingsSection.NETWORK,
                    title = "Wi-Fi",
                    subtitle = "$wifiSubtitle • Manage known networks",
                    icon = Icons.Rounded.Wifi,
                    keywords = "wifi wireless wlan internet ssid",
                    badge = if (telemetry.wifiDetails.isConnected) "Connected" else null,
                    onClick = { goToSubPage(Win11SettingsSubPage.NET_WIFI) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "net_cellular",
                    section = Win11SettingsSection.NETWORK,
                    title = "Cellular & mobile network",
                    subtitle = if (telemetry.isCellularConnected) "Mobile data active • SIM & roaming" else "SIM cards, mobile data & roaming",
                    icon = Icons.Rounded.SignalCellularAlt,
                    keywords = "mobile data sim 4g 5g lte carrier",
                    onClick = { goToSubPage(Win11SettingsSubPage.NET_CELLULAR) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "net_airplane",
                    section = Win11SettingsSection.NETWORK,
                    title = "Airplane mode",
                    subtitle = if (environmentInfo.isAirplaneModeOn) "On • Wireless radios paused" else "Stop all wireless communication",
                    icon = Icons.Rounded.AirplanemodeActive,
                    keywords = "airplane flight offline radio",
                    badge = if (environmentInfo.isAirplaneModeOn) "On" else "Off",
                    onClick = { goToSubPage(Win11SettingsSubPage.NET_AIRPLANE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "net_hotspot",
                    section = Win11SettingsSection.NETWORK,
                    title = "Mobile hotspot & tethering",
                    subtitle = "Share your cellular connection over Wi-Fi or USB",
                    icon = Icons.Rounded.WifiTethering,
                    keywords = "hotspot tethering share internet",
                    onClick = { goToSubPage(Win11SettingsSubPage.NET_HOTSPOT) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "net_vpn",
                    section = Win11SettingsSection.NETWORK,
                    title = "VPN",
                    subtitle = "Add or manage virtual private networks",
                    icon = Icons.Rounded.VpnKey,
                    keywords = "vpn tunnel private network",
                    onClick = { goToSubPage(Win11SettingsSubPage.NET_VPN) }
                )
            )

            // PERSONALIZATION
            add(
                Win11SettingsEntry(
                    id = "pers_bg_photo",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Background photo",
                    subtitle = "Choose wallpaper presets or custom image from Android Photos",
                    icon = Icons.Rounded.Wallpaper,
                    keywords = "wallpaper background photo gallery",
                    onClick = { goToSubPage(Win11SettingsSubPage.PERS_BACKGROUND) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_themes",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Windows wallpaper presets",
                    subtitle = "Active: ${preferences.wallpaperOption.displayName}",
                    icon = Icons.Rounded.Palette,
                    keywords = "bloom flow theme preset wallpaper",
                    onClick = { goToSubPage(Win11SettingsSubPage.PERS_BACKGROUND) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_colors",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Colors & app mode",
                    subtitle = if (preferences.isDarkTheme) "Dark mode active • Night light & Mica contrast" else "Light mode active • Night light & Mica contrast",
                    icon = Icons.Rounded.DarkMode,
                    keywords = "dark light mode theme colors accent",
                    badge = if (preferences.isDarkTheme) "Dark" else "Light",
                    onClick = { goToSubPage(Win11SettingsSubPage.PERS_COLORS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_taskbar",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Taskbar",
                    subtitle = "${preferences.taskbarStyle.label} • ${preferences.taskbarAlignment.label} • ${preferences.taskbarHeightDp} dp",
                    icon = Icons.Rounded.ViewWeek,
                    keywords = "taskbar dock alignment search system tray height navbar fullscreen",
                    badge = "${preferences.taskbarHeightDp} dp",
                    onClick = { goToSubPage(Win11SettingsSubPage.PERS_TASKBAR) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_taskbar_tray",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "System tray icons",
                    subtitle = "Personalization > Taskbar • Network, battery, volume, clock & overflow",
                    icon = Icons.Rounded.Tune,
                    keywords = "tray clock date battery network volume seconds hidden icons",
                    searchOnly = true,
                    onClick = { goToSubPage(Win11SettingsSubPage.PERS_TASKBAR) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_widgets",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Desktop widgets",
                    subtitle = "Add or manage Android home screen widgets",
                    icon = Icons.Rounded.Widgets,
                    keywords = "widgets desktop android appwidget",
                    onClick = onOpenWidgetPicker
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_desktop_layout",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Desktop grid, size & icons",
                    subtitle = buildString {
                        val gridLabel = if (preferences.desktopGridColumns == 0 && preferences.desktopGridRows == 0) {
                            "Auto"
                        } else {
                            val c = if (preferences.desktopGridColumns == 0) "Auto" else "${preferences.desktopGridColumns}"
                            val r = if (preferences.desktopGridRows == 0) "Auto" else "${preferences.desktopGridRows}"
                            "$c × $r"
                        }
                        append("Grid: $gridLabel • Scale: ${(preferences.desktopScale * 100).toInt()}%")
                    },
                    icon = Icons.Rounded.Tune,
                    keywords = "desktop grid columns rows size scale hide settings personalize icon",
                    badge = "Layout",
                    onClick = onOpenDesktopLayout
                )
            )
            add(
                Win11SettingsEntry(
                    id = "pers_restore",
                    section = Win11SettingsSection.PERSONALIZATION,
                    title = "Desktop icon layout",
                    subtitle = "Restore default desktop shortcuts",
                    icon = Icons.Rounded.Restore,
                    keywords = "desktop icons shortcuts restore",
                    onClick = onRestoreDefaults
                )
            )

            // APPS
            add(
                Win11SettingsEntry(
                    id = "apps_installed",
                    section = Win11SettingsSection.APPS,
                    title = "Installed apps",
                    subtitle = "Manage, launch, or pin apps to your desktop",
                    icon = Icons.Rounded.Apps,
                    keywords = "installed apps manager pin launcher",
                    badge = "${installedApps.size}",
                    onClick = { goToSubPage(Win11SettingsSubPage.APPS_INSTALLED) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "apps_android",
                    section = Win11SettingsSection.APPS,
                    title = "Android app settings",
                    subtitle = "Storage, permissions, force stop & uninstall",
                    icon = Icons.Rounded.Tune,
                    keywords = "uninstall storage permissions cache",
                    onClick = { goToSubPage(Win11SettingsSubPage.APPS_ANDROID_SETTINGS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "apps_home",
                    section = Win11SettingsSection.APPS,
                    title = "Default home launcher",
                    subtitle = "Current: ${homeLauncherStatus.currentDefaultHomeLabel}",
                    icon = Icons.Rounded.Home,
                    keywords = "home launcher default switch role",
                    badge = if (homeLauncherStatus.isDefaultHome) "Active" else "Preview",
                    onClick = { goToSubPage(Win11SettingsSubPage.APPS_DEFAULT_HOME) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "apps_defaults",
                    section = Win11SettingsSection.APPS,
                    title = "Default apps",
                    subtitle = "Browser, phone, SMS & digital assistant apps",
                    icon = Icons.Rounded.Settings,
                    keywords = "default browser assistant sms phone",
                    onClick = { goToSubPage(Win11SettingsSubPage.APPS_DEFAULT_APPS) }
                )
            )

            // ACCOUNTS
            add(
                Win11SettingsEntry(
                    id = "acc_info",
                    section = Win11SettingsSection.ACCOUNTS,
                    title = "Your info",
                    subtitle = "Signed in as ${preferences.userName} • Rename, avatar & sign out",
                    icon = Icons.Rounded.AccountCircle,
                    keywords = "profile name rename account",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACC_YOUR_INFO) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "acc_avatar",
                    section = Win11SettingsSection.ACCOUNTS,
                    title = "Account picture",
                    subtitle = "Choose or reset profile photo from Android Photos",
                    icon = Icons.Rounded.PhotoCamera,
                    keywords = "avatar photo profile picture",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACC_YOUR_INFO) }
                )
            )
            if (!preferences.userAvatarUri.isNullOrBlank()) {
                add(
                    Win11SettingsEntry(
                        id = "acc_avatar_reset",
                        section = Win11SettingsSection.ACCOUNTS,
                        title = "Reset account picture",
                        subtitle = "Restore default Windows profile icon",
                        icon = Icons.Rounded.DeleteOutline,
                        keywords = "remove clear reset avatar",
                        onClick = { goToSubPage(Win11SettingsSubPage.ACC_YOUR_INFO) }
                    )
                )
            }
            add(
                Win11SettingsEntry(
                    id = "acc_sync",
                    section = Win11SettingsSection.ACCOUNTS,
                    title = "Email, Google & sync accounts",
                    subtitle = "Work profile & Android system accounts",
                    icon = Icons.Rounded.Sync,
                    keywords = "google email sync accounts work",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACC_EMAIL_SYNC) }
                )
            )

            // TIME & LANGUAGE
            add(
                Win11SettingsEntry(
                    id = "time_date",
                    section = Win11SettingsSection.TIME_LANGUAGE,
                    title = "Date & time",
                    subtitle = "Time zone, 24-hour clock & taskbar seconds",
                    icon = Icons.Rounded.Schedule,
                    keywords = "clock timezone date automatic",
                    onClick = { goToSubPage(Win11SettingsSubPage.TIME_DATE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "time_24h",
                    section = Win11SettingsSection.TIME_LANGUAGE,
                    title = "Taskbar clock format",
                    subtitle = if (preferences.use24HourClock) "Using 24-hour format" else "Using 12-hour format",
                    icon = Icons.Rounded.Schedule,
                    keywords = "24 hour 12 hour am pm clock",
                    badge = if (preferences.use24HourClock) "24h" else "12h",
                    onClick = { goToSubPage(Win11SettingsSubPage.TIME_DATE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "time_seconds",
                    section = Win11SettingsSection.TIME_LANGUAGE,
                    title = "Show seconds in taskbar clock",
                    subtitle = if (preferences.showSecondsInClock) "Seconds visible on taskbar" else "Hours and minutes only",
                    icon = Icons.Rounded.Schedule,
                    keywords = "seconds taskbar clock precision",
                    badge = if (preferences.showSecondsInClock) "On" else "Off",
                    onClick = { goToSubPage(Win11SettingsSubPage.TIME_DATE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "time_lang",
                    section = Win11SettingsSection.TIME_LANGUAGE,
                    title = "Language & region",
                    subtitle = "Locale (${Locale.getDefault().displayLanguage}) & regional formats",
                    icon = Icons.Rounded.Language,
                    keywords = "language region locale country",
                    onClick = { goToSubPage(Win11SettingsSubPage.TIME_LANGUAGE_REGION) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "time_typing",
                    section = Win11SettingsSection.TIME_LANGUAGE,
                    title = "Typing",
                    subtitle = "Keyboard layouts and input methods",
                    icon = Icons.Rounded.Keyboard,
                    keywords = "keyboard typing spellcheck",
                    onClick = { goToSubPage(Win11SettingsSubPage.TIME_TYPING) }
                )
            )

            // GAMING
            add(
                Win11SettingsEntry(
                    id = "game_perf",
                    section = Win11SettingsSection.GAMING,
                    title = "Game performance & battery",
                    subtitle = "Refresh rate (${telemetry.refreshRateHz} Hz) & unrestricted power",
                    icon = Icons.Rounded.Speed,
                    keywords = "game mode fps performance battery optimization",
                    onClick = { goToSubPage(Win11SettingsSubPage.GAME_MODE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "game_dnd",
                    section = Win11SettingsSection.GAMING,
                    title = "Do Not Disturb while playing",
                    subtitle = "Silence incoming alerts during sessions",
                    icon = Icons.Rounded.CenterFocusStrong,
                    keywords = "do not disturb focus mute alerts",
                    onClick = { goToSubPage(Win11SettingsSubPage.GAME_MODE) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "game_display",
                    section = Win11SettingsSection.GAMING,
                    title = "Display & refresh rate",
                    subtitle = "Configure screen smoothness & brightness",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "refresh rate hz screen graphics",
                    onClick = { goToSubPage(Win11SettingsSubPage.ADVANCED_DISPLAY) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "game_audio",
                    section = Win11SettingsSection.GAMING,
                    title = "Game audio & volume",
                    subtitle = "Output levels and system sound settings",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    keywords = "sound audio headphones",
                    onClick = { goToSubPage(Win11SettingsSubPage.GAME_AUDIO) }
                )
            )

            // ACCESSIBILITY
            add(
                Win11SettingsEntry(
                    id = "acc_vision",
                    section = Win11SettingsSection.ACCESSIBILITY,
                    title = "Vision, TalkBack & interaction",
                    subtitle = "Desktop text/icon size, contrast & Android accessibility",
                    icon = Icons.Rounded.AccessibilityNew,
                    keywords = "accessibility talkback font size contrast zoom",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACCESS_VISION) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "acc_captions",
                    section = Win11SettingsSection.ACCESSIBILITY,
                    title = "Captions & hearing",
                    subtitle = "System subtitles and caption styling",
                    icon = Icons.Rounded.ClosedCaption,
                    keywords = "captions subtitles hearing audio",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACCESS_CAPTIONS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "acc_display",
                    section = Win11SettingsSection.ACCESSIBILITY,
                    title = "Brightness & screen readability",
                    subtitle = "Adjust screen brightness, dark theme and night light",
                    icon = Icons.Rounded.DisplaySettings,
                    keywords = "brightness eye comfort dark theme",
                    onClick = { goToSubPage(Win11SettingsSubPage.ACCESS_VISION) }
                )
            )

            // PRIVACY & SECURITY
            add(
                Win11SettingsEntry(
                    id = "priv_security",
                    section = Win11SettingsSection.PRIVACY_SECURITY,
                    title = "Device security & screen lock",
                    subtitle = if (environmentInfo.isDeviceSecure) "Screen lock protected • PIN & biometrics" else "PIN, fingerprint, encryption & Play Protect",
                    icon = Icons.Rounded.Lock,
                    keywords = "security lockscreen pin fingerprint biometrics",
                    badge = if (environmentInfo.isDeviceSecure) "Protected" else null,
                    onClick = { goToSubPage(Win11SettingsSubPage.PRIV_SECURITY) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "priv_dashboard",
                    section = Win11SettingsSection.PRIVACY_SECURITY,
                    title = "Privacy & app permissions",
                    subtitle = "Live permission audit for Wi-Fi, Bluetooth, Brightness & Alerts",
                    icon = Icons.Rounded.Security,
                    keywords = "privacy permissions camera mic",
                    onClick = { goToSubPage(Win11SettingsSubPage.PRIV_PERMISSIONS) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "priv_location",
                    section = Win11SettingsSection.PRIVACY_SECURITY,
                    title = "Location",
                    subtitle = if (environmentInfo.isLocationEnabled) "Enabled • GPS and Wi-Fi scanning access" else "Disabled • GPS and Wi-Fi scanning access",
                    icon = Icons.Rounded.LocationOn,
                    keywords = "location gps wifi scan",
                    badge = if (environmentInfo.isLocationEnabled) "On" else "Off",
                    onClick = { goToSubPage(Win11SettingsSubPage.PRIV_LOCATION) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "priv_home_guard",
                    section = Win11SettingsSection.PRIVACY_SECURITY,
                    title = "Safe Home switch confirmation",
                    subtitle = if (preferences.safeHomeGuardEnabled) "Ask confirmation before changing default Home" else "Switch directly without confirmation dialog",
                    icon = Icons.Rounded.Home,
                    keywords = "safe home guard protection",
                    badge = if (preferences.safeHomeGuardEnabled) "On" else "Off",
                    onClick = { goToSubPage(Win11SettingsSubPage.PRIV_SECURITY) }
                )
            )

            // WINDOWS UPDATE
            add(
                Win11SettingsEntry(
                    id = "upd_check",
                    section = Win11SettingsSection.WINDOWS_UPDATE,
                    title = "Check for launcher updates",
                    subtitle = when (githubUpdateState.status) {
                        GitHubUpdateStatus.UPDATE_AVAILABLE ->
                            "New version ${githubUpdateState.latestTag ?: ""} available from ${preferences.githubRepoSlug}"
                        GitHubUpdateStatus.UP_TO_DATE ->
                            "You're up to date (v${githubUpdateState.currentVersion})"
                        GitHubUpdateStatus.CHECKING -> "Checking GitHub releases..."
                        GitHubUpdateStatus.ERROR ->
                            githubUpdateState.errorMessage ?: "Could not check releases"
                        GitHubUpdateStatus.NOT_CONFIGURED,
                        GitHubUpdateStatus.IDLE ->
                            "Tap to check ${preferences.githubRepoSlug.ifBlank { "GitHub repository" }}"
                    },
                    icon = Icons.Rounded.Refresh,
                    keywords = "update github release version check",
                    badge = updateBadge,
                    onClick = onCheckGitHubUpdates
                )
            )
            if (githubUpdateState.status == GitHubUpdateStatus.UPDATE_AVAILABLE) {
                add(
                    Win11SettingsEntry(
                        id = "upd_install",
                        section = Win11SettingsSection.WINDOWS_UPDATE,
                        title = "Download & install ${githubUpdateState.latestTag ?: "update"}",
                        subtitle = if (!githubUpdateState.apkAssetUrl.isNullOrBlank()) {
                            "Install APK release directly inside launcher"
                        } else {
                            "Open release page on GitHub"
                        },
                        icon = Icons.Rounded.Download,
                        keywords = "download install apk update",
                        badge = "Install",
                        onClick = {
                            if (!githubUpdateState.apkAssetUrl.isNullOrBlank()) {
                                onStartInAppUpdate()
                            } else {
                                onOpenGitHubRelease(false)
                            }
                        }
                    )
                )
            }
            add(
                Win11SettingsEntry(
                    id = "upd_auto",
                    section = Win11SettingsSection.WINDOWS_UPDATE,
                    title = "Auto-check updates on launch",
                    subtitle = if (preferences.autoCheckUpdates) "Automatically checks GitHub on startup" else "Manual update checks only",
                    icon = Icons.Rounded.Update,
                    keywords = "auto update startup background",
                    badge = if (preferences.autoCheckUpdates) "On" else "Off",
                    onClick = { onSetAutoCheckUpdates(!preferences.autoCheckUpdates) }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "upd_repo",
                    section = Win11SettingsSection.WINDOWS_UPDATE,
                    title = "GitHub release source",
                    subtitle = preferences.githubRepoSlug.ifBlank { "Configure owner/repo" },
                    icon = Icons.Rounded.Settings,
                    keywords = "github repo slug source",
                    onClick = { showGitHubRepoDialog = true }
                )
            )
            add(
                Win11SettingsEntry(
                    id = "upd_android",
                    section = Win11SettingsSection.WINDOWS_UPDATE,
                    title = "Android system update",
                    subtitle = "Check device OS & security patch level",
                    icon = Icons.Rounded.SystemUpdate,
                    keywords = "android os system security patch",
                    onClick = onOpenSystemUpdateSettings
                )
            )
        }
    }

    val isSearching = searchQuery.isNotBlank()
    val visibleEntries = remember(entries, activeSection, searchQuery) {
        if (isSearching) {
            filterWin11SettingsEntries(entries, searchQuery)
        } else {
            entries.filter { it.section == activeSection && !it.searchOnly }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(winColors.micaSurface)
            .testTag("win11_settings_window")
    ) {
        val isWide = maxWidth >= 560.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                Win11SettingsSidebar(
                    activeSection = activeSection,
                    isSearching = isSearching,
                    searchQuery = searchQuery,
                    userName = preferences.userName,
                    userAvatarUri = preferences.userAvatarUri,
                    deviceSubtitle = telemetry.deviceModel,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectSection = { section ->
                        searchQuery = ""
                        onSelectSection(section)
                    },
                    onPickAvatar = onPickUserAvatar,
                    onAccountHeaderClick = {
                        searchQuery = ""
                        onSelectSection(Win11SettingsSection.ACCOUNTS)
                    },
                    modifier = Modifier
                        .width(228.dp)
                        .fillMaxHeight()
                )
            }

            if (!isSearching &&
                (activeSubPage == Win11SettingsSubPage.DISPLAY ||
                    activeSubPage == Win11SettingsSubPage.ADVANCED_DISPLAY ||
                    activeSubPage == Win11SettingsSubPage.GRAPHICS)
            ) {
                Win11DisplaySettingsSubPage(
                    subPage = activeSubPage,
                    isWide = isWide,
                    preferences = preferences,
                    telemetry = telemetry,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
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
                    onOpenBatteryOptimizationSettings = onOpenBatteryOptimizationSettings,
                    onOpenAllAppsSettings = onOpenAllAppsSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else if (!isSearching &&
                (activeSubPage == Win11SettingsSubPage.SOUND ||
                    activeSubPage == Win11SettingsSubPage.NOTIFICATIONS ||
                    activeSubPage == Win11SettingsSubPage.FOCUS ||
                    activeSubPage == Win11SettingsSubPage.POWER_BATTERY ||
                    activeSubPage == Win11SettingsSubPage.STORAGE ||
                    activeSubPage == Win11SettingsSubPage.NEARBY_CAST ||
                    activeSubPage == Win11SettingsSubPage.ABOUT)
            ) {
                Win11SystemSubPages(
                    subPage = activeSubPage,
                    isWide = isWide,
                    preferences = preferences,
                    telemetry = telemetry,
                    githubUpdateState = githubUpdateState,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
                    onToggleMute = onToggleMute,
                    onMediaVolumeChange = onMediaVolumeChange,
                    onRingVolumeChange = onRingVolumeChange,
                    onAlarmVolumeChange = onAlarmVolumeChange,
                    onRingerModeSelect = onRingerModeSelect,
                    onBrightnessChange = onBrightnessChange,
                    onSetNotificationsEnabled = onSetNotificationsEnabled,
                    onSetShowTrayNotificationDot = onSetShowTrayNotificationDot,
                    onSetUpdateAlertsEnabled = onSetUpdateAlertsEnabled,
                    onSetFocusHideNotificationDot = onSetFocusHideNotificationDot,
                    onClearUpdateCache = onClearUpdateCache,
                    onSetNearbySharingMode = onSetNearbySharingMode,
                    onToggleWifiOrPanel = onToggleWifiOrPanel,
                    onSetUserName = onSetUserName,
                    onShowMessage = onShowMessage,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else if (!isSearching &&
                (activeSubPage == Win11SettingsSubPage.APPS_INSTALLED ||
                    activeSubPage == Win11SettingsSubPage.APPS_ANDROID_SETTINGS ||
                    activeSubPage == Win11SettingsSubPage.APPS_DEFAULT_HOME ||
                    activeSubPage == Win11SettingsSubPage.APPS_DEFAULT_APPS)
            ) {
                Win11AppsSubPages(
                    subPage = activeSubPage,
                    isWide = isWide,
                    preferences = preferences,
                    installedApps = installedApps,
                    workProfileStatus = workProfileStatus,
                    homeLauncherStatus = homeLauncherStatus,
                    environmentInfo = environmentInfo,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
                    onLaunchApp = onLaunchApp,
                    onToggleDesktopApp = onToggleDesktopApp,
                    onTogglePinStart = onTogglePinStart,
                    onTogglePinTaskbar = onTogglePinTaskbar,
                    onOpenAppInfo = onOpenAppInfo,
                    onOpenAppInfoByPackage = onOpenAppInfoByPackage,
                    onOpenAllAppsSettings = onOpenAllAppsSettings,
                    onRequestSafeHomeSwitch = onRequestSafeHomeSwitch,
                    onSetSafeHomeGuard = onSetSafeHomeGuard,
                    onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
                    onOpenFallbackLauncher = onOpenFallbackLauncher,
                    onOpenDefaultAppsSettings = onOpenDefaultAppsSettings,
                    onToggleWorkProfilePaused = onToggleWorkProfilePaused,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else if (!isSearching &&
                (activeSubPage == Win11SettingsSubPage.BT_DEVICES ||
                    activeSubPage == Win11SettingsSubPage.BT_DISPLAYS ||
                    activeSubPage == Win11SettingsSubPage.BT_INPUT ||
                    activeSubPage == Win11SettingsSubPage.BT_HARDWARE ||
                    activeSubPage == Win11SettingsSubPage.NET_WIFI ||
                    activeSubPage == Win11SettingsSubPage.NET_CELLULAR ||
                    activeSubPage == Win11SettingsSubPage.NET_AIRPLANE ||
                    activeSubPage == Win11SettingsSubPage.NET_HOTSPOT ||
                    activeSubPage == Win11SettingsSubPage.NET_VPN)
            ) {
                Win11ConnectivitySubPages(
                    subPage = activeSubPage,
                    isWide = isWide,
                    telemetry = telemetry,
                    environmentInfo = environmentInfo,
                    wifiScanState = wifiScanState,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
                    onOpenBluetoothSettings = onOpenBluetoothSettings,
                    onOpenCastSettings = onOpenCastSettings,
                    onOpenInputKeyboardSettings = onOpenInputKeyboardSettings,
                    onOpenSystemSettings = onOpenSystemSettings,
                    onToggleWifiOrPanel = onToggleWifiOrPanel,
                    onOpenWifiPanel = onOpenWifiPanel,
                    onOpenWifiSettings = onOpenWifiSettings,
                    onStartWifiScan = onStartWifiScan,
                    onStopWifiScan = onStopWifiScan,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onOpenLocationSettings = onOpenLocationSettings,
                    onOpenCellularNetworkSettings = onOpenCellularNetworkSettings,
                    onOpenAirplaneModeSettings = onOpenAirplaneModeSettings,
                    onOpenHotspotTetheringSettings = onOpenHotspotTetheringSettings,
                    onOpenVpnSettings = onOpenVpnSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else if (!isSearching && activeSubPage == Win11SettingsSubPage.PERS_TASKBAR) {
                Win11TaskbarSubPage(
                    isWide = isWide,
                    preferences = preferences,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
                    onSetHideStatusBar = onSetHideStatusBar,
                    onSetHideNavBar = onSetHideNavBar,
                    onSetTaskbarAlignment = onSetTaskbarAlignment,
                    onSetTaskbarHeightDp = onSetTaskbarHeightDp,
                    onSetTaskbarStyle = onSetTaskbarStyle,
                    onSetTaskbarIconSize = onSetTaskbarIconSize,
                    onSetTaskbarOpacity = onSetTaskbarOpacity,
                    onSetTaskbarShowDivider = onSetTaskbarShowDivider,
                    onSetTaskbarShowActiveIndicator = onSetTaskbarShowActiveIndicator,
                    onSetTaskbarSearchMode = onSetTaskbarSearchMode,
                    onSetShowTaskView = onSetShowTaskView,
                    onSetShowFileExplorer = onSetShowFileExplorer,
                    onSetShowPinnedApps = onSetShowPinnedApps,
                    onSetShowHiddenTray = onSetShowHiddenTray,
                    onSetShowTrayNetwork = onSetShowTrayNetwork,
                    onSetShowTrayVolume = onSetShowTrayVolume,
                    onSetShowTrayBattery = onSetShowTrayBattery,
                    onSetShowTrayBatteryPercent = onSetShowTrayBatteryPercent,
                    onSetShowTrayClock = onSetShowTrayClock,
                    onSetShowTrayDate = onSetShowTrayDate,
                    onSetShowTrayNotificationDot = onSetShowTrayNotificationDot,
                    onSet24HourClock = onSet24HourClock,
                    onSetShowSeconds = onSetShowSeconds,
                    onSetShowDesktopButton = onSetShowDesktopButton,
                    onResetTaskbarDefaults = onResetTaskbarDefaults,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else if (!isSearching && activeSubPage != Win11SettingsSubPage.NONE) {
                Win11OtherSettingsSubPages(
                    subPage = activeSubPage,
                    isWide = isWide,
                    preferences = preferences,
                    telemetry = telemetry,
                    workProfileStatus = workProfileStatus,
                    environmentInfo = environmentInfo,
                    currentTimeMillis = currentTimeMillis,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onNavigateSubPage = onNavigateSubPage,
                    onSelectWallpaper = onSelectWallpaper,
                    onPickCustomWallpaper = onPickCustomWallpaper,
                    onSetDarkTheme = onSetDarkTheme,
                    onSetNightLightEnabled = onSetNightLightEnabled,
                    onSetNightLightWarmth = onSetNightLightWarmth,
                    onSetUserName = onSetUserName,
                    onPickUserAvatar = onPickUserAvatar,
                    onClearUserAvatar = onClearUserAvatar,
                    onSignOutUser = onSignOutUser,
                    onToggleWorkProfilePaused = onToggleWorkProfilePaused,
                    onOpenAndroidAccountsSettings = onOpenAndroidAccountsSettings,
                    onSet24HourClock = onSet24HourClock,
                    onSetShowSeconds = onSetShowSeconds,
                    onOpenDateTimeSettings = onOpenDateTimeSettings,
                    onOpenLanguageRegionSettings = onOpenLanguageRegionSettings,
                    onOpenInputKeyboardSettings = onOpenInputKeyboardSettings,
                    onOpenBatteryOptimizationSettings = onOpenBatteryOptimizationSettings,
                    onOpenFocusDndSettings = onOpenFocusDndSettings,
                    onToggleMute = onToggleMute,
                    onMediaVolumeChange = onMediaVolumeChange,
                    onOpenSoundSettings = onOpenSoundSettings,
                    onSetDesktopIconSize = onSetDesktopIconSize,
                    onOpenAccessibilitySettings = onOpenAccessibilitySettings,
                    onOpenCaptioningSettings = onOpenCaptioningSettings,
                    onSetSafeHomeGuard = onSetSafeHomeGuard,
                    onOpenSecuritySettings = onOpenSecuritySettings,
                    onOpenPrivacySettings = onOpenPrivacySettings,
                    onOpenLocationSettings = onOpenLocationSettings,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            } else {
                Win11SettingsDetailPane(
                    activeSection = activeSection,
                    isWide = isWide,
                    isSearching = isSearching,
                    searchQuery = searchQuery,
                    visibleEntries = visibleEntries,
                    preferences = preferences,
                    telemetry = telemetry,
                    githubUpdateState = githubUpdateState,
                    isRenamingHero = isRenamingHero,
                    onToggleDrawer = { isDrawerOpen = !isDrawerOpen },
                    onToggleRenameHero = { isRenamingHero = it },
                    onSaveUserName = { newName ->
                        val cleaned = newName.trim()
                        if (cleaned.isNotEmpty()) {
                            onSetUserName(cleaned)
                        }
                        isRenamingHero = false
                    },
                    onPickAvatar = onPickUserAvatar,
                    onJumpToUpdate = { onSelectSection(Win11SettingsSection.WINDOWS_UPDATE) },
                    onOpenStorage = { onNavigateSubPage(Win11SettingsSubPage.STORAGE) },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        }

        // Collapsible drawer on phones / narrow windows
        if (!isWide) {
            AnimatedVisibility(
                visible = isDrawerOpen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { isDrawerOpen = false }
                )
            }
            AnimatedVisibility(
                visible = isDrawerOpen,
                enter = slideInHorizontally { -it } + fadeIn(),
                exit = slideOutHorizontally { -it } + fadeOut()
            ) {
                Win11SettingsSidebar(
                    activeSection = activeSection,
                    isSearching = isSearching,
                    searchQuery = searchQuery,
                    userName = preferences.userName,
                    userAvatarUri = preferences.userAvatarUri,
                    deviceSubtitle = telemetry.deviceModel,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectSection = { section ->
                        searchQuery = ""
                        onSelectSection(section)
                        isDrawerOpen = false
                    },
                    onPickAvatar = {
                        isDrawerOpen = false
                        onPickUserAvatar()
                    },
                    onAccountHeaderClick = {
                        searchQuery = ""
                        onSelectSection(Win11SettingsSection.ACCOUNTS)
                        isDrawerOpen = false
                    },
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(winColors.micaSurface)
                        .border(1.dp, winColors.border)
                        .testTag("settings_mobile_drawer")
                )
            }
        }
    }

    if (showGitHubRepoDialog) {
        Win11GitHubRepoDialog(
            initialSlug = preferences.githubRepoSlug,
            onSave = { slug ->
                onSaveAndCheckGitHubRepo(slug)
                showGitHubRepoDialog = false
            },
            onDismiss = { showGitHubRepoDialog = false }
        )
    }
}

@Composable
private fun Win11SettingsSidebar(
    activeSection: Win11SettingsSection,
    isSearching: Boolean,
    searchQuery: String,
    userName: String,
    userAvatarUri: String?,
    deviceSubtitle: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectSection: (Win11SettingsSection) -> Unit,
    onPickAvatar: () -> Unit,
    onAccountHeaderClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var searchFocused by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .padding(start = 10.dp, end = 8.dp, top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // User profile header matching Windows 11 Settings
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAccountHeaderClick)
                .padding(horizontal = 6.dp, vertical = 6.dp)
                .testTag("settings_sidebar_profile"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onPickAvatar)
                    .testTag("settings_sidebar_avatar"),
                contentAlignment = Alignment.Center
            ) {
                Win11UserAvatar(avatarUri = userAvatarUri, size = 44.dp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = userName,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = deviceSubtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = winColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Windows 11 "Find a setting" search field with bottom accent bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(winColors.searchFieldBg)
                .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Find a setting",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                            color = winColors.textSecondary
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = winColors.textPrimary,
                            fontSize = 13.sp
                        ),
                        cursorBrush = SolidColor(winColors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { searchFocused = it.isFocused }
                            .testTag("settings_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.testTag("settings_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = winColors.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = winColors.textSecondary,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (searchFocused || searchQuery.isNotEmpty()) 2.dp else 1.dp)
                    .background(
                        if (searchFocused || searchQuery.isNotEmpty()) winColors.accent else winColors.subtleBorder
                    )
            )
        }

        // Scrollable 11 Windows 11 category tabs
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Win11SettingsSection.entries.forEach { section ->
                val selected = !isSearching && section == activeSection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) winColors.cardSurface else Color.Transparent)
                        .clickable { onSelectSection(section) }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("settings_tab_${section.name}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(16.dp)
                            .clip(CircleShape)
                            .background(if (selected) winColors.accent else Color.Transparent)
                    )
                    Icon(
                        imageVector = sectionIcon(section),
                        contentDescription = null,
                        tint = if (selected) winColors.accent else winColors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = section.label,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        ),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Win11SettingsDetailPane(
    activeSection: Win11SettingsSection,
    isWide: Boolean,
    isSearching: Boolean,
    searchQuery: String,
    visibleEntries: List<Win11SettingsEntry>,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    githubUpdateState: GitHubUpdateState,
    isRenamingHero: Boolean,
    onToggleDrawer: () -> Unit,
    onToggleRenameHero: (Boolean) -> Unit,
    onSaveUserName: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onJumpToUpdate: () -> Unit,
    onOpenStorage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current

    Column(
        modifier = modifier
            .padding(horizontal = if (isWide) 20.dp else 14.dp)
    ) {
        // Large Windows 11 section heading + drawer menu trigger on phones
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                text = if (isSearching) "Search results" else activeSection.label,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        val detailScrollState = rememberScrollState()
        androidx.compose.runtime.LaunchedEffect(activeSection, isSearching) {
            detailScrollState.scrollTo(0)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(detailScrollState)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!isSearching && activeSection == Win11SettingsSection.SYSTEM) {
                Win11SystemHeroCard(
                    preferences = preferences,
                    telemetry = telemetry,
                    githubUpdateState = githubUpdateState,
                    isRenaming = isRenamingHero,
                    onToggleRename = onToggleRenameHero,
                    onSaveName = onSaveUserName,
                    onPickAvatar = onPickAvatar,
                    onJumpToUpdate = onJumpToUpdate,
                    onOpenStorage = onOpenStorage
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (isSearching && visibleEntries.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = winColors.textSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "No settings found for \"$searchQuery\"",
                        style = MaterialTheme.typography.bodyMedium,
                        color = winColors.textSecondary
                    )
                }
            } else {
                visibleEntries.forEach { entry ->
                    androidx.compose.runtime.key(entry.id) {
                        Win11SettingRowCard(
                            entry = entry,
                            showCategoryTag = isSearching
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Win11SystemHeroCard(
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    githubUpdateState: GitHubUpdateState,
    isRenaming: Boolean,
    onToggleRename: (Boolean) -> Unit,
    onSaveName: (String) -> Unit,
    onPickAvatar: () -> Unit,
    onJumpToUpdate: () -> Unit,
    onOpenStorage: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var nameDraft by remember(preferences.userName, isRenaming) {
        mutableStateOf(preferences.userName)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("settings_system_hero_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Framed active wallpaper thumbnail + clickable avatar overlay badge
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(60.dp)
                    .testTag("settings_hero_preview_box")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp))
                        .border(2.dp, winColors.border, RoundedCornerShape(6.dp))
                        .clickable(onClick = onPickAvatar)
                ) {
                    if (preferences.wallpaperOption == WallpaperOption.CUSTOM_URI &&
                        !preferences.customWallpaperUri.isNullOrBlank()
                    ) {
                        AsyncImage(
                            model = preferences.customWallpaperUri,
                            contentDescription = "Active wallpaper",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val resId = when (preferences.wallpaperOption) {
                            WallpaperOption.BLOOM_DARK, WallpaperOption.CUSTOM_URI -> R.drawable.img_win11_bloom_dark
                            WallpaperOption.BLOOM_LIGHT -> R.drawable.img_win11_bloom_light
                            WallpaperOption.CAPTURED_FLOW -> R.drawable.img_win11_captured_flow
                        }
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = "Active wallpaper",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onPickAvatar)
                        .padding(4.dp),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Win11UserAvatar(
                        avatarUri = preferences.userAvatarUri,
                        size = 24.dp,
                        modifier = Modifier.border(1.5.dp, winColors.micaSurface, CircleShape)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = preferences.userName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${telemetry.deviceModel} • ${telemetry.androidVersion}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = winColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isRenaming) "Cancel" else "Rename",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = winColors.accent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(4.dp))
                            .clickable { onToggleRename(!isRenaming) }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("settings_hero_rename_button")
                    )
                    Text(
                        text = "Change avatar",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = winColors.accent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(4.dp))
                            .clickable(onClick = onPickAvatar)
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                            .testTag("settings_hero_avatar_button")
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = isRenaming,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(winColors.cardSurface)
                    .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text("Device / Account name") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("settings_hero_rename_input")
                )
                Button(
                    onClick = { onSaveName(nameDraft) },
                    enabled = nameDraft.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                    modifier = Modifier.testTag("settings_hero_rename_save")
                ) {
                    Text("Save")
                }
            }
        }

        // Quick status strip matching Microsoft 365 / Windows Update summary under hero
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenStorage)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storage,
                    contentDescription = null,
                    tint = winColors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Storage",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = String.format(
                            Locale.getDefault(),
                            "%.0f / %.0f GB used",
                            telemetry.usedStorageGb,
                            telemetry.totalStorageGb
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = winColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onJumpToUpdate)
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Update,
                    contentDescription = null,
                    tint = winColors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = "Windows Update",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = when (githubUpdateState.status) {
                            GitHubUpdateStatus.UPDATE_AVAILABLE -> "Update ${githubUpdateState.latestTag ?: ""} ready"
                            GitHubUpdateStatus.UP_TO_DATE -> "Up to date • v${githubUpdateState.currentVersion}"
                            else -> "v${githubUpdateState.currentVersion}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = winColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun Win11SettingRowCard(
    entry: Win11SettingsEntry,
    showCategoryTag: Boolean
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
            .clickable(onClick = entry.onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("settings_row_${entry.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = entry.icon,
            contentDescription = null,
            tint = winColors.textPrimary.copy(alpha = 0.88f),
            modifier = Modifier.size(20.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = entry.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (showCategoryTag) "${entry.section.label} • ${entry.subtitle}" else entry.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = winColors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!entry.badge.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(winColors.accent.copy(alpha = 0.16f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = entry.badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.accent
                )
            }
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
private fun Win11GitHubRepoDialog(
    initialSlug: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var draft by remember(initialSlug) { mutableStateOf(initialSlug) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = winColors.micaSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, winColors.border, RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "GitHub release source",
                    style = MaterialTheme.typography.titleMedium,
                    color = winColors.textPrimary
                )
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("owner/repository") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(draft) },
                        colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft)
                    ) {
                        Text("Save & Check")
                    }
                }
            }
        }
    }
}
