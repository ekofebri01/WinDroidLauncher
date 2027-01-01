package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.ContextMenuRequest
import com.example.model.DesktopIconSize
import com.example.model.DesktopPage
import com.example.model.DesktopShortcut
import com.example.model.InstalledApp
import com.example.model.LauncherPreferences
import com.example.ui.theme.LocalWin11Colors

private enum class DesktopOptionCategory(
    val title: String,
    val icon: ImageVector,
    val tag: String
) {
    VIEW_ICONS("Tampilan & Ikon", Icons.Rounded.GridView, "desktop_opt_cat_view"),
    LAYOUT_WIDGETS("Tata Letak & Widget", Icons.Rounded.Widgets, "desktop_opt_cat_layout"),
    SYSTEM_LAUNCHER("Sistem & Peluncur", Icons.Rounded.Settings, "desktop_opt_cat_system")
}

@Composable
fun Win11ContextMenuDialog(
    request: ContextMenuRequest,
    preferences: LauncherPreferences,
    onDismiss: () -> Unit,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onOpenApp: (InstalledApp) -> Unit,
    onTogglePinStart: (String) -> Unit,
    onTogglePinTaskbar: (String) -> Unit,
    onToggleDesktopApp: (String) -> Unit,
    onRemoveShortcut: (DesktopShortcut) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onSetIconSize: (DesktopIconSize) -> Unit,
    onToggleSortAlpha: () -> Unit,
    onRefreshDesktop: () -> Unit,
    onOpenPersonalize: () -> Unit,
    onRestoreDefaultShortcuts: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    fallbackHomeLabel: String? = null,
    onSwitchToSystemHome: () -> Unit = {},
    hasDesktopWidgets: Boolean = false,
    onAddWidget: () -> Unit = {},
    onEditWidgets: () -> Unit = {},
    onOpenDesktopLayout: () -> Unit = {},
    desktopPages: List<DesktopPage> = emptyList(),
    activeDesktopPage: Int = 0,
    onAddDesktopPage: () -> Unit = {},
    onMoveShortcutToPage: (shortcutId: String, targetPageIndex: Int) -> Unit = { _, _ -> }
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(10.dp)
    var expandedCategory by remember(request.isDesktopBackground) {
        mutableStateOf<DesktopOptionCategory?>(DesktopOptionCategory.VIEW_ICONS)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(
                    min = 216.dp,
                    max = if (request.isDesktopBackground) 248.dp else 256.dp
                )
                .shadow(22.dp, shape)
                .border(1.dp, winColors.border, shape)
                .testTag(
                    if (request.isDesktopBackground) "desktop_options_panel"
                    else "shortcut_context_menu_panel"
                ),
            shape = shape,
            color = winColors.micaSurface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp)
            ) {
                if (request.isDesktopBackground) {
                    Text(
                        text = "Desktop options",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )

                    DesktopOptionCategory.entries.forEachIndexed { index, category ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                color = winColors.subtleBorder
                            )
                        }
                        val isExpanded = expandedCategory == category
                        DesktopAccordionHeader(
                            category = category,
                            isExpanded = isExpanded,
                            onClick = {
                                expandedCategory = if (isExpanded) null else category
                            }
                        )

                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 4.dp)
                            ) {
                                when (category) {
                                    DesktopOptionCategory.VIEW_ICONS -> {
                                        Text(
                                            text = "Ukuran ikon",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = winColors.textSecondary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 2.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            DesktopIconSize.entries.forEach { size ->
                                                val selected = preferences.desktopIconSize == size
                                                val shortLabel = when (size) {
                                                    DesktopIconSize.SMALL -> "S"
                                                    DesktopIconSize.MEDIUM -> "M"
                                                    DesktopIconSize.LARGE -> "L"
                                                }
                                                DesktopIconSizeChip(
                                                    label = shortLabel,
                                                    selected = selected,
                                                    onClick = { onSetIconSize(size) },
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("desktop_opt_size_${size.name}")
                                                )
                                            }
                                        }
                                        CompactContextMenuRow(
                                            icon = if (preferences.sortAlphabetically) Icons.Rounded.Check else Icons.Rounded.Refresh,
                                            label = if (preferences.sortAlphabetically) "Sort by Name (Aktif)" else "Sort by Name",
                                            isHighlighted = preferences.sortAlphabetically,
                                            onClick = onToggleSortAlpha
                                        )
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Refresh,
                                            label = "Refresh desktop",
                                            onClick = {
                                                onRefreshDesktop()
                                                onDismiss()
                                            }
                                        )
                                    }

                                    DesktopOptionCategory.LAYOUT_WIDGETS -> {
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Widgets,
                                            label = "Tambah Widget Aplikasi",
                                            onClick = {
                                                onDismiss()
                                                onAddWidget()
                                            }
                                        )
                                        if (hasDesktopWidgets) {
                                            CompactContextMenuRow(
                                                icon = Icons.Rounded.Tune,
                                                label = "Atur / Ubah Ukuran Widget",
                                                onClick = {
                                                    onDismiss()
                                                    onEditWidgets()
                                                }
                                            )
                                        }
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Add,
                                            label = "Tambah halaman desktop",
                                            onClick = {
                                                onDismiss()
                                                onAddDesktopPage()
                                            }
                                        )
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Tune,
                                            label = "Grid, ukuran & halaman desktop...",
                                            onClick = {
                                                onDismiss()
                                                onOpenDesktopLayout()
                                            }
                                        )
                                    }

                                    DesktopOptionCategory.SYSTEM_LAUNCHER -> {
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Home,
                                            label = "Restore default icons",
                                            onClick = {
                                                onRestoreDefaultShortcuts()
                                                onDismiss()
                                            }
                                        )
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Settings,
                                            label = "Personalize",
                                            onClick = {
                                                onDismiss()
                                                onOpenPersonalize()
                                            }
                                        )
                                        CompactContextMenuRow(
                                            icon = Icons.Rounded.Home,
                                            label = "Set as Default Launcher (Aman)",
                                            onClick = {
                                                onDismiss()
                                                onOpenHomeSettings()
                                            }
                                        )
                                        if (!fallbackHomeLabel.isNullOrBlank()) {
                                            CompactContextMenuRow(
                                                icon = Icons.AutoMirrored.Rounded.ExitToApp,
                                                label = "Kembali ke $fallbackHomeLabel",
                                                onClick = {
                                                    onDismiss()
                                                    onSwitchToSystemHome()
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val app = request.app
                    val shortcut = request.shortcut
                    val title = shortcut?.label ?: app?.label ?: "Options"
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = winColors.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    if (shortcut != null) {
                        CompactContextMenuRow(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            label = "Open",
                            onClick = { onOpenShortcut(shortcut) }
                        )
                    } else if (app != null) {
                        CompactContextMenuRow(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            label = "Open",
                            onClick = { onOpenApp(app) }
                        )
                    }

                    if (app != null) {
                        val isStartPinned = preferences.pinnedStartPackages.contains(app.appKey)
                        val isTaskbarPinned = preferences.pinnedTaskbarPackages.contains(app.appKey)
                        val isDesktopPinned = preferences.desktopAppPackages.contains(app.appKey)

                        CompactContextMenuRow(
                            icon = Icons.Rounded.PushPin,
                            label = if (isStartPinned) "Unpin from Start" else "Pin to Start",
                            onClick = { onTogglePinStart(app.appKey) }
                        )
                        CompactContextMenuRow(
                            icon = Icons.Rounded.PushPin,
                            label = if (isTaskbarPinned) "Unpin from Taskbar" else "Pin to Taskbar",
                            onClick = { onTogglePinTaskbar(app.appKey) }
                        )
                        CompactContextMenuRow(
                            icon = Icons.Rounded.Home,
                            label = if (isDesktopPinned) "Remove from Desktop" else "Add shortcut to Desktop",
                            onClick = { onToggleDesktopApp(app.appKey) }
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp), color = winColors.subtleBorder)
                        CompactContextMenuRow(
                            icon = Icons.Rounded.Info,
                            label = "App info & Uninstall",
                            onClick = { onOpenAppInfo(app) }
                        )
                    } else if (shortcut != null) {
                        CompactContextMenuRow(
                            icon = Icons.Rounded.Close,
                            label = "Hide from Desktop",
                            onClick = { onRemoveShortcut(shortcut) }
                        )
                    }

                    if (shortcut != null && desktopPages.size > 1) {
                        val currentPage = preferences.desktopShortcutPages[shortcut.id] ?: activeDesktopPage
                        HorizontalDivider(modifier = Modifier.padding(vertical = 3.dp), color = winColors.subtleBorder)
                        desktopPages.forEachIndexed { pageIdx, page ->
                            if (pageIdx != currentPage) {
                                CompactContextMenuRow(
                                    icon = Icons.AutoMirrored.Rounded.DriveFileMove,
                                    label = "Pindah ke ${page.title}",
                                    onClick = { onMoveShortcutToPage(shortcut.id, pageIdx) }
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
private fun DesktopAccordionHeader(
    category: DesktopOptionCategory,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "accordionArrowRotation"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(category.tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            tint = if (isExpanded) winColors.accent else winColors.textSecondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = category.title,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isExpanded) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (isExpanded) winColors.textPrimary else winColors.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = if (isExpanded) "Tutup ${category.title}" else "Buka ${category.title}",
            tint = winColors.textSecondary,
            modifier = Modifier
                .size(18.dp)
                .rotate(arrowRotation)
        )
    }
}

@Composable
private fun DesktopIconSizeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(32.dp)
            .clip(shape)
            .background(if (selected) winColors.accent.copy(alpha = 0.20f) else winColors.cardSurface)
            .border(
                width = 1.dp,
                color = if (selected) winColors.accent else winColors.subtleBorder,
                shape = shape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) winColors.accent else winColors.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactContextMenuRow(
    icon: ImageVector,
    label: String,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isHighlighted) winColors.accent else winColors.textPrimary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isHighlighted) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (isHighlighted) winColors.accent else winColors.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}
