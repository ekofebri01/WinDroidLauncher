package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClipboardMode
import com.example.model.ExplorerClipboard
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerViewMode
import com.example.model.MountedSafFolder
import com.example.model.SystemTelemetry
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

@Composable
fun Win11ExplorerHomeView(
    recentFiles: List<ExplorerItem>,
    mountedFolders: List<MountedSafFolder>,
    onNavigate: (ExplorerLocation) -> Unit,
    onOpenMounted: (MountedSafFolder) -> Unit,
    onMountNew: () -> Unit,
    onOpenItem: (ExplorerItem) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var frequentExpanded by remember { mutableStateOf(true) }
    var storageExpanded by remember { mutableStateOf(true) }
    var recentExpanded by remember { mutableStateOf(true) }

    val quickFolders = remember {
        listOf(
            Triple("Downloads", "This PC", Win11FolderVariant.DOWNLOADS),
            Triple("Documents", "This PC", Win11FolderVariant.DOCUMENTS),
            Triple("Pictures", "This PC", Win11FolderVariant.PICTURES),
            Triple("Desktop", "This PC", Win11FolderVariant.DESKTOP),
            Triple("Music", "This PC", Win11FolderVariant.MUSIC)
        )
    }

    val totalFrequentCount = quickFolders.size + mountedFolders.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(winColors.explorerCanvas),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Frequent folders (N) — Classic Windows 10 blue collapsible header with trailing line
        item {
            Win11SectionHeader(
                title = "Frequent folders ($totalFrequentCount)",
                expanded = frequentExpanded,
                onToggle = { frequentExpanded = !frequentExpanded },
                showTrailingLine = true
            )
        }

        if (frequentExpanded) {
            item {
                val combinedTiles = buildList {
                    quickFolders.forEach { (title, sub, variant) ->
                        add(
                            ClassicFolderTileData(
                                title = title,
                                subtitle = sub,
                                variant = variant,
                                showSyncBadge = false,
                                onClick = { onNavigate(ExplorerLocation.LocalFolder(title, title)) }
                            )
                        )
                    }
                    mountedFolders.forEach { mounted ->
                        add(
                            ClassicFolderTileData(
                                title = mounted.displayName,
                                subtitle = "Device Storage",
                                variant = Win11FolderVariant.DEFAULT,
                                showSyncBadge = true,
                                onClick = { onOpenMounted(mounted) }
                            )
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(start = 10.dp, top = 2.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    combinedTiles.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { tile ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable(onClick = tile.onClick)
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Win11BadgedFolderIcon(
                                        variant = tile.variant,
                                        size = 42.dp,
                                        showSyncBadge = tile.showSyncBadge
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(1.dp)
                                    ) {
                                        Text(
                                            text = tile.title,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Normal
                                            ),
                                            color = winColors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = tile.subtitle,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Normal
                                            ),
                                            color = winColors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(1.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.PushPin,
                                            contentDescription = "Pinned",
                                            tint = winColors.textSecondary.copy(alpha = 0.62f),
                                            modifier = Modifier
                                                .size(11.dp)
                                                .rotate(42f)
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Device Storage compact link if no SAF folder is connected yet
        if (mountedFolders.isEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Win11SectionHeader(
                        title = "Device Storage",
                        expanded = storageExpanded,
                        onToggle = { storageExpanded = !storageExpanded },
                        showTrailingLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "+ Mount Folder",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = winColors.explorerSectionHeader,
                        modifier = Modifier
                            .clickable(onClick = onMountNew)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            if (storageExpanded) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, bottom = 6.dp)
                            .clickable(onClick = onMountNew)
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Win11BadgedFolderIcon(
                            variant = Win11FolderVariant.DEFAULT,
                            size = 20.dp,
                            showSyncBadge = true
                        )
                        Text(
                            text = "Connect real Android folder (Downloads, DCIM, Documents)",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = winColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Recent files (N) — Classic Windows 10 clean single-column list with right-side location
        item {
            Spacer(modifier = Modifier.height(2.dp))
            Win11SectionHeader(
                title = "Recent files (${recentFiles.size})",
                expanded = recentExpanded,
                onToggle = { recentExpanded = !recentExpanded },
                showTrailingLine = true
            )
        }

        if (recentExpanded) {
            if (recentFiles.isEmpty()) {
                item {
                    Text(
                        text = "No recent files yet.",
                        style = MaterialTheme.typography.labelSmall,
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 8.dp)
                    )
                }
            } else {
                items(recentFiles, key = { it.id }) { file ->
                    val folderPart = file.localRelativePath
                        ?.substringBeforeLast('/', "")
                        ?.replace('/', '\\')
                        .orEmpty()
                    val locLabel = if (folderPart.isNotBlank()) "This PC\\$folderPart" else "This PC"

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenItem(file) }
                            .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.weight(1.3f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Win11FolderOrItemIcon(item = file, size = 18.dp)
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = winColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = locLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = winColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private data class ClassicFolderTileData(
    val title: String,
    val subtitle: String,
    val variant: Win11FolderVariant,
    val showSyncBadge: Boolean,
    val onClick: () -> Unit
)

@Composable
fun Win11ExplorerThisPcView(
    telemetry: SystemTelemetry,
    installedAppsCount: Int,
    mountedFolders: List<MountedSafFolder>,
    onNavigate: (ExplorerLocation) -> Unit,
    onOpenMounted: (MountedSafFolder) -> Unit,
    onMountNew: () -> Unit,
    onOpenAppManager: () -> Unit,
    onOpenSystemStorage: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val diskProgress = (telemetry.usedStorageGb / telemetry.totalStorageGb.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val driveBarColor = if (diskProgress >= 0.90f) Color(0xFFDA2626) else winColors.explorerDriveBar
    var drivesExpanded by remember { mutableStateOf(true) }
    var toolsExpanded by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(winColors.explorerCanvas)
            .testTag("explorer_this_pc_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Win11SectionHeader(
                title = "Devices and drives",
                expanded = drivesExpanded,
                onToggle = { drivesExpanded = !drivesExpanded },
                showTrailingLine = true
            )
        }

        if (drivesExpanded) {
            item {
                // Classic Windows 10 Horizontal Drive Tile with flat rectangular usage meter
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(ExplorerLocation.LocalFolder("", "Local Disk (C:)")) }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Win11DriveIcon(isOsDrive = true, size = 44.dp)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Local Disk (C:)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = winColors.textPrimary
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(13.dp)
                                .background(winColors.explorerDriveTrack)
                                .border(0.5.dp, winColors.explorerAddressBorder, RoundedCornerShape(0.dp))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(diskProgress.coerceAtLeast(0.03f))
                                    .height(13.dp)
                                    .background(driveBarColor)
                            )
                        }
                        Text(
                            text = String.format(
                                Locale.getDefault(),
                                "%.1f GB free of %.0f GB",
                                (telemetry.totalStorageGb - telemetry.usedStorageGb).coerceAtLeast(0f),
                                telemetry.totalStorageGb
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = winColors.textSecondary
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Win11SectionHeader(
                title = "Connected folders & system tools",
                expanded = toolsExpanded,
                onToggle = { toolsExpanded = !toolsExpanded },
                showTrailingLine = true
            )
        }

        if (toolsExpanded) {
            items(mountedFolders, key = { it.treeUriString }) { mounted ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(winColors.explorerNavActive.copy(alpha = 0.45f))
                        .clickable { onOpenMounted(mounted) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Win11DriveIcon(isOsDrive = false, size = 32.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            mounted.displayName,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, fontSize = 12.5.sp),
                            color = winColors.textPrimary
                        )
                        Text("Mounted Android folder (SAF)", style = MaterialTheme.typography.labelSmall, color = winColors.textSecondary)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(winColors.explorerNavActive.copy(alpha = 0.45f))
                            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
                            .clickable(onClick = onMountNew)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(19.dp))
                        Text("Mount Folder", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = winColors.textPrimary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(winColors.explorerNavActive.copy(alpha = 0.45f))
                            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenAppManager)
                            .padding(12.dp)
                            .testTag("explorer_apps_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Apps, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(19.dp))
                        Text("Apps ($installedAppsCount)", style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = winColors.textPrimary)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(onClick = onOpenSystemStorage)
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Storage, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                    Text(
                        text = "Open Android System Storage Settings",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        color = winColors.accent
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11ExplorerFolderItemsView(
    items: List<ExplorerItem>,
    selectedIds: Set<String>,
    clipboard: ExplorerClipboard?,
    viewMode: ExplorerViewMode,
    sortBy: ExplorerSortBy,
    sortAscending: Boolean,
    isRecycleBin: Boolean,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    onItemClick: (ExplorerItem) -> Unit,
    onItemToggleSelect: (ExplorerItem) -> Unit,
    onMountNew: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val cutIds = remember(clipboard) {
        if (clipboard?.mode == ClipboardMode.CUT) clipboard.items.map { it.id }.toSet() else emptySet()
    }

    if (items.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(winColors.explorerCanvas),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                if (isRecycleBin) {
                    Win11RecycleBinIcon(size = 52.dp)
                } else {
                    Win11BadgedFolderIcon(variant = Win11FolderVariant.DEFAULT, size = 52.dp)
                }
                Text(
                    text = if (isRecycleBin) "Recycle Bin is empty." else "This folder is empty.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = winColors.textSecondary
                )
                if (!isRecycleBin) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onMountNew)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Use '+ New' to create files or Mount a device folder",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                            color = winColors.accent
                        )
                    }
                }
            }
        }
        return
    }

    when (viewMode) {
        ExplorerViewMode.DETAILS -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(winColors.explorerCanvas)
            ) {
                // Authentic Windows 11 Details sortable table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(28.dp))
                    SortableHeaderCell("Name", ExplorerSortBy.NAME, sortBy, sortAscending, onSetSortBy, Modifier.weight(1.7f))
                    HeaderPipe()
                    SortableHeaderCell("Date modified", ExplorerSortBy.DATE_MODIFIED, sortBy, sortAscending, onSetSortBy, Modifier.weight(1.05f))
                    HeaderPipe()
                    SortableHeaderCell("Size", ExplorerSortBy.SIZE, sortBy, sortAscending, onSetSortBy, Modifier.width(68.dp), alignEnd = true)
                }
                HorizontalDivider(color = winColors.subtleBorder)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(items, key = { it.id }) { item ->
                        val isSelected = selectedIds.contains(item.id)
                        val isCut = cutIds.contains(item.id)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                .alpha(if (isCut) 0.48f else 1f)
                                .background(if (isSelected) winColors.explorerNavActive else Color.Transparent)
                                .then(
                                    if (isSelected) Modifier.border(1.dp, winColors.accent.copy(alpha = 0.45f), RoundedCornerShape(0.dp))
                                    else Modifier
                                )
                                .combinedClickable(
                                    onClick = { onItemClick(item) },
                                    onLongClick = { onItemToggleSelect(item) }
                                )
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = "Select",
                                tint = if (isSelected) winColors.accent else winColors.textSecondary.copy(alpha = 0.42f),
                                modifier = Modifier
                                    .size(17.dp)
                                    .clickable { onItemToggleSelect(item) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Win11FolderOrItemIcon(item = item, size = 20.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = winColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.7f)
                            )
                            Text(
                                text = formatExplorerDate(item.lastModifiedMillis),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = winColors.textSecondary,
                                maxLines = 1,
                                modifier = Modifier.weight(1.05f).padding(start = 6.dp)
                            )
                            Text(
                                text = formatExplorerBytes(item.sizeBytes, item.isDirectory),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = winColors.textSecondary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(68.dp)
                            )
                        }
                    }
                }
            }
        }
        ExplorerViewMode.LARGE_ICONS, ExplorerViewMode.TILES -> {
            val cellMin = if (viewMode == ExplorerViewMode.LARGE_ICONS) 98.dp else 168.dp
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = cellMin),
                modifier = Modifier
                    .fillMaxSize()
                    .background(winColors.explorerCanvas),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    val isSelected = selectedIds.contains(item.id)
                    val isCut = cutIds.contains(item.id)
                    val shape = RoundedCornerShape(6.dp)

                    if (viewMode == ExplorerViewMode.LARGE_ICONS) {
                        Column(
                            modifier = Modifier
                                .alpha(if (isCut) 0.48f else 1f)
                                .clip(shape)
                                .background(if (isSelected) winColors.selectionFill else Color.Transparent)
                                .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                .combinedClickable(
                                    onClick = { onItemClick(item) },
                                    onLongClick = { onItemToggleSelect(item) }
                                )
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Win11FolderOrItemIcon(item = item, size = 50.dp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = winColors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .alpha(if (isCut) 0.48f else 1f)
                                .clip(shape)
                                .background(if (isSelected) winColors.selectionFill else winColors.explorerNavActive.copy(alpha = 0.4f))
                                .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                .combinedClickable(
                                    onClick = { onItemClick(item) },
                                    onLongClick = { onItemToggleSelect(item) }
                                )
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Win11FolderOrItemIcon(item = item, size = 36.dp)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                    color = winColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (item.isDirectory) "File folder" else formatExplorerBytes(item.sizeBytes, false),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = winColors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortableHeaderCell(
    label: String,
    targetSort: ExplorerSortBy,
    activeSort: ExplorerSortBy,
    ascending: Boolean,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    modifier: Modifier = Modifier,
    alignEnd: Boolean = false
) {
    val winColors = LocalWin11Colors.current
    val isActive = activeSort == targetSort
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .clickable { onSetSortBy(targetSort) }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (alignEnd) Arrangement.End else Arrangement.Start
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isActive) winColors.textPrimary else winColors.textSecondary,
            maxLines = 1
        )
        if (isActive) {
            Icon(
                imageVector = if (ascending) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                contentDescription = if (ascending) "Ascending" else "Descending",
                tint = winColors.accent,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
private fun HeaderPipe() {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .width(1.dp)
            .height(14.dp)
            .background(winColors.subtleBorder)
    )
}

@Composable
fun Win11ExplorerDetailsPane(
    location: ExplorerLocation,
    selectedItem: ExplorerItem?,
    totalItems: Int,
    onOpenSelected: (ExplorerItem) -> Unit,
    onShareSelected: (ExplorerItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var propertiesExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .background(winColors.explorerCanvas)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (selectedItem == null) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Win11LocationGlyph(location = location, size = 56.dp)
                Text(
                    text = location.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "$totalItems item${if (totalItems == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = winColors.textSecondary
                )
            }
            HorizontalDivider(color = winColors.subtleBorder)
            Text(
                text = "Select a file or folder (checkbox or long-press) to view its details and quick actions.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = winColors.textSecondary
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Win11FolderOrItemIcon(item = selectedItem, size = 60.dp)
                Text(
                    text = selectedItem.name,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(winColors.explorerNavActive)
                        .clickable { onOpenSelected(selectedItem) }
                        .padding(vertical = 7.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Open", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = winColors.textPrimary)
                }
                if (!selectedItem.isDirectory) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(winColors.explorerNavActive)
                            .clickable { onShareSelected(selectedItem) }
                            .padding(vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = winColors.textPrimary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = winColors.textPrimary)
                    }
                }
            }

            HorizontalDivider(color = winColors.subtleBorder)

            Win11SectionHeader(
                title = "Properties",
                expanded = propertiesExpanded,
                onToggle = { propertiesExpanded = !propertiesExpanded }
            )
            AnimatedVisibility(visible = propertiesExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExplorerPropLine("Type", if (selectedItem.isDirectory) "File folder" else selectedItem.kind.name.lowercase().replaceFirstChar { it.uppercase() })
                    ExplorerPropLine("Size", formatExplorerBytes(selectedItem.sizeBytes, selectedItem.isDirectory))
                    ExplorerPropLine("Modified", formatExplorerDate(selectedItem.lastModifiedMillis))
                    ExplorerPropLine("Location", location.title)
                }
            }
        }
    }
}

@Composable
private fun ExplorerPropLine(label: String, value: String) {
    val winColors = LocalWin11Colors.current
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp), color = winColors.textSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = winColors.textPrimary)
    }
}

@Composable
private fun Win11SectionHeader(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    showTrailingLine: Boolean = false
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(vertical = 3.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (expanded) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = if (expanded) "Collapse $title" else "Expand $title",
            tint = winColors.textSecondary.copy(alpha = 0.78f),
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Normal
            ),
            color = winColors.explorerSectionHeader,
            maxLines = 1
        )
        if (showTrailingLine) {
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .weight(1f)
                    .height(1.dp)
                    .background(winColors.explorerAddressBorder.copy(alpha = 0.65f))
            )
        }
    }
}
