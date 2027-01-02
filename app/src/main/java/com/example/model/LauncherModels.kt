package com.example.model

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap

@Immutable
data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: ImageBitmap?,
    val isSystemApp: Boolean = false,
    val isWorkProfile: Boolean = false,
    val userSerialNumber: Long = 0L
) {
    /**
     * Backward-compatible unique key: Personal apps stay as bare packageName so existing
     * DataStore pins remain valid, while Work Profile apps are namespaced by profile serial.
     */
    val appKey: String
        get() = if (isWorkProfile) "work:${userSerialNumber}:${packageName}" else packageName
}

@Immutable
data class WorkProfileStatus(
    val hasWorkProfile: Boolean = false,
    val isPaused: Boolean = false,
    val workProfileSerial: Long? = null
)

enum class ShortcutKind {
    THIS_PC,
    USER_FILES,
    BROWSER,
    SETTINGS,
    RECYCLE_BIN,
    APP
}

@Immutable
data class DesktopShortcut(
    val id: String,
    val label: String,
    val kind: ShortcutKind,
    val packageName: String? = null,
    val app: InstalledApp? = null
)

@Immutable
data class DesktopPage(
    val id: String,
    val title: String
)

@Immutable
data class DesktopGridCell(
    val col: Int,
    val row: Int
)

@Immutable
data class DesktopWidget(
    val appWidgetId: Int,
    val providerPackage: String,
    val providerClass: String,
    val label: String,
    val xDp: Float = 24f,
    val yDp: Float = 24f,
    val widthDp: Float = 240f,
    val heightDp: Float = 150f,
    val minWidthDp: Int = 96,
    val minHeightDp: Int = 72,
    val pageIndex: Int = 0
)

@Immutable
data class AppWidgetItem(
    val providerPackage: String,
    val providerClass: String,
    val appName: String,
    val widgetLabel: String,
    val defaultWidthDp: Float,
    val defaultHeightDp: Float,
    val minWidthDp: Int,
    val minHeightDp: Int,
    val previewBitmap: ImageBitmap? = null,
    val appIcon: ImageBitmap? = null,
    val providerInfo: AppWidgetProviderInfo? = null
)

enum class WallpaperOption(val displayName: String) {
    BLOOM_DARK("Bloom Dark"),
    BLOOM_LIGHT("Bloom Light"),
    CAPTURED_FLOW("Captured Flow"),
    CUSTOM_URI("Custom Photo")
}

enum class DesktopIconSize(val label: String, val iconDp: Int, val cellWidthDp: Int, val cellHeightDp: Int) {
    SMALL("Small icons", 38, 76, 84),
    MEDIUM("Medium icons", 46, 86, 94),
    LARGE("Large icons", 56, 98, 106)
}

enum class TaskbarAlignment(val label: String) {
    CENTER("Center"),
    LEFT("Left")
}

enum class TaskbarStyle(val label: String) {
    DOCKED("Docked"),
    FLOATING("Floating")
}

enum class TaskbarIconSize(val label: String, val iconDp: Int, val appIconDp: Int) {
    SMALL("Small", 18, 22),
    MEDIUM("Medium", 22, 26),
    LARGE("Large", 26, 30)
}

enum class TaskbarSearchMode(val label: String) {
    AUTO("Auto"),
    ICON_ONLY("Icon"),
    SEARCH_BOX("Search Box"),
    HIDDEN("Hidden")
}

enum class ActivePanel {
    NONE,
    START_MENU,
    SEARCH,
    WIFI,
    SOUND,
    BATTERY,
    QUICK_SETTINGS,
    CALENDAR_NOTIFICATIONS,
    TASK_VIEW,
    HIDDEN_TRAY
}

enum class StartupStage {
    BOOTING,
    LOGIN,
    SIGNING_IN,
    READY
}

enum class DesktopWindowType(val defaultTitle: String) {
    FILE_EXPLORER("File Explorer"),
    THIS_PC("This PC"),
    USER_FILES("User Files"),
    SETTINGS_PERSONALIZE("Settings")
}

enum class Win11SettingsSection(val label: String) {
    SYSTEM("System"),
    BLUETOOTH("Bluetooth & devices"),
    NETWORK("Network & internet"),
    PERSONALIZATION("Personalization"),
    APPS("Apps"),
    ACCOUNTS("Accounts"),
    TIME_LANGUAGE("Time & language"),
    GAMING("Gaming"),
    ACCESSIBILITY("Accessibility"),
    PRIVACY_SECURITY("Privacy & security"),
    WINDOWS_UPDATE("Windows Update")
}

enum class Win11SettingsSubPage {
    NONE,
    DISPLAY,
    ADVANCED_DISPLAY,
    GRAPHICS,
    SOUND,
    NOTIFICATIONS,
    FOCUS,
    POWER_BATTERY,
    STORAGE,
    NEARBY_CAST,
    ABOUT,
    BT_DEVICES,
    BT_DISPLAYS,
    BT_INPUT,
    BT_HARDWARE,
    NET_WIFI,
    NET_CELLULAR,
    NET_AIRPLANE,
    NET_HOTSPOT,
    NET_VPN,
    PERS_BACKGROUND,
    PERS_COLORS,
    PERS_TASKBAR,
    APPS_INSTALLED,
    APPS_ANDROID_SETTINGS,
    APPS_DEFAULT_HOME,
    APPS_DEFAULT_APPS,
    ACC_YOUR_INFO,
    ACC_EMAIL_SYNC,
    TIME_DATE,
    TIME_LANGUAGE_REGION,
    TIME_TYPING,
    GAME_MODE,
    GAME_AUDIO,
    ACCESS_VISION,
    ACCESS_CAPTIONS,
    PRIV_SECURITY,
    PRIV_PERMISSIONS,
    PRIV_LOCATION
}

fun Win11SettingsSubPage.parentSection(): Win11SettingsSection? = when (this) {
    Win11SettingsSubPage.NONE -> null
    Win11SettingsSubPage.DISPLAY,
    Win11SettingsSubPage.ADVANCED_DISPLAY,
    Win11SettingsSubPage.GRAPHICS,
    Win11SettingsSubPage.SOUND,
    Win11SettingsSubPage.NOTIFICATIONS,
    Win11SettingsSubPage.FOCUS,
    Win11SettingsSubPage.POWER_BATTERY,
    Win11SettingsSubPage.STORAGE,
    Win11SettingsSubPage.NEARBY_CAST,
    Win11SettingsSubPage.ABOUT -> Win11SettingsSection.SYSTEM

    Win11SettingsSubPage.BT_DEVICES,
    Win11SettingsSubPage.BT_DISPLAYS,
    Win11SettingsSubPage.BT_INPUT,
    Win11SettingsSubPage.BT_HARDWARE -> Win11SettingsSection.BLUETOOTH

    Win11SettingsSubPage.NET_WIFI,
    Win11SettingsSubPage.NET_CELLULAR,
    Win11SettingsSubPage.NET_AIRPLANE,
    Win11SettingsSubPage.NET_HOTSPOT,
    Win11SettingsSubPage.NET_VPN -> Win11SettingsSection.NETWORK

    Win11SettingsSubPage.PERS_BACKGROUND,
    Win11SettingsSubPage.PERS_COLORS,
    Win11SettingsSubPage.PERS_TASKBAR -> Win11SettingsSection.PERSONALIZATION

    Win11SettingsSubPage.APPS_INSTALLED,
    Win11SettingsSubPage.APPS_ANDROID_SETTINGS,
    Win11SettingsSubPage.APPS_DEFAULT_HOME,
    Win11SettingsSubPage.APPS_DEFAULT_APPS -> Win11SettingsSection.APPS

    Win11SettingsSubPage.ACC_YOUR_INFO,
    Win11SettingsSubPage.ACC_EMAIL_SYNC -> Win11SettingsSection.ACCOUNTS

    Win11SettingsSubPage.TIME_DATE,
    Win11SettingsSubPage.TIME_LANGUAGE_REGION,
    Win11SettingsSubPage.TIME_TYPING -> Win11SettingsSection.TIME_LANGUAGE

    Win11SettingsSubPage.GAME_MODE,
    Win11SettingsSubPage.GAME_AUDIO -> Win11SettingsSection.GAMING

    Win11SettingsSubPage.ACCESS_VISION,
    Win11SettingsSubPage.ACCESS_CAPTIONS -> Win11SettingsSection.ACCESSIBILITY

    Win11SettingsSubPage.PRIV_SECURITY,
    Win11SettingsSubPage.PRIV_PERMISSIONS,
    Win11SettingsSubPage.PRIV_LOCATION -> Win11SettingsSection.PRIVACY_SECURITY
}

enum class NearbySharingMode(val label: String) {
    OFF("Off"),
    MY_DEVICES("My devices only"),
    EVERYONE("Everyone nearby")
}

enum class DisplayOrientationMode(val label: String) {
    AUTO("Auto (System)"),
    LANDSCAPE("Landscape"),
    PORTRAIT("Portrait"),
    REVERSE_LANDSCAPE("Landscape (flipped)")
}

@Immutable
data class DesktopWindowState(
    val type: DesktopWindowType,
    val title: String = type.defaultTitle,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false
)

@Immutable
data class WifiConnectionDetails(
    val isWifiEnabled: Boolean = false,
    val isConnected: Boolean = false,
    val ssid: String? = null,
    val linkSpeedMbps: Int? = null,
    val frequencyMhz: Int? = null,
    val signalLevel: Int = 0,
    val ipAddress: String? = null,
    val bssid: String? = null,
    val wifiStandardLabel: String? = null,
    val gatewayAddress: String? = null,
    val dnsServersLabel: String? = null,
    val securitySummary: String? = null
)

@Immutable
data class WifiNetworkItem(
    val ssid: String,
    val bssid: String,
    val signalLevel: Int = 0,
    val frequencyMhz: Int? = null,
    val isSecured: Boolean = false,
    val isConnected: Boolean = false
)

@Immutable
data class WifiScanState(
    val networks: List<WifiNetworkItem> = emptyList(),
    val isScanning: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val isLocationEnabled: Boolean = true,
    val statusMessage: String? = null
)

@Immutable
data class BluetoothDeviceItem(
    val name: String,
    val address: String,
    val categoryLabel: String = "Paired device",
    val isPaired: Boolean = true
)

@Immutable
data class BluetoothDetails(
    val hasAdapter: Boolean = false,
    val isEnabled: Boolean = false,
    val hasPermission: Boolean = false,
    val hasScanPermission: Boolean = false,
    val pairedDevices: List<BluetoothDeviceItem> = emptyList()
)

@Immutable
data class BluetoothScanState(
    val isScanning: Boolean = false,
    val discoveredDevices: List<BluetoothDeviceItem> = emptyList(),
    val statusMessage: String? = null
)

enum class RingerModeOption(val label: String) {
    NORMAL("Normal"),
    VIBRATE("Vibrate"),
    SILENT("Silent")
}

@Immutable
data class SystemTelemetry(
    val batteryPercent: Int = 85,
    val isCharging: Boolean = false,
    val batteryPlugSource: String? = null,
    val batteryHealth: String? = null,
    val batteryTemperatureC: Float? = null,
    val batteryVoltageMv: Int? = null,
    val isWifiConnected: Boolean = true,
    val isCellularConnected: Boolean = false,
    val networkLabel: String = "Wi-Fi",
    val mediaVolume: Int = 7,
    val maxMediaVolume: Int = 15,
    val isMuted: Boolean = false,
    val ringVolume: Int = 5,
    val maxRingVolume: Int = 7,
    val alarmVolume: Int = 5,
    val maxAlarmVolume: Int = 7,
    val ringerMode: RingerModeOption = RingerModeOption.NORMAL,
    val brightnessLevel: Int = 140,
    val canWriteBrightness: Boolean = false,
    val isBluetoothEnabled: Boolean = false,
    val wifiDetails: WifiConnectionDetails = WifiConnectionDetails(),
    val bluetoothDetails: BluetoothDetails = BluetoothDetails(),
    val hasTorch: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val torchMaxStrength: Int = 1,
    val torchStrength: Int = 1,
    val isTorchSosActive: Boolean = false,
    val totalRamMb: Long = 8192L,
    val availableRamMb: Long = 4096L,
    val totalStorageGb: Float = 128f,
    val usedStorageGb: Float = 42f,
    val deviceModel: String = "Android PC",
    val androidVersion: String = "15",
    val screenWidthPx: Int = 1080,
    val screenHeightPx: Int = 2400,
    val densityDpi: Int = 420,
    val refreshRateHz: Int = 60,
    val isHdrSupported: Boolean = false,
    val hdrTypesLabel: String = "SDR (Standard)",
    val connectedDisplaysCount: Int = 1
)

@Immutable
data class LauncherPreferences(
    val isDarkTheme: Boolean = true,
    val wallpaperOption: WallpaperOption = WallpaperOption.BLOOM_DARK,
    val customWallpaperUri: String? = null,
    val desktopIconSize: DesktopIconSize = DesktopIconSize.MEDIUM,
    val taskbarAlignment: TaskbarAlignment = TaskbarAlignment.CENTER,
    val taskbarHeightDp: Int = 54,
    val taskbarStyle: TaskbarStyle = TaskbarStyle.DOCKED,
    val taskbarIconSize: TaskbarIconSize = TaskbarIconSize.MEDIUM,
    val taskbarOpacity: Float = 0.90f,
    val taskbarShowDivider: Boolean = true,
    val taskbarShowActiveIndicator: Boolean = true,
    val taskbarSearchMode: TaskbarSearchMode = TaskbarSearchMode.AUTO,
    val showTaskViewInTaskbar: Boolean = true,
    val showFileExplorerInTaskbar: Boolean = true,
    val showPinnedAppsInTaskbar: Boolean = true,
    val showHiddenTrayInTaskbar: Boolean = true,
    val showTrayNetwork: Boolean = true,
    val showTrayVolume: Boolean = true,
    val showTrayBattery: Boolean = true,
    val showTrayBatteryPercent: Boolean = true,
    val showTrayClock: Boolean = true,
    val showTrayDate: Boolean = true,
    val showTrayNotificationDot: Boolean = true,
    val showDesktopButtonInTaskbar: Boolean = true,
    val use24HourClock: Boolean = true,
    val showSecondsInClock: Boolean = false,
    val hideSystemStatusBar: Boolean = false,
    val hideSystemNavBar: Boolean = false,
    val userName: String = "Administrator",
    val userAvatarUri: String? = null,
    val pinnedStartPackages: List<String> = emptyList(),
    val pinnedTaskbarPackages: List<String> = emptyList(),
    val desktopAppPackages: List<String> = emptyList(),
    val recentAppPackages: List<String> = emptyList(),
    val hiddenDefaultShortcuts: Set<String> = emptySet(),
    val sortAlphabetically: Boolean = false,
    val safeHomeGuardEnabled: Boolean = true,
    val githubRepoSlug: String = "",
    val autoCheckUpdates: Boolean = true,
    val desktopShortcutOrder: List<String> = emptyList(),
    val desktopWidgets: List<DesktopWidget> = emptyList(),
    val nightLightEnabled: Boolean = false,
    val nightLightWarmth: Float = 0.35f,
    val displayOrientation: DisplayOrientationMode = DisplayOrientationMode.AUTO,
    val desktopGridColumns: Int = 0,
    val desktopGridRows: Int = 0,
    val desktopScale: Float = 1.0f,
    val desktopPages: List<DesktopPage> = listOf(DesktopPage(id = "desktop_1", title = "Desktop 1")),
    val activeDesktopPage: Int = 0,
    val desktopShortcutPages: Map<String, Int> = emptyMap(),
    val desktopShortcutPositions: Map<String, DesktopGridCell> = emptyMap(),
    val notificationsEnabled: Boolean = true,
    val updateAlertsEnabled: Boolean = true,
    val focusHideNotificationDot: Boolean = true,
    val nearbySharingMode: NearbySharingMode = NearbySharingMode.MY_DEVICES
)

@Immutable
data class HomeLauncherStatus(
    val isDefaultHome: Boolean = false,
    val currentDefaultHomeLabel: String = "System Launcher",
    val currentDefaultHomePackage: String? = null,
    val otherHomeLaunchers: List<InstalledApp> = emptyList()
)

enum class GitHubUpdateStatus {
    IDLE,
    CHECKING,
    UPDATE_AVAILABLE,
    UP_TO_DATE,
    NOT_CONFIGURED,
    ERROR
}

enum class InAppUpdateStage {
    NONE,
    PERMISSION_REQUIRED,
    DOWNLOADING,
    VERIFYING,
    INSTALLING,
    CLEANING_UP,
    INSTALLED_SUCCESS,
    FAILED
}

@Immutable
data class GitHubUpdateState(
    val status: GitHubUpdateStatus = GitHubUpdateStatus.IDLE,
    val currentVersion: String = "1.0",
    val latestTag: String? = null,
    val releaseTitle: String? = null,
    val releaseNotes: String? = null,
    val releaseUrl: String? = null,
    val apkAssetUrl: String? = null,
    val apkSizeBytes: Long = 0L,
    val publishedAt: String? = null,
    val errorMessage: String? = null,
    val lastCheckedMillis: Long? = null,
    val inAppStage: InAppUpdateStage = InAppUpdateStage.NONE,
    val downloadProgress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val installProgress: Float = 0f,
    val downloadedApkPath: String? = null,
    val cleanedUpAfterInstall: Boolean = false
)

@Immutable
data class ContextMenuRequest(
    val shortcut: DesktopShortcut? = null,
    val app: InstalledApp? = null,
    val isDesktopBackground: Boolean = false
)

@Immutable
data class DefaultAppEntry(
    val categoryId: String,
    val categoryTitle: String,
    val appLabel: String,
    val packageName: String?,
    val isConfigured: Boolean
)

@Immutable
data class PermissionAuditEntry(
    val id: String,
    val title: String,
    val description: String,
    val isGranted: Boolean,
    val statusLabel: String
)

@Immutable
data class SettingsEnvironmentInfo(
    val defaultApps: List<DefaultAppEntry> = emptyList(),
    val permissionAudit: List<PermissionAuditEntry> = emptyList(),
    val enabledInputMethods: List<String> = emptyList(),
    val isLocationEnabled: Boolean = false,
    val isAirplaneModeOn: Boolean = false,
    val isDeviceSecure: Boolean = false
)

enum class PowerAction(
    val label: String,
    val confirmButtonLabel: String,
    val description: String,
    val isAdvancedRoot: Boolean,
    val rootCommand: String,
    val systemRebootReason: String? = null
) {
    SHUTDOWN(
        label = "Shut down",
        confirmButtonLabel = "Shut down",
        description = "Mematikan perangkat sepenuhnya. Di perangkat non-root, Android memerlukan tombol Power fisik.",
        isAdvancedRoot = false,
        rootCommand = "svc power shutdown || reboot -p"
    ),
    RESTART(
        label = "Restart",
        confirmButtonLabel = "Restart",
        description = "Memulai ulang sistem Android. Di perangkat non-root, Android memerlukan tombol Power fisik.",
        isAdvancedRoot = false,
        rootCommand = "svc power reboot || reboot"
    ),
    RECOVERY(
        label = "Recovery",
        confirmButtonLabel = "Ke Recovery",
        description = "Restart langsung ke mode Recovery (TWRP, OrangeFox, atau bawaan). Memerlukan akses root.",
        isAdvancedRoot = true,
        rootCommand = "svc power reboot recovery || reboot recovery",
        systemRebootReason = "recovery"
    ),
    BOOTLOADER(
        label = "Bootloader",
        confirmButtonLabel = "Ke Bootloader",
        description = "Restart langsung ke mode Bootloader / Fastboot. Memerlukan akses root.",
        isAdvancedRoot = true,
        rootCommand = "svc power reboot bootloader || reboot bootloader",
        systemRebootReason = "bootloader"
    ),
    DOWNLOAD(
        label = "Download Mode",
        confirmButtonLabel = "Ke Download",
        description = "Restart ke mode Download (Odin) khusus perangkat Samsung. Memerlukan akses root.",
        isAdvancedRoot = true,
        rootCommand = "reboot download",
        systemRebootReason = "download"
    ),
    SOFT_REBOOT(
        label = "Soft Reboot",
        confirmButtonLabel = "Soft Reboot",
        description = "Me-restart antarmuka Android & SystemUI (zygote) dengan cepat tanpa mematikan kernel. Memerlukan akses root.",
        isAdvancedRoot = true,
        rootCommand = "setprop ctl.restart zygote"
    ),
    SAFE_MODE(
        label = "Safe Mode",
        confirmButtonLabel = "Ke Safe Mode",
        description = "Restart ke Safe Mode dengan aplikasi pihak ketiga dinonaktifkan sementara. Memerlukan akses root.",
        isAdvancedRoot = true,
        rootCommand = "setprop persist.sys.safemode 1 && (svc power reboot || reboot)"
    )
}

sealed interface PowerActionResult {
    data object Success : PowerActionResult
    data class RootDenied(val detail: String?) : PowerActionResult
    data class UnavailableNonRoot(val message: String) : PowerActionResult
}
