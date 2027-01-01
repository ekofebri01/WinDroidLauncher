package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClipboardMode
import com.example.model.ExplorerClipboard
import com.example.model.ExplorerLocation
import com.example.model.ExplorerTab
import com.example.model.ExplorerViewMode
import com.example.model.MountedSafFolder
import com.example.ui.theme.LocalWin11Colors

/**
 * Multi-tab Title Bar Strip embedded directly into Win11WindowFrame customTitleBar alongside
 * Minimize, Maximize/Restore, and Close caption buttons. Adaptively compresses tabs on narrow
 * windows and auto-scrolls to the newly added active tab.
 */
@Composable
fun Win11ExplorerTabStrip(
    tabs: List<ExplorerTab>,
    activeTabIndex: Int,
    dragModifier: Modifier,
    captionButtons: @Composable () -> Unit,
    onSelectTab: (Int) -> Unit,
    onAddTab: () -> Unit,
    onCloseTab: (Int) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val tabScrollState = rememberScrollState()
    LaunchedEffect(activeTabIndex, tabs.size) {
        if (activeTabIndex == tabs.lastIndex) {
            tabScrollState.animateScrollTo(tabScrollState.maxValue)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(winColors.explorerTabBar)
            .then(dragModifier)
            .padding(start = 6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            val newTabReserve = 34.dp
            val maxStripWidth = (maxWidth - newTabReserve).coerceAtLeast(48.dp)
            val dividerCount = (tabs.size - 1).coerceAtLeast(0)
            val dividerReserve = (dividerCount * 5).dp
            val minTabWidth = if (maxWidth < 260.dp) 44.dp else 76.dp
            val fittedTabWidth = if (tabs.isEmpty()) {
                180.dp
            } else {
                ((maxStripWidth - dividerReserve) / tabs.size)
                    .coerceIn(minTabWidth, 180.dp)
            }
            val showCloseButton = tabs.size > 1 && fittedTabWidth >= 68.dp
            val tabHorizontalStart = if (fittedTabWidth < 68.dp) 6.dp else 9.dp
            val tabHorizontalEnd = if (fittedTabWidth < 68.dp) 4.dp else 6.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .horizontalScroll(tabScrollState),
                verticalAlignment = Alignment.Bottom
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == activeTabIndex
                    val showTrailingDivider = !isSelected &&
                        index != activeTabIndex - 1 &&
                        index < tabs.lastIndex

                    val tabTitle = if (tab.location == ExplorerLocation.Home) "File Explorer" else tab.location.title

                    Row(
                        modifier = Modifier
                            .height(if (isSelected) 30.dp else 28.dp)
                            .width(fittedTabWidth)
                            .background(if (isSelected) winColors.explorerRibbonBg else Color.Transparent)
                            .then(
                                if (isSelected) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = winColors.explorerAddressBorder.copy(alpha = 0.75f),
                                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
                                    )
                                } else Modifier
                            )
                            .clickable { onSelectTab(index) }
                            .padding(start = tabHorizontalStart, end = tabHorizontalEnd)
                            .testTag("explorer_tab_$index"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (fittedTabWidth < 68.dp) 4.dp else 6.dp)
                    ) {
                        Win11LocationGlyph(location = tab.location, size = 14.dp)
                        Text(
                            text = tabTitle,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = if (fittedTabWidth < 68.dp) 11.sp else 11.5.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (isSelected) winColors.textPrimary else winColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (showCloseButton) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onCloseTab(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close tab",
                                    tint = winColors.textSecondary,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    if (showTrailingDivider) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 7.dp, start = 2.dp, end = 2.dp)
                                .width(1.dp)
                                .height(14.dp)
                                .background(winColors.explorerAddressBorder.copy(alpha = 0.85f))
                        )
                    }
                }

                // New Tab "+" button
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp, bottom = 2.dp)
                        .size(26.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .clickable(onClick = onAddTab)
                        .testTag("explorer_new_tab_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "New tab",
                        tint = winColors.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Box(modifier = Modifier.align(Alignment.Top)) {
            captionButtons()
        }
    }
}

/**
 * Classic Windows 10 Navigation, Bordered Breadcrumb Address Bar (with dropdown & attached Refresh)
 * and Search Box Row.
 */
@Composable
fun Win11ExplorerAddressRow(
    location: ExplorerLocation,
    canGoBack: Boolean,
    canGoForward: Boolean,
    canGoUp: Boolean,
    searchQuery: String,
    showCompactMenuButton: Boolean,
    onToggleCompactNav: () -> Unit,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onUp: () -> Unit,
    onRefresh: () -> Unit,
    onNavigate: (ExplorerLocation) -> Unit,
    onSearchChange: (String) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val searchPlaceholder = when (location) {
        ExplorerLocation.Home -> "Search Quick access"
        else -> "Search ${location.title}"
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .background(winColors.explorerToolbar)
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        val isWide = maxWidth >= 560.dp
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                if (showCompactMenuButton) {
                    ExplorerToolbarNavBtn(
                        icon = Icons.Rounded.Menu,
                        enabled = true,
                        contentDescription = "Navigation pane",
                        onClick = onToggleCompactNav,
                        modifier = Modifier.testTag("explorer_nav_toggle")
                    )
                }
                ExplorerToolbarNavBtn(Icons.AutoMirrored.Rounded.ArrowBack, canGoBack, "Back", onBack)
                ExplorerToolbarNavBtn(Icons.AutoMirrored.Rounded.ArrowForward, canGoForward, "Forward", onForward)
                ExplorerToolbarNavBtn(Icons.Rounded.ArrowUpward, canGoUp, "Up", onUp)

                Spacer(modifier = Modifier.width(4.dp))

                ClassicBreadcrumbAddressBar(
                    location = location,
                    onNavigate = onNavigate,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f)
                )

                if (isWide) {
                    Spacer(modifier = Modifier.width(6.dp))
                    ClassicSearchField(
                        query = searchQuery,
                        placeholder = searchPlaceholder,
                        onQueryChange = onSearchChange,
                        modifier = Modifier.width(184.dp)
                    )
                }
            }

            if (!isWide) {
                ClassicSearchField(
                    query = searchQuery,
                    placeholder = searchPlaceholder,
                    onQueryChange = onSearchChange,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ClassicBreadcrumbAddressBar(
    location: ExplorerLocation,
    onNavigate: (ExplorerLocation) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var showJumpMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .height(28.dp)
            .background(winColors.explorerAddressBg)
            .border(1.dp, winColors.explorerAddressBorder, RoundedCornerShape(0.dp)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Scrollable breadcrumb trail
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .horizontalScroll(rememberScrollState())
                .padding(start = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Win11LocationGlyph(location = location, size = 14.dp)
            Spacer(modifier = Modifier.width(3.dp))
            when (location) {
                ExplorerLocation.Home -> {
                    CrumbChevron()
                    CrumbText("Quick access") { onNavigate(ExplorerLocation.Home) }
                    CrumbChevron()
                }
                ExplorerLocation.ThisPc -> {
                    CrumbChevron()
                    CrumbText("This PC") { onNavigate(ExplorerLocation.ThisPc) }
                    CrumbChevron()
                }
                ExplorerLocation.RecycleBin -> {
                    CrumbChevron()
                    CrumbText("Recycle Bin") { onNavigate(ExplorerLocation.RecycleBin) }
                }
                is ExplorerLocation.LocalFolder -> {
                    CrumbChevron()
                    CrumbText("This PC") { onNavigate(ExplorerLocation.ThisPc) }
                    CrumbChevron()
                    CrumbText("Local Disk (C:)") {
                        onNavigate(ExplorerLocation.LocalFolder("", "Local Disk (C:)"))
                    }
                    val parts = location.relativePath.trim('/').split('/').filter { it.isNotBlank() }
                    var running = ""
                    parts.forEach { part ->
                        running = if (running.isBlank()) part else "$running/$part"
                        val targetRel = running
                        CrumbChevron()
                        CrumbText(part) { onNavigate(ExplorerLocation.LocalFolder(targetRel, part)) }
                    }
                }
                is ExplorerLocation.SafFolder -> {
                    CrumbChevron()
                    CrumbText("Device Storage") { onNavigate(ExplorerLocation.Home) }
                    location.breadcrumbs.forEachIndexed { idx, crumb ->
                        CrumbChevron()
                        CrumbText(crumb.title) {
                            val subTrail = location.breadcrumbs.take(idx + 1)
                            onNavigate(
                                ExplorerLocation.SafFolder(
                                    treeUriString = location.treeUriString,
                                    documentUriString = crumb.documentUriString,
                                    title = crumb.title,
                                    breadcrumbs = subTrail
                                )
                            )
                        }
                    }
                }
            }
        }

        // Quick-jump dropdown caret inside address bar
        Box {
            Box(
                modifier = Modifier
                    .size(width = 22.dp, height = 28.dp)
                    .clickable { showJumpMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Quick locations",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
            DropdownMenu(
                expanded = showJumpMenu,
                onDismissRequest = { showJumpMenu = false },
                containerColor = winColors.explorerToolbar
            ) {
                val quickStops = listOf(
                    "Quick access" to ExplorerLocation.Home,
                    "This PC" to ExplorerLocation.ThisPc,
                    "Desktop" to ExplorerLocation.LocalFolder("Desktop", "Desktop"),
                    "Downloads" to ExplorerLocation.LocalFolder("Downloads", "Downloads"),
                    "Documents" to ExplorerLocation.LocalFolder("Documents", "Documents"),
                    "Pictures" to ExplorerLocation.LocalFolder("Pictures", "Pictures"),
                    "Music" to ExplorerLocation.LocalFolder("Music", "Music"),
                    "Recycle Bin" to ExplorerLocation.RecycleBin
                )
                quickStops.forEach { (label, target) ->
                    DropdownMenuItem(
                        text = { Text(label, color = winColors.textPrimary) },
                        leadingIcon = { Win11LocationGlyph(location = target, size = 16.dp) },
                        onClick = {
                            showJumpMenu = false
                            onNavigate(target)
                        }
                    )
                }
            }
        }

        // Attached vertical border + Refresh box on far right of address bar (exact Win10 look)
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(winColors.explorerAddressBorder)
        )
        Box(
            modifier = Modifier
                .size(width = 26.dp, height = 28.dp)
                .clickable(onClick = onRefresh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "Refresh",
                tint = winColors.textPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CrumbText(text: String, onClick: () -> Unit) {
    val winColors = LocalWin11Colors.current
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Normal),
        color = winColors.textPrimary,
        maxLines = 1,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 3.dp, vertical = 2.dp)
    )
}

@Composable
private fun CrumbChevron() {
    val winColors = LocalWin11Colors.current
    Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = winColors.textSecondary.copy(alpha = 0.85f),
        modifier = Modifier.size(13.dp)
    )
}

@Composable
private fun ClassicSearchField(
    query: String,
    placeholder: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = modifier
            .height(28.dp)
            .background(winColors.explorerAddressBg)
            .border(1.dp, winColors.explorerAddressBorder, RoundedCornerShape(0.dp))
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Normal),
                    color = winColors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(color = winColors.textPrimary, fontSize = 11.5.sp),
                cursorBrush = SolidColor(winColors.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explorer_search_input")
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Clear search",
                tint = winColors.textSecondary,
                modifier = Modifier
                    .size(14.dp)
                    .clickable { onQueryChange("") }
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = winColors.textSecondary,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun ExplorerToolbarNavBtn(
    icon: ImageVector,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.size(28.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.35f),
            modifier = Modifier.size(16.dp)
        )
    }
}

/**
 * Classic Windows 10 Left Navigation Pane with full-width soft sky-blue selection band,
 * collapsible blue-starred Quick access with right-aligned pin icons, collapsible This PC,
 * Device Storage (real Android SAF folders with green sync badges), and Recycle Bin.
 */
@Composable
fun Win11ExplorerNavigationPane(
    activeLocation: ExplorerLocation,
    mountedFolders: List<MountedSafFolder>,
    onNavigate: (ExplorerLocation) -> Unit,
    onOpenMounted: (MountedSafFolder) -> Unit,
    onUnmount: (String) -> Unit,
    onMountNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var quickAccessExpanded by remember { mutableStateOf(true) }
    var thisPcExpanded by remember { mutableStateOf(true) }
    var storageExpanded by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .background(winColors.explorerCanvas)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Collapsible Quick access root node (matches blue star + full-width soft blue band)
        ClassicNavRow(
            label = "Quick access",
            selected = activeLocation == ExplorerLocation.Home,
            expandChevron = true,
            isExpanded = quickAccessExpanded,
            onToggleExpand = { quickAccessExpanded = !quickAccessExpanded },
            onClick = { onNavigate(ExplorerLocation.Home) },
            icon = { Win11HomeFluentIcon(size = 16.dp) }
        )

        if (quickAccessExpanded) {
            val pinnedFolders = listOf(
                "Downloads" to Win11FolderVariant.DOWNLOADS,
                "Documents" to Win11FolderVariant.DOCUMENTS,
                "Pictures" to Win11FolderVariant.PICTURES,
                "Desktop" to Win11FolderVariant.DESKTOP,
                "Music" to Win11FolderVariant.MUSIC
            )
            pinnedFolders.forEach { (name, variant) ->
                ClassicNavRow(
                    label = name,
                    selected = activeLocation == ExplorerLocation.LocalFolder(name, name),
                    indentDp = 18,
                    showPin = true,
                    onClick = { onNavigate(ExplorerLocation.LocalFolder(name, name)) },
                    icon = { Win11BadgedFolderIcon(variant = variant, size = 16.dp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Collapsible Device Storage (real Android SAF folders replacing OneDrive/Network)
        ClassicNavRow(
            label = "Device Storage",
            selected = false,
            expandChevron = true,
            isExpanded = storageExpanded,
            onToggleExpand = { storageExpanded = !storageExpanded },
            onClick = onMountNew,
            icon = { Win11BadgedFolderIcon(variant = Win11FolderVariant.DEFAULT, size = 16.dp, showSyncBadge = true) }
        )
        if (storageExpanded) {
            mountedFolders.forEach { mounted ->
                val isSelected = activeLocation is ExplorerLocation.SafFolder &&
                    activeLocation.treeUriString == mounted.treeUriString
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(if (isSelected) winColors.explorerNavActive else Color.Transparent)
                        .clickable { onOpenMounted(mounted) }
                        .padding(start = 26.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Win11BadgedFolderIcon(
                        variant = Win11FolderVariant.DEFAULT,
                        size = 15.dp,
                        showSyncBadge = true
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = mounted.displayName,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Normal),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Unmount",
                        tint = winColors.textSecondary,
                        modifier = Modifier
                            .size(13.dp)
                            .clickable { onUnmount(mounted.treeUriString) }
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
                    .clickable(onClick = onMountNew)
                    .padding(start = 26.dp, end = 8.dp)
                    .testTag("explorer_mount_folder_nav"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(14.dp))
                Text(
                    text = "Mount Folder...",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Normal),
                    color = winColors.accent,
                    maxLines = 1
                )
            }
        }

        // Collapsible This PC node
        ClassicNavRow(
            label = "This PC",
            selected = activeLocation == ExplorerLocation.ThisPc,
            expandChevron = true,
            isExpanded = thisPcExpanded,
            onToggleExpand = { thisPcExpanded = !thisPcExpanded },
            onClick = { onNavigate(ExplorerLocation.ThisPc) },
            icon = { Win11ThisPcIcon(size = 16.dp) }
        )
        if (thisPcExpanded) {
            ClassicNavRow(
                label = "Local Disk (C:)",
                selected = activeLocation == ExplorerLocation.LocalFolder("", "Local Disk (C:)"),
                indentDp = 18,
                onClick = { onNavigate(ExplorerLocation.LocalFolder("", "Local Disk (C:)")) },
                icon = { Win11DriveIcon(isOsDrive = true, size = 16.dp) }
            )
        }

        // Recycle Bin
        ClassicNavRow(
            label = "Recycle Bin",
            selected = activeLocation == ExplorerLocation.RecycleBin,
            onClick = { onNavigate(ExplorerLocation.RecycleBin) },
            icon = { Win11RecycleBinIcon(size = 16.dp) }
        )
    }
}

@Composable
private fun ClassicNavRow(
    label: String,
    selected: Boolean,
    indentDp: Int = 0,
    showPin: Boolean = false,
    expandChevron: Boolean = false,
    isExpanded: Boolean = false,
    onToggleExpand: (() -> Unit)? = null,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(if (selected) winColors.explorerNavActive else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(start = (4 + indentDp).dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (expandChevron) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clickable(enabled = onToggleExpand != null) { onToggleExpand?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.KeyboardArrowDown else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(13.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }

        Spacer(modifier = Modifier.width(2.dp))
        icon()
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 11.5.sp,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            ),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (showPin) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = "Pinned",
                tint = winColors.textSecondary.copy(alpha = 0.52f),
                modifier = Modifier
                    .size(11.dp)
                    .rotate(42f)
            )
        }
    }
}

/**
 * Slim classic Windows 10 bottom status bar with item count left, selection/clipboard status,
 * and crisp bordered Details / Large Icons square buttons on the right.
 */
@Composable
fun Win11ExplorerStatusBar(
    location: ExplorerLocation,
    totalItems: Int,
    recentCount: Int,
    mountedCount: Int,
    selectedCount: Int,
    selectedBytes: Long,
    clipboard: ExplorerClipboard?,
    viewMode: ExplorerViewMode,
    onSetViewMode: (ExplorerViewMode) -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(winColors.explorerToolbar)
            .padding(start = 10.dp, end = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            val countText = when (location) {
                ExplorerLocation.Home -> "${5 + mountedCount + recentCount} items"
                ExplorerLocation.ThisPc -> "1 drive  •  $mountedCount mounted"
                else -> {
                    val base = "$totalItems item${if (totalItems == 1) "" else "s"}"
                    if (selectedCount > 0) {
                        val sizePart = if (selectedBytes > 0L) "  ${formatExplorerBytes(selectedBytes, false)}" else ""
                        "$base  |  $selectedCount item${if (selectedCount == 1) "" else "s"} selected$sizePart"
                    } else base
                }
            }
            Text(
                text = countText,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = winColors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (clipboard != null && clipboard.items.isNotEmpty()) {
                val label = if (clipboard.mode == ClipboardMode.CUT) "cut" else "copied"
                Text(
                    text = "| ${clipboard.items.size} $label",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                    color = winColors.accent,
                    maxLines = 1
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = viewMode.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = winColors.textSecondary,
                maxLines = 1
            )
            StatusViewToggleBtn(
                active = viewMode == ExplorerViewMode.DETAILS,
                icon = Icons.AutoMirrored.Rounded.ViewList,
                contentDescription = "Details view",
                onClick = { onSetViewMode(ExplorerViewMode.DETAILS) }
            )
            StatusViewToggleBtn(
                active = viewMode != ExplorerViewMode.DETAILS,
                icon = Icons.Rounded.GridView,
                contentDescription = "Large icons view",
                onClick = { onSetViewMode(ExplorerViewMode.LARGE_ICONS) }
            )
        }
    }
}

@Composable
private fun StatusViewToggleBtn(
    active: Boolean,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .size(20.dp)
            .background(if (active) winColors.explorerNavActive else Color.Transparent)
            .then(
                if (active) Modifier.border(1.dp, winColors.accent.copy(alpha = 0.7f), RoundedCornerShape(0.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) winColors.accent else winColors.textSecondary,
            modifier = Modifier.size(13.dp)
        )
    }
}
