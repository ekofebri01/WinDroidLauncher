package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ExplorerItem
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerViewMode
import com.example.model.FileItemKind
import com.example.ui.theme.LocalWin11Colors
import java.io.File

private enum class CanvasSubMenu {
    MAIN,
    VIEW,
    SORT,
    NEW
}

/**
 * Renders live image thumbnails for IMAGE files at medium/large/tile sizes,
 * falling back cleanly to the Windows 11 folder/file fluent vector icons.
 */
@Composable
fun Win11ExplorerThumbnailOrIcon(
    item: ExplorerItem,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val thumbModel = remember(item.id, item.absolutePath, item.safDocumentUri) {
        when {
            item.isDirectory || item.kind != FileItemKind.IMAGE -> null
            item.absolutePath != null -> File(item.absolutePath)
            item.safDocumentUri != null -> item.safDocumentUri
            else -> null
        }
    }

    if (thumbModel != null && size >= 30.dp) {
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(4.dp))
                .background(winColors.explorerNavActive.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Win11FileFluentIcon(kind = FileItemKind.IMAGE, size = size * 0.78f)
            AsyncImage(
                model = thumbModel,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    } else {
        Win11FolderOrItemIcon(item = item, size = size, modifier = modifier)
    }
}

/**
 * Authentic Windows 11 right-click (long-press) context menu for a file or folder item,
 * featuring the top quick-action icon row (Cut, Copy, Rename, Share, Delete) plus full menu rows.
 */
@Composable
fun Win11ExplorerItemContextMenu(
    expanded: Boolean,
    item: ExplorerItem,
    isSelected: Boolean,
    isRecycleBin: Boolean,
    hasClipboard: Boolean,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onOpenInNewTab: () -> Unit,
    onOpenWith: () -> Unit,
    onToggleSelect: () -> Unit,
    onCut: () -> Unit,
    onCopy: () -> Unit,
    onPasteIntoFolder: () -> Unit,
    onRename: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    onRestore: () -> Unit,
    onCopyPath: () -> Unit,
    onProperties: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = winColors.explorerToolbar,
        modifier = Modifier.testTag("explorer_item_context_menu")
    ) {
        // Signature Windows 11 top quick-action icon strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isRecycleBin) {
                ContextQuickIcon(
                    icon = Icons.Rounded.RestoreFromTrash,
                    label = "Restore",
                    tint = winColors.accent,
                    onClick = {
                        onDismiss()
                        onRestore()
                    }
                )
                ContextQuickIcon(
                    icon = Icons.Rounded.DeleteForever,
                    label = "Delete",
                    tint = Color(0xFFD13438),
                    onClick = {
                        onDismiss()
                        onDelete()
                    }
                )
            } else {
                ContextQuickIcon(
                    icon = Icons.Rounded.ContentCut,
                    label = "Cut",
                    tint = winColors.textPrimary,
                    onClick = {
                        onDismiss()
                        onCut()
                    }
                )
                ContextQuickIcon(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Copy",
                    tint = winColors.textPrimary,
                    onClick = {
                        onDismiss()
                        onCopy()
                    }
                )
                ContextQuickIcon(
                    icon = Icons.Rounded.DriveFileRenameOutline,
                    label = "Rename",
                    tint = winColors.textPrimary,
                    onClick = {
                        onDismiss()
                        onRename()
                    }
                )
                if (!item.isDirectory) {
                    ContextQuickIcon(
                        icon = Icons.Rounded.Share,
                        label = "Share",
                        tint = winColors.textPrimary,
                        onClick = {
                            onDismiss()
                            onShare()
                        }
                    )
                }
                ContextQuickIcon(
                    icon = Icons.Rounded.Delete,
                    label = "Delete",
                    tint = Color(0xFFD13438),
                    onClick = {
                        onDismiss()
                        onDelete()
                    }
                )
            }
        }

        HorizontalDivider(color = winColors.subtleBorder)

        if (!isRecycleBin) {
            DropdownMenuItem(
                text = { Text("Open", color = winColors.textPrimary, fontWeight = FontWeight.Medium) },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = winColors.accent)
                },
                onClick = {
                    onDismiss()
                    onOpen()
                }
            )
            if (item.isDirectory) {
                DropdownMenuItem(
                    text = { Text("Open in new tab", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Tab, contentDescription = null, tint = winColors.textPrimary)
                    },
                    onClick = {
                        onDismiss()
                        onOpenInNewTab()
                    }
                )
                if (hasClipboard) {
                    DropdownMenuItem(
                        text = { Text("Paste into folder", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = winColors.accent)
                        },
                        onClick = {
                            onDismiss()
                            onPasteIntoFolder()
                        }
                    )
                }
            } else {
                DropdownMenuItem(
                    text = { Text("Open with...", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = winColors.textSecondary)
                    },
                    onClick = {
                        onDismiss()
                        onOpenWith()
                    }
                )
            }
        }

        DropdownMenuItem(
            text = { Text(if (isSelected) "Deselect" else "Select", color = winColors.textPrimary) },
            leadingIcon = {
                Icon(Icons.Rounded.CheckBox, contentDescription = null, tint = winColors.accent)
            },
            onClick = {
                onDismiss()
                onToggleSelect()
            }
        )
        DropdownMenuItem(
            text = { Text("Copy path", color = winColors.textPrimary) },
            leadingIcon = {
                Icon(Icons.Rounded.Link, contentDescription = null, tint = winColors.textPrimary)
            },
            onClick = {
                onDismiss()
                onCopyPath()
            }
        )
        HorizontalDivider(color = winColors.subtleBorder)
        DropdownMenuItem(
            text = { Text("Properties", color = winColors.textPrimary) },
            leadingIcon = {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = winColors.accent)
            },
            onClick = {
                onDismiss()
                onProperties()
            }
        )
    }
}

/**
 * Windows 11 empty-area (background canvas) context menu opened via long-press.
 */
@Composable
fun Win11ExplorerCanvasContextMenu(
    expanded: Boolean,
    viewMode: ExplorerViewMode,
    sortBy: ExplorerSortBy,
    sortAscending: Boolean,
    compactView: Boolean,
    showHiddenFiles: Boolean,
    canPaste: Boolean,
    hasItems: Boolean,
    isRecycleBin: Boolean,
    onDismiss: () -> Unit,
    onSetViewMode: (ExplorerViewMode) -> Unit,
    onToggleCompactView: () -> Unit,
    onToggleHiddenFiles: () -> Unit,
    onSetSortBy: (ExplorerSortBy) -> Unit,
    onSetSortDirection: (Boolean) -> Unit,
    onRefresh: () -> Unit,
    onPaste: () -> Unit,
    onNewFolder: () -> Unit,
    onNewTextFile: () -> Unit,
    onSelectAll: () -> Unit,
    onEmptyTrash: () -> Unit,
    onProperties: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var subMenu by remember(expanded) { mutableStateOf(CanvasSubMenu.MAIN) }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = winColors.explorerToolbar,
        modifier = Modifier.testTag("explorer_canvas_context_menu")
    ) {
        when (subMenu) {
            CanvasSubMenu.MAIN -> {
                DropdownMenuItem(
                    text = { Text("View", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(iconForViewMode(viewMode), contentDescription = null, tint = winColors.accent)
                    },
                    trailingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = winColors.textSecondary)
                    },
                    onClick = { subMenu = CanvasSubMenu.VIEW }
                )
                DropdownMenuItem(
                    text = { Text("Sort by", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = null, tint = winColors.accent)
                    },
                    trailingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = winColors.textSecondary)
                    },
                    onClick = { subMenu = CanvasSubMenu.SORT }
                )
                DropdownMenuItem(
                    text = { Text("Refresh", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, tint = winColors.textPrimary)
                    },
                    onClick = {
                        onDismiss()
                        onRefresh()
                    }
                )
                HorizontalDivider(color = winColors.subtleBorder)
                if (isRecycleBin) {
                    DropdownMenuItem(
                        text = { Text("Empty Recycle Bin", color = Color(0xFFD13438)) },
                        leadingIcon = {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = Color(0xFFD13438))
                        },
                        enabled = hasItems,
                        onClick = {
                            onDismiss()
                            onEmptyTrash()
                        }
                    )
                } else {
                    if (canPaste) {
                        DropdownMenuItem(
                            text = { Text("Paste", color = winColors.textPrimary, fontWeight = FontWeight.Medium) },
                            leadingIcon = {
                                Icon(Icons.Rounded.ContentPaste, contentDescription = null, tint = winColors.accent)
                            },
                            onClick = {
                                onDismiss()
                                onPaste()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("New", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = Color(0xFFE0B44A))
                        },
                        trailingIcon = {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = winColors.textSecondary)
                        },
                        onClick = { subMenu = CanvasSubMenu.NEW }
                    )
                }
                if (hasItems) {
                    DropdownMenuItem(
                        text = { Text("Select all", color = winColors.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.SelectAll, contentDescription = null, tint = winColors.textPrimary)
                        },
                        onClick = {
                            onDismiss()
                            onSelectAll()
                        }
                    )
                }
                HorizontalDivider(color = winColors.subtleBorder)
                DropdownMenuItem(
                    text = { Text("Properties", color = winColors.textPrimary) },
                    leadingIcon = {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = winColors.accent)
                    },
                    onClick = {
                        onDismiss()
                        onProperties()
                    }
                )
            }

            CanvasSubMenu.VIEW -> {
                DropdownMenuItem(
                    text = { Text("Back", color = winColors.accent, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = winColors.accent)
                    },
                    onClick = { subMenu = CanvasSubMenu.MAIN }
                )
                HorizontalDivider(color = winColors.subtleBorder)
                ExplorerViewMode.entries.forEach { mode ->
                    val active = mode == viewMode
                    DropdownMenuItem(
                        text = {
                            Text(
                                mode.label,
                                color = if (active) winColors.accent else winColors.textPrimary,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                iconForViewMode(mode),
                                contentDescription = null,
                                tint = if (active) winColors.accent else winColors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        trailingIcon = {
                            if (active) Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                        },
                        onClick = {
                            onDismiss()
                            onSetViewMode(mode)
                        }
                    )
                }
                HorizontalDivider(color = winColors.subtleBorder)
                DropdownMenuItem(
                    text = { Text("Compact view", color = winColors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.ViewAgenda, contentDescription = null, tint = winColors.textSecondary) },
                    trailingIcon = {
                        if (compactView) Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                    },
                    onClick = {
                        onDismiss()
                        onToggleCompactView()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Hidden items", color = winColors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.Visibility, contentDescription = null, tint = winColors.textSecondary) },
                    trailingIcon = {
                        if (showHiddenFiles) Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                    },
                    onClick = {
                        onDismiss()
                        onToggleHiddenFiles()
                    }
                )
            }

            CanvasSubMenu.SORT -> {
                DropdownMenuItem(
                    text = { Text("Back", color = winColors.accent, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = winColors.accent)
                    },
                    onClick = { subMenu = CanvasSubMenu.MAIN }
                )
                HorizontalDivider(color = winColors.subtleBorder)
                ExplorerSortBy.entries.forEach { option ->
                    val active = option == sortBy
                    DropdownMenuItem(
                        text = {
                            Text(
                                option.label,
                                color = if (active) winColors.accent else winColors.textPrimary,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        leadingIcon = {
                            Icon(
                                if (active) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (active) winColors.accent else winColors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = {
                            onDismiss()
                            onSetSortBy(option)
                        }
                    )
                }
                HorizontalDivider(color = winColors.subtleBorder)
                DropdownMenuItem(
                    text = { Text("Ascending", color = if (sortAscending) winColors.accent else winColors.textPrimary) },
                    leadingIcon = {
                        if (sortAscending) Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                    },
                    onClick = {
                        onDismiss()
                        onSetSortDirection(true)
                    }
                )
                DropdownMenuItem(
                    text = { Text("Descending", color = if (!sortAscending) winColors.accent else winColors.textPrimary) },
                    leadingIcon = {
                        if (!sortAscending) Icon(Icons.Rounded.Check, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(15.dp))
                    },
                    onClick = {
                        onDismiss()
                        onSetSortDirection(false)
                    }
                )
            }

            CanvasSubMenu.NEW -> {
                DropdownMenuItem(
                    text = { Text("Back", color = winColors.accent, fontWeight = FontWeight.Medium) },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, tint = winColors.accent)
                    },
                    onClick = { subMenu = CanvasSubMenu.MAIN }
                )
                HorizontalDivider(color = winColors.subtleBorder)
                DropdownMenuItem(
                    text = { Text("Folder", color = winColors.textPrimary) },
                    leadingIcon = { Icon(Icons.Rounded.CreateNewFolder, contentDescription = null, tint = Color(0xFFE0B44A)) },
                    onClick = {
                        onDismiss()
                        onNewFolder()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Text Document (.txt)", color = winColors.textPrimary) },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = null, tint = winColors.accent) },
                    onClick = {
                        onDismiss()
                        onNewTextFile()
                    }
                )
            }
        }
    }
}

@Composable
private fun ContextQuickIcon(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
            color = LocalWin11Colors.current.textSecondary,
            maxLines = 1
        )
    }
}
