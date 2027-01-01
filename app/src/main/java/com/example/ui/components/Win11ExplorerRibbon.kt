package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerticalSplit
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewComfy
import androidx.compose.material.icons.rounded.ViewModule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExplorerLocation
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerViewMode
import com.example.ui.theme.LocalWin11Colors

/**
 * Always-visible Windows 11 File Explorer Command Bar with + New, Cut/Copy/Paste/Rename/Share/Delete,
 * Sort, full 8-mode View menu + layout toggles, Details pane toggle, and overflow actions.
 */
@Composable
fun Win11ExplorerCommandBar(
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
    showHiddenFiles: Boolean,
    compactView: Boolean,
    showItemCheckBoxes: Boolean,
    onNewFolder: () -> Unit,
    onNewTextFile: () -> Unit,
    onNewMarkdownFile: () -> Unit,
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
    onSetSortDirection: (Boolean) -> Unit,
    onSetViewMode: (ExplorerViewMode) -> Unit,
    onToggleDetailsPane: () -> Unit,
    onToggleHiddenFiles: () -> Unit,
    onToggleCompactView: () -> Unit,
    onToggleItemCheckBoxes: () -> Unit,
    onSelectAll: () -> Unit,
    onInvertSelection: () -> Unit,
    onClearSelection: () -> Unit,
    onCopyPath: () -> Unit,
    onOpenProperties: () -> Unit,
    onRefresh: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var showNewMenu by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showViewMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    val canPasteHere = hasClipboard &&
        (location is ExplorerLocation.LocalFolder || location is ExplorerLocation.SafFolder)
    val isBrowsableFolder = location != ExplorerLocation.Home && location != ExplorerLocation.ThisPc

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(winColors.explorerToolbar)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // + New dropdown button
            Box {
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(32.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(winColors.explorerNavActive.copy(alpha = 0.55f))
                        .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
                        .clickable { showNewMenu = true }
                        .padding(horizontal = 10.dp)
                        .testTag("explorer_new_menu_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(winColors.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = winColors.accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = "New",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = winColors.textPrimary,
                        maxLines = 1
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = winColors.textSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                }

                DropdownMenu(
                    expanded = showNewMenu,
                    onDismissRequest = { showNewMenu = false },
                    containerColor = winColors.explorerToolbar
                ) {
                    DropdownMenuItem(
                        text = { Text("Folder", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = Color(0xFFE0B44A))
                        },
                        onClick = {
                            showNewMenu = false
                            onNewFolder()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Text Document (.txt)", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            showNewMenu = false
                            onNewTextFile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Markdown Note (.md)", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Description, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            showNewMenu = false
                            onNewMarkdownFile()
                        }
                    )
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        text = { Text("Import File from Device...", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = winColors.textPrimary)
                        },
                        onClick = {
                            showNewMenu = false
                            onImportFile()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Mount Device Folder (SAF)...", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            showNewMenu = false
                            onMountDeviceFolder()
                        }
                    )
                }
            }

            CommandBarDivider()

            // Quick File Operations Cluster
            if (location == ExplorerLocation.RecycleBin) {
                CommandIconBtn(
                    icon = Icons.Rounded.RestoreFromTrash,
                    contentDescription = "Restore selected",
                    enabled = hasSelection,
                    tint = winColors.accent,
                    onClick = onRestore,
                    tag = "explorer_cmd_restore"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.DeleteForever,
                    contentDescription = "Empty Recycle Bin",
                    enabled = hasItems,
                    tint = Color(0xFFD13438),
                    onClick = onEmptyTrash,
                    tag = "explorer_cmd_empty_trash"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.Delete,
                    contentDescription = "Delete permanently",
                    enabled = hasSelection,
                    tint = Color(0xFFD13438),
                    onClick = onDelete,
                    tag = "explorer_cmd_delete"
                )
            } else {
                CommandIconBtn(
                    icon = Icons.Rounded.ContentCut,
                    contentDescription = "Cut",
                    enabled = hasSelection,
                    tint = winColors.textPrimary,
                    onClick = onCut,
                    tag = "explorer_cmd_cut"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.ContentCopy,
                    contentDescription = "Copy",
                    enabled = hasSelection,
                    tint = winColors.textPrimary,
                    onClick = onCopy,
                    tag = "explorer_cmd_copy"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.ContentPaste,
                    contentDescription = "Paste",
                    enabled = canPasteHere,
                    tint = winColors.accent,
                    onClick = onPaste,
                    tag = "explorer_cmd_paste"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.DriveFileRenameOutline,
                    contentDescription = "Rename",
                    enabled = singleSelected,
                    tint = winColors.textPrimary,
                    onClick = onRename,
                    tag = "explorer_cmd_rename"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    enabled = singleSelected && !singleIsDirectory,
                    tint = winColors.textPrimary,
                    onClick = onShare,
                    tag = "explorer_cmd_share"
                )
                CommandIconBtn(
                    icon = Icons.Rounded.Delete,
                    contentDescription = "Delete",
                    enabled = hasSelection,
                    tint = Color(0xFFD13438),
                    onClick = onDelete,
                    tag = "explorer_cmd_delete"
                )
            }

            CommandBarDivider()

            // Sort dropdown
            Box {
                CommandLabelBtn(
                    icon = Icons.AutoMirrored.Rounded.Sort,
                    label = "Sort",
                    hasChevron = true,
                    active = false,
                    onClick = { showSortMenu = true },
                    tag = "explorer_cmd_sort"
                )
                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    containerColor = winColors.explorerToolbar
                ) {
                    ExplorerSortBy.entries.forEach { option ->
                        val active = sortBy == option
                        DropdownMenuItem(
                            modifier = Modifier.testTag("explorer_sort_option_${option.name}"),
                            text = {
                                Text(
                                    text = option.label,
                                    color = if (active) winColors.accent else winColors.textPrimary,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (active) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (active) winColors.accent else winColors.textSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            onClick = {
                                showSortMenu = false
                                onSetSortBy(option)
                            }
                        )
                    }
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        modifier = Modifier.testTag("explorer_sort_asc"),
                        text = {
                            Text(
                                text = "Ascending",
                                color = if (sortAscending) winColors.accent else winColors.textPrimary,
                                fontWeight = if (sortAscending) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            if (sortAscending) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            showSortMenu = false
                            onSetSortDirection(true)
                        }
                    )
                    DropdownMenuItem(
                        modifier = Modifier.testTag("explorer_sort_desc"),
                        text = {
                            Text(
                                text = "Descending",
                                color = if (!sortAscending) winColors.accent else winColors.textPrimary,
                                fontWeight = if (!sortAscending) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            if (!sortAscending) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(16.dp))
                            }
                        },
                        onClick = {
                            showSortMenu = false
                            onSetSortDirection(false)
                        }
                    )
                }
            }

            // View dropdown (All 8 Windows 11 View modes + Show toggles)
            Box {
                CommandLabelBtn(
                    icon = iconForViewMode(viewMode),
                    label = "View",
                    hasChevron = true,
                    active = false,
                    onClick = { showViewMenu = true },
                    tag = "explorer_cmd_view"
                )
                DropdownMenu(
                    expanded = showViewMenu,
                    onDismissRequest = { showViewMenu = false },
                    containerColor = winColors.explorerToolbar
                ) {
                    ExplorerViewMode.entries.forEach { mode ->
                        val active = viewMode == mode
                        DropdownMenuItem(
                            modifier = Modifier.testTag("explorer_view_option_${mode.name}"),
                            text = {
                                Text(
                                    text = mode.label,
                                    color = if (active) winColors.accent else winColors.textPrimary,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = iconForViewMode(mode),
                                    contentDescription = null,
                                    tint = if (active) winColors.accent else winColors.textSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            },
                            trailingIcon = {
                                if (active) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                                }
                            },
                            onClick = {
                                showViewMenu = false
                                onSetViewMode(mode)
                            }
                        )
                    }
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        text = { Text("Compact view", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.ViewAgenda, contentDescription = null, tint = winColors.textSecondary, modifier = Modifier.size(17.dp))
                        },
                        trailingIcon = {
                            if (compactView) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                            }
                        },
                        onClick = {
                            showViewMenu = false
                            onToggleCompactView()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Item check boxes", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.CheckBox, contentDescription = null, tint = winColors.textSecondary, modifier = Modifier.size(17.dp))
                        },
                        trailingIcon = {
                            if (showItemCheckBoxes) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                            }
                        },
                        onClick = {
                            showViewMenu = false
                            onToggleItemCheckBoxes()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Hidden items", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Visibility, contentDescription = null, tint = winColors.textSecondary, modifier = Modifier.size(17.dp))
                        },
                        trailingIcon = {
                            if (showHiddenFiles) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                            }
                        },
                        onClick = {
                            showViewMenu = false
                            onToggleHiddenFiles()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Details pane", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.VerticalSplit, contentDescription = null, tint = winColors.textSecondary, modifier = Modifier.size(17.dp))
                        },
                        trailingIcon = {
                            if (showDetailsPane) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                            }
                        },
                        onClick = {
                            showViewMenu = false
                            onToggleDetailsPane()
                        }
                    )
                }
            }

            CommandBarDivider()

            // Details pane quick button
            CommandLabelBtn(
                icon = Icons.Rounded.VerticalSplit,
                label = "Details",
                hasChevron = false,
                active = showDetailsPane,
                onClick = onToggleDetailsPane,
                tag = "explorer_cmd_details_pane"
            )

            // See more (...) overflow menu
            Box {
                CommandIconBtn(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "See more",
                    enabled = true,
                    tint = winColors.textPrimary,
                    onClick = { showMoreMenu = true },
                    tag = "explorer_cmd_more"
                )
                DropdownMenu(
                    expanded = showMoreMenu,
                    onDismissRequest = { showMoreMenu = false },
                    containerColor = winColors.explorerToolbar
                ) {
                    if (isBrowsableFolder) {
                        DropdownMenuItem(
                            text = { Text("Select all", color = winColors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.SelectAll, contentDescription = null, tint = winColors.textPrimary) },
                            enabled = hasItems,
                            onClick = {
                                showMoreMenu = false
                                onSelectAll()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Invert selection", color = winColors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.SelectAll, contentDescription = null, tint = winColors.textSecondary) },
                            enabled = hasItems,
                            onClick = {
                                showMoreMenu = false
                                onInvertSelection()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Select none", color = winColors.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.ClearAll, contentDescription = null, tint = winColors.textSecondary) },
                            enabled = hasSelection,
                            onClick = {
                                showMoreMenu = false
                                onClearSelection()
                            }
                        )
                        HorizontalDivider(color = winColors.subtleBorder)
                    }
                    if (singleSelected) {
                        DropdownMenuItem(
                            text = { Text("Open", color = winColors.textPrimary) },
                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = winColors.accent) },
                            onClick = {
                                showMoreMenu = false
                                onOpenSelected()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Copy path", color = winColors.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = winColors.textPrimary) },
                        onClick = {
                            showMoreMenu = false
                            onCopyPath()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Properties", color = winColors.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = winColors.accent) },
                        onClick = {
                            showMoreMenu = false
                            onOpenProperties()
                        }
                    )
                    HorizontalDivider(color = winColors.subtleBorder)
                    DropdownMenuItem(
                        text = { Text("Refresh", color = winColors.textPrimary) },
                        leadingIcon = { Icon(Icons.Rounded.Refresh, contentDescription = null, tint = winColors.textPrimary) },
                        onClick = {
                            showMoreMenu = false
                            onRefresh()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Explorer help", color = winColors.textPrimary) },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = winColors.textSecondary) },
                        onClick = {
                            showMoreMenu = false
                            showHelpDialog = true
                        }
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = winColors.explorerAddressBorder.copy(alpha = 0.65f))
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            containerColor = winColors.explorerToolbar,
            title = {
                Text(
                    "Windows 11 File Explorer Tips",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "• Grant All Files Access inside Local Disk (C:) to browse, copy, cut, rename, and delete real internal Android files.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Long-press any file, folder, or empty canvas area (instead of right-click) to open the full Windows 11 context menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Tap item checkboxes or choose 'Select all' to copy, move, or delete multiple items at once.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Text(
                        "• Sort order and View layout are saved automatically across restarts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("OK", color = winColors.accent)
                }
            }
        )
    }
}

fun iconForViewMode(mode: ExplorerViewMode): ImageVector = when (mode) {
    ExplorerViewMode.EXTRA_LARGE_ICONS -> Icons.Rounded.GridView
    ExplorerViewMode.LARGE_ICONS -> Icons.Rounded.GridView
    ExplorerViewMode.MEDIUM_ICONS -> Icons.Rounded.Apps
    ExplorerViewMode.SMALL_ICONS -> Icons.Rounded.ViewComfy
    ExplorerViewMode.LIST -> Icons.AutoMirrored.Rounded.ViewList
    ExplorerViewMode.DETAILS -> Icons.AutoMirrored.Rounded.ViewList
    ExplorerViewMode.TILES -> Icons.Rounded.ViewModule
    ExplorerViewMode.CONTENT -> Icons.Rounded.ViewAgenda
}

@Composable
private fun CommandBarDivider() {
    val winColors = LocalWin11Colors.current
    VerticalDivider(
        modifier = Modifier
            .height(22.dp)
            .padding(horizontal = 4.dp),
        thickness = 1.dp,
        color = winColors.subtleBorder
    )
}

@Composable
private fun CommandIconBtn(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    tag: String
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else winColors.textSecondary.copy(alpha = 0.34f),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CommandLabelBtn(
    icon: ImageVector,
    label: String,
    hasChevron: Boolean,
    active: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) winColors.explorerNavActive else Color.Transparent)
            .then(
                if (active) Modifier.border(1.dp, winColors.accent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) winColors.accent else winColors.textPrimary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (active) winColors.accent else winColors.textPrimary,
            maxLines = 1
        )
        if (hasChevron) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = winColors.textSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
