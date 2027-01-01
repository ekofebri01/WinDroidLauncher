package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.FolderShared
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.model.ExplorerStorageStatus
import com.example.model.ExplorerViewMode
import com.example.ui.theme.LocalWin11Colors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11ExplorerFolderItemsView(
    location: ExplorerLocation,
    items: List<ExplorerItem>,
    selectedIds: Set<String>,
    clipboard: ExplorerClipboard?,
    viewMode: ExplorerViewMode,
    sortBy: ExplorerSortBy,
    sortAscending: Boolean,
    compactView: Boolean,
    showHiddenFiles: Boolean,
    showItemCheckBoxes: Boolean,
    storageStatus: ExplorerStorageStatus,
    onRequestAllFilesAccess: () -> Unit,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    onSetSortDirection: (Boolean) -> Unit,
    onSetViewMode: (ExplorerViewMode) -> Unit,
    onToggleCompactView: () -> Unit,
    onToggleHiddenFiles: () -> Unit,
    onItemClick: (ExplorerItem) -> Unit,
    onItemToggleSelect: (ExplorerItem) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onOpenInNewTab: (ExplorerItem) -> Unit,
    onOpenExternally: (ExplorerItem) -> Unit,
    onCutItem: (ExplorerItem) -> Unit,
    onCopyItem: (ExplorerItem) -> Unit,
    onPaste: () -> Unit,
    onPasteIntoFolder: (ExplorerItem) -> Unit,
    onRenameItem: (ExplorerItem) -> Unit,
    onShareItem: (ExplorerItem) -> Unit,
    onDeleteItem: (ExplorerItem) -> Unit,
    onRestoreItem: (ExplorerItem) -> Unit,
    onEmptyTrash: () -> Unit,
    onCopyPath: (ExplorerItem?) -> Unit,
    onInspectProperties: (ExplorerItem?) -> Unit,
    onNewFolder: () -> Unit,
    onNewTextFile: () -> Unit,
    onRefresh: () -> Unit,
    onMountNew: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val isRecycleBin = location == ExplorerLocation.RecycleBin
    val canPasteHere = clipboard != null &&
        (location is ExplorerLocation.LocalFolder || location is ExplorerLocation.SafFolder)
    val cutIds = remember(clipboard) {
        if (clipboard?.mode == ClipboardMode.CUT) clipboard.items.map { it.id }.toSet() else emptySet()
    }
    val showCheckboxesNow = showItemCheckBoxes || selectedIds.isNotEmpty()

    var menuItemId by remember { mutableStateOf<String?>(null) }
    var showCanvasMenu by remember { mutableStateOf(false) }
    var itemPressCount by remember { mutableIntStateOf(0) }

    val rowVerticalPadding = if (compactView) 2.dp else 5.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(winColors.explorerCanvas)
    ) {
        if (location is ExplorerLocation.LocalFolder && !storageStatus.hasAllFilesAccess) {
            InternalStorageAccessBanner(
                onGrantAccess = onRequestAllFilesAccess
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (itemPressCount == 0) onClearSelection() },
                    onLongClick = { if (itemPressCount == 0) showCanvasMenu = true }
                )
                .testTag("explorer_folder_canvas")
        ) {
            if (items.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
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
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onMountNew)
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Long-press empty area for options, or Mount a SAF folder",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                    color = winColors.accent
                                )
                            }
                        }
                    }
                }
            } else {
                when (viewMode) {
                    ExplorerViewMode.DETAILS -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val showTypeCol = maxWidth >= 430.dp
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(32.dp)
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (showCheckboxesNow) Spacer(modifier = Modifier.width(30.dp))
                                    SortableHeaderCell("Name", ExplorerSortBy.NAME, sortBy, sortAscending, onSetSortBy, Modifier.weight(1.6f))
                                    HeaderPipe()
                                    SortableHeaderCell("Date modified", ExplorerSortBy.DATE_MODIFIED, sortBy, sortAscending, onSetSortBy, Modifier.weight(1.05f))
                                    if (showTypeCol) {
                                        HeaderPipe()
                                        SortableHeaderCell("Type", ExplorerSortBy.TYPE, sortBy, sortAscending, onSetSortBy, Modifier.weight(0.75f))
                                    }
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
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                        ) {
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
                                                        onLongClick = { menuItemId = item.id }
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = rowVerticalPadding)
                                                    .testTag("explorer_item_${item.name}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (showCheckboxesNow) {
                                                    ItemSelectCheckbox(
                                                        checked = isSelected,
                                                        itemName = item.name,
                                                        onToggle = { onItemToggleSelect(item) }
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                }
                                                Win11ExplorerThumbnailOrIcon(item = item, size = if (compactView) 18.dp else 20.dp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = item.name,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                                    color = winColors.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1.6f)
                                                )
                                                Text(
                                                    text = formatExplorerDate(item.lastModifiedMillis),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                    color = winColors.textSecondary,
                                                    maxLines = 1,
                                                    modifier = Modifier.weight(1.05f).padding(start = 6.dp)
                                                )
                                                if (showTypeCol) {
                                                    Text(
                                                        text = itemTypeLabel(item),
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                        color = winColors.textSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(0.75f).padding(start = 6.dp)
                                                    )
                                                }
                                                Text(
                                                    text = formatExplorerBytes(item.sizeBytes, item.isDirectory),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                    color = winColors.textSecondary,
                                                    textAlign = TextAlign.End,
                                                    modifier = Modifier.width(68.dp)
                                                )
                                            }

                                            Win11ExplorerItemContextMenu(
                                                expanded = menuItemId == item.id,
                                                item = item,
                                                isSelected = isSelected,
                                                isRecycleBin = isRecycleBin,
                                                hasClipboard = clipboard != null,
                                                onDismiss = { menuItemId = null },
                                                onOpen = { onItemClick(item) },
                                                onOpenInNewTab = { onOpenInNewTab(item) },
                                                onOpenWith = { onOpenExternally(item) },
                                                onToggleSelect = { onItemToggleSelect(item) },
                                                onCut = { onCutItem(item) },
                                                onCopy = { onCopyItem(item) },
                                                onPasteIntoFolder = { onPasteIntoFolder(item) },
                                                onRename = { onRenameItem(item) },
                                                onShare = { onShareItem(item) },
                                                onDelete = { onDeleteItem(item) },
                                                onRestore = { onRestoreItem(item) },
                                                onCopyPath = { onCopyPath(item) },
                                                onProperties = { onInspectProperties(item) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ExplorerViewMode.LIST -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 190.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(if (compactView) 1.dp else 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                val isSelected = selectedIds.contains(item.id)
                                val isCut = cutIds.contains(item.id)
                                val shape = RoundedCornerShape(4.dp)
                                Box(
                                    modifier = Modifier.trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (isCut) 0.48f else 1f)
                                            .clip(shape)
                                            .background(if (isSelected) winColors.selectionFill else Color.Transparent)
                                            .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                            .combinedClickable(
                                                onClick = { onItemClick(item) },
                                                onLongClick = { menuItemId = item.id }
                                            )
                                            .padding(horizontal = 6.dp, vertical = rowVerticalPadding)
                                            .testTag("explorer_item_${item.name}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (showCheckboxesNow) {
                                            ItemSelectCheckbox(isSelected, item.name) { onItemToggleSelect(item) }
                                        }
                                        Win11FolderOrItemIcon(item = item, size = 18.dp)
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = winColors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Win11ExplorerItemContextMenu(
                                        expanded = menuItemId == item.id,
                                        item = item,
                                        isSelected = isSelected,
                                        isRecycleBin = isRecycleBin,
                                        hasClipboard = clipboard != null,
                                        onDismiss = { menuItemId = null },
                                        onOpen = { onItemClick(item) },
                                        onOpenInNewTab = { onOpenInNewTab(item) },
                                        onOpenWith = { onOpenExternally(item) },
                                        onToggleSelect = { onItemToggleSelect(item) },
                                        onCut = { onCutItem(item) },
                                        onCopy = { onCopyItem(item) },
                                        onPasteIntoFolder = { onPasteIntoFolder(item) },
                                        onRename = { onRenameItem(item) },
                                        onShare = { onShareItem(item) },
                                        onDelete = { onDeleteItem(item) },
                                        onRestore = { onRestoreItem(item) },
                                        onCopyPath = { onCopyPath(item) },
                                        onProperties = { onInspectProperties(item) }
                                    )
                                }
                            }
                        }
                    }

                    ExplorerViewMode.SMALL_ICONS -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 148.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                val isSelected = selectedIds.contains(item.id)
                                val isCut = cutIds.contains(item.id)
                                val shape = RoundedCornerShape(4.dp)
                                Box(
                                    modifier = Modifier.trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (isCut) 0.48f else 1f)
                                            .clip(shape)
                                            .background(if (isSelected) winColors.selectionFill else Color.Transparent)
                                            .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                            .combinedClickable(
                                                onClick = { onItemClick(item) },
                                                onLongClick = { menuItemId = item.id }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 5.dp)
                                            .testTag("explorer_item_${item.name}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (showCheckboxesNow) {
                                            ItemSelectCheckbox(isSelected, item.name) { onItemToggleSelect(item) }
                                        }
                                        Win11FolderOrItemIcon(item = item, size = 18.dp)
                                        Text(
                                            text = item.name,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                            color = winColors.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Win11ExplorerItemContextMenu(
                                        expanded = menuItemId == item.id,
                                        item = item,
                                        isSelected = isSelected,
                                        isRecycleBin = isRecycleBin,
                                        hasClipboard = clipboard != null,
                                        onDismiss = { menuItemId = null },
                                        onOpen = { onItemClick(item) },
                                        onOpenInNewTab = { onOpenInNewTab(item) },
                                        onOpenWith = { onOpenExternally(item) },
                                        onToggleSelect = { onItemToggleSelect(item) },
                                        onCut = { onCutItem(item) },
                                        onCopy = { onCopyItem(item) },
                                        onPasteIntoFolder = { onPasteIntoFolder(item) },
                                        onRename = { onRenameItem(item) },
                                        onShare = { onShareItem(item) },
                                        onDelete = { onDeleteItem(item) },
                                        onRestore = { onRestoreItem(item) },
                                        onCopyPath = { onCopyPath(item) },
                                        onProperties = { onInspectProperties(item) }
                                    )
                                }
                            }
                        }
                    }

                    ExplorerViewMode.MEDIUM_ICONS,
                    ExplorerViewMode.LARGE_ICONS,
                    ExplorerViewMode.EXTRA_LARGE_ICONS -> {
                        val (cellMin, iconSize) = when (viewMode) {
                            ExplorerViewMode.EXTRA_LARGE_ICONS -> 124.dp to 76.dp
                            ExplorerViewMode.LARGE_ICONS -> 96.dp to 50.dp
                            else -> 78.dp to 36.dp
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = cellMin),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(if (compactView) 4.dp else 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(if (compactView) 4.dp else 8.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                val isSelected = selectedIds.contains(item.id)
                                val isCut = cutIds.contains(item.id)
                                val shape = RoundedCornerShape(6.dp)
                                Box(
                                    modifier = Modifier.trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (isCut) 0.48f else 1f)
                                            .clip(shape)
                                            .background(if (isSelected) winColors.selectionFill else Color.Transparent)
                                            .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                            .combinedClickable(
                                                onClick = { onItemClick(item) },
                                                onLongClick = { menuItemId = item.id }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 8.dp)
                                            .testTag("explorer_item_${item.name}")
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Win11ExplorerThumbnailOrIcon(item = item, size = iconSize)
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
                                        if (showCheckboxesNow) {
                                            Box(modifier = Modifier.align(Alignment.TopStart)) {
                                                ItemSelectCheckbox(isSelected, item.name) { onItemToggleSelect(item) }
                                            }
                                        }
                                    }

                                    Win11ExplorerItemContextMenu(
                                        expanded = menuItemId == item.id,
                                        item = item,
                                        isSelected = isSelected,
                                        isRecycleBin = isRecycleBin,
                                        hasClipboard = clipboard != null,
                                        onDismiss = { menuItemId = null },
                                        onOpen = { onItemClick(item) },
                                        onOpenInNewTab = { onOpenInNewTab(item) },
                                        onOpenWith = { onOpenExternally(item) },
                                        onToggleSelect = { onItemToggleSelect(item) },
                                        onCut = { onCutItem(item) },
                                        onCopy = { onCopyItem(item) },
                                        onPasteIntoFolder = { onPasteIntoFolder(item) },
                                        onRename = { onRenameItem(item) },
                                        onShare = { onShareItem(item) },
                                        onDelete = { onDeleteItem(item) },
                                        onRestore = { onRestoreItem(item) },
                                        onCopyPath = { onCopyPath(item) },
                                        onProperties = { onInspectProperties(item) }
                                    )
                                }
                            }
                        }
                    }

                    ExplorerViewMode.TILES -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 176.dp),
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                val isSelected = selectedIds.contains(item.id)
                                val isCut = cutIds.contains(item.id)
                                val shape = RoundedCornerShape(6.dp)
                                Box(
                                    modifier = Modifier.trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (isCut) 0.48f else 1f)
                                            .clip(shape)
                                            .background(if (isSelected) winColors.selectionFill else winColors.explorerNavActive.copy(alpha = 0.4f))
                                            .then(if (isSelected) Modifier.border(1.dp, winColors.selectionBorder, shape) else Modifier)
                                            .combinedClickable(
                                                onClick = { onItemClick(item) },
                                                onLongClick = { menuItemId = item.id }
                                            )
                                            .padding(10.dp)
                                            .testTag("explorer_item_${item.name}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (showCheckboxesNow) {
                                            ItemSelectCheckbox(isSelected, item.name) { onItemToggleSelect(item) }
                                        }
                                        Win11ExplorerThumbnailOrIcon(item = item, size = 38.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                                                color = winColors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = itemTypeLabel(item),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = winColors.textSecondary,
                                                maxLines = 1
                                            )
                                            if (!item.isDirectory) {
                                                Text(
                                                    text = formatExplorerBytes(item.sizeBytes, false),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                    color = winColors.textSecondary
                                                )
                                            }
                                        }
                                    }

                                    Win11ExplorerItemContextMenu(
                                        expanded = menuItemId == item.id,
                                        item = item,
                                        isSelected = isSelected,
                                        isRecycleBin = isRecycleBin,
                                        hasClipboard = clipboard != null,
                                        onDismiss = { menuItemId = null },
                                        onOpen = { onItemClick(item) },
                                        onOpenInNewTab = { onOpenInNewTab(item) },
                                        onOpenWith = { onOpenExternally(item) },
                                        onToggleSelect = { onItemToggleSelect(item) },
                                        onCut = { onCutItem(item) },
                                        onCopy = { onCopyItem(item) },
                                        onPasteIntoFolder = { onPasteIntoFolder(item) },
                                        onRename = { onRenameItem(item) },
                                        onShare = { onShareItem(item) },
                                        onDelete = { onDeleteItem(item) },
                                        onRestore = { onRestoreItem(item) },
                                        onCopyPath = { onCopyPath(item) },
                                        onProperties = { onInspectProperties(item) }
                                    )
                                }
                            }
                        }
                    }

                    ExplorerViewMode.CONTENT -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(10.dp),
                            verticalArrangement = Arrangement.spacedBy(if (compactView) 3.dp else 6.dp)
                        ) {
                            items(items, key = { it.id }) { item ->
                                val isSelected = selectedIds.contains(item.id)
                                val isCut = cutIds.contains(item.id)
                                val shape = RoundedCornerShape(6.dp)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .trackItemPress { delta -> itemPressCount = (itemPressCount + delta).coerceAtLeast(0) }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .alpha(if (isCut) 0.48f else 1f)
                                            .clip(shape)
                                            .background(if (isSelected) winColors.selectionFill else winColors.explorerNavActive.copy(alpha = 0.25f))
                                            .border(1.dp, if (isSelected) winColors.selectionBorder else winColors.subtleBorder.copy(alpha = 0.5f), shape)
                                            .combinedClickable(
                                                onClick = { onItemClick(item) },
                                                onLongClick = { menuItemId = item.id }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp)
                                            .testTag("explorer_item_${item.name}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        if (showCheckboxesNow) {
                                            ItemSelectCheckbox(isSelected, item.name) { onItemToggleSelect(item) }
                                        }
                                        Win11ExplorerThumbnailOrIcon(item = item, size = 34.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Medium
                                                ),
                                                color = winColors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Type: ${itemTypeLabel(item)}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = winColors.textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatExplorerDate(item.lastModifiedMillis),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = winColors.textSecondary
                                            )
                                            Text(
                                                text = formatExplorerBytes(item.sizeBytes, item.isDirectory),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                                color = winColors.textSecondary
                                            )
                                        }
                                    }

                                    Win11ExplorerItemContextMenu(
                                        expanded = menuItemId == item.id,
                                        item = item,
                                        isSelected = isSelected,
                                        isRecycleBin = isRecycleBin,
                                        hasClipboard = clipboard != null,
                                        onDismiss = { menuItemId = null },
                                        onOpen = { onItemClick(item) },
                                        onOpenInNewTab = { onOpenInNewTab(item) },
                                        onOpenWith = { onOpenExternally(item) },
                                        onToggleSelect = { onItemToggleSelect(item) },
                                        onCut = { onCutItem(item) },
                                        onCopy = { onCopyItem(item) },
                                        onPasteIntoFolder = { onPasteIntoFolder(item) },
                                        onRename = { onRenameItem(item) },
                                        onShare = { onShareItem(item) },
                                        onDelete = { onDeleteItem(item) },
                                        onRestore = { onRestoreItem(item) },
                                        onCopyPath = { onCopyPath(item) },
                                        onProperties = { onInspectProperties(item) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Empty canvas long-press context menu
            Win11ExplorerCanvasContextMenu(
                expanded = showCanvasMenu,
                viewMode = viewMode,
                sortBy = sortBy,
                sortAscending = sortAscending,
                compactView = compactView,
                showHiddenFiles = showHiddenFiles,
                canPaste = canPasteHere,
                hasItems = items.isNotEmpty(),
                isRecycleBin = isRecycleBin,
                onDismiss = { showCanvasMenu = false },
                onSetViewMode = onSetViewMode,
                onToggleCompactView = onToggleCompactView,
                onToggleHiddenFiles = onToggleHiddenFiles,
                onSetSortBy = onSetSortBy,
                onSetSortDirection = onSetSortDirection,
                onRefresh = onRefresh,
                onPaste = onPaste,
                onNewFolder = onNewFolder,
                onNewTextFile = onNewTextFile,
                onSelectAll = onSelectAll,
                onEmptyTrash = onEmptyTrash,
                onProperties = { onInspectProperties(null) }
            )
        }
    }
}

@Composable
private fun InternalStorageAccessBanner(
    onGrantAccess: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(winColors.explorerNavActive.copy(alpha = 0.72f))
            .border(1.dp, winColors.accent.copy(alpha = 0.35f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .testTag("explorer_internal_access_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.FolderShared,
            contentDescription = null,
            tint = winColors.accent,
            modifier = Modifier.size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "App Sandbox Mode",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp),
                color = winColors.textPrimary,
                maxLines = 1
            )
            Text(
                text = "Grant All Files Access to browse real internal storage.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = winColors.textSecondary,
                maxLines = 2
            )
        }
        Button(
            onClick = onGrantAccess,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
            modifier = Modifier.testTag("explorer_grant_storage_access")
        ) {
            Text("Grant Access", fontSize = 11.sp)
        }
    }
}

@Composable
private fun ItemSelectCheckbox(
    checked: Boolean,
    itemName: String,
    onToggle: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(22.dp)
            .clickable(onClick = onToggle)
            .testTag("explorer_select_$itemName"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
            contentDescription = if (checked) "Deselect $itemName" else "Select $itemName",
            tint = if (checked) winColors.accent else winColors.textSecondary.copy(alpha = 0.55f),
            modifier = Modifier.size(17.dp)
        )
    }
}

private fun Modifier.trackItemPress(onDelta: (Int) -> Unit): Modifier =
    this.pointerInput(Unit) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false)
            onDelta(1)
            try {
                waitForUpOrCancellation()
            } finally {
                onDelta(-1)
            }
        }
    }

private fun itemTypeLabel(item: ExplorerItem): String =
    if (item.isDirectory) "File folder"
    else "${item.kind.name.lowercase().replaceFirstChar { it.uppercase() }} file"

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
                text = "Tap an item's checkbox or long-press an item for right-click actions and properties.",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = winColors.textSecondary
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Win11ExplorerThumbnailOrIcon(item = selectedItem, size = 64.dp)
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
                        .minimumInteractiveComponentSize()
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
                            .minimumInteractiveComponentSize()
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
                    ExplorerPropLine("Type", itemTypeLabel(selectedItem))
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
