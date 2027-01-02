package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.DesktopWidgetManager
import com.example.model.ActivePanel
import com.example.model.DesktopShortcut
import com.example.model.DesktopWindowType
import com.example.model.DisplayOrientationMode
import com.example.model.ExplorerLocation
import com.example.model.GitHubUpdateStatus
import com.example.model.ShortcutKind
import com.example.model.StartupStage
import com.example.model.WallpaperOption
import com.example.model.Win11SettingsSection
import com.example.model.Win11SettingsSubPage
import com.example.ui.components.SafeHomeChooserDialog
import com.example.ui.components.UserFilesWindowContent
import com.example.ui.components.Win11CalendarFlyout
import com.example.ui.components.Win11ContextMenuDialog
import com.example.ui.components.Win11DesktopGrid
import com.example.ui.components.Win11DesktopLayoutDialog
import com.example.ui.components.Win11DesktopPageIndicator
import com.example.ui.components.Win11DesktopWidgetsLayer
import com.example.ui.components.Win11ExplorerTabStrip
import com.example.ui.components.Win11FileExplorerContent
import com.example.ui.components.Win11HiddenTrayFlyout
import com.example.ui.components.Win11BootScreen
import com.example.ui.components.Win11InAppUpdateDialog
import com.example.ui.components.Win11PowerConfirmDialog
import com.example.ui.components.Win11QuickSettingsFlyout
import com.example.ui.components.Win11SettingsTitleBar
import com.example.ui.components.Win11SettingsWindow
import com.example.ui.components.Win11SignInScreen
import com.example.ui.components.Win11StartMenu
import com.example.ui.components.Win11TaskViewFlyout
import com.example.ui.components.Win11Taskbar
import com.example.ui.components.Win11BatteryFlyout
import com.example.ui.components.Win11SoundFlyout
import com.example.ui.components.Win11WifiFlyout
import com.example.ui.components.Win11WidgetPickerDialog
import com.example.ui.components.Win11WindowFrame
import com.example.ui.theme.Win11LauncherTheme
import com.example.ui.theme.WinNightLightAmber
import com.example.viewmodel.FileExplorerViewModel
import com.example.viewmodel.LauncherViewModel
import com.example.viewmodel.PendingWidgetAction

class MainActivity : ComponentActivity() {

    private var homeIntentSeq by mutableIntStateOf(0)
    private var activeBindAction: PendingWidgetAction.BindPermission? = null
    private var activeConfigureAction: PendingWidgetAction.Configure? = null
    private var onConfigureResultCallback: ((Boolean, PendingWidgetAction.Configure) -> Unit)? = null

    @Deprecated("Required for AppWidgetHost configure activity result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION")
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == DesktopWidgetManager.REQUEST_CONFIGURE_APPWIDGET) {
            val pending = activeConfigureAction
            activeConfigureAction = null
            if (pending != null) {
                onConfigureResultCallback?.invoke(resultCode == RESULT_OK, pending)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            homeIntentSeq++
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            val viewModel: LauncherViewModel = viewModel()
            val explorerViewModel: FileExplorerViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val explorerState by explorerViewModel.state.collectAsStateWithLifecycle()
            val explorerToast by explorerViewModel.toastEvent.collectAsStateWithLifecycle()
            val installPrompt by viewModel.installPromptIntent.collectAsStateWithLifecycle()
            val pendingWidgetAction by viewModel.pendingWidgetAction.collectAsStateWithLifecycle()
            val wifiScanState by viewModel.wifiScanState.collectAsStateWithLifecycle()
            val bluetoothScanState by viewModel.bluetoothScanState.collectAsStateWithLifecycle()
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current

            val homeRoleLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshHomeLauncherStatus()
            }

            val unknownSourcesLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.onResumeCheckInstallPermission()
            }

            val bindWidgetLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) { result ->
                val pending = activeBindAction
                activeBindAction = null
                if (pending != null) {
                    viewModel.onBindPermissionResult(
                        granted = result.resultCode == RESULT_OK,
                        appWidgetId = pending.appWidgetId,
                        item = pending.item
                    )
                }
            }

            DisposableEffect(viewModel) {
                onConfigureResultCallback = { ok, action ->
                    viewModel.onConfigureWidgetResult(
                        ok = ok,
                        appWidgetId = action.appWidgetId,
                        item = action.item,
                        deleteOnCancel = action.deleteOnCancel
                    )
                }
                onDispose {
                    onConfigureResultCallback = null
                }
            }

            val bluetoothEnableLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                viewModel.refreshTelemetry()
            }

            val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                viewModel.refreshTelemetry()
            }

            val wifiLocationPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                viewModel.refreshWifiPermissionState()
                if (granted) {
                    viewModel.startWifiScan()
                }
            }

            val allFilesAccessLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                explorerViewModel.onAppResumed()
            }

            val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestMultiplePermissions()
            ) {
                explorerViewModel.onAppResumed()
            }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.widgetManager.startListening()
                        Lifecycle.Event.ON_STOP -> viewModel.widgetManager.stopListening()
                        Lifecycle.Event.ON_RESUME -> {
                            viewModel.refreshHomeLauncherStatus()
                            viewModel.refreshTelemetry()
                            viewModel.onResumeCheckInstallPermission()
                            explorerViewModel.onAppResumed()
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    viewModel.widgetManager.stopListening()
                }
            }

            LaunchedEffect(homeIntentSeq) {
                if (homeIntentSeq > 0) {
                    viewModel.handleHomeIntent()
                }
            }

            LaunchedEffect(pendingWidgetAction) {
                when (val action = pendingWidgetAction) {
                    is PendingWidgetAction.BindPermission -> {
                        activeBindAction = action
                        viewModel.clearPendingWidgetAction()
                        runCatching {
                            bindWidgetLauncher.launch(action.intent)
                        }.onFailure {
                            activeBindAction = null
                            viewModel.onBindPermissionResult(false, action.appWidgetId, action.item)
                        }
                    }
                    is PendingWidgetAction.Configure -> {
                        activeConfigureAction = action
                        viewModel.clearPendingWidgetAction()
                        val launched = viewModel.widgetManager.launchConfigureActivity(
                            activity = this@MainActivity,
                            appWidgetId = action.appWidgetId
                        )
                        if (!launched) {
                            activeConfigureAction = null
                            viewModel.onConfigureWidgetResult(
                                ok = false,
                                appWidgetId = action.appWidgetId,
                                item = action.item,
                                deleteOnCancel = action.deleteOnCancel
                            )
                        }
                    }
                    null -> Unit
                }
            }

            LaunchedEffect(installPrompt) {
                installPrompt?.let { promptIntent ->
                    runCatching {
                        context.startActivity(promptIntent)
                    }.onFailure {
                        viewModel.showToast("Tidak dapat membuka prompt instalasi sistem")
                    }
                    viewModel.clearInstallPromptIntent()
                }
            }

            val photoPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    viewModel.setWallpaper(WallpaperOption.CUSTOM_URI, uri.toString())
                }
            }

            val avatarPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        context.contentResolver.takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        )
                    }
                    viewModel.setUserAvatarUri(uri.toString())
                }
            }

            val mountFolderLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocumentTree()
            ) { treeUri: Uri? ->
                if (treeUri != null) {
                    explorerViewModel.mountSafTreeUri(treeUri)
                }
            }

            val importFileLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { docUri: Uri? ->
                if (docUri != null) {
                    explorerViewModel.importFileUri(docUri)
                }
            }

            // Sync system bars immersion preference (status bar + navigation bar)
            LaunchedEffect(
                state.preferences.hideSystemStatusBar,
                state.preferences.hideSystemNavBar,
                state.preferences.isDarkTheme
            ) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (state.preferences.hideSystemStatusBar) {
                    controller.hide(WindowInsetsCompat.Type.statusBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.statusBars())
                }
                if (state.preferences.hideSystemNavBar) {
                    controller.hide(WindowInsetsCompat.Type.navigationBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.navigationBars())
                }
            }

            // Apply in-app Display orientation preference
            LaunchedEffect(state.preferences.displayOrientation) {
                requestedOrientation = when (state.preferences.displayOrientation) {
                    DisplayOrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    DisplayOrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    DisplayOrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    DisplayOrientationMode.REVERSE_LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                }
            }

            LaunchedEffect(state.toastMessage) {
                state.toastMessage?.let { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearToast()
                }
            }

            LaunchedEffect(explorerToast) {
                explorerToast?.let { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    explorerViewModel.clearToast()
                }
            }

            // Intercept Back button cleanly for startup flow, panels, and windows
            BackHandler(
                enabled = state.startupStage != StartupStage.READY ||
                    state.isLocked ||
                    state.showSafeHomeDialog ||
                    state.pendingPowerAction != null ||
                    state.showWidgetPickerDialog ||
                    state.showDesktopLayoutDialog ||
                    state.editingWidgetId != null ||
                    state.activePanel != ActivePanel.NONE ||
                    state.openWindows.any { !it.isMinimized } ||
                    state.contextMenu != null
            ) {
                when {
                    state.startupStage != StartupStage.READY || state.isLocked -> {
                        // Keep startup boot / login screen active on Back press
                    }
                    state.pendingPowerAction != null -> viewModel.dismissPowerConfirm()
                    state.showSafeHomeDialog -> viewModel.dismissSafeHomeDialog()
                    state.showWidgetPickerDialog -> viewModel.dismissWidgetPicker()
                    state.showDesktopLayoutDialog -> viewModel.dismissDesktopLayoutDialog()
                    state.contextMenu != null -> viewModel.dismissContextMenu()
                    state.editingWidgetId != null -> viewModel.stopEditingWidget()
                    state.activePanel != ActivePanel.NONE -> viewModel.closeAllPanels()
                    state.activeWindowType == DesktopWindowType.FILE_EXPLORER &&
                        explorerState.activeTab.backStack.isNotEmpty() -> {
                        explorerViewModel.navigateBack()
                    }
                    state.activeWindowType == DesktopWindowType.SETTINGS_PERSONALIZE &&
                        (state.activeSettingsSubPage != Win11SettingsSubPage.NONE || state.settingsBackStack.isNotEmpty()) -> {
                        viewModel.navigateSettingsBack()
                    }
                    state.activeWindowType != null -> {
                        val active = state.activeWindowType
                        if (active != null) viewModel.minimizeWindow(active)
                    }
                }
            }

            Win11LauncherTheme(darkTheme = state.preferences.isDarkTheme) {
                Win11DesktopRoot(
                    state = state,
                    wifiScanState = wifiScanState,
                    bluetoothScanState = bluetoothScanState,
                    explorerState = explorerState,
                    viewModel = viewModel,
                    explorerViewModel = explorerViewModel,
                    onPickCustomWallpaper = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onPickUserAvatar = {
                        avatarPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onMountDeviceFolder = { mountFolderLauncher.launch(null) },
                    onImportFile = { importFileLauncher.launch(arrayOf("*/*")) },
                    onRequestAllFilesAccess = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                            val appIntent = Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            runCatching {
                                allFilesAccessLauncher.launch(appIntent)
                            }.onFailure {
                                runCatching {
                                    allFilesAccessLauncher.launch(
                                        Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                                    )
                                }.onFailure {
                                    viewModel.showToast("Tidak dapat membuka pengaturan izin akses semua file")
                                }
                            }
                        } else {
                            legacyStoragePermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_EXTERNAL_STORAGE,
                                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                                )
                            )
                        }
                    },
                    onLaunchSystemHomeRole = {
                        viewModel.dismissSafeHomeDialog()
                        val roleIntent = viewModel.createHomeRoleRequestIntent()
                        if (roleIntent != null) {
                            runCatching { homeRoleLauncher.launch(roleIntent) }
                                .onFailure { viewModel.openHomeLauncherSettings() }
                        } else {
                            viewModel.openHomeLauncherSettings()
                        }
                    },
                    onRequestUnknownSourcesPermission = {
                        runCatching {
                            unknownSourcesLauncher.launch(viewModel.openUnknownSourcesPermission())
                        }.onFailure {
                            viewModel.showToast("Tidak dapat membuka pengaturan izin sumber tidak dikenal")
                        }
                    },
                    onRequestLocationPermission = {
                        wifiLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onRequestBluetoothPermissions = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            bluetoothPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.BLUETOOTH_CONNECT,
                                    Manifest.permission.BLUETOOTH_SCAN
                                )
                            )
                        } else {
                            wifiLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                        }
                    },
                    onBluetoothToggleClick = {
                        val bt = state.telemetry.bluetoothDetails
                        if (!bt.hasAdapter) {
                            viewModel.openBluetoothSettings()
                        } else if (!bt.isEnabled) {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !bt.hasPermission) {
                                bluetoothPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.BLUETOOTH_CONNECT,
                                        Manifest.permission.BLUETOOTH_SCAN
                                    )
                                )
                            } else {
                                runCatching {
                                    bluetoothEnableLauncher.launch(viewModel.createBluetoothEnableIntent())
                                }.onFailure {
                                    viewModel.openBluetoothSettings()
                                }
                            }
                        } else {
                            viewModel.openBluetoothSettings()
                        }
                    },
                    onBrightnessChange = { level ->
                        val appliedSystem = viewModel.setSystemBrightness(level)
                        if (!appliedSystem) {
                            val clampedFraction = (level / 255f).coerceIn(0.05f, 1f)
                            window.attributes = window.attributes.apply {
                                screenBrightness = clampedFraction
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun Win11DesktopRoot(
    state: com.example.viewmodel.LauncherUiState,
    wifiScanState: com.example.model.WifiScanState,
    bluetoothScanState: com.example.model.BluetoothScanState,
    explorerState: com.example.model.FileExplorerState,
    viewModel: LauncherViewModel,
    explorerViewModel: FileExplorerViewModel,
    onPickCustomWallpaper: () -> Unit,
    onPickUserAvatar: () -> Unit,
    onMountDeviceFolder: () -> Unit,
    onImportFile: () -> Unit,
    onRequestAllFilesAccess: () -> Unit,
    onLaunchSystemHomeRole: () -> Unit,
    onRequestUnknownSourcesPermission: () -> Unit,
    onRequestLocationPermission: () -> Unit,
    onRequestBluetoothPermissions: () -> Unit,
    onBluetoothToggleClick: () -> Unit,
    onBrightnessChange: (Int) -> Unit
) {
    val prefs = state.preferences
    val fallbackHomeApp = state.homeLauncherStatus.otherHomeLaunchers.firstOrNull()
    val pageCount = prefs.desktopPages.size.coerceAtLeast(1)
    val safeActivePage = prefs.activeDesktopPage.coerceIn(0, pageCount - 1)
    val pagerState = rememberPagerState(
        initialPage = safeActivePage,
        pageCount = { pageCount }
    )
    val latestActivePage by rememberUpdatedState(safeActivePage)
    val latestPageCount by rememberUpdatedState(pageCount)
    var isProgrammaticScroll by remember { mutableStateOf(false) }

    LaunchedEffect(safeActivePage, pageCount) {
        val target = safeActivePage.coerceIn(0, pageCount - 1)
        if (pagerState.currentPage != target) {
            isProgrammaticScroll = true
            try {
                pagerState.animateScrollToPage(target)
            } finally {
                isProgrammaticScroll = false
            }
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow {
            Triple(pagerState.settledPage, pagerState.currentPage, pagerState.isScrollInProgress)
        }.collect { (settled, current, scrolling) ->
            if (!scrolling && !isProgrammaticScroll && settled == current) {
                val clamped = settled.coerceIn(0, latestPageCount - 1)
                if (clamped != latestActivePage) {
                    viewModel.selectDesktopPage(clamped)
                }
            }
        }
    }

    val shortcutCountsByPage = remember(state.desktopShortcutsByPage, pageCount) {
        (0 until pageCount).map { idx ->
            state.desktopShortcutsByPage.getOrElse(idx) { emptyList() }.size
        }
    }
    val widgetCountsByPage = remember(prefs.desktopWidgets, pageCount) {
        (0 until pageCount).map { idx ->
            prefs.desktopWidgets.count { it.pageIndex.coerceIn(0, pageCount - 1) == idx }
        }
    }

    fun openThisPcInExplorer() {
        explorerViewModel.openLocationInActiveOrNewTab(ExplorerLocation.ThisPc)
        viewModel.openWindow(DesktopWindowType.FILE_EXPLORER)
    }

    fun handleOpenShortcut(shortcut: DesktopShortcut) {
        when (shortcut.kind) {
            ShortcutKind.THIS_PC -> {
                viewModel.selectShortcut(shortcut.id)
                openThisPcInExplorer()
            }
            ShortcutKind.USER_FILES -> {
                explorerViewModel.openLocationInActiveOrNewTab(ExplorerLocation.Home)
                viewModel.selectShortcut(shortcut.id)
                viewModel.openWindow(DesktopWindowType.FILE_EXPLORER)
            }
            ShortcutKind.RECYCLE_BIN -> {
                explorerViewModel.openLocationInActiveOrNewTab(ExplorerLocation.RecycleBin)
                viewModel.selectShortcut(shortcut.id)
                viewModel.openWindow(DesktopWindowType.FILE_EXPLORER)
            }
            else -> viewModel.openShortcut(shortcut)
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        com.example.ui.components.LocalWorkProfilePaused provides state.workProfileStatus.isPaused
    ) {
    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Desktop Wallpaper Layer
        WallpaperBackground(
            option = prefs.wallpaperOption,
            customUri = prefs.customWallpaperUri,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Main Desktop Workspace + Bottom Taskbar
        Column(modifier = Modifier.fillMaxSize()) {
            // Desktop Canvas (Respects status bar cutout at top)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .then(if (!prefs.hideSystemStatusBar) Modifier.statusBarsPadding() else Modifier)
            ) {
                // Multi-page Virtual Desktops Pager (Icons + Per-Page Widgets)
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = state.editingWidgetId == null &&
                        state.contextMenu == null &&
                        state.activePanel == ActivePanel.NONE,
                    key = { idx -> prefs.desktopPages.getOrNull(idx)?.id ?: "page_$idx" },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("desktop_pager")
                ) { pageIdx ->
                    val pageShortcuts = state.desktopShortcutsByPage.getOrElse(pageIdx) { emptyList() }
                    val pageWidgets = prefs.desktopWidgets.filter {
                        it.pageIndex.coerceIn(0, pageCount - 1) == pageIdx
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("desktop_page_$pageIdx")
                    ) {
                        Win11DesktopGrid(
                            shortcuts = pageShortcuts,
                            savedPositions = prefs.desktopShortcutPositions,
                            iconSize = prefs.desktopIconSize,
                            gridColumns = prefs.desktopGridColumns,
                            gridRows = prefs.desktopGridRows,
                            desktopScale = prefs.desktopScale,
                            selectedShortcutId = state.selectedShortcutId,
                            onDesktopTap = { viewModel.closeAllPanels() },
                            onDesktopLongPress = { viewModel.showDesktopBackgroundMenu() },
                            onShortcutTap = { handleOpenShortcut(it) },
                            onShortcutLongPress = { viewModel.showShortcutContextMenu(it) },
                            onMoveShortcutToCell = { shortcutId, targetCell, resolvedPositions ->
                                viewModel.moveShortcutToGridCell(
                                    shortcutId = shortcutId,
                                    targetCell = targetCell,
                                    currentResolvedPositions = resolvedPositions
                                )
                            }
                        )

                        Win11DesktopWidgetsLayer(
                            widgets = pageWidgets,
                            widgetManager = viewModel.widgetManager,
                            editingWidgetId = state.editingWidgetId,
                            desktopPages = prefs.desktopPages,
                            onStartEditing = { viewModel.startEditingWidget(it) },
                            onStopEditing = { viewModel.stopEditingWidget() },
                            onUpdateBounds = { id, x, y, w, h ->
                                viewModel.updateWidgetBounds(id, x, y, w, h)
                            },
                            onReconfigureWidget = { viewModel.reconfigureDesktopWidget(it) },
                            onMoveWidgetToPage = { id, targetIdx ->
                                viewModel.moveWidgetToPage(id, targetIdx)
                            },
                            onRemoveWidget = { viewModel.removeDesktopWidget(it) }
                        )
                    }
                }

                // Bottom Page Dots Strip (visible when 2+ pages exist)
                Win11DesktopPageIndicator(
                    pages = prefs.desktopPages,
                    activePageIndex = safeActivePage,
                    onSelectPage = { viewModel.selectDesktopPage(it) },
                    onAddPage = { viewModel.addDesktopPage() },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 6.dp)
                )

                // Open Windows Layer
                state.openWindows.filterNot { it.isMinimized }.forEachIndexed { index, winState ->
                    androidx.compose.runtime.key(winState.type) {
                        val isExplorer = winState.type == DesktopWindowType.FILE_EXPLORER
                        val isSettings = winState.type == DesktopWindowType.SETTINGS_PERSONALIZE
                        Win11WindowFrame(
                            windowState = winState,
                            isFocused = state.activeWindowType == winState.type,
                            cascadeIndex = index,
                            onFocus = { viewModel.openWindow(winState.type) },
                            onMinimize = { viewModel.minimizeWindow(winState.type) },
                            onToggleMaximize = { viewModel.toggleMaximizeWindow(winState.type) },
                            onClose = { viewModel.closeWindow(winState.type) },
                            useExplorerFrameColors = isExplorer,
                            customTitleBar = when {
                                isExplorer -> { dragModifier, captionButtons ->
                                    Win11ExplorerTabStrip(
                                        tabs = explorerState.tabs,
                                        activeTabIndex = explorerState.activeTabIndex,
                                        dragModifier = dragModifier,
                                        captionButtons = captionButtons,
                                        onSelectTab = { explorerViewModel.selectTab(it) },
                                        onAddTab = { explorerViewModel.addNewTab() },
                                        onCloseTab = { explorerViewModel.closeTab(it) }
                                    )
                                }
                                isSettings -> { dragModifier, captionButtons ->
                                    Win11SettingsTitleBar(
                                        canNavigateBack = state.activeSettingsSubPage != Win11SettingsSubPage.NONE ||
                                            state.settingsBackStack.isNotEmpty(),
                                        onNavigateBack = { viewModel.navigateSettingsBack() },
                                        dragModifier = dragModifier,
                                        captionButtons = captionButtons
                                    )
                                }
                                else -> null
                            }
                        ) {
                        when (winState.type) {
                            DesktopWindowType.FILE_EXPLORER -> Win11FileExplorerContent(
                                state = explorerState,
                                telemetry = state.telemetry,
                                installedAppsCount = state.installedApps.size,
                                onSelectTab = { explorerViewModel.selectTab(it) },
                                onAddTab = { explorerViewModel.addNewTab() },
                                onCloseTab = { explorerViewModel.closeTab(it) },
                                onNavigate = { explorerViewModel.navigateTo(it) },
                                onBack = { explorerViewModel.navigateBack() },
                                onForward = { explorerViewModel.navigateForward() },
                                onUp = { explorerViewModel.navigateUp() },
                                onRefresh = { explorerViewModel.refreshCurrentTab() },
                                onSearchChange = { explorerViewModel.updateSearchQuery(it) },
                                onSetViewMode = { explorerViewModel.setViewMode(it) },
                                onSetSortBy = { explorerViewModel.setSortBy(it) },
                                onSetSortDirection = { explorerViewModel.setSortDirection(it) },
                                onToggleDetailsPane = { explorerViewModel.toggleDetailsPane() },
                                onToggleHiddenFiles = { explorerViewModel.toggleHiddenFiles() },
                                onToggleCompactView = { explorerViewModel.toggleCompactView() },
                                onToggleItemCheckBoxes = { explorerViewModel.toggleItemCheckBoxes() },
                                onItemClick = { explorerViewModel.openItem(it) },
                                onOpenInNewTab = { explorerViewModel.openFolderInNewTab(it) },
                                onItemToggleSelect = { explorerViewModel.toggleItemSelection(it.id) },
                                onSelectAll = { explorerViewModel.selectAllItems() },
                                onInvertSelection = { explorerViewModel.invertSelection() },
                                onClearSelection = { explorerViewModel.clearSelection() },
                                onCreateFolder = { explorerViewModel.createNewFolder(it) },
                                onCreateTextFile = { explorerViewModel.createNewTextFile(it) },
                                onImportFile = onImportFile,
                                onMountDeviceFolder = onMountDeviceFolder,
                                onOpenMountedFolder = { explorerViewModel.openMountedSafFolder(it) },
                                onUnmountSafFolder = { explorerViewModel.unmountSafFolder(it) },
                                onRequestAllFilesAccess = onRequestAllFilesAccess,
                                onRenameItem = { item, newName -> explorerViewModel.renameItem(item, newName) },
                                onCopySelected = { explorerViewModel.copySelected() },
                                onCutSelected = { explorerViewModel.cutSelected() },
                                onCopySingle = { explorerViewModel.copyItems(listOf(it)) },
                                onCutSingle = { explorerViewModel.cutItems(listOf(it)) },
                                onPaste = { explorerViewModel.pasteClipboard() },
                                onPasteIntoFolder = { explorerViewModel.pasteIntoFolderItem(it) },
                                onDeleteSelected = { explorerViewModel.deleteSelected() },
                                onDeleteSingle = { explorerViewModel.deleteItems(listOf(it)) },
                                onRestoreSelected = { explorerViewModel.restoreSelectedFromTrash() },
                                onRestoreSingle = { explorerViewModel.restoreItemsFromTrash(listOf(it)) },
                                onEmptyTrash = { explorerViewModel.emptyRecycleBin() },
                                onShareItem = { explorerViewModel.shareItem(it) },
                                onCopyPath = { explorerViewModel.copyPathToClipboard(it) },
                                onInspectProperties = { explorerViewModel.inspectProperties(it) },
                                onDismissProperties = { explorerViewModel.dismissProperties() },
                                onOpenAppManager = {
                                    viewModel.openSettingsWindow(
                                        section = Win11SettingsSection.APPS,
                                        subPage = Win11SettingsSubPage.APPS_INSTALLED
                                    )
                                },
                                onOpenSystemStorage = { viewModel.openStorageSettings() },
                                onSavePreviewText = { explorerViewModel.savePreviewText(it) },
                                onOpenPreviewExternally = { explorerViewModel.openExternally(it) },
                                onSetImageAsWallpaper = { item ->
                                    val uri = explorerViewModel.getFileUriForWallpaper(item)
                                    if (uri != null) {
                                        viewModel.setWallpaper(WallpaperOption.CUSTOM_URI, uri)
                                        explorerViewModel.dismissPreview()
                                        viewModel.showToast("Desktop wallpaper updated")
                                    }
                                },
                                onDismissPreview = { explorerViewModel.dismissPreview() },
                                showEmbeddedTabStrip = false
                            )
                            DesktopWindowType.THIS_PC -> Unit
                            DesktopWindowType.USER_FILES -> UserFilesWindowContent(
                                onOpenMimeCategory = { viewModel.openDocumentFolder(it) },
                                onOpenStorageSettings = { viewModel.openStorageSettings() }
                            )
                            DesktopWindowType.SETTINGS_PERSONALIZE -> Win11SettingsWindow(
                                activeSection = state.activeSettingsSection,
                                activeSubPage = state.activeSettingsSubPage,
                                preferences = prefs,
                                telemetry = state.telemetry,
                                homeLauncherStatus = state.homeLauncherStatus,
                                githubUpdateState = state.githubUpdateState,
                                installedApps = state.installedApps,
                                workProfileStatus = state.workProfileStatus,
                                environmentInfo = state.settingsEnvironmentInfo,
                                wifiScanState = wifiScanState,
                                currentTimeMillis = state.currentTimeMillis,
                                onSelectSection = { viewModel.selectSettingsSection(it) },
                                onNavigateSubPage = { viewModel.navigateToSettingsSubPage(it) },
                                onBrightnessChange = onBrightnessChange,
                                onSetNightLightEnabled = { viewModel.setNightLightEnabled(it) },
                                onSetNightLightWarmth = { viewModel.setNightLightWarmth(it) },
                                onSetDesktopIconSize = { viewModel.setDesktopIconSize(it) },
                                onSetDisplayOrientation = { viewModel.setDisplayOrientation(it) },
                                onSetHideStatusBar = { viewModel.setHideSystemStatusBar(it) },
                                onSetHideNavBar = { viewModel.setHideSystemNavBar(it) },
                                onOpenWriteSettingsPermission = { viewModel.openWriteSettingsPermission() },
                                onSetUserName = { viewModel.setUserName(it) },
                                onPickUserAvatar = onPickUserAvatar,
                                onClearUserAvatar = { viewModel.setUserAvatarUri(null) },
                                onSetDarkTheme = { viewModel.setDarkTheme(it) },
                                onSelectWallpaper = { viewModel.setWallpaper(it) },
                                onPickCustomWallpaper = onPickCustomWallpaper,
                                onOpenWidgetPicker = { viewModel.openWidgetPicker() },
                                onOpenDesktopLayout = { viewModel.openDesktopLayoutDialog() },
                                onRestoreDefaults = { viewModel.restoreDefaultShortcuts() },
                                onRequestSafeHomeSwitch = {
                                    if (prefs.safeHomeGuardEnabled) {
                                        viewModel.requestSafeHomeSwitch()
                                    } else {
                                        onLaunchSystemHomeRole()
                                    }
                                },
                                onSetSafeHomeGuard = { viewModel.setSafeHomeGuard(it) },
                                onSet24HourClock = { viewModel.setUse24HourClock(it) },
                                onSetShowSeconds = { viewModel.setShowSecondsInClock(it) },
                                onCheckGitHubUpdates = { viewModel.checkForGitHubUpdates() },
                                onStartInAppUpdate = { viewModel.startInAppUpdate() },
                                onOpenGitHubRelease = { preferApk -> viewModel.openGitHubReleaseUrl(preferApk) },
                                onSetAutoCheckUpdates = { viewModel.setAutoCheckUpdates(it) },
                                onSaveAndCheckGitHubRepo = { viewModel.saveAndCheckGitHubRepo(it) },
                                onOpenDisplaySettings = { viewModel.openDisplaySettings() },
                                onOpenSoundSettings = { viewModel.openSoundSettings() },
                                onOpenNotificationsSettings = { viewModel.openNotificationsSettings() },
                                onOpenFocusDndSettings = { viewModel.openFocusDndSettings() },
                                onOpenBatterySettings = { viewModel.openBatterySettings() },
                                onOpenStorageSettings = { viewModel.openStorageSettings() },
                                onOpenCastSettings = { viewModel.openCastSettings() },
                                onOpenAboutDeviceSettings = { viewModel.openAboutDeviceSettings() },
                                onOpenBluetoothSettings = { viewModel.openBluetoothSettings() },
                                onOpenInputKeyboardSettings = { viewModel.openInputKeyboardSettings() },
                                onOpenWifiSettings = { viewModel.openWifiSettings() },
                                onOpenCellularNetworkSettings = { viewModel.openCellularNetworkSettings() },
                                onOpenAirplaneModeSettings = { viewModel.openAirplaneModeSettings() },
                                onOpenHotspotTetheringSettings = { viewModel.openHotspotTetheringSettings() },
                                onOpenVpnSettings = { viewModel.openVpnSettings() },
                                onOpenAllAppsSettings = { viewModel.openAllAppsSettings() },
                                onOpenDefaultAppsSettings = { viewModel.openDefaultAppsSettings() },
                                onOpenAndroidAccountsSettings = { viewModel.openAndroidAccountsSettings() },
                                onOpenDateTimeSettings = { viewModel.openDateTimeSettings() },
                                onOpenLanguageRegionSettings = { viewModel.openLanguageRegionSettings() },
                                onOpenBatteryOptimizationSettings = { viewModel.openBatteryOptimizationSettings() },
                                onOpenAccessibilitySettings = { viewModel.openAccessibilitySettings() },
                                onOpenCaptioningSettings = { viewModel.openCaptioningSettings() },
                                onOpenSecuritySettings = { viewModel.openSecuritySettings() },
                                onOpenPrivacySettings = { viewModel.openPrivacySettings() },
                                onOpenLocationSettings = { viewModel.openLocationSettings() },
                                onOpenSystemUpdateSettings = { viewModel.openSystemUpdateSettings() },
                                onOpenSystemSettings = { viewModel.openSystemSettings() },
                                onLaunchApp = { viewModel.launchApp(it) },
                                onToggleDesktopApp = { viewModel.toggleDesktopApp(it) },
                                onTogglePinStart = { viewModel.togglePinToStart(it) },
                                onTogglePinTaskbar = { viewModel.togglePinToTaskbar(it) },
                                onOpenAppInfo = { viewModel.openAppInfo(it) },
                                onOpenAppInfoByPackage = { viewModel.openAppInfoByPackage(it) },
                                onOpenHomeLauncherSettings = { viewModel.openHomeLauncherSettings() },
                                onOpenFallbackLauncher = { viewModel.launchFallbackHomeLauncher(it) },
                                onToggleWorkProfilePaused = { viewModel.toggleWorkProfilePaused() },
                                onSignOutUser = { viewModel.signOutUser() },
                                onToggleMute = { viewModel.toggleMute() },
                                onMediaVolumeChange = { viewModel.setMediaVolume(it) },
                                onRingVolumeChange = { viewModel.setRingVolume(it) },
                                onAlarmVolumeChange = { viewModel.setAlarmVolume(it) },
                                onRingerModeSelect = { viewModel.setRingerMode(it) },
                                onSetNotificationsEnabled = { viewModel.setNotificationsEnabled(it) },
                                onSetShowTrayNotificationDot = { viewModel.setShowTrayNotificationDot(it) },
                                onSetUpdateAlertsEnabled = { viewModel.setUpdateAlertsEnabled(it) },
                                onSetFocusHideNotificationDot = { viewModel.setFocusHideNotificationDot(it) },
                                onClearUpdateCache = { viewModel.clearUpdateCache() },
                                onSetNearbySharingMode = { viewModel.setNearbySharingMode(it) },
                                onToggleWifiOrPanel = { viewModel.toggleWifiOrOpenPanel() },
                                onShowMessage = { viewModel.showToast(it) },
                                onSetTaskbarAlignment = { viewModel.setTaskbarAlignment(it) },
                                onSetTaskbarHeightDp = { viewModel.setTaskbarHeightDp(it) },
                                onSetTaskbarStyle = { viewModel.setTaskbarStyle(it) },
                                onSetTaskbarIconSize = { viewModel.setTaskbarIconSize(it) },
                                onSetTaskbarOpacity = { viewModel.setTaskbarOpacity(it) },
                                onSetTaskbarShowDivider = { viewModel.setTaskbarShowDivider(it) },
                                onSetTaskbarShowActiveIndicator = { viewModel.setTaskbarShowActiveIndicator(it) },
                                onSetTaskbarSearchMode = { viewModel.setTaskbarSearchMode(it) },
                                onSetShowTaskView = { viewModel.setShowTaskViewInTaskbar(it) },
                                onSetShowFileExplorer = { viewModel.setShowFileExplorerInTaskbar(it) },
                                onSetShowPinnedApps = { viewModel.setShowPinnedAppsInTaskbar(it) },
                                onSetShowHiddenTray = { viewModel.setShowHiddenTrayInTaskbar(it) },
                                onSetShowTrayNetwork = { viewModel.setShowTrayNetwork(it) },
                                onSetShowTrayVolume = { viewModel.setShowTrayVolume(it) },
                                onSetShowTrayBattery = { viewModel.setShowTrayBattery(it) },
                                onSetShowTrayBatteryPercent = { viewModel.setShowTrayBatteryPercent(it) },
                                onSetShowTrayClock = { viewModel.setShowTrayClock(it) },
                                onSetShowTrayDate = { viewModel.setShowTrayDate(it) },
                                onSetShowDesktopButton = { viewModel.setShowDesktopButtonInTaskbar(it) },
                                onResetTaskbarDefaults = { viewModel.resetTaskbarSettingsToDefault() },
                                onOpenWifiPanel = { viewModel.openWifiPanel() },
                                onStartWifiScan = { viewModel.startWifiScan() },
                                onStopWifiScan = { viewModel.stopWifiScan() },
                                onRequestLocationPermission = onRequestLocationPermission
                            )
                        }
                    }
                    }
                }

                // Scrim for dismissing open flyouts/start menu when tapping outside
                if (state.activePanel != ActivePanel.NONE) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.14f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { viewModel.closeAllPanels() }
                    )
                }

                // Start Menu / Search Overlay
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.START_MENU || state.activePanel == ActivePanel.SEARCH,
                    enter = fadeIn() + slideInVertically { it / 4 } + scaleIn(
                        initialScale = 0.94f,
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    ),
                    exit = fadeOut() + slideOutVertically { it / 5 } + scaleOut(
                        targetScale = 0.95f,
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Win11StartMenu(
                        userName = prefs.userName,
                        pinnedApps = state.pinnedStartApps,
                        allApps = state.installedApps,
                        recentApps = state.recentApps,
                        recommendedFiles = explorerState.recentFiles,
                        searchQuery = state.searchQuery,
                        showAllApps = state.showAllAppsInStart,
                        showPowerMenu = state.showPowerMenu,
                        searchFocusedMode = state.activePanel == ActivePanel.SEARCH,
                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                        onToggleAllApps = { viewModel.setShowAllAppsInStart(it) },
                        onAppClick = { viewModel.launchApp(it) },
                        onAppLongPress = { viewModel.showAppContextMenu(it) },
                        onRecommendedFileClick = { file ->
                            viewModel.openWindow(DesktopWindowType.FILE_EXPLORER)
                            explorerViewModel.openItem(file)
                        },
                        onOpenWindow = { type ->
                            if (type == DesktopWindowType.THIS_PC) {
                                openThisPcInExplorer()
                            } else {
                                viewModel.openWindow(type)
                            }
                        },
                        onRetract = { viewModel.closeAllPanels() },
                        onTogglePowerMenu = { viewModel.togglePowerMenu() },
                        onLockClick = { viewModel.lockScreen() },
                        onRefreshClick = {
                            viewModel.refreshInstalledApps()
                            viewModel.closeAllPanels()
                        },
                        onHomeSettingsClick = {
                            if (prefs.safeHomeGuardEnabled) {
                                viewModel.requestSafeHomeSwitch()
                            } else {
                                viewModel.closeAllPanels()
                                onLaunchSystemHomeRole()
                            }
                        },
                        fallbackHomeLabel = fallbackHomeApp?.label,
                        onSwitchToSystemHome = { viewModel.launchFallbackHomeLauncher(fallbackHomeApp) },
                        hasWorkProfile = state.workProfileStatus.hasWorkProfile,
                        isWorkProfilePaused = state.workProfileStatus.isPaused,
                        onToggleWorkProfilePaused = { viewModel.toggleWorkProfilePaused() },
                        userAvatarUri = prefs.userAvatarUri,
                        onSetUserName = { viewModel.setUserName(it) },
                        onPickAvatarClick = onPickUserAvatar,
                        onClearAvatarClick = { viewModel.setUserAvatarUri(null) },
                        onOpenSystemAccounts = { viewModel.openAndroidAccountsSettings() },
                        onSignOutClick = { viewModel.signOutUser() },
                        isRootDetected = state.isRootBinaryDetected,
                        onPowerActionSelect = { viewModel.requestPowerAction(it) }
                    )
                }

                // Quick Settings Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.QUICK_SETTINGS,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Win11QuickSettingsFlyout(
                        telemetry = state.telemetry,
                        wifiScanState = wifiScanState,
                        bluetoothScanState = bluetoothScanState,
                        homeStatus = state.homeLauncherStatus,
                        safeHomeGuardEnabled = prefs.safeHomeGuardEnabled,
                        isDarkTheme = prefs.isDarkTheme,
                        selectedWallpaper = prefs.wallpaperOption,
                        onWifiToggleClick = { viewModel.toggleWifiOrOpenPanel() },
                        onWifiPanelClick = { viewModel.openWifiPanel() },
                        onWifiSettingsClick = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.NETWORK,
                                subPage = Win11SettingsSubPage.NET_WIFI
                            )
                        },
                        onStartWifiScan = { viewModel.startWifiScan() },
                        onStopWifiScan = { viewModel.stopWifiScan() },
                        onRequestLocationPermission = onRequestLocationPermission,
                        onOpenLocationSettings = { viewModel.openLocationSettings() },
                        onBluetoothToggleClick = onBluetoothToggleClick,
                        onBluetoothSettingsClick = { viewModel.openBluetoothSettings() },
                        onStartBluetoothDiscovery = { viewModel.startBluetoothDiscovery() },
                        onStopBluetoothDiscovery = { viewModel.stopBluetoothDiscovery() },
                        onRequestBluetoothPermissions = onRequestBluetoothPermissions,
                        onSetDarkTheme = { viewModel.setDarkTheme(it) },
                        onSelectWallpaper = { viewModel.setWallpaper(it) },
                        onToggleFlashlight = { viewModel.toggleFlashlight() },
                        onSetTorchStrength = { viewModel.setTorchStrength(it) },
                        onToggleTorchSos = { viewModel.toggleTorchSos() },
                        onStopTorchSos = { viewModel.stopTorchSos() },
                        onToggleMute = { viewModel.toggleMute() },
                        onRingerModeSelect = { viewModel.setRingerMode(it) },
                        onHomeSettingsClick = {
                            if (prefs.safeHomeGuardEnabled) {
                                viewModel.requestSafeHomeSwitch()
                            } else {
                                viewModel.closeAllPanels()
                                onLaunchSystemHomeRole()
                            }
                        },
                        onToggleSafeHomeGuard = { viewModel.setSafeHomeGuard(it) },
                        onRequestSetDefaultHome = {
                            viewModel.closeAllPanels()
                            onLaunchSystemHomeRole()
                        },
                        onSwitchLauncher = { viewModel.launchFallbackHomeLauncher(it) },
                        onOpenSystemHomeSettings = { viewModel.openHomeLauncherSettings() },
                        onDisplaySettingsClick = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.SYSTEM,
                                subPage = Win11SettingsSubPage.DISPLAY
                            )
                        },
                        onOpenPersonalize = { viewModel.openSettingsWindow(Win11SettingsSection.SYSTEM) },
                        onVolumeChange = { viewModel.setMediaVolume(it) },
                        onRingVolumeChange = { viewModel.setRingVolume(it) },
                        onAlarmVolumeChange = { viewModel.setAlarmVolume(it) },
                        onBrightnessChange = onBrightnessChange,
                        onRequestWriteBrightness = { viewModel.openWriteSettingsPermission() },
                        onSoundSettingsClick = { viewModel.openSoundSettings() },
                        onBatteryClick = { viewModel.openBatterySettings() },
                        onOpenTaskbarSettings = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.PERSONALIZATION,
                                subPage = Win11SettingsSubPage.PERS_TASKBAR
                            )
                        }
                    )
                }

                // Standalone Wi-Fi Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.WIFI,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Win11WifiFlyout(
                        telemetry = state.telemetry,
                        wifiScanState = wifiScanState,
                        onDismiss = { viewModel.closeAllPanels() },
                        onToggleWifi = { viewModel.toggleWifiOrOpenPanel() },
                        onStartScan = { viewModel.startWifiScan() },
                        onStopScan = { viewModel.stopWifiScan() },
                        onRequestLocationPermission = onRequestLocationPermission,
                        onOpenLocationSettings = { viewModel.openLocationSettings() },
                        onOpenWifiPanel = { viewModel.openWifiPanel() },
                        onOpenWifiSettings = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.NETWORK,
                                subPage = Win11SettingsSubPage.NET_WIFI
                            )
                        }
                    )
                }

                // Standalone Sound Mixer Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.SOUND,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Win11SoundFlyout(
                        telemetry = state.telemetry,
                        onDismiss = { viewModel.closeAllPanels() },
                        onToggleMute = { viewModel.toggleMute() },
                        onMediaVolumeChange = { viewModel.setMediaVolume(it) },
                        onRingVolumeChange = { viewModel.setRingVolume(it) },
                        onAlarmVolumeChange = { viewModel.setAlarmVolume(it) },
                        onRingerModeSelect = { viewModel.setRingerMode(it) },
                        onOpenSoundSettings = { viewModel.openSoundSettings() }
                    )
                }

                // Standalone Battery & Power Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.BATTERY,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Win11BatteryFlyout(
                        telemetry = state.telemetry,
                        onDismiss = { viewModel.closeAllPanels() },
                        onOpenBatterySettings = { viewModel.openBatterySettings() },
                        onOpenQuickSettings = { viewModel.togglePanel(ActivePanel.QUICK_SETTINGS) }
                    )
                }

                // Calendar & Notifications Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.CALENDAR_NOTIFICATIONS,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                ) {
                    Win11CalendarFlyout(
                        currentTimeMillis = state.currentTimeMillis,
                        telemetry = state.telemetry,
                        githubUpdateState = state.githubUpdateState,
                        onOpenThisPc = { openThisPcInExplorer() },
                        onOpenUpdateSettings = { viewModel.openSettingsWindow(Win11SettingsSection.WINDOWS_UPDATE) }
                    )
                }

                // Task View Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.TASK_VIEW,
                    enter = fadeIn() + scaleIn(initialScale = 0.94f),
                    exit = fadeOut() + scaleOut(targetScale = 0.95f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(12.dp)
                ) {
                    Win11TaskViewFlyout(
                        openWindows = state.openWindows,
                        recentApps = state.recentApps,
                        desktopPages = prefs.desktopPages,
                        activeDesktopPage = safeActivePage,
                        shortcutCountsByPage = shortcutCountsByPage,
                        widgetCountsByPage = widgetCountsByPage,
                        onSelectDesktopPage = { viewModel.selectDesktopPage(it, closePanels = true) },
                        onAddDesktopPage = { viewModel.addDesktopPage(closePanels = true) },
                        onRemoveDesktopPage = { viewModel.removeDesktopPage(it) },
                        onFocusWindow = { viewModel.openWindow(it) },
                        onCloseWindow = { viewModel.closeWindow(it) },
                        onLaunchApp = { viewModel.launchApp(it) }
                    )
                }

                // Hidden Tray Flyout
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.activePanel == ActivePanel.HIDDEN_TRAY,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 96.dp, bottom = 10.dp)
                ) {
                    Win11HiddenTrayFlyout(
                        isFlashlightOn = state.telemetry.isFlashlightOn,
                        isDarkTheme = prefs.isDarkTheme,
                        onToggleFlashlight = { viewModel.toggleFlashlight() },
                        onToggleTheme = { viewModel.setDarkTheme(!prefs.isDarkTheme) },
                        onRefreshApps = {
                            viewModel.refreshInstalledApps()
                            viewModel.closeAllPanels()
                        },
                        onOpenPersonalize = { viewModel.openSettingsWindow(Win11SettingsSection.PERSONALIZATION) },
                        onOpenTaskbarSettings = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.PERSONALIZATION,
                                subPage = Win11SettingsSubPage.PERS_TASKBAR
                            )
                        },
                        onOpenWifiSettings = {
                            viewModel.openSettingsWindow(
                                section = Win11SettingsSection.NETWORK,
                                subPage = Win11SettingsSubPage.NET_WIFI
                            )
                        }
                    )
                }
            }

            // 3. Bottom Windows 11 Taskbar
            Win11Taskbar(
                activePanel = state.activePanel,
                preferences = prefs,
                pinnedApps = state.pinnedTaskbarApps,
                openWindows = state.openWindows,
                activeWindowType = state.activeWindowType,
                telemetry = state.telemetry,
                currentTimeMillis = state.currentTimeMillis,
                onStartClick = { viewModel.togglePanel(ActivePanel.START_MENU) },
                onSearchClick = { viewModel.togglePanel(ActivePanel.SEARCH) },
                onTaskViewClick = { viewModel.togglePanel(ActivePanel.TASK_VIEW) },
                onFileExplorerClick = {
                    viewModel.focusOrToggleWindowFromTaskbar(DesktopWindowType.FILE_EXPLORER)
                },
                onHiddenTrayClick = { viewModel.togglePanel(ActivePanel.HIDDEN_TRAY) },
                onWifiClick = { viewModel.togglePanel(ActivePanel.WIFI) },
                onSoundClick = { viewModel.togglePanel(ActivePanel.SOUND) },
                onBatteryClick = { viewModel.togglePanel(ActivePanel.BATTERY) },
                onQuickSettingsClick = { viewModel.togglePanel(ActivePanel.QUICK_SETTINGS) },
                onClockClick = { viewModel.togglePanel(ActivePanel.CALENDAR_NOTIFICATIONS) },
                onShowDesktopClick = { viewModel.showDesktop() },
                onPinnedAppClick = { viewModel.launchApp(it) },
                onPinnedAppLongPress = { viewModel.showAppContextMenu(it) },
                onWindowTaskbarClick = { viewModel.focusOrToggleWindowFromTaskbar(it) },
                onTaskbarLongClick = {
                    viewModel.openSettingsWindow(
                        section = Win11SettingsSection.PERSONALIZATION,
                        subPage = Win11SettingsSubPage.PERS_TASKBAR
                    )
                },
                hasNotificationBadge = state.githubUpdateState.status == GitHubUpdateStatus.UPDATE_AVAILABLE
            )
        }

        // 4. Context Menu Overlay
        state.contextMenu?.let { menuReq ->
            Win11ContextMenuDialog(
                request = menuReq,
                preferences = prefs,
                onDismiss = { viewModel.dismissContextMenu() },
                onOpenShortcut = { handleOpenShortcut(it) },
                onOpenApp = { viewModel.launchApp(it) },
                onTogglePinStart = { viewModel.togglePinToStart(it) },
                onTogglePinTaskbar = { viewModel.togglePinToTaskbar(it) },
                onToggleDesktopApp = { viewModel.toggleDesktopApp(it) },
                onRemoveShortcut = { viewModel.removeShortcutFromDesktop(it) },
                onOpenAppInfo = { viewModel.openAppInfo(it) },
                onSetIconSize = { viewModel.setDesktopIconSize(it) },
                onToggleSortAlpha = { viewModel.toggleSortAlphabetically() },
                onRefreshDesktop = { viewModel.refreshInstalledApps() },
                onOpenPersonalize = { viewModel.openSettingsWindow(Win11SettingsSection.PERSONALIZATION) },
                onRestoreDefaultShortcuts = { viewModel.restoreDefaultShortcuts() },
                onOpenHomeSettings = {
                    if (prefs.safeHomeGuardEnabled) {
                        viewModel.requestSafeHomeSwitch()
                    } else {
                        onLaunchSystemHomeRole()
                    }
                },
                fallbackHomeLabel = fallbackHomeApp?.label,
                onSwitchToSystemHome = { viewModel.launchFallbackHomeLauncher(fallbackHomeApp) },
                hasDesktopWidgets = prefs.desktopWidgets.any {
                    it.pageIndex.coerceIn(0, pageCount - 1) == safeActivePage
                },
                onAddWidget = { viewModel.openWidgetPicker() },
                onEditWidgets = { viewModel.startEditingWidget(null) },
                onOpenDesktopLayout = { viewModel.openDesktopLayoutDialog() },
                desktopPages = prefs.desktopPages,
                activeDesktopPage = safeActivePage,
                onAddDesktopPage = { viewModel.addDesktopPage() },
                onMoveShortcutToPage = { id, targetIdx ->
                    viewModel.moveShortcutToPage(id, targetIdx)
                }
            )
        }

        // 5. Widget Picker Dialog
        if (state.showWidgetPickerDialog) {
            Win11WidgetPickerDialog(
                availableWidgets = state.availableWidgets,
                isLoading = state.isLoadingWidgets,
                onSelectWidget = { viewModel.onWidgetPicked(it) },
                onDismiss = { viewModel.dismissWidgetPicker() }
            )
        }

        // 5b. Desktop Grid, Size & Icons Dialog
        if (state.showDesktopLayoutDialog) {
            Win11DesktopLayoutDialog(
                preferences = prefs,
                shortcutCountsByPage = shortcutCountsByPage,
                widgetCountsByPage = widgetCountsByPage,
                onSelectDesktopPage = { viewModel.selectDesktopPage(it) },
                onAddDesktopPage = { viewModel.addDesktopPage() },
                onRenameDesktopPage = { idx, title -> viewModel.renameDesktopPage(idx, title) },
                onRemoveDesktopPage = { viewModel.removeDesktopPage(it) },
                onSetGridColumns = { viewModel.setDesktopGridColumns(it) },
                onSetGridRows = { viewModel.setDesktopGridRows(it) },
                onSetDesktopScale = { viewModel.setDesktopScale(it) },
                onSetIconSize = { viewModel.setDesktopIconSize(it) },
                onSetDefaultShortcutVisible = { id, visible ->
                    viewModel.setDefaultShortcutVisible(id, visible)
                },
                onResetDefaults = { viewModel.resetDesktopLayoutDefaults() },
                onDismiss = { viewModel.dismissDesktopLayoutDialog() }
            )
        }

        // 6. Safe Default Home Chooser Dialog
        if (state.showSafeHomeDialog) {
            SafeHomeChooserDialog(
                status = state.homeLauncherStatus,
                onDismiss = { viewModel.dismissSafeHomeDialog() },
                onConfirmSystemHomeChooser = onLaunchSystemHomeRole,
                onOpenFallbackLauncher = { target -> viewModel.launchFallbackHomeLauncher(target) }
            )
        }

        // 6. Animated In-App APK Update & Auto-Cleanup Dialog
        Win11InAppUpdateDialog(
            updateState = state.githubUpdateState,
            onRequestInstallPermission = onRequestUnknownSourcesPermission,
            onRetryUpdate = { viewModel.startInAppUpdate() },
            onDismiss = { viewModel.dismissInAppUpdateStage() }
        )

        // 6b. Windows 11 Power Action Confirmation Dialog (Shut down / Restart / Advanced root reboot)
        state.pendingPowerAction?.let { pendingAction ->
            Win11PowerConfirmDialog(
                action = pendingAction,
                isRootDetected = state.isRootBinaryDetected,
                isExecuting = state.isExecutingPowerAction,
                onDismiss = { viewModel.dismissPowerConfirm() },
                onConfirm = { viewModel.confirmPendingPowerAction() }
            )
        }

        // 7. Pre-Desktop Sign-In Login Overlay (Cold Start & Manual Lock/Sign Out)
        AnimatedVisibility(
            visible = state.isLocked ||
                state.startupStage == StartupStage.LOGIN ||
                state.startupStage == StartupStage.SIGNING_IN,
            enter = fadeIn(),
            exit = fadeOut() + slideOutVertically { -it / 3 }
        ) {
            Win11SignInScreen(
                currentTimeMillis = state.currentTimeMillis,
                use24HourClock = prefs.use24HourClock,
                telemetry = state.telemetry,
                userName = prefs.userName,
                userAvatarUri = prefs.userAvatarUri,
                isSigningIn = state.startupStage == StartupStage.SIGNING_IN,
                onSignInClick = { viewModel.signInFromLogin() },
                backgroundContent = {
                    WallpaperBackground(
                        option = prefs.wallpaperOption,
                        customUri = prefs.customWallpaperUri,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
        }

        // 7b. Initial Windows 11 Boot Loading Overlay (2s on Cold Start)
        AnimatedVisibility(
            visible = state.startupStage == StartupStage.BOOTING,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Win11BootScreen()
        }

        // 8. Non-touch-intercepting In-App Night Light Overlay
        if (prefs.nightLightEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        WinNightLightAmber.copy(
                            alpha = (prefs.nightLightWarmth * 0.45f).coerceIn(0.05f, 0.36f)
                        )
                    )
                    .testTag("night_light_overlay")
            )
        }
    }
    }
}

@Composable
private fun WallpaperBackground(
    option: WallpaperOption,
    customUri: String?,
    modifier: Modifier = Modifier
) {
    if (option == WallpaperOption.CUSTOM_URI && !customUri.isNullOrBlank()) {
        AsyncImage(
            model = customUri,
            contentDescription = "Desktop Wallpaper",
            contentScale = ContentScale.Crop,
            error = painterResource(id = R.drawable.img_win11_bloom_dark),
            modifier = modifier
        )
    } else {
        val resId = when (option) {
            WallpaperOption.BLOOM_LIGHT -> R.drawable.img_win11_bloom_light
            WallpaperOption.CAPTURED_FLOW -> R.drawable.img_win11_captured_flow
            else -> R.drawable.img_win11_bloom_dark
        }
        Image(
            painter = painterResource(id = resId),
            contentDescription = "Windows 11 Wallpaper",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}
