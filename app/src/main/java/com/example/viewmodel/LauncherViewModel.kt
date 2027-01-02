package com.example.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.ApkInstallerManager
import com.example.data.DesktopWidgetManager
import com.example.data.GitHubUpdateRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.SystemRepository
import com.example.model.ActivePanel
import com.example.model.AppWidgetItem
import com.example.model.BluetoothScanState
import com.example.model.ContextMenuRequest
import com.example.model.DesktopGridCell
import com.example.model.DesktopIconSize
import com.example.model.DesktopPage
import com.example.model.DesktopShortcut
import com.example.model.DesktopWidget
import com.example.model.DesktopWindowState
import com.example.model.DesktopWindowType
import com.example.model.DisplayOrientationMode
import com.example.model.GitHubUpdateState
import com.example.model.GitHubUpdateStatus
import com.example.model.HomeLauncherStatus
import com.example.model.InAppUpdateStage
import com.example.model.InstalledApp
import com.example.model.RingerModeOption
import com.example.model.SettingsEnvironmentInfo
import com.example.model.WorkProfileStatus
import com.example.model.LauncherPreferences
import com.example.model.ShortcutKind
import com.example.model.StartupStage
import com.example.model.SystemTelemetry
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarIconSize
import com.example.model.TaskbarSearchMode
import com.example.model.TaskbarStyle
import com.example.model.WallpaperOption
import com.example.model.WifiScanState
import com.example.model.NearbySharingMode
import com.example.model.PowerAction
import com.example.model.PowerActionResult
import com.example.model.Win11SettingsSection
import com.example.model.Win11SettingsSubPage
import com.example.model.parentSection
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Calendar

data class LauncherUiState(
    val preferences: LauncherPreferences = LauncherPreferences(),
    val installedApps: List<InstalledApp> = emptyList(),
    val workProfileStatus: WorkProfileStatus = WorkProfileStatus(),
    val isLoadingApps: Boolean = true,
    val desktopShortcuts: List<DesktopShortcut> = emptyList(),
    val desktopShortcutsByPage: List<List<DesktopShortcut>> = emptyList(),
    val pinnedStartApps: List<InstalledApp> = emptyList(),
    val pinnedTaskbarApps: List<InstalledApp> = emptyList(),
    val recentApps: List<InstalledApp> = emptyList(),
    val telemetry: SystemTelemetry = SystemTelemetry(),
    val currentTimeMillis: Long = System.currentTimeMillis(),
    val activePanel: ActivePanel = ActivePanel.NONE,
    val openWindows: List<DesktopWindowState> = emptyList(),
    val activeWindowType: DesktopWindowType? = null,
    val selectedShortcutId: String? = null,
    val searchQuery: String = "",
    val showAllAppsInStart: Boolean = false,
    val showPowerMenu: Boolean = false,
    val isLocked: Boolean = false,
    val startupStage: StartupStage = StartupStage.BOOTING,
    val contextMenu: ContextMenuRequest? = null,
    val showSafeHomeDialog: Boolean = false,
    val homeLauncherStatus: HomeLauncherStatus = HomeLauncherStatus(),
    val githubUpdateState: GitHubUpdateState = GitHubUpdateState(currentVersion = BuildConfig.VERSION_NAME),
    val toastMessage: String? = null,
    val showWidgetPickerDialog: Boolean = false,
    val availableWidgets: List<AppWidgetItem> = emptyList(),
    val isLoadingWidgets: Boolean = false,
    val editingWidgetId: Int? = null,
    val showDesktopLayoutDialog: Boolean = false,
    val activeSettingsSection: Win11SettingsSection = Win11SettingsSection.SYSTEM,
    val activeSettingsSubPage: Win11SettingsSubPage = Win11SettingsSubPage.NONE,
    val settingsBackStack: List<Win11SettingsSection> = emptyList(),
    val settingsEnvironmentInfo: SettingsEnvironmentInfo = SettingsEnvironmentInfo(),
    val pendingPowerAction: PowerAction? = null,
    val isRootBinaryDetected: Boolean = false,
    val isExecutingPowerAction: Boolean = false
)

sealed interface PendingWidgetAction {
    data class BindPermission(
        val appWidgetId: Int,
        val item: AppWidgetItem,
        val intent: Intent
    ) : PendingWidgetAction

    data class Configure(
        val appWidgetId: Int,
        val item: AppWidgetItem,
        val deleteOnCancel: Boolean
    ) : PendingWidgetAction
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = LauncherPreferencesRepository(application)
    private val systemRepo = SystemRepository(application)
    private val githubUpdateRepo = GitHubUpdateRepository()
    private val apkInstaller = ApkInstallerManager(application)
    val widgetManager = DesktopWidgetManager(application)

    private val installedAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val workProfileStatusFlow = MutableStateFlow(systemRepo.readWorkProfileStatus())
    private val isLoadingAppsFlow = MutableStateFlow(true)
    private val telemetryFlow = MutableStateFlow(systemRepo.readCurrentTelemetry())
    private val homeStatusFlow = MutableStateFlow(systemRepo.readHomeLauncherStatus())
    private val settingsEnvironmentFlow = MutableStateFlow(systemRepo.readSettingsEnvironmentInfo())
    private val githubUpdateFlow = MutableStateFlow(
        GitHubUpdateState(currentVersion = BuildConfig.VERSION_NAME)
    )
    private val _installPromptIntent = MutableStateFlow<Intent?>(null)
    val installPromptIntent: StateFlow<Intent?> = _installPromptIntent

    private val _pendingWidgetAction = MutableStateFlow<PendingWidgetAction?>(null)
    val pendingWidgetAction: StateFlow<PendingWidgetAction?> = _pendingWidgetAction

    private val _wifiScanState = MutableStateFlow(WifiScanState())
    val wifiScanState: StateFlow<WifiScanState> = _wifiScanState

    private val _bluetoothScanState = MutableStateFlow(BluetoothScanState())
    val bluetoothScanState: StateFlow<BluetoothScanState> = _bluetoothScanState

    private var wifiScanJob: Job? = null
    private var bluetoothDiscoveryJob: Job? = null
    private var torchSosJob: Job? = null

    private val availableWidgetsFlow = MutableStateFlow<List<AppWidgetItem>>(emptyList())
    private val isLoadingWidgetsFlow = MutableStateFlow(false)

    private val uiInteractionFlow = MutableStateFlow(InteractionState())

    private data class InteractionState(
        val activePanel: ActivePanel = ActivePanel.NONE,
        val openWindows: List<DesktopWindowState> = emptyList(),
        val activeWindowType: DesktopWindowType? = null,
        val selectedShortcutId: String? = null,
        val searchQuery: String = "",
        val showAllAppsInStart: Boolean = false,
        val showPowerMenu: Boolean = false,
        val isLocked: Boolean = false,
        val startupStage: StartupStage = StartupStage.BOOTING,
        val contextMenu: ContextMenuRequest? = null,
        val showSafeHomeDialog: Boolean = false,
        val toastMessage: String? = null,
        val showWidgetPickerDialog: Boolean = false,
        val editingWidgetId: Int? = null,
        val showDesktopLayoutDialog: Boolean = false,
        val activeSettingsSection: Win11SettingsSection = Win11SettingsSection.SYSTEM,
        val activeSettingsSubPage: Win11SettingsSubPage = Win11SettingsSubPage.NONE,
        val settingsBackStack: List<Win11SettingsSection> = emptyList(),
        val pendingPowerAction: PowerAction? = null,
        val isRootBinaryDetected: Boolean = false,
        val isExecutingPowerAction: Boolean = false
    )

    private val clockFlow: StateFlow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            val now = Calendar.getInstance()
            val millisUntilNextSecond = 1000L - now.get(Calendar.MILLISECOND)
            delay(millisUntilNextSecond.coerceIn(250L, 1000L))
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), System.currentTimeMillis())

    val uiState: StateFlow<LauncherUiState> = combine(
        prefsRepo.preferencesFlow,
        installedAppsFlow,
        isLoadingAppsFlow,
        telemetryFlow,
        clockFlow,
        homeStatusFlow,
        githubUpdateFlow,
        availableWidgetsFlow,
        isLoadingWidgetsFlow,
        workProfileStatusFlow,
        uiInteractionFlow,
        settingsEnvironmentFlow
    ) { values ->
        val prefs = values[0] as LauncherPreferences
        @Suppress("UNCHECKED_CAST")
        val apps = values[1] as List<InstalledApp>
        val isLoading = values[2] as Boolean
        val telemetry = values[3] as SystemTelemetry
        val timeMillis = values[4] as Long
        val homeStatus = values[5] as HomeLauncherStatus
        val updateState = values[6] as GitHubUpdateState
        @Suppress("UNCHECKED_CAST")
        val widgets = values[7] as List<AppWidgetItem>
        val isLoadingWidgets = values[8] as Boolean
        val workStatus = values[9] as WorkProfileStatus
        val interaction = values[10] as InteractionState
        val settingsEnv = values[11] as SettingsEnvironmentInfo

        val appByKey = apps.associateBy { it.appKey }

        val defaultStartSeed = computeDefaultStartSeed(apps)
        val startKeys = prefs.pinnedStartPackages.ifEmpty { defaultStartSeed }
        val pinnedStartApps = startKeys.mapNotNull { appByKey[it] }

        val defaultTaskbarSeed = computeDefaultTaskbarSeed(apps)
        val taskbarKeys = prefs.pinnedTaskbarPackages.ifEmpty { defaultTaskbarSeed }
        val pinnedTaskbarApps = taskbarKeys.mapNotNull { appByKey[it] }

        val recentApps = prefs.recentAppPackages.mapNotNull { appByKey[it] }
            .ifEmpty { apps.filterNot { it.isWorkProfile }.take(4) }

        val desktopShortcuts = buildDesktopShortcuts(prefs, appByKey)
        val pageCount = prefs.desktopPages.size.coerceAtLeast(1)
        val desktopShortcutsByPage = (0 until pageCount).map { pageIdx ->
            desktopShortcuts.filter { shortcut ->
                val assigned = prefs.desktopShortcutPages[shortcut.id] ?: 0
                assigned.coerceIn(0, pageCount - 1) == pageIdx
            }
        }

        LauncherUiState(
            preferences = prefs,
            installedApps = apps,
            workProfileStatus = workStatus,
            isLoadingApps = isLoading,
            desktopShortcuts = desktopShortcuts,
            desktopShortcutsByPage = desktopShortcutsByPage,
            pinnedStartApps = pinnedStartApps,
            pinnedTaskbarApps = pinnedTaskbarApps,
            recentApps = recentApps,
            telemetry = telemetry,
            currentTimeMillis = timeMillis,
            activePanel = interaction.activePanel,
            openWindows = interaction.openWindows,
            activeWindowType = interaction.activeWindowType,
            selectedShortcutId = interaction.selectedShortcutId,
            searchQuery = interaction.searchQuery,
            showAllAppsInStart = interaction.showAllAppsInStart,
            showPowerMenu = interaction.showPowerMenu,
            isLocked = interaction.isLocked,
            startupStage = interaction.startupStage,
            contextMenu = interaction.contextMenu,
            showSafeHomeDialog = interaction.showSafeHomeDialog,
            homeLauncherStatus = homeStatus,
            githubUpdateState = updateState,
            toastMessage = interaction.toastMessage,
            showWidgetPickerDialog = interaction.showWidgetPickerDialog,
            availableWidgets = widgets,
            isLoadingWidgets = isLoadingWidgets,
            editingWidgetId = interaction.editingWidgetId,
            showDesktopLayoutDialog = interaction.showDesktopLayoutDialog,
            activeSettingsSection = interaction.activeSettingsSection,
            activeSettingsSubPage = interaction.activeSettingsSubPage,
            settingsBackStack = interaction.settingsBackStack,
            settingsEnvironmentInfo = settingsEnv,
            pendingPowerAction = interaction.pendingPowerAction,
            isRootBinaryDetected = interaction.isRootBinaryDetected,
            isExecutingPowerAction = interaction.isExecutingPowerAction
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LauncherUiState())

    init {
        viewModelScope.launch {
            delay(2_000L)
            uiInteractionFlow.update { current ->
                if (current.startupStage == StartupStage.BOOTING) {
                    current.copy(startupStage = StartupStage.LOGIN)
                } else {
                    current
                }
            }
        }
        refreshInstalledApps()
        refreshHomeLauncherStatus()
        apkInstaller.registerListeners(
            onProgress = { progress ->
                githubUpdateFlow.update { st ->
                    if (st.inAppStage == InAppUpdateStage.INSTALLING) {
                        st.copy(installProgress = progress.coerceIn(0f, 1f))
                    } else st
                }
            },
            onUserAction = { intent ->
                _installPromptIntent.value = intent
            },
            onSuccess = {
                viewModelScope.launch {
                    completeInstallAndCleanup()
                }
            },
            onFailure = { errorMsg ->
                val apkPath = githubUpdateFlow.value.downloadedApkPath
                githubUpdateRepo.cleanupUpdateFiles(getApplication(), apkPath)
                viewModelScope.launch { prefsRepo.setPendingUpdateCleanupPath(null) }
                githubUpdateFlow.update {
                    it.copy(
                        inAppStage = InAppUpdateStage.FAILED,
                        errorMessage = errorMsg,
                        downloadedApkPath = null
                    )
                }
            }
        )
        viewModelScope.launch {
            val pendingPath = prefsRepo.pendingUpdateCleanupFlow.first()
            if (!pendingPath.isNullOrBlank()) {
                githubUpdateRepo.cleanupUpdateFiles(getApplication(), pendingPath)
                prefsRepo.setPendingUpdateCleanupPath(null)
                githubUpdateFlow.update {
                    it.copy(
                        status = GitHubUpdateStatus.UP_TO_DATE,
                        inAppStage = InAppUpdateStage.INSTALLED_SUCCESS,
                        installProgress = 1f,
                        cleanedUpAfterInstall = true,
                        downloadedApkPath = null
                    )
                }
            } else {
                // Ensure no stray update files remain in cache
                githubUpdateRepo.cleanupUpdateFiles(getApplication())
            }
            val initialPrefs = prefsRepo.preferencesFlow.first()
            if (initialPrefs.autoCheckUpdates && initialPrefs.githubRepoSlug.isNotBlank()) {
                checkForGitHubUpdates(initialPrefs.githubRepoSlug, silent = true)
            }
        }
        viewModelScope.launch {
            systemRepo.observePackageChanges().collect {
                refreshInstalledApps()
                refreshHomeLauncherStatus()
            }
        }
        viewModelScope.launch {
            systemRepo.observeSystemTelemetry().collect { snapshot ->
                telemetryFlow.value = snapshot
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopWifiScan()
        stopBluetoothDiscovery()
        stopTorchSos()
        apkInstaller.dispose()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            isLoadingAppsFlow.value = true
            workProfileStatusFlow.value = systemRepo.readWorkProfileStatus()
            installedAppsFlow.value = systemRepo.loadInstalledApps()
            telemetryFlow.value = systemRepo.readCurrentTelemetry()
            isLoadingAppsFlow.value = false
        }
    }

    fun toggleWorkProfilePaused() {
        val current = workProfileStatusFlow.value
        if (!current.hasWorkProfile) {
            showToast("Work Profile tidak terdeteksi di perangkat ini")
            return
        }
        val targetPause = !current.isPaused
        when (systemRepo.requestWorkProfilePaused(targetPause)) {
            SystemRepository.WorkProfileToggleResult.SUCCESS -> {
                workProfileStatusFlow.value = systemRepo.readWorkProfileStatus()
                refreshInstalledApps()
                showToast(
                    if (targetPause) "Work Profile dijeda" else "Work Profile diaktifkan"
                )
            }
            SystemRepository.WorkProfileToggleResult.REQUIRES_DEFAULT_HOME -> {
                showToast("Jadikan Win11 Launcher sebagai Home default untuk menjeda/mengaktifkan Work Profile")
            }
            SystemRepository.WorkProfileToggleResult.UNSUPPORTED_API -> {
                showToast("Fitur jeda Work Profile membutuhkan Android 9 ke atas")
            }
            SystemRepository.WorkProfileToggleResult.NO_WORK_PROFILE -> {
                workProfileStatusFlow.value = WorkProfileStatus()
                showToast("Work Profile tidak ditemukan")
            }
            SystemRepository.WorkProfileToggleResult.FAILED -> {
                showToast("Tidak dapat mengubah status Work Profile saat ini")
            }
        }
    }

    private fun computeDefaultStartSeed(apps: List<InstalledApp>): List<String> {
        val personalApps = apps.filterNot { it.isWorkProfile }
        val preferredKeywords = listOf(
            "chrome", "browser", "messages", "dialer", "phone", "contacts",
            "camera", "gallery", "photos", "settings", "vending", "play",
            "calendar", "clock", "calculator", "gmail", "mail", "maps", "youtube"
        )
        val prioritized = preferredKeywords.mapNotNull { kw ->
            personalApps.firstOrNull {
                it.packageName.lowercase().contains(kw) || it.label.lowercase().contains(kw)
            }?.appKey
        }.distinct()
        val combined = (prioritized + personalApps.map { it.appKey }).distinct()
        return combined.take(12)
    }

    private fun computeDefaultTaskbarSeed(apps: List<InstalledApp>): List<String> {
        val personalApps = apps.filterNot { it.isWorkProfile }
        val preferredKeywords = listOf("chrome", "browser", "dialer", "phone", "messages", "camera", "vending")
        val prioritized = preferredKeywords.mapNotNull { kw ->
            personalApps.firstOrNull {
                it.packageName.lowercase().contains(kw) || it.label.lowercase().contains(kw)
            }?.appKey
        }.distinct()
        return (prioritized + personalApps.map { it.appKey }).distinct().take(4)
    }

    private fun buildDesktopShortcuts(
        prefs: LauncherPreferences,
        appByKey: Map<String, InstalledApp>
    ): List<DesktopShortcut> {
        val defaults = listOf(
            DesktopShortcut("sys_this_pc", "This PC", ShortcutKind.THIS_PC),
            DesktopShortcut("sys_user_files", "File Explorer", ShortcutKind.USER_FILES),
            DesktopShortcut("sys_browser", "Edge", ShortcutKind.BROWSER),
            DesktopShortcut("sys_personalize", "Personalize", ShortcutKind.SETTINGS),
            DesktopShortcut("sys_recycle_bin", "Recycle Bin", ShortcutKind.RECYCLE_BIN)
        ).filterNot { prefs.hiddenDefaultShortcuts.contains(it.id) }

        val userApps = prefs.desktopAppPackages.mapNotNull { key ->
            appByKey[key]?.let { app ->
                DesktopShortcut(
                    id = "app_$key",
                    label = app.label,
                    kind = ShortcutKind.APP,
                    packageName = key,
                    app = app
                )
            }
        }
        val combined = defaults + userApps
        val sorted = if (prefs.sortAlphabetically) {
            combined.sortedBy { it.label.lowercase() }
        } else {
            combined
        }
        if (prefs.desktopShortcutOrder.isNotEmpty()) {
            val byId = sorted.associateBy { it.id }
            val ordered = prefs.desktopShortcutOrder.mapNotNull { byId[it] }
            val remaining = sorted.filterNot { prefs.desktopShortcutOrder.contains(it.id) }
            return ordered + remaining
        }
        return sorted
    }

    fun reorderDesktopShortcuts(fromId: String, toId: String) {
        val currentShortcuts = buildDesktopShortcuts(uiState.value.preferences, installedAppsFlow.value.associateBy { it.appKey })
        val currentIds = currentShortcuts.map { it.id }.toMutableList()
        val fromIdx = currentIds.indexOf(fromId)
        val toIdx = currentIds.indexOf(toId)
        if (fromIdx >= 0 && toIdx >= 0) {
            val item = currentIds.removeAt(fromIdx)
            currentIds.add(toIdx, item)
            viewModelScope.launch {
                prefsRepo.setDesktopShortcutOrder(currentIds)
            }
        }
    }

    fun togglePanel(panel: ActivePanel) {
        var openingWifi = false
        var openingQuickSettings = false
        var openingTelemetryPanel = false
        uiInteractionFlow.update { current ->
            val next = if (current.activePanel == panel) ActivePanel.NONE else panel
            openingWifi = next == ActivePanel.WIFI
            openingQuickSettings = next == ActivePanel.QUICK_SETTINGS
            openingTelemetryPanel = next == ActivePanel.SOUND || next == ActivePanel.BATTERY
            current.copy(
                activePanel = next,
                searchQuery = if (next == ActivePanel.START_MENU || next == ActivePanel.SEARCH) "" else current.searchQuery,
                showAllAppsInStart = false,
                showPowerMenu = false,
                contextMenu = null
            )
        }
        if (openingWifi || openingQuickSettings || openingTelemetryPanel) {
            refreshTelemetry()
            if (openingWifi || openingQuickSettings) {
                refreshWifiPermissionState()
            }
            if (!openingQuickSettings) {
                if (!openingWifi) stopWifiScan()
                stopBluetoothDiscovery()
                stopTorchSos()
            }
        } else {
            stopWifiScan()
            stopBluetoothDiscovery()
            stopTorchSos()
        }
    }

    fun closeAllPanels() {
        stopWifiScan()
        stopBluetoothDiscovery()
        stopTorchSos()
        uiInteractionFlow.update {
            it.copy(
                activePanel = ActivePanel.NONE,
                showPowerMenu = false,
                contextMenu = null,
                selectedShortcutId = null,
                editingWidgetId = null
            )
        }
    }

    fun selectShortcut(id: String?) {
        uiInteractionFlow.update {
            it.copy(
                selectedShortcutId = id,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
    }

    fun openShortcut(shortcut: DesktopShortcut) {
        uiInteractionFlow.update {
            it.copy(
                selectedShortcutId = shortcut.id,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
        when (shortcut.kind) {
            ShortcutKind.THIS_PC -> openWindow(DesktopWindowType.FILE_EXPLORER)
            ShortcutKind.USER_FILES -> openWindow(DesktopWindowType.USER_FILES)
            ShortcutKind.SETTINGS -> openSettingsWindow(Win11SettingsSection.PERSONALIZATION)
            ShortcutKind.RECYCLE_BIN -> openWindow(DesktopWindowType.FILE_EXPLORER)
            ShortcutKind.BROWSER -> {
                if (!systemRepo.openDefaultBrowser()) {
                    showToast("No web browser installed")
                }
            }
            ShortcutKind.APP -> shortcut.app?.let { launchApp(it) }
        }
    }

    fun openSettingsWindow(
        section: Win11SettingsSection = Win11SettingsSection.SYSTEM,
        subPage: Win11SettingsSubPage = Win11SettingsSubPage.NONE
    ) {
        val resolvedSection = subPage.parentSection() ?: section
        refreshSettingsEnvironment()
        refreshTelemetry()
        uiInteractionFlow.update { current ->
            val existing = current.openWindows.firstOrNull { it.type == DesktopWindowType.SETTINGS_PERSONALIZE }
            val updatedList = if (existing == null) {
                current.openWindows + DesktopWindowState(type = DesktopWindowType.SETTINGS_PERSONALIZE)
            } else {
                current.openWindows.filterNot { it.type == DesktopWindowType.SETTINGS_PERSONALIZE } +
                    existing.copy(isMinimized = false)
            }
            val nextStack = if (existing != null && !existing.isMinimized && current.activeSettingsSection != resolvedSection) {
                (current.settingsBackStack + current.activeSettingsSection).takeLast(12)
            } else {
                emptyList()
            }
            current.copy(
                openWindows = updatedList,
                activeWindowType = DesktopWindowType.SETTINGS_PERSONALIZE,
                activePanel = ActivePanel.NONE,
                contextMenu = null,
                activeSettingsSection = resolvedSection,
                activeSettingsSubPage = subPage,
                settingsBackStack = nextStack
            )
        }
    }

    fun selectSettingsSection(section: Win11SettingsSection) {
        refreshSettingsEnvironment()
        uiInteractionFlow.update { current ->
            if (current.activeSettingsSection == section && current.activeSettingsSubPage == Win11SettingsSubPage.NONE) {
                current
            } else {
                val updatedStack = if (current.activeSettingsSection != section) {
                    (current.settingsBackStack + current.activeSettingsSection).takeLast(12)
                } else {
                    current.settingsBackStack
                }
                current.copy(
                    activeSettingsSection = section,
                    activeSettingsSubPage = Win11SettingsSubPage.NONE,
                    settingsBackStack = updatedStack
                )
            }
        }
    }

    fun navigateToSettingsSubPage(subPage: Win11SettingsSubPage) {
        refreshSettingsEnvironment()
        uiInteractionFlow.update { current ->
            val targetSection = subPage.parentSection() ?: current.activeSettingsSection
            if (current.activeSettingsSection == targetSection &&
                current.activeSettingsSubPage == subPage
            ) {
                current
            } else {
                val updatedStack = if (current.activeSettingsSection != targetSection) {
                    (current.settingsBackStack + current.activeSettingsSection).takeLast(12)
                } else {
                    current.settingsBackStack
                }
                current.copy(
                    activeSettingsSection = targetSection,
                    activeSettingsSubPage = subPage,
                    settingsBackStack = updatedStack
                )
            }
        }
    }

    fun navigateSettingsBack(): Boolean {
        var popped = false
        uiInteractionFlow.update { current ->
            when {
                current.activeSettingsSubPage == Win11SettingsSubPage.ADVANCED_DISPLAY ||
                    current.activeSettingsSubPage == Win11SettingsSubPage.GRAPHICS -> {
                    popped = true
                    current.copy(activeSettingsSubPage = Win11SettingsSubPage.DISPLAY)
                }
                current.activeSettingsSubPage != Win11SettingsSubPage.NONE -> {
                    popped = true
                    current.copy(activeSettingsSubPage = Win11SettingsSubPage.NONE)
                }
                current.settingsBackStack.isNotEmpty() -> {
                    popped = true
                    current.copy(
                        activeSettingsSection = current.settingsBackStack.last(),
                        activeSettingsSubPage = Win11SettingsSubPage.NONE,
                        settingsBackStack = current.settingsBackStack.dropLast(1)
                    )
                }
                else -> current
            }
        }
        return popped
    }

    fun openWindow(type: DesktopWindowType) {
        val resolvedType = if (type == DesktopWindowType.THIS_PC) {
            DesktopWindowType.FILE_EXPLORER
        } else {
            type
        }
        uiInteractionFlow.update { current ->
            val existing = current.openWindows.firstOrNull { it.type == resolvedType }
            val updatedList = if (existing == null) {
                current.openWindows + DesktopWindowState(type = resolvedType)
            } else {
                current.openWindows.filterNot { it.type == resolvedType } + existing.copy(isMinimized = false)
            }
            current.copy(
                openWindows = updatedList,
                activeWindowType = resolvedType,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
    }

    fun focusOrToggleWindowFromTaskbar(type: DesktopWindowType) {
        uiInteractionFlow.update { current ->
            val target = current.openWindows.firstOrNull { it.type == type }
            if (target == null) {
                current.copy(
                    openWindows = current.openWindows + DesktopWindowState(type = type),
                    activeWindowType = type,
                    activePanel = ActivePanel.NONE
                )
            } else if (current.activeWindowType == type && !target.isMinimized) {
                val updated = current.openWindows.map {
                    if (it.type == type) it.copy(isMinimized = true) else it
                }
                val nextActive = updated.lastOrNull { !it.isMinimized }?.type
                current.copy(openWindows = updated, activeWindowType = nextActive, activePanel = ActivePanel.NONE)
            } else {
                val updated = current.openWindows.filterNot { it.type == type } + target.copy(isMinimized = false)
                current.copy(openWindows = updated, activeWindowType = type, activePanel = ActivePanel.NONE)
            }
        }
    }

    fun minimizeWindow(type: DesktopWindowType) {
        uiInteractionFlow.update { current ->
            val updated = current.openWindows.map {
                if (it.type == type) it.copy(isMinimized = true) else it
            }
            val nextActive = updated.lastOrNull { !it.isMinimized }?.type
            current.copy(openWindows = updated, activeWindowType = nextActive)
        }
    }

    fun toggleMaximizeWindow(type: DesktopWindowType) {
        uiInteractionFlow.update { current ->
            val updated = current.openWindows.map {
                if (it.type == type) it.copy(isMaximized = !it.isMaximized, isMinimized = false) else it
            }
            current.copy(openWindows = updated, activeWindowType = type)
        }
    }

    fun closeWindow(type: DesktopWindowType) {
        uiInteractionFlow.update { current ->
            val updated = current.openWindows.filterNot { it.type == type }
            val nextActive = updated.lastOrNull { !it.isMinimized }?.type
            current.copy(openWindows = updated, activeWindowType = nextActive)
        }
    }

    fun showDesktop() {
        uiInteractionFlow.update { current ->
            val anyVisible = current.openWindows.any { !it.isMinimized }
            val updated = if (anyVisible) {
                current.openWindows.map { it.copy(isMinimized = true) }
            } else {
                current.openWindows.map { it.copy(isMinimized = false) }
            }
            current.copy(
                openWindows = updated,
                activeWindowType = if (anyVisible) null else updated.lastOrNull()?.type,
                activePanel = ActivePanel.NONE,
                contextMenu = null,
                showPowerMenu = false
            )
        }
    }

    fun launchApp(app: InstalledApp) {
        if (app.isWorkProfile && workProfileStatusFlow.value.isPaused) {
            showToast("Work Profile sedang dijeda — aktifkan kembali di tab Work untuk membuka ${app.label}")
            return
        }
        closeAllPanels()
        if (systemRepo.launchApp(app)) {
            viewModelScope.launch {
                prefsRepo.recordRecentApp(app.appKey)
            }
        } else {
            showToast("Unable to open ${app.label}")
        }
    }

    fun updateSearchQuery(query: String) {
        uiInteractionFlow.update { it.copy(searchQuery = query) }
    }

    fun setShowAllAppsInStart(showAll: Boolean) {
        uiInteractionFlow.update { it.copy(showAllAppsInStart = showAll) }
    }

    fun togglePowerMenu() {
        var opening = false
        uiInteractionFlow.update {
            opening = !it.showPowerMenu
            it.copy(showPowerMenu = opening)
        }
        if (opening) {
            refreshRootStatus()
        }
    }

    fun refreshRootStatus() {
        viewModelScope.launch {
            val detected = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                systemRepo.isRootBinaryAvailable()
            }
            uiInteractionFlow.update { it.copy(isRootBinaryDetected = detected) }
        }
    }

    fun lockScreen() {
        uiInteractionFlow.update {
            it.copy(
                isLocked = true,
                startupStage = StartupStage.LOGIN,
                activePanel = ActivePanel.NONE,
                showPowerMenu = false,
                contextMenu = null
            )
        }
    }

    fun signInFromLogin() {
        if (uiInteractionFlow.value.startupStage == StartupStage.SIGNING_IN) return
        uiInteractionFlow.update {
            it.copy(
                startupStage = StartupStage.SIGNING_IN,
                activePanel = ActivePanel.NONE,
                showPowerMenu = false,
                contextMenu = null
            )
        }
        viewModelScope.launch {
            delay(450L)
            uiInteractionFlow.update {
                it.copy(
                    isLocked = false,
                    startupStage = StartupStage.READY
                )
            }
        }
    }

    fun unlockScreen() {
        uiInteractionFlow.update {
            it.copy(
                isLocked = false,
                startupStage = StartupStage.READY
            )
        }
    }

    fun showDesktopBackgroundMenu() {
        uiInteractionFlow.update {
            it.copy(
                contextMenu = ContextMenuRequest(isDesktopBackground = true),
                activePanel = ActivePanel.NONE
            )
        }
    }

    fun showShortcutContextMenu(shortcut: DesktopShortcut) {
        uiInteractionFlow.update {
            it.copy(
                selectedShortcutId = shortcut.id,
                contextMenu = ContextMenuRequest(shortcut = shortcut, app = shortcut.app)
            )
        }
    }

    fun showAppContextMenu(app: InstalledApp) {
        uiInteractionFlow.update {
            it.copy(contextMenu = ContextMenuRequest(app = app))
        }
    }

    fun dismissContextMenu() {
        uiInteractionFlow.update { it.copy(contextMenu = null) }
    }

    fun togglePinToStart(packageName: String) {
        val seed = computeDefaultStartSeed(installedAppsFlow.value)
        viewModelScope.launch {
            prefsRepo.togglePinToStart(packageName, seed)
        }
        dismissContextMenu()
    }

    fun togglePinToTaskbar(packageName: String) {
        val seed = computeDefaultTaskbarSeed(installedAppsFlow.value)
        viewModelScope.launch {
            prefsRepo.togglePinToTaskbar(packageName, seed)
        }
        dismissContextMenu()
    }

    fun toggleDesktopApp(packageName: String) {
        val activePage = uiState.value.preferences.activeDesktopPage
        viewModelScope.launch {
            prefsRepo.toggleDesktopApp(packageName, targetPageIndex = activePage)
        }
        dismissContextMenu()
    }

    fun removeShortcutFromDesktop(shortcut: DesktopShortcut) {
        viewModelScope.launch {
            if (shortcut.kind == ShortcutKind.APP && shortcut.packageName != null) {
                prefsRepo.toggleDesktopApp(shortcut.packageName)
            } else {
                prefsRepo.hideDefaultShortcut(shortcut.id)
            }
        }
        dismissContextMenu()
    }

    fun restoreDefaultShortcuts() {
        viewModelScope.launch { prefsRepo.restoreDefaultShortcuts() }
        showToast("Default desktop icons restored")
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkTheme(isDark) }
    }

    fun setWallpaper(option: WallpaperOption, customUri: String? = null) {
        viewModelScope.launch { prefsRepo.setWallpaper(option, customUri) }
    }

    fun setDesktopIconSize(size: DesktopIconSize) {
        viewModelScope.launch { prefsRepo.setDesktopIconSize(size) }
        dismissContextMenu()
    }

    fun setDesktopGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepo.setDesktopGridColumns(columns) }
    }

    fun setDesktopGridRows(rows: Int) {
        viewModelScope.launch { prefsRepo.setDesktopGridRows(rows) }
    }

    fun setDesktopScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setDesktopScale(scale) }
    }

    fun setDefaultShortcutVisible(shortcutId: String, visible: Boolean) {
        viewModelScope.launch { prefsRepo.setDefaultShortcutVisible(shortcutId, visible) }
    }

    fun resetDesktopLayoutDefaults() {
        viewModelScope.launch { prefsRepo.resetDesktopLayoutDefaults() }
        showToast("Tata letak & ukuran desktop dikembalikan ke default")
    }

    fun selectDesktopPage(index: Int, closePanels: Boolean = false) {
        viewModelScope.launch {
            prefsRepo.setActiveDesktopPage(index)
        }
        uiInteractionFlow.update { current ->
            current.copy(
                selectedShortcutId = null,
                editingWidgetId = null,
                contextMenu = null,
                activePanel = if (closePanels) ActivePanel.NONE else current.activePanel
            )
        }
    }

    fun addDesktopPage(title: String? = null, closePanels: Boolean = false) {
        viewModelScope.launch {
            val currentCount = uiState.value.preferences.desktopPages.size
            if (currentCount >= 8) {
                showToast("Maksimal 8 halaman desktop")
                return@launch
            }
            val createdIdx = prefsRepo.addDesktopPage(title)
            showToast("Halaman Desktop ${createdIdx + 1} ditambahkan")
        }
        uiInteractionFlow.update { current ->
            current.copy(
                selectedShortcutId = null,
                editingWidgetId = null,
                contextMenu = null,
                activePanel = if (closePanels) ActivePanel.NONE else current.activePanel
            )
        }
    }

    fun renameDesktopPage(index: Int, newTitle: String) {
        viewModelScope.launch {
            prefsRepo.renameDesktopPage(index, newTitle)
        }
    }

    fun removeDesktopPage(index: Int) {
        val currentPages = uiState.value.preferences.desktopPages
        if (currentPages.size <= 1) {
            showToast("Minimal harus ada 1 halaman desktop")
            return
        }
        viewModelScope.launch {
            prefsRepo.removeDesktopPage(index)
            showToast("Halaman dihapus (ikon & widget dipindah ke Desktop 1)")
        }
        uiInteractionFlow.update { current ->
            current.copy(
                selectedShortcutId = null,
                editingWidgetId = null
            )
        }
    }

    fun moveShortcutToPage(shortcutId: String, targetPageIndex: Int) {
        val pageLabel = uiState.value.preferences.desktopPages.getOrNull(targetPageIndex)?.title
            ?: "Desktop ${targetPageIndex + 1}"
        viewModelScope.launch {
            prefsRepo.moveShortcutToPage(shortcutId, targetPageIndex)
            showToast("Ikon dipindahkan ke $pageLabel")
        }
        dismissContextMenu()
    }

    fun moveShortcutToGridCell(
        shortcutId: String,
        targetCell: DesktopGridCell,
        currentResolvedPositions: Map<String, DesktopGridCell>
    ) {
        val originCell = currentResolvedPositions[shortcutId]
        if (originCell == targetCell) {
            uiInteractionFlow.update { it.copy(selectedShortcutId = shortcutId) }
            return
        }
        val updates = currentResolvedPositions.toMutableMap()
        val occupantId = currentResolvedPositions.entries
            .firstOrNull { it.key != shortcutId && it.value == targetCell }
            ?.key
        updates[shortcutId] = targetCell
        if (occupantId != null && originCell != null) {
            updates[occupantId] = originCell
        }
        viewModelScope.launch {
            prefsRepo.updateShortcutGridPositions(
                updates = updates,
                disableAlphabeticalSort = true
            )
        }
        uiInteractionFlow.update {
            it.copy(
                selectedShortcutId = shortcutId,
                contextMenu = null
            )
        }
    }

    fun moveWidgetToPage(appWidgetId: Int, targetPageIndex: Int) {
        val pageLabel = uiState.value.preferences.desktopPages.getOrNull(targetPageIndex)?.title
            ?: "Desktop ${targetPageIndex + 1}"
        viewModelScope.launch {
            prefsRepo.moveWidgetToPage(appWidgetId, targetPageIndex)
            prefsRepo.setActiveDesktopPage(targetPageIndex)
            showToast("Widget dipindahkan ke $pageLabel")
        }
        uiInteractionFlow.update { it.copy(editingWidgetId = null) }
    }

    fun openDesktopLayoutDialog() {
        uiInteractionFlow.update {
            it.copy(
                showDesktopLayoutDialog = true,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
    }

    fun dismissDesktopLayoutDialog() {
        uiInteractionFlow.update { it.copy(showDesktopLayoutDialog = false) }
    }

    fun setTaskbarAlignment(alignment: TaskbarAlignment) {
        viewModelScope.launch { prefsRepo.setTaskbarAlignment(alignment) }
    }

    fun setTaskbarHeightDp(heightDp: Int) {
        viewModelScope.launch { prefsRepo.setTaskbarHeightDp(heightDp) }
    }

    fun setTaskbarStyle(style: TaskbarStyle) {
        viewModelScope.launch { prefsRepo.setTaskbarStyle(style) }
    }

    fun setTaskbarIconSize(iconSize: TaskbarIconSize) {
        viewModelScope.launch { prefsRepo.setTaskbarIconSize(iconSize) }
    }

    fun setTaskbarOpacity(opacity: Float) {
        viewModelScope.launch { prefsRepo.setTaskbarOpacity(opacity) }
    }

    fun setTaskbarShowDivider(show: Boolean) {
        viewModelScope.launch { prefsRepo.setTaskbarShowDivider(show) }
    }

    fun setTaskbarShowActiveIndicator(show: Boolean) {
        viewModelScope.launch { prefsRepo.setTaskbarShowActiveIndicator(show) }
    }

    fun setTaskbarSearchMode(mode: TaskbarSearchMode) {
        viewModelScope.launch { prefsRepo.setTaskbarSearchMode(mode) }
    }

    fun setShowTaskViewInTaskbar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTaskViewInTaskbar(show) }
    }

    fun setShowFileExplorerInTaskbar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowFileExplorerInTaskbar(show) }
    }

    fun setShowPinnedAppsInTaskbar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowPinnedAppsInTaskbar(show) }
    }

    fun setShowHiddenTrayInTaskbar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowHiddenTrayInTaskbar(show) }
    }

    fun setShowTrayNetwork(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayNetwork(show) }
    }

    fun setShowTrayVolume(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayVolume(show) }
    }

    fun setShowTrayBattery(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayBattery(show) }
    }

    fun setShowTrayBatteryPercent(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayBatteryPercent(show) }
    }

    fun setShowTrayClock(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayClock(show) }
    }

    fun setShowTrayDate(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayDate(show) }
    }

    fun setShowTrayNotificationDot(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowTrayNotificationDot(show) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) }
    }

    fun setUpdateAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setUpdateAlertsEnabled(enabled) }
    }

    fun setFocusHideNotificationDot(hide: Boolean) {
        viewModelScope.launch { prefsRepo.setFocusHideNotificationDot(hide) }
    }

    fun setNearbySharingMode(mode: NearbySharingMode) {
        viewModelScope.launch { prefsRepo.setNearbySharingMode(mode) }
    }

    fun clearUpdateCache() {
        viewModelScope.launch {
            githubUpdateRepo.cleanupUpdateFiles(getApplication())
            showToast("Update cache cleared")
        }
    }

    fun setShowDesktopButtonInTaskbar(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowDesktopButtonInTaskbar(show) }
    }

    fun resetTaskbarSettingsToDefault() {
        viewModelScope.launch { prefsRepo.resetTaskbarSettingsToDefault() }
        showToast("Pengaturan taskbar dikembalikan ke default")
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { prefsRepo.setUse24HourClock(use24h) }
    }

    fun setShowSecondsInClock(showSeconds: Boolean) {
        viewModelScope.launch { prefsRepo.setShowSecondsInClock(showSeconds) }
    }

    fun setHideSystemStatusBar(hide: Boolean) {
        viewModelScope.launch { prefsRepo.setHideSystemStatusBar(hide) }
    }

    fun setHideSystemNavBar(hide: Boolean) {
        viewModelScope.launch { prefsRepo.setHideSystemNavBar(hide) }
    }

    fun setNightLightEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setNightLightEnabled(enabled) }
    }

    fun setNightLightWarmth(warmth: Float) {
        viewModelScope.launch { prefsRepo.setNightLightWarmth(warmth) }
    }

    fun setDisplayOrientation(mode: DisplayOrientationMode) {
        viewModelScope.launch { prefsRepo.setDisplayOrientation(mode) }
    }

    fun setUserName(name: String) {
        viewModelScope.launch { prefsRepo.setUserName(name) }
    }

    fun setUserAvatarUri(uri: String?) {
        viewModelScope.launch { prefsRepo.setUserAvatarUri(uri) }
        showToast(if (uri.isNullOrBlank()) "Account picture reset" else "Account picture updated")
    }

    fun openAndroidAccountsSettings() {
        closeAllPanels()
        if (!systemRepo.openAndroidAccountsSettings()) {
            showToast("Unable to open device accounts settings")
        }
    }

    fun signOutUser() {
        val name = uiState.value.preferences.userName
        lockScreen()
        showToast("Signed out of $name")
    }

    fun toggleSortAlphabetically() {
        val current = uiState.value.preferences.sortAlphabetically
        viewModelScope.launch { prefsRepo.setSortAlphabetically(!current) }
        dismissContextMenu()
    }

    fun refreshTelemetry() {
        val currentSos = torchSosJob?.isActive == true
        telemetryFlow.value = systemRepo.readCurrentTelemetry().copy(isTorchSosActive = currentSos)
        refreshWifiPermissionState()
        refreshSettingsEnvironment()
    }

    fun refreshSettingsEnvironment() {
        homeStatusFlow.value = systemRepo.readHomeLauncherStatus()
        settingsEnvironmentFlow.value = systemRepo.readSettingsEnvironmentInfo()
    }

    fun openAppInfoByPackage(packageName: String) {
        systemRepo.openAppInfo(packageName)
    }

    fun refreshWifiPermissionState() {
        val hasPerm = systemRepo.hasLocationPermission()
        val locEnabled = systemRepo.isLocationEnabled()
        val cached = if (hasPerm) {
            systemRepo.readCachedWifiNetworks(telemetryFlow.value.wifiDetails.ssid)
        } else {
            emptyList()
        }
        _wifiScanState.update {
            it.copy(
                hasLocationPermission = hasPerm,
                isLocationEnabled = locEnabled,
                networks = if (cached.isNotEmpty()) cached else it.networks
            )
        }
    }

    fun toggleWifiOrOpenPanel() {
        val msg = systemRepo.toggleWifiOrOpenPanel()
        if (msg != null) {
            showToast(msg)
        }
        refreshTelemetry()
    }

    fun startWifiScan() {
        val hasPerm = systemRepo.hasLocationPermission()
        val locEnabled = systemRepo.isLocationEnabled()
        _wifiScanState.update {
            it.copy(hasLocationPermission = hasPerm, isLocationEnabled = locEnabled)
        }
        if (!hasPerm || !locEnabled) return
        wifiScanJob?.cancel()
        wifiScanJob = viewModelScope.launch {
            systemRepo.observeWifiScan(telemetryFlow.value.wifiDetails.ssid).collect { (scanning, networks) ->
                _wifiScanState.update {
                    it.copy(
                        isScanning = scanning,
                        networks = networks,
                        hasLocationPermission = true,
                        isLocationEnabled = systemRepo.isLocationEnabled()
                    )
                }
            }
        }
    }

    fun stopWifiScan() {
        wifiScanJob?.cancel()
        wifiScanJob = null
        _wifiScanState.update { it.copy(isScanning = false) }
    }

    fun createBluetoothEnableIntent(): Intent = systemRepo.createBluetoothEnableIntent()

    fun startBluetoothDiscovery() {
        if (!systemRepo.hasBluetoothScanPermission()) {
            refreshTelemetry()
            return
        }
        bluetoothDiscoveryJob?.cancel()
        _bluetoothScanState.update { it.copy(isScanning = true, discoveredDevices = emptyList()) }
        bluetoothDiscoveryJob = viewModelScope.launch {
            systemRepo.observeBluetoothDiscovery().collect { (scanning, device) ->
                _bluetoothScanState.update { state ->
                    val updated = if (device != null && state.discoveredDevices.none { it.address.equals(device.address, true) }) {
                        state.discoveredDevices + device
                    } else {
                        state.discoveredDevices
                    }
                    state.copy(isScanning = scanning, discoveredDevices = updated)
                }
            }
        }
    }

    fun stopBluetoothDiscovery() {
        bluetoothDiscoveryJob?.cancel()
        bluetoothDiscoveryJob = null
        _bluetoothScanState.update { it.copy(isScanning = false) }
    }

    fun setMediaVolume(level: Int) {
        systemRepo.setMediaVolume(level)
        refreshTelemetry()
    }

    fun setRingVolume(level: Int) {
        systemRepo.setRingVolume(level)
        refreshTelemetry()
    }

    fun setAlarmVolume(level: Int) {
        systemRepo.setAlarmVolume(level)
        refreshTelemetry()
    }

    fun setRingerMode(mode: RingerModeOption) {
        val ok = systemRepo.setRingerMode(mode)
        if (!ok) {
            showToast("Grant Do Not Disturb access to switch to Silent mode")
            systemRepo.openNotificationPolicySettings()
        }
        refreshTelemetry()
    }

    fun setSystemBrightness(level: Int): Boolean {
        val applied = systemRepo.setSystemBrightness(level)
        if (applied) {
            refreshTelemetry()
        }
        return applied
    }

    fun toggleMute() {
        systemRepo.toggleMute()
        refreshTelemetry()
    }

    fun toggleFlashlight() {
        stopTorchSos()
        val active = systemRepo.toggleFlashlight()
        telemetryFlow.value = systemRepo.readCurrentTelemetry().copy(
            isFlashlightOn = active,
            isTorchSosActive = false
        )
    }

    fun setTorchStrength(level: Int) {
        val applied = systemRepo.setTorchStrength(level)
        telemetryFlow.update { it.copy(torchStrength = applied) }
    }

    fun toggleTorchSos() {
        if (torchSosJob?.isActive == true) {
            stopTorchSos()
            systemRepo.setTorchEnabled(false)
            refreshTelemetry()
            return
        }
        torchSosJob = viewModelScope.launch {
            telemetryFlow.update { it.copy(isTorchSosActive = true) }
            val pattern = longArrayOf(
                200, 150, 200, 150, 200, 350,
                550, 150, 550, 150, 550, 350,
                200, 150, 200, 150, 200, 800
            )
            while (isActive) {
                for (i in pattern.indices) {
                    if (!isActive) break
                    val on = i % 2 == 0
                    systemRepo.setTorchEnabled(on)
                    telemetryFlow.update { it.copy(isFlashlightOn = on, isTorchSosActive = true) }
                    delay(pattern[i])
                }
            }
        }
    }

    fun stopTorchSos() {
        val wasActive = torchSosJob?.isActive == true
        torchSosJob?.cancel()
        torchSosJob = null
        if (wasActive) {
            systemRepo.setTorchEnabled(false)
            telemetryFlow.update { it.copy(isFlashlightOn = false, isTorchSosActive = false) }
        }
    }

    fun requestPowerAction(action: PowerAction) {
        refreshRootStatus()
        uiInteractionFlow.update {
            it.copy(
                showPowerMenu = false,
                activePanel = ActivePanel.NONE,
                contextMenu = null,
                pendingPowerAction = action,
                isExecutingPowerAction = false
            )
        }
    }

    fun dismissPowerConfirm() {
        uiInteractionFlow.update { current ->
            if (current.isExecutingPowerAction) current
            else current.copy(pendingPowerAction = null)
        }
    }

    fun confirmPendingPowerAction() {
        val current = uiInteractionFlow.value
        val action = current.pendingPowerAction ?: return
        if (current.isExecutingPowerAction) return

        uiInteractionFlow.update { it.copy(isExecutingPowerAction = true) }
        viewModelScope.launch {
            val result = systemRepo.executePowerAction(action)
            uiInteractionFlow.update {
                it.copy(
                    pendingPowerAction = null,
                    isExecutingPowerAction = false
                )
            }
            when (result) {
                is PowerActionResult.Success -> {
                    showToast("Menjalankan ${action.label}...")
                }
                is PowerActionResult.RootDenied -> {
                    val detail = result.detail?.let { " ($it)" }.orEmpty()
                    showToast("Akses root ditolak atau gagal menjalankan ${action.label}$detail.")
                }
                is PowerActionResult.UnavailableNonRoot -> {
                    showToast(result.message)
                }
            }
        }
    }

    fun performShutdown() = requestPowerAction(PowerAction.SHUTDOWN)

    fun performRestart() = requestPowerAction(PowerAction.RESTART)

    fun performRecoveryReboot() = requestPowerAction(PowerAction.RECOVERY)

    fun performBootloaderReboot() = requestPowerAction(PowerAction.BOOTLOADER)

    fun openAppInfo(app: InstalledApp) {
        dismissContextMenu()
        systemRepo.openAppInfo(app)
    }

    fun openAppInfo(packageName: String) {
        dismissContextMenu()
        systemRepo.openAppInfo(packageName)
    }

    fun refreshHomeLauncherStatus() {
        homeStatusFlow.value = systemRepo.readHomeLauncherStatus()
    }

    fun requestSafeHomeSwitch() {
        refreshHomeLauncherStatus()
        uiInteractionFlow.update {
            it.copy(
                activePanel = ActivePanel.NONE,
                showPowerMenu = false,
                contextMenu = null,
                showSafeHomeDialog = true
            )
        }
    }

    fun dismissSafeHomeDialog() {
        uiInteractionFlow.update { it.copy(showSafeHomeDialog = false) }
    }

    fun setSafeHomeGuard(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setSafeHomeGuard(enabled) }
    }

    fun createHomeRoleRequestIntent(): Intent? = systemRepo.createHomeRoleRequestIntent()

    fun launchFallbackHomeLauncher(target: InstalledApp? = null) {
        val candidate = target ?: homeStatusFlow.value.otherHomeLaunchers.firstOrNull()
        dismissSafeHomeDialog()
        closeAllPanels()
        if (candidate != null && systemRepo.launchFallbackHomeLauncher(candidate)) {
            showToast("Beralih ke ${candidate.label}")
        } else {
            systemRepo.openHomeLauncherSettings()
        }
    }

    fun handleHomeIntent() {
        uiInteractionFlow.update {
            it.copy(
                activePanel = ActivePanel.NONE,
                showPowerMenu = false,
                contextMenu = null,
                showSafeHomeDialog = false,
                isLocked = false
            )
        }
        refreshHomeLauncherStatus()
    }

    fun saveAndCheckGitHubRepo(rawRepo: String) {
        val normalized = GitHubUpdateRepository.normalizeGitHubRepoSlug(rawRepo)
        if (normalized == null) {
            githubUpdateFlow.value = GitHubUpdateState(
                status = GitHubUpdateStatus.NOT_CONFIGURED,
                currentVersion = BuildConfig.VERSION_NAME,
                errorMessage = "Format repo tidak valid. Gunakan format owner/repo (contoh: torvalds/linux)."
            )
            return
        }
        viewModelScope.launch {
            prefsRepo.setGitHubRepoSlug(normalized)
            checkForGitHubUpdates(normalized)
        }
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setAutoCheckUpdates(enabled) }
    }

    fun checkForGitHubUpdates(repoOverride: String? = null, silent: Boolean = false) {
        val targetRepo = (repoOverride ?: uiState.value.preferences.githubRepoSlug).trim()
        viewModelScope.launch {
            githubUpdateFlow.update {
                it.copy(
                    status = GitHubUpdateStatus.CHECKING,
                    currentVersion = BuildConfig.VERSION_NAME,
                    errorMessage = null
                )
            }
            val result = githubUpdateRepo.checkLatestUpdate(targetRepo)
            githubUpdateFlow.value = result
            if (!silent) {
                when (result.status) {
                    GitHubUpdateStatus.UPDATE_AVAILABLE ->
                        showToast("Update GitHub tersedia: ${result.latestTag}")
                    GitHubUpdateStatus.UP_TO_DATE ->
                        showToast("Aplikasi sudah versi terbaru (${result.currentVersion})")
                    GitHubUpdateStatus.NOT_CONFIGURED ->
                        showToast("Isi repositori GitHub (owner/repo) terlebih dahulu")
                    GitHubUpdateStatus.ERROR ->
                        showToast(result.errorMessage ?: "Gagal cek update GitHub")
                    else -> Unit
                }
            }
        }
    }

    fun openGitHubReleaseUrl(preferApkAsset: Boolean = false) {
        val st = githubUpdateFlow.value
        val url = (if (preferApkAsset) st.apkAssetUrl else null) ?: st.releaseUrl
        if (url != null) {
            if (!systemRepo.openExternalUrl(url)) {
                showToast("Tidak ada browser untuk membuka tautan rilis")
            }
        }
    }

    fun startInAppUpdate() {
        val current = githubUpdateFlow.value
        val apkUrl = current.apkAssetUrl
        if (apkUrl.isNullOrBlank()) {
            showToast("Rilis ini belum memiliki file .apk, membuka halaman GitHub")
            openGitHubReleaseUrl(preferApkAsset = false)
            return
        }
        if (!apkInstaller.canRequestPackageInstalls()) {
            githubUpdateFlow.update {
                it.copy(
                    inAppStage = InAppUpdateStage.PERMISSION_REQUIRED,
                    errorMessage = null
                )
            }
            return
        }
        downloadAndInstallUpdate(apkUrl, current.latestTag ?: "latest")
    }

    fun openUnknownSourcesPermission(): Intent = apkInstaller.createUnknownSourcesIntent()

    fun onResumeCheckInstallPermission() {
        if (githubUpdateFlow.value.inAppStage == InAppUpdateStage.PERMISSION_REQUIRED &&
            apkInstaller.canRequestPackageInstalls()
        ) {
            startInAppUpdate()
        }
    }

    private fun downloadAndInstallUpdate(apkUrl: String, versionTag: String) {
        viewModelScope.launch {
            githubUpdateFlow.update {
                it.copy(
                    inAppStage = InAppUpdateStage.DOWNLOADING,
                    downloadProgress = 0f,
                    downloadedBytes = 0L,
                    totalBytes = it.apkSizeBytes,
                    installProgress = 0f,
                    errorMessage = null,
                    cleanedUpAfterInstall = false
                )
            }
            val downloadResult = runCatching {
                githubUpdateRepo.downloadApk(
                    context = getApplication(),
                    apkUrl = apkUrl,
                    versionTag = versionTag
                ) { downloaded, total ->
                    val effectiveTotal = if (total > 0L) total else githubUpdateFlow.value.apkSizeBytes
                    val fraction = if (effectiveTotal > 0L) {
                        (downloaded.toFloat() / effectiveTotal.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    githubUpdateFlow.update { st ->
                        st.copy(
                            downloadedBytes = downloaded,
                            totalBytes = effectiveTotal,
                            downloadProgress = fraction
                        )
                    }
                }
            }

            val apkFile = downloadResult.getOrNull()
            if (apkFile == null) {
                val err = downloadResult.exceptionOrNull()?.message ?: "Gagal mengunduh file update"
                githubUpdateRepo.cleanupUpdateFiles(getApplication())
                githubUpdateFlow.update {
                    it.copy(
                        inAppStage = InAppUpdateStage.FAILED,
                        errorMessage = err
                    )
                }
                return@launch
            }

            githubUpdateFlow.update {
                it.copy(
                    inAppStage = InAppUpdateStage.VERIFYING,
                    downloadProgress = 1f,
                    downloadedApkPath = apkFile.absolutePath
                )
            }
            prefsRepo.setPendingUpdateCleanupPath(apkFile.absolutePath)
            delay(450L)

            githubUpdateFlow.update {
                it.copy(
                    inAppStage = InAppUpdateStage.INSTALLING,
                    installProgress = 0.1f
                )
            }
            val installRes = apkInstaller.installApk(apkFile)
            if (installRes.isFailure) {
                val err = installRes.exceptionOrNull()?.message ?: "Gagal memulai proses instalasi"
                githubUpdateRepo.cleanupUpdateFiles(getApplication(), apkFile.absolutePath)
                prefsRepo.setPendingUpdateCleanupPath(null)
                githubUpdateFlow.update {
                    it.copy(
                        inAppStage = InAppUpdateStage.FAILED,
                        errorMessage = err,
                        downloadedApkPath = null
                    )
                }
            }
        }
    }

    private suspend fun completeInstallAndCleanup() {
        val apkPath = githubUpdateFlow.value.downloadedApkPath
        githubUpdateFlow.update {
            it.copy(
                inAppStage = InAppUpdateStage.CLEANING_UP,
                installProgress = 0.95f
            )
        }
        delay(350L)
        githubUpdateRepo.cleanupUpdateFiles(getApplication(), apkPath)
        prefsRepo.setPendingUpdateCleanupPath(null)
        githubUpdateFlow.update {
            it.copy(
                status = GitHubUpdateStatus.UP_TO_DATE,
                inAppStage = InAppUpdateStage.INSTALLED_SUCCESS,
                installProgress = 1f,
                downloadedApkPath = null,
                cleanedUpAfterInstall = true
            )
        }
    }

    fun clearInstallPromptIntent() {
        _installPromptIntent.value = null
    }

    fun dismissInAppUpdateStage() {
        val stage = githubUpdateFlow.value.inAppStage
        if (stage == InAppUpdateStage.FAILED ||
            stage == InAppUpdateStage.INSTALLED_SUCCESS ||
            stage == InAppUpdateStage.PERMISSION_REQUIRED
        ) {
            githubUpdateRepo.cleanupUpdateFiles(getApplication(), githubUpdateFlow.value.downloadedApkPath)
            viewModelScope.launch { prefsRepo.setPendingUpdateCleanupPath(null) }
            githubUpdateFlow.update {
                it.copy(
                    inAppStage = InAppUpdateStage.NONE,
                    downloadedApkPath = null,
                    errorMessage = if (stage == InAppUpdateStage.FAILED) it.errorMessage else null
                )
            }
        }
    }

    fun openHomeLauncherSettings() = systemRepo.openHomeLauncherSettings()
    fun openWifiPanel() = systemRepo.openWifiPanel()
    fun openWifiSettings() = systemRepo.openWifiSettings()
    fun openBluetoothSettings() = systemRepo.openBluetoothSettings()
    fun openLocationSettings() = systemRepo.openLocationSettings()
    fun openDisplaySettings() = systemRepo.openDisplaySettings()
    fun openSoundSettings() = systemRepo.openSoundSettings()
    fun openNotificationsSettings() = systemRepo.openNotificationsSettings()
    fun openFocusDndSettings() = systemRepo.openNotificationPolicySettings()
    fun openBatterySettings() = systemRepo.openBatterySettings()
    fun openBatteryOptimizationSettings() = systemRepo.openBatteryOptimizationSettings()
    fun openWriteSettingsPermission() = systemRepo.openWriteSettingsPermission()
    fun openStorageSettings() = systemRepo.openStorageSettings()
    fun openCastSettings() = systemRepo.openCastSettings()
    fun openAboutDeviceSettings() = systemRepo.openAboutDeviceSettings()
    fun openInputKeyboardSettings() = systemRepo.openInputKeyboardSettings()
    fun openCellularNetworkSettings() = systemRepo.openCellularNetworkSettings()
    fun openAirplaneModeSettings() = systemRepo.openAirplaneModeSettings()
    fun openHotspotTetheringSettings() = systemRepo.openHotspotTetheringSettings()
    fun openVpnSettings() = systemRepo.openVpnSettings()
    fun openAllAppsSettings() = systemRepo.openAllAppsSettings()
    fun openDefaultAppsSettings() = systemRepo.openDefaultAppsSettings()
    fun openDateTimeSettings() = systemRepo.openDateTimeSettings()
    fun openLanguageRegionSettings() = systemRepo.openLanguageRegionSettings()
    fun openAccessibilitySettings() = systemRepo.openAccessibilitySettings()
    fun openCaptioningSettings() = systemRepo.openCaptioningSettings()
    fun openSecuritySettings() = systemRepo.openSecuritySettings()
    fun openPrivacySettings() = systemRepo.openPrivacySettings()
    fun openSystemUpdateSettings() = systemRepo.openSystemUpdateSettings()
    fun openSystemSettings() = systemRepo.openSystemSettings()
    fun openDocumentFolder(mimeType: String) = systemRepo.openDocumentFolder(mimeType)

    fun openWidgetPicker() {
        uiInteractionFlow.update {
            it.copy(
                showWidgetPickerDialog = true,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
        viewModelScope.launch {
            isLoadingWidgetsFlow.value = true
            availableWidgetsFlow.value = widgetManager.loadAvailableAppWidgets()
            isLoadingWidgetsFlow.value = false
        }
    }

    fun dismissWidgetPicker() {
        uiInteractionFlow.update { it.copy(showWidgetPickerDialog = false) }
    }

    fun onWidgetPicked(item: AppWidgetItem) {
        dismissWidgetPicker()
        val info = item.providerInfo ?: widgetManager.findProviderInfo(item.providerPackage, item.providerClass)
        if (info == null) {
            showToast("Widget tidak tersedia di perangkat")
            return
        }
        val appWidgetId = widgetManager.allocateAppWidgetId()
        if (appWidgetId < 0) {
            showToast("Gagal mengalokasikan ID widget")
            return
        }
        val allowed = widgetManager.bindAppWidgetIfAllowed(appWidgetId, info)
        if (allowed) {
            proceedAfterWidgetBound(appWidgetId, item, info)
        } else {
            val intent = widgetManager.createBindIntent(
                appWidgetId = appWidgetId,
                info = info,
                widthDp = item.defaultWidthDp,
                heightDp = item.defaultHeightDp
            )
            _pendingWidgetAction.value = PendingWidgetAction.BindPermission(appWidgetId, item, intent)
        }
    }

    fun onBindPermissionResult(granted: Boolean, appWidgetId: Int, item: AppWidgetItem) {
        if (!granted) {
            widgetManager.deleteAppWidgetId(appWidgetId)
            showToast("Izin pemasangan widget dibatalkan")
            return
        }
        val info = item.providerInfo ?: widgetManager.findProviderInfo(item.providerPackage, item.providerClass)
        if (info == null) {
            widgetManager.deleteAppWidgetId(appWidgetId)
            return
        }
        proceedAfterWidgetBound(appWidgetId, item, info)
    }

    private fun proceedAfterWidgetBound(
        appWidgetId: Int,
        item: AppWidgetItem,
        info: android.appwidget.AppWidgetProviderInfo
    ) {
        if (widgetManager.needsInitialConfiguration(info)) {
            _pendingWidgetAction.value = PendingWidgetAction.Configure(
                appWidgetId = appWidgetId,
                item = item,
                deleteOnCancel = true
            )
        } else {
            commitNewDesktopWidget(appWidgetId, item)
        }
    }

    fun onConfigureWidgetResult(ok: Boolean, appWidgetId: Int, item: AppWidgetItem, deleteOnCancel: Boolean) {
        if (!ok) {
            if (deleteOnCancel) {
                widgetManager.deleteAppWidgetId(appWidgetId)
                showToast("Konfigurasi widget dibatalkan")
            }
            return
        }
        if (deleteOnCancel) {
            commitNewDesktopWidget(appWidgetId, item)
        }
    }

    private fun commitNewDesktopWidget(appWidgetId: Int, item: AppWidgetItem) {
        val activePage = uiState.value.preferences.activeDesktopPage
        val count = uiState.value.preferences.desktopWidgets.count { it.pageIndex == activePage }
        val startX = 108f + (count % 3) * 24f
        val startY = 20f + (count % 4) * 28f
        val widget = DesktopWidget(
            appWidgetId = appWidgetId,
            providerPackage = item.providerPackage,
            providerClass = item.providerClass,
            label = item.widgetLabel,
            xDp = startX,
            yDp = startY,
            widthDp = item.defaultWidthDp,
            heightDp = item.defaultHeightDp,
            minWidthDp = item.minWidthDp,
            minHeightDp = item.minHeightDp,
            pageIndex = activePage
        )
        viewModelScope.launch {
            prefsRepo.addDesktopWidget(widget)
            uiInteractionFlow.update { it.copy(editingWidgetId = appWidgetId) }
            showToast("Widget ditambahkan — seret tepi/sudut untuk ubah ukuran")
        }
    }

    fun reconfigureDesktopWidget(widget: DesktopWidget) {
        val item = AppWidgetItem(
            providerPackage = widget.providerPackage,
            providerClass = widget.providerClass,
            appName = widget.label,
            widgetLabel = widget.label,
            defaultWidthDp = widget.widthDp,
            defaultHeightDp = widget.heightDp,
            minWidthDp = widget.minWidthDp,
            minHeightDp = widget.minHeightDp
        )
        _pendingWidgetAction.value = PendingWidgetAction.Configure(
            appWidgetId = widget.appWidgetId,
            item = item,
            deleteOnCancel = false
        )
    }

    fun clearPendingWidgetAction() {
        _pendingWidgetAction.value = null
    }

    fun startEditingWidget(appWidgetId: Int?) {
        val resolvedId = appWidgetId ?: uiState.value.preferences.desktopWidgets.lastOrNull()?.appWidgetId
        uiInteractionFlow.update {
            it.copy(
                editingWidgetId = resolvedId,
                activePanel = ActivePanel.NONE,
                contextMenu = null
            )
        }
    }

    fun stopEditingWidget() {
        uiInteractionFlow.update { it.copy(editingWidgetId = null) }
    }

    fun updateWidgetBounds(
        appWidgetId: Int,
        xDp: Float,
        yDp: Float,
        widthDp: Float,
        heightDp: Float
    ) {
        viewModelScope.launch {
            prefsRepo.updateDesktopWidgetBounds(appWidgetId, xDp, yDp, widthDp, heightDp)
        }
    }

    fun removeDesktopWidget(appWidgetId: Int) {
        widgetManager.deleteAppWidgetId(appWidgetId)
        viewModelScope.launch {
            prefsRepo.removeDesktopWidget(appWidgetId)
            uiInteractionFlow.update { current ->
                if (current.editingWidgetId == appWidgetId) {
                    current.copy(editingWidgetId = null)
                } else current
            }
            showToast("Widget dihapus dari desktop")
        }
    }

    fun showToast(message: String) {
        uiInteractionFlow.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        uiInteractionFlow.update { it.copy(toastMessage = null) }
    }
}
