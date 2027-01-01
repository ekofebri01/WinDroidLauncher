package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.ExplorerStorageStatus
import com.example.model.MountedSafFolder
import com.example.model.SystemTelemetry
import com.example.ui.theme.LocalWin11Colors
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11ExplorerHomeView(
    recentFiles: List<ExplorerItem>,
    mountedFolders: List<MountedSafFolder>,
    onNavigate: (ExplorerLocation) -> Unit,
    onOpenMounted: (MountedSafFolder) -> Unit,
    onMountNew: () -> Unit,
    onOpenItem: (ExplorerItem) -> Unit,
    onOpenExternally: (ExplorerItem) -> Unit,
    onCutItem: (ExplorerItem) -> Unit,
    onCopyItem: (ExplorerItem) -> Unit,
    onRenameItem: (ExplorerItem) -> Unit,
    onShareItem: (ExplorerItem) -> Unit,
    onDeleteItem: (ExplorerItem) -> Unit,
    onCopyPath: (ExplorerItem) -> Unit,
    onInspectProperties: (ExplorerItem) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var frequentExpanded by remember { mutableStateOf(true) }
    var storageExpanded by remember { mutableStateOf(true) }
    var recentExpanded by remember { mutableStateOf(true) }
    var recentMenuId by remember { mutableStateOf<String?>(null) }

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
                            text = "Connect external or SD card folder via SAF",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                            color = winColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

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

                    Box(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onOpenItem(file) },
                                    onLongClick = { recentMenuId = file.id }
                                )
                                .padding(start = 16.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1.3f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Win11ExplorerThumbnailOrIcon(item = file, size = 18.dp)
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

                        Win11ExplorerItemContextMenu(
                            expanded = recentMenuId == file.id,
                            item = file,
                            isSelected = false,
                            isRecycleBin = false,
                            hasClipboard = false,
                            onDismiss = { recentMenuId = null },
                            onOpen = { onOpenItem(file) },
                            onOpenInNewTab = {},
                            onOpenWith = { onOpenExternally(file) },
                            onToggleSelect = { onOpenItem(file) },
                            onCut = { onCutItem(file) },
                            onCopy = { onCopyItem(file) },
                            onPasteIntoFolder = {},
                            onRename = { onRenameItem(file) },
                            onShare = { onShareItem(file) },
                            onDelete = { onDeleteItem(file) },
                            onRestore = {},
                            onCopyPath = { onCopyPath(file) },
                            onProperties = { onInspectProperties(file) }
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
    storageStatus: ExplorerStorageStatus,
    onRequestAllFilesAccess: () -> Unit,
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(winColors.explorerNavActive.copy(alpha = 0.22f))
                        .border(1.dp, winColors.subtleBorder.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .clickable { onNavigate(ExplorerLocation.LocalFolder("", "Local Disk (C:)")) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("explorer_drive_c_card"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Win11DriveIcon(isOsDrive = true, size = 44.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Local Disk (C:)",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = winColors.textPrimary
                                )
                                Text(
                                    text = if (storageStatus.isRealInternalRootActive) "Internal Storage" else "Sandbox",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                                    color = if (storageStatus.isRealInternalRootActive) Color(0xFF28A745) else winColors.accent,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(
                                            if (storageStatus.isRealInternalRootActive) Color(0xFF28A745).copy(alpha = 0.14f)
                                            else winColors.accent.copy(alpha = 0.14f)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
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
                                    "%.1f GB free of %.0f GB  •  %s",
                                    (telemetry.totalStorageGb - telemetry.usedStorageGb).coerceAtLeast(0f),
                                    telemetry.totalStorageGb,
                                    if (storageStatus.isRealInternalRootActive) storageStatus.rootDisplayPath
                                    else "Grant All Files Access for real storage"
                                ),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = winColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (!storageStatus.hasAllFilesAccess) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = onRequestAllFilesAccess,
                                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("explorer_grant_storage_access")
                            ) {
                                Text("Grant Internal Storage Access", fontSize = 11.5.sp)
                            }
                        }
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

@Composable
fun Win11SectionHeader(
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
