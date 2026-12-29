package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerViewMode
import com.example.model.FileExplorerState
import com.example.model.MountedSafFolder
import com.example.model.SystemTelemetry
import com.example.ui.theme.LocalWin11Colors

private enum class ExplorerDialogMode {
    NONE,
    NEW_FOLDER,
    NEW_FILE,
    RENAME
}

@Composable
fun Win11FileExplorerContent(
    state: FileExplorerState,
    telemetry: SystemTelemetry,
    installedAppsCount: Int,
    onSelectTab: (Int) -> Unit,
    onAddTab: () -> Unit,
    onCloseTab: (Int) -> Unit,
    onNavigate: (ExplorerLocation) -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onUp: () -> Unit,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSetViewMode: (ExplorerViewMode) -> Unit,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    onToggleDetailsPane: () -> Unit,
    onItemClick: (ExplorerItem) -> Unit,
    onItemToggleSelect: (ExplorerItem) -> Unit,
    onClearSelection: () -> Unit,
    onCreateFolder: (String) -> Unit,
    onCreateTextFile: (String) -> Unit,
    onImportFile: () -> Unit,
    onMountDeviceFolder: () -> Unit,
    onOpenMountedFolder: (MountedSafFolder) -> Unit,
    onUnmountSafFolder: (String) -> Unit,
    onRenameSelected: (String) -> Unit,
    onCopySelected: () -> Unit,
    onCutSelected: () -> Unit,
    onPaste: () -> Unit,
    onDeleteSelected: () -> Unit,
    onRestoreSelected: () -> Unit,
    onEmptyTrash: () -> Unit,
    onShareItem: (ExplorerItem) -> Unit,
    onOpenAppManager: () -> Unit,
    onOpenSystemStorage: () -> Unit,
    onSavePreviewText: (String) -> Unit,
    onOpenPreviewExternally: (ExplorerItem) -> Unit,
    onSetImageAsWallpaper: (ExplorerItem) -> Unit,
    onDismissPreview: () -> Unit,
    showEmbeddedTabStrip: Boolean = true
) {
    val winColors = LocalWin11Colors.current
    val activeTab = state.activeTab
    val location = activeTab.location
    val selectedItems = remember(state.selectedIds, state.currentItems) {
        state.currentItems.filter { state.selectedIds.contains(it.id) }
    }
    val selectedBytes = remember(selectedItems) {
        selectedItems.filterNot { it.isDirectory }.sumOf { it.sizeBytes }
    }

    var dialogMode by remember { mutableStateOf(ExplorerDialogMode.NONE) }
    var showNavDrawerCompact by remember { mutableStateOf(false) }
    var activeRibbonTab by remember { mutableStateOf(ExplorerRibbonTab.NONE) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(winColors.explorerCanvas)
            .testTag("win11_file_explorer")
    ) {
        // Fallback embedded tab strip when not hosted inside Win11WindowFrame customTitleBar
        if (showEmbeddedTabStrip) {
            Win11ExplorerTabStrip(
                tabs = state.tabs,
                activeTabIndex = state.activeTabIndex,
                dragModifier = Modifier,
                captionButtons = {},
                onSelectTab = onSelectTab,
                onAddTab = onAddTab,
                onCloseTab = onCloseTab
            )
        }

        // 1. Classic Windows 10 Ribbon Bar (File / Home / Share / View — collapsed by default)
        Win11ExplorerRibbonBar(
            activeTab = activeRibbonTab,
            onSelectTab = { activeRibbonTab = it },
            location = location,
            hasSelection = selectedItems.isNotEmpty(),
            singleSelected = selectedItems.size == 1,
            singleIsDirectory = selectedItems.firstOrNull()?.isDirectory == true,
            hasClipboard = state.clipboard != null,
            hasItems = state.currentItems.isNotEmpty(),
            sortBy = state.sortBy,
            sortAscending = state.sortAscending,
            viewMode = state.viewMode,
            showDetailsPane = state.showDetailsPane,
            onNewFolder = { dialogMode = ExplorerDialogMode.NEW_FOLDER },
            onNewTextFile = { dialogMode = ExplorerDialogMode.NEW_FILE },
            onImportFile = onImportFile,
            onMountDeviceFolder = onMountDeviceFolder,
            onOpenSelected = { selectedItems.firstOrNull()?.let(onItemClick) },
            onCut = onCutSelected,
            onCopy = onCopySelected,
            onPaste = onPaste,
            onRename = { dialogMode = ExplorerDialogMode.RENAME },
            onShare = { selectedItems.firstOrNull()?.let(onShareItem) },
            onDelete = onDeleteSelected,
            onRestore = onRestoreSelected,
            onEmptyTrash = onEmptyTrash,
            onSetSortBy = onSetSortBy,
            onSetViewMode = onSetViewMode,
            onToggleDetailsPane = onToggleDetailsPane,
            onClearSelection = onClearSelection,
            onRefresh = onRefresh
        )

        // 2. Navigation, Bordered Breadcrumb Address Bar (with Refresh) & Search Row
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp
            Win11ExplorerAddressRow(
                location = location,
                canGoBack = activeTab.backStack.isNotEmpty(),
                canGoForward = activeTab.forwardStack.isNotEmpty(),
                canGoUp = location != ExplorerLocation.Home,
                searchQuery = state.searchQuery,
                showCompactMenuButton = !isWide,
                onToggleCompactNav = { showNavDrawerCompact = !showNavDrawerCompact },
                onBack = onBack,
                onForward = onForward,
                onUp = onUp,
                onRefresh = onRefresh,
                onNavigate = onNavigate,
                onSearchChange = onSearchChange
            )
        }

        HorizontalDivider(color = winColors.explorerAddressBorder.copy(alpha = 0.55f))

        // 3. Split Body: Left Navigation Pane + Center Content Canvas + Right Details Inspector
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val showPermanentNav = maxWidth >= 560.dp
            val showRightDetails = state.showDetailsPane && maxWidth >= 620.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (showPermanentNav) {
                    Win11ExplorerNavigationPane(
                        activeLocation = location,
                        mountedFolders = state.mountedSafFolders,
                        onNavigate = onNavigate,
                        onOpenMounted = onOpenMountedFolder,
                        onUnmount = onUnmountSafFolder,
                        onMountNew = onMountDeviceFolder,
                        modifier = Modifier
                            .width(196.dp)
                            .fillMaxHeight()
                    )
                    VerticalDivider(color = winColors.subtleBorder)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (location) {
                        ExplorerLocation.Home -> Win11ExplorerHomeView(
                            recentFiles = state.recentFiles,
                            mountedFolders = state.mountedSafFolders,
                            onNavigate = onNavigate,
                            onOpenMounted = onOpenMountedFolder,
                            onMountNew = onMountDeviceFolder,
                            onOpenItem = onItemClick
                        )
                        ExplorerLocation.ThisPc -> Win11ExplorerThisPcView(
                            telemetry = telemetry,
                            installedAppsCount = installedAppsCount,
                            mountedFolders = state.mountedSafFolders,
                            onNavigate = onNavigate,
                            onOpenMounted = onOpenMountedFolder,
                            onMountNew = onMountDeviceFolder,
                            onOpenAppManager = onOpenAppManager,
                            onOpenSystemStorage = onOpenSystemStorage
                        )
                        else -> Win11ExplorerFolderItemsView(
                            items = state.currentItems,
                            selectedIds = state.selectedIds,
                            clipboard = state.clipboard,
                            viewMode = state.viewMode,
                            sortBy = state.sortBy,
                            sortAscending = state.sortAscending,
                            isRecycleBin = location == ExplorerLocation.RecycleBin,
                            onSetSortBy = onSetSortBy,
                            onItemClick = onItemClick,
                            onItemToggleSelect = onItemToggleSelect,
                            onMountNew = onMountDeviceFolder
                        )
                    }

                    // Compact Drawer Overlay on Narrow / Portrait Phone Screens
                    if (!showPermanentNav && showNavDrawerCompact) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.34f))
                                .clickable { showNavDrawerCompact = false }
                        ) {
                            Win11ExplorerNavigationPane(
                                activeLocation = location,
                                mountedFolders = state.mountedSafFolders,
                                onNavigate = {
                                    onNavigate(it)
                                    showNavDrawerCompact = false
                                },
                                onOpenMounted = {
                                    onOpenMountedFolder(it)
                                    showNavDrawerCompact = false
                                },
                                onUnmount = onUnmountSafFolder,
                                onMountNew = {
                                    showNavDrawerCompact = false
                                    onMountDeviceFolder()
                                },
                                modifier = Modifier
                                    .width(220.dp)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                if (showRightDetails) {
                    VerticalDivider(color = winColors.subtleBorder)
                    Win11ExplorerDetailsPane(
                        location = location,
                        selectedItem = selectedItems.firstOrNull(),
                        totalItems = state.currentItems.size,
                        onOpenSelected = onItemClick,
                        onShareSelected = onShareItem,
                        modifier = Modifier
                            .width(214.dp)
                            .fillMaxHeight()
                    )
                }
            }
        }

        // 4. Bottom Windows 11 Slim Status Bar
        HorizontalDivider(color = winColors.subtleBorder)
        Win11ExplorerStatusBar(
            location = location,
            totalItems = state.currentItems.size,
            recentCount = state.recentFiles.size,
            mountedCount = state.mountedSafFolders.size,
            selectedCount = selectedItems.size,
            selectedBytes = selectedBytes,
            clipboard = state.clipboard,
            viewMode = state.viewMode,
            onSetViewMode = onSetViewMode
        )
    }

    // Dialogs & Previews
    when (dialogMode) {
        ExplorerDialogMode.NEW_FOLDER -> ExplorerNameInputDialog(
            title = "New Folder",
            label = "Folder name",
            initialValue = "New folder",
            confirmText = "Create",
            onDismiss = { dialogMode = ExplorerDialogMode.NONE },
            onConfirm = {
                onCreateFolder(it)
                dialogMode = ExplorerDialogMode.NONE
            }
        )
        ExplorerDialogMode.NEW_FILE -> ExplorerNameInputDialog(
            title = "New Text Document",
            label = "File name",
            initialValue = "New Text Document.txt",
            confirmText = "Create",
            onDismiss = { dialogMode = ExplorerDialogMode.NONE },
            onConfirm = {
                onCreateTextFile(it)
                dialogMode = ExplorerDialogMode.NONE
            }
        )
        ExplorerDialogMode.RENAME -> {
            val currentName = selectedItems.firstOrNull()?.name.orEmpty()
            ExplorerNameInputDialog(
                title = "Rename",
                label = "New name",
                initialValue = currentName,
                confirmText = "Rename",
                onDismiss = { dialogMode = ExplorerDialogMode.NONE },
                onConfirm = {
                    onRenameSelected(it)
                    dialogMode = ExplorerDialogMode.NONE
                }
            )
        }
        ExplorerDialogMode.NONE -> Unit
    }

    state.previewState?.let { preview ->
        ExplorerPreviewDialog(
            preview = preview,
            onDismiss = onDismissPreview,
            onSaveText = onSavePreviewText,
            onOpenExternally = onOpenPreviewExternally,
            onSetAsWallpaper = onSetImageAsWallpaper
        )
    }
}
