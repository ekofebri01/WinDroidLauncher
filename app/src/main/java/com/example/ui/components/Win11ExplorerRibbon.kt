package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExplorerLocation
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerViewMode
import com.example.ui.theme.LocalWin11Colors

enum class ExplorerRibbonTab {
    NONE,
    HOME,
    SHARE,
    VIEW
}

/**
 * Classic Windows 10 File Explorer Ribbon Tab Strip + Collapsible Drawer.
 * Starts collapsed by default (matching reference screenshot) and expands smoothly
 * when the user taps Home, Share, View, or the expand chevron.
 */
@Composable
fun Win11ExplorerRibbonBar(
    activeTab: ExplorerRibbonTab,
    onSelectTab: (ExplorerRibbonTab) -> Unit,
    location: ExplorerLocation,
    hasSelection: Boolean,
    singleSelected: Boolean,
    singleIsDirectory: Boolean,
    hasClipboard: Boolean,
    hasItems: Boolean,
    sortBy: ExplorerSortBy,
    sortAscending: Boolean,
    viewMode: ExplorerViewMode,
    showDetailsPane: Boolean,
    onNewFolder: () -> Unit,
    onNewTextFile: () -> Unit,
    onImportFile: () -> Unit,
    onMountDeviceFolder: () -> Unit,
    onOpenSelected: () -> Unit,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPaste: () -> Unit,
    onRename: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onEmptyTrash: () -> Unit,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    onSetViewMode: (ExplorerViewMode) -> Unit,
    onToggleDetailsPane: () -> Unit,
    onClearSelection: () -> Unit,
    onRefresh: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var showFileMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var lastExpandedTab by remember { mutableStateOf(ExplorerRibbonTab.HOME) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Top Ribbon Menu Row: [File] Home  Share  View   ...   v  (?)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(winColors.explorerTabBar),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Solid Blue "File" Tab (classic Windows 10 signature)
            Box {
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .background(winColors.explorerFileTabBg)
                        .clickable { showFileMenu = true }
                        .padding(horizontal = 18.dp)
                        .testTag("explorer_new_menu_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "File",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                }

                DropdownMenu(
                    expanded = showFileMenu,
                    onDismissRequest = { showFileMenu = false },
                    containerColor = winColors.explorerToolbar
                ) {
                    DropdownMenuItem(
                        text = { Text("New Folder", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = Color(0xFFE0B44A))
                        },
                        onClick = {
                            showFileMenu = false
                            onNewFolder()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("New Text Document", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            showFileMenu = false
                            onNewTextFile()
                        }
                    )
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        text = { Text("Import File from Device...", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = winColors.textPrimary)
                        },
                        onClick = {
                            showFileMenu = false
                            onImportFile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Connect Device Folder (SAF)...", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            showFileMenu = false
                            onMountDeviceFolder()
                        }
                    )
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        text = { Text("Refresh", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = winColors.textPrimary)
                        },
                        onClick = {
                            showFileMenu = false
                            onRefresh()
                        }
                    )
                }
            }

            // Home / Share / View Tabs
            RibbonTabLabel(
                label = "Home",
                isActive = activeTab == ExplorerRibbonTab.HOME,
                onClick = {
                    val next = if (activeTab == ExplorerRibbonTab.HOME) ExplorerRibbonTab.NONE else {
                        lastExpandedTab = ExplorerRibbonTab.HOME
                        ExplorerRibbonTab.HOME
                    }
                    onSelectTab(next)
                }
            )
            RibbonTabLabel(
                label = "Share",
                isActive = activeTab == ExplorerRibbonTab.SHARE,
                onClick = {
                    val next = if (activeTab == ExplorerRibbonTab.SHARE) ExplorerRibbonTab.NONE else {
                        lastExpandedTab = ExplorerRibbonTab.SHARE
                        ExplorerRibbonTab.SHARE
                    }
                    onSelectTab(next)
                }
            )
            RibbonTabLabel(
                label = "View",
                isActive = activeTab == ExplorerRibbonTab.VIEW,
                onClick = {
                    val next = if (activeTab == ExplorerRibbonTab.VIEW) ExplorerRibbonTab.NONE else {
                        lastExpandedTab = ExplorerRibbonTab.VIEW
                        ExplorerRibbonTab.VIEW
                    }
                    onSelectTab(next)
                }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Expand / Collapse Ribbon Chevron
            Box(
                modifier = Modifier
                    .size(width = 28.dp, height = 30.dp)
                    .clickable {
                        onSelectTab(if (activeTab == ExplorerRibbonTab.NONE) lastExpandedTab else ExplorerRibbonTab.NONE)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (activeTab == ExplorerRibbonTab.NONE) Icons.Rounded.KeyboardArrowDown else Icons.Rounded.KeyboardArrowUp,
                    contentDescription = if (activeTab == ExplorerRibbonTab.NONE) "Expand ribbon" else "Minimize ribbon",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Classic Blue Circular Help (?) Button
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(26.dp)
                    .clickable { showHelpDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(winColors.explorerFileTabBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QuestionMark,
                        contentDescription = "File Explorer Help",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // Bottom hairline beneath tab bar (hidden under active merged tab seamlessly via drawer bg)
        if (activeTab == ExplorerRibbonTab.NONE) {
            HorizontalDivider(thickness = 1.dp, color = winColors.explorerAddressBorder.copy(alpha = 0.7f))
        }

        // Expandable Ribbon Command Drawer
        AnimatedVisibility(
            visible = activeTab != ExplorerRibbonTab.NONE,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(winColors.explorerRibbonBg)
            ) {
                HorizontalDivider(thickness = 1.dp, color = winColors.explorerAddressBorder.copy(alpha = 0.65f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    when (activeTab) {
                        ExplorerRibbonTab.HOME -> {
                            RibbonGroup(label = "Clipboard") {
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.ContentPaste,
                                    label = "Paste",
                                    enabled = hasClipboard && location is ExplorerLocation.LocalFolder,
                                    tint = winColors.accent,
                                    onClick = onPaste
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    RibbonCompactBtn(Icons.Rounded.ContentCut, "Cut", hasSelection, onCut)
                                    RibbonCompactBtn(Icons.Rounded.ContentCopy, "Copy", hasSelection, onCopy)
                                }
                            }
                            RibbonGroupDivider()
                            RibbonGroup(label = "Organize") {
                                if (location == ExplorerLocation.RecycleBin) {
                                    RibbonLargeBtn(
                                        icon = Icons.Rounded.RestoreFromTrash,
                                        label = "Restore",
                                        enabled = hasSelection,
                                        tint = winColors.accent,
                                        onClick = onRestore
                                    )
                                    RibbonLargeBtn(
                                        icon = Icons.Rounded.DeleteForever,
                                        label = "Empty Bin",
                                        enabled = hasItems,
                                        tint = Color(0xFFD13438),
                                        onClick = onEmptyTrash
                                    )
                                } else {
                                    RibbonLargeBtn(
                                        icon = Icons.Rounded.Delete,
                                        label = "Delete",
                                        enabled = hasSelection,
                                        tint = Color(0xFFD13438),
                                        onClick = onDelete
                                    )
                                    RibbonLargeBtn(
                                        icon = Icons.Rounded.DriveFileRenameOutline,
                                        label = "Rename",
                                        enabled = singleSelected && location != ExplorerLocation.RecycleBin,
                                        tint = winColors.textPrimary,
                                        onClick = onRename
                                    )
                                }
                            }
                            RibbonGroupDivider()
                            RibbonGroup(label = "New") {
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.CreateNewFolder,
                                    label = "New folder",
                                    enabled = true,
                                    tint = Color(0xFFDAA520),
                                    onClick = onNewFolder
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    RibbonCompactBtn(Icons.AutoMirrored.Rounded.NoteAdd, "New file", true, onNewTextFile)
                                    RibbonCompactBtn(Icons.Rounded.FolderOpen, "Mount SAF", true, onMountDeviceFolder)
                                }
                            }
                            if (hasSelection) {
                                RibbonGroupDivider()
                                RibbonGroup(label = "Select") {
                                    RibbonLargeBtn(
                                        icon = Icons.Rounded.ClearAll,
                                        label = "Clear",
                                        enabled = true,
                                        tint = winColors.textSecondary,
                                        onClick = onClearSelection
                                    )
                                }
                            }
                        }
                        ExplorerRibbonTab.SHARE -> {
                            RibbonGroup(label = "Send") {
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.Share,
                                    label = "Share",
                                    enabled = singleSelected && !singleIsDirectory,
                                    tint = winColors.accent,
                                    onClick = onShare
                                )
                                RibbonLargeBtn(
                                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    label = "Open",
                                    enabled = singleSelected,
                                    tint = winColors.textPrimary,
                                    onClick = onOpenSelected
                                )
                            }
                            RibbonGroupDivider()
                            RibbonGroup(label = "Device") {
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.UploadFile,
                                    label = "Import",
                                    enabled = true,
                                    tint = winColors.textPrimary,
                                    onClick = onImportFile
                                )
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.FolderOpen,
                                    label = "Mount SAF",
                                    enabled = true,
                                    tint = winColors.accent,
                                    onClick = onMountDeviceFolder
                                )
                            }
                        }
                        ExplorerRibbonTab.VIEW -> {
                            RibbonGroup(label = "Panes") {
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.VerticalSplit,
                                    label = "Details",
                                    enabled = true,
                                    highlighted = showDetailsPane,
                                    tint = if (showDetailsPane) winColors.accent else winColors.textPrimary,
                                    onClick = onToggleDetailsPane
                                )
                            }
                            RibbonGroupDivider()
                            RibbonGroup(label = "Layout") {
                                RibbonLargeBtn(
                                    icon = Icons.AutoMirrored.Rounded.ViewList,
                                    label = "Details",
                                    enabled = true,
                                    highlighted = viewMode == ExplorerViewMode.DETAILS,
                                    tint = if (viewMode == ExplorerViewMode.DETAILS) winColors.accent else winColors.textPrimary,
                                    onClick = { onSetViewMode(ExplorerViewMode.DETAILS) }
                                )
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.GridView,
                                    label = "Large icons",
                                    enabled = true,
                                    highlighted = viewMode == ExplorerViewMode.LARGE_ICONS,
                                    tint = if (viewMode == ExplorerViewMode.LARGE_ICONS) winColors.accent else winColors.textPrimary,
                                    onClick = { onSetViewMode(ExplorerViewMode.LARGE_ICONS) }
                                )
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.ViewModule,
                                    label = "Tiles",
                                    enabled = true,
                                    highlighted = viewMode == ExplorerViewMode.TILES,
                                    tint = if (viewMode == ExplorerViewMode.TILES) winColors.accent else winColors.textPrimary,
                                    onClick = { onSetViewMode(ExplorerViewMode.TILES) }
                                )
                            }
                            RibbonGroupDivider()
                            RibbonGroup(label = "Current view") {
                                Box {
                                    RibbonLargeBtn(
                                        icon = Icons.AutoMirrored.Rounded.Sort,
                                        label = "Sort by",
                                        enabled = true,
                                        tint = winColors.textPrimary,
                                        onClick = { showSortMenu = true }
                                    )
                                    DropdownMenu(
                                        expanded = showSortMenu,
                                        onDismissRequest = { showSortMenu = false },
                                        containerColor = winColors.explorerToolbar
                                    ) {
                                        ExplorerSortBy.entries.forEach { sortOption ->
                                            val active = sortBy == sortOption
                                            val arrow = if (active) (if (sortAscending) "  ↑" else "  ↓") else ""
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "${sortOption.label}$arrow",
                                                        color = if (active) winColors.accent else winColors.textPrimary,
                                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                                    )
                                                },
                                                leadingIcon = {
                                                    if (active) {
                                                        Icon(
                                                            Icons.Rounded.Check,
                                                            contentDescription = null,
                                                            tint = winColors.accent,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                },
                                                onClick = {
                                                    showSortMenu = false
                                                    onSetSortBy(sortOption)
                                                }
                                            )
                                        }
                                    }
                                }
                                RibbonLargeBtn(
                                    icon = Icons.Rounded.Refresh,
                                    label = "Refresh",
                                    enabled = true,
                                    tint = winColors.textPrimary,
                                    onClick = onRefresh
                                )
                            }
                        }
                        ExplorerRibbonTab.NONE -> Unit
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = winColors.explorerAddressBorder.copy(alpha = 0.7f))
            }
        }
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = winColors.explorerToolbar,
            title = {
                Text(
                    "File Explorer Help",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Tap File to create folders, create text documents, import files, or connect real Android folders via SAF.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Tap Home, Share, or View to expand the classic ribbon toolbar; tap again or use the chevron on the right to collapse it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Long-press or tap checkboxes on items to multi-select for Cut, Copy, Rename, Share, or Delete.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Folders connected via Device Storage show a green checkmark badge indicating live device storage access.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("Close", color = winColors.accent)
                }
            }
        )
    }
}

@Composable
private fun RibbonTabLabel(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .height(30.dp)
            .background(if (isActive) winColors.explorerRibbonBg else Color.Transparent)
            .then(
                if (isActive) {
                    Modifier.border(
                        width = 1.dp,
                        color = winColors.explorerAddressBorder.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(0.dp)
                    )
                } else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (isActive) FontWeight.Medium else FontWeight.Normal
            ),
            color = winColors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun RibbonGroup(
    label: String,
    content: @Composable () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.weight(1f)
        ) {
            content()
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = winColors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun RibbonGroupDivider() {
    val winColors = LocalWin11Colors.current
    VerticalDivider(
        modifier = Modifier
            .fillMaxHeight()
            .padding(vertical = 4.dp, horizontal = 2.dp),
        thickness = 1.dp,
        color = winColors.explorerAddressBorder.copy(alpha = 0.6f)
    )
}

@Composable
private fun RibbonLargeBtn(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    highlighted: Boolean = false,
    tint: Color,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val resolvedTint = if (enabled) tint else winColors.textSecondary.copy(alpha = 0.35f)
    Column(
        modifier = Modifier
            .width(54.dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(2.dp))
            .background(if (highlighted) winColors.explorerNavActive.copy(alpha = 0.7f) else Color.Transparent)
            .then(
                if (highlighted) Modifier.border(1.dp, winColors.accent.copy(alpha = 0.55f), RoundedCornerShape(2.dp))
                else Modifier
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = resolvedTint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (enabled) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.4f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun RibbonCompactBtn(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .height(22.dp)
            .clip(RoundedCornerShape(2.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (enabled) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.35f),
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
            color = if (enabled) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.4f),
            maxLines = 1
        )
    }
}
