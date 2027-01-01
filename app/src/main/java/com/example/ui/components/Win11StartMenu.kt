package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopWindowType
import com.example.model.ExplorerItem
import com.example.model.InstalledApp
import com.example.ui.theme.LocalWin11Colors
import kotlinx.coroutines.launch

@Composable
fun Win11StartMenu(
    userName: String,
    pinnedApps: List<InstalledApp>,
    allApps: List<InstalledApp>,
    recentApps: List<InstalledApp>,
    recommendedFiles: List<ExplorerItem>,
    searchQuery: String,
    showAllApps: Boolean,
    showPowerMenu: Boolean,
    searchFocusedMode: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleAllApps: (Boolean) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onRecommendedFileClick: (ExplorerItem) -> Unit,
    onOpenWindow: (DesktopWindowType) -> Unit,
    onRetract: () -> Unit,
    onTogglePowerMenu: () -> Unit,
    onLockClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onHomeSettingsClick: () -> Unit,
    fallbackHomeLabel: String? = null,
    onSwitchToSystemHome: () -> Unit = {},
    hasWorkProfile: Boolean = false,
    isWorkProfilePaused: Boolean = false,
    onToggleWorkProfilePaused: () -> Unit = {},
    userAvatarUri: String? = null,
    onSetUserName: (String) -> Unit = {},
    onPickAvatarClick: () -> Unit = {},
    onClearAvatarClick: () -> Unit = {},
    onOpenSystemAccounts: () -> Unit = {},
    onSignOutClick: () -> Unit = {},
    onShutdownClick: () -> Unit = {},
    onRestartClick: () -> Unit = {},
    onRecoveryClick: () -> Unit = {},
    onBootloaderClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var allAppsViewMode by remember { mutableStateOf(StartAllAppsViewMode.LIST) }
    var showAccountMenu by remember { mutableStateOf(false) }
    var showEditAccountDialog by remember { mutableStateOf(false) }

    val filteredApps = remember(allApps, searchQuery) {
        if (searchQuery.isBlank()) allApps
        else allApps.filter {
            it.label.contains(searchQuery, ignoreCase = true) ||
                it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredFiles = remember(recommendedFiles, searchQuery) {
        if (searchQuery.isBlank()) recommendedFiles.take(4)
        else recommendedFiles.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                (it.localRelativePath?.contains(searchQuery, ignoreCase = true) == true)
        }
    }

    val shape = RoundedCornerShape(12.dp)
    val contentMode = when {
        searchFocusedMode || searchQuery.isNotBlank() -> "search"
        showAllApps -> "all_apps"
        else -> "pinned"
    }

    Surface(
        modifier = modifier
            .widthIn(max = 580.dp)
            .fillMaxWidth()
            .heightIn(min = 420.dp, max = 610.dp)
            .shadow(28.dp, shape)
            .border(1.dp, winColors.border, shape)
            .testTag("win11_start_menu"),
        shape = shape,
        color = winColors.micaSurface
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Clean Windows 11 Top Search Pill (no handle bar or retract chevron)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 22.dp, bottom = 14.dp)
            ) {
                val sidePad = if (maxWidth >= 460.dp) 26.dp else 18.dp
                val isActiveSearch = searchFocusedMode || searchQuery.isNotEmpty()

                Row(
                    modifier = Modifier
                        .padding(horizontal = sidePad)
                        .fillMaxWidth()
                        .height(38.dp)
                        .clip(CircleShape)
                        .background(winColors.searchFieldBg.copy(alpha = if (winColors.isDark) 0.72f else 0.92f))
                        .border(
                            width = 1.dp,
                            color = if (isActiveSearch) winColors.accent.copy(alpha = 0.55f) else winColors.subtleBorder,
                            shape = CircleShape
                        )
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = if (isActiveSearch) winColors.accent else winColors.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search for apps, settings, and documents",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = winColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = winColors.textPrimary,
                                fontSize = 13.sp
                            ),
                            cursorBrush = SolidColor(winColors.accent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .clickable { onSearchQueryChange("") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = winColors.textSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // Main Start Content Area
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val sidePad = if (maxWidth >= 460.dp) 26.dp else 18.dp
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = sidePad)
                ) {
                    AnimatedContent(
                        targetState = contentMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "start_menu_mode"
                    ) { mode ->
                        when (mode) {
                            "search" -> SearchResultsPane(
                                query = searchQuery,
                                appResults = filteredApps,
                                fileResults = filteredFiles,
                                onAppClick = onAppClick,
                                onAppLongPress = onAppLongPress,
                                onFileClick = onRecommendedFileClick,
                                onOpenWindow = onOpenWindow
                            )
                            "all_apps" -> Win11AllAppsPane(
                                apps = allApps,
                                viewMode = allAppsViewMode,
                                onViewModeChange = { allAppsViewMode = it },
                                onBackClick = { onToggleAllApps(false) },
                                onAppClick = onAppClick,
                                onAppLongPress = onAppLongPress,
                                hasWorkProfile = hasWorkProfile,
                                isWorkProfilePaused = isWorkProfilePaused,
                                onToggleWorkProfilePaused = onToggleWorkProfilePaused
                            )
                            else -> PinnedAndRecommendedPane(
                                pinnedApps = pinnedApps,
                                recentApps = recentApps,
                                recommendedFiles = recommendedFiles,
                                onAllAppsClick = { onToggleAllApps(true) },
                                onAppClick = onAppClick,
                                onAppLongPress = onAppLongPress,
                                onRecommendedFileClick = onRecommendedFileClick,
                                onOpenWindow = onOpenWindow
                            )
                        }
                    }
                }
            }

            // Inset Translucent Mica Profile & Power Footer
            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(
                        if (winColors.isDark) Color.Black.copy(alpha = 0.24f)
                        else Color(0xFF000000).copy(alpha = 0.045f)
                    )
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (showAccountMenu) winColors.cardSurface.copy(alpha = 0.7f)
                                else Color.Transparent
                            )
                            .clickable {
                                if (showPowerMenu) onTogglePowerMenu()
                                showAccountMenu = !showAccountMenu
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("start_user_profile"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Win11UserAvatar(avatarUri = userAvatarUri, size = 30.dp)
                        Text(
                            text = userName,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            color = winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Win11AccountFlyoutMenu(
                        expanded = showAccountMenu,
                        userName = userName,
                        userAvatarUri = userAvatarUri,
                        hasWorkProfile = hasWorkProfile,
                        isWorkProfilePaused = isWorkProfilePaused,
                        fallbackHomeLabel = fallbackHomeLabel,
                        onDismiss = { showAccountMenu = false },
                        onEditNameClick = { showEditAccountDialog = true },
                        onPickAvatarClick = onPickAvatarClick,
                        onClearAvatarClick = onClearAvatarClick,
                        onOpenAccountSettings = { onOpenWindow(DesktopWindowType.SETTINGS_PERSONALIZE) },
                        onOpenSystemAccounts = onOpenSystemAccounts,
                        onOpenThisPc = { onOpenWindow(DesktopWindowType.THIS_PC) },
                        onToggleWorkProfilePaused = onToggleWorkProfilePaused,
                        onLockClick = onLockClick,
                        onSignOutClick = onSignOutClick,
                        onSwitchToSystemHome = onSwitchToSystemHome
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onOpenWindow(DesktopWindowType.SETTINGS_PERSONALIZE) },
                        modifier = Modifier.testTag("start_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Launcher Settings",
                            tint = winColors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Box {
                        IconButton(
                            onClick = onTogglePowerMenu,
                            modifier = Modifier.testTag("start_power_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PowerSettingsNew,
                                contentDescription = "Power menu",
                                tint = winColors.textPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = showPowerMenu,
                            onDismissRequest = onTogglePowerMenu,
                            containerColor = winColors.micaSurface
                        ) {
                            DropdownMenuItem(
                                text = { Text("Shut down", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, tint = winColors.textPrimary)
                                },
                                onClick = {
                                    onTogglePowerMenu()
                                    onShutdownClick()
                                },
                                modifier = Modifier.testTag("power_menu_shutdown")
                            )
                            DropdownMenuItem(
                                text = { Text("Restart", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = winColors.textPrimary)
                                },
                                onClick = {
                                    onTogglePowerMenu()
                                    onRestartClick()
                                },
                                modifier = Modifier.testTag("power_menu_restart")
                            )
                            DropdownMenuItem(
                                text = { Text("Restart to Recovery (Root)", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = winColors.accent)
                                },
                                onClick = {
                                    onTogglePowerMenu()
                                    onRecoveryClick()
                                },
                                modifier = Modifier.testTag("power_menu_recovery")
                            )
                            DropdownMenuItem(
                                text = { Text("Restart to Bootloader (Root)", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = winColors.accent)
                                },
                                onClick = {
                                    onTogglePowerMenu()
                                    onBootloaderClick()
                                },
                                modifier = Modifier.testTag("power_menu_bootloader")
                            )
                            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
                            DropdownMenuItem(
                                text = { Text("Lock screen", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = winColors.textPrimary)
                                },
                                onClick = onLockClick
                            )
                            DropdownMenuItem(
                                text = { Text("Refresh apps", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, tint = winColors.textPrimary)
                                },
                                onClick = onRefreshClick
                            )
                            DropdownMenuItem(
                                text = { Text("Default Home App (Aman)", color = winColors.textPrimary) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Apps, contentDescription = null, tint = winColors.textPrimary)
                                },
                                onClick = onHomeSettingsClick
                            )
                            if (!fallbackHomeLabel.isNullOrBlank()) {
                                DropdownMenuItem(
                                    text = { Text("Kembali ke $fallbackHomeLabel", color = winColors.textPrimary) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.ExitToApp,
                                            contentDescription = null,
                                            tint = winColors.accent
                                        )
                                    },
                                    onClick = onSwitchToSystemHome
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditAccountDialog) {
        Win11EditAccountDialog(
            currentName = userName,
            onDismiss = { showEditAccountDialog = false },
            onSave = onSetUserName
        )
    }
}

private sealed interface StartPinnedEntry {
    val key: String
    val label: String

    data class BuiltIn(
        override val key: String,
        override val label: String,
        val windowType: DesktopWindowType
    ) : StartPinnedEntry

    data class UserApp(
        override val key: String,
        override val label: String,
        val app: InstalledApp
    ) : StartPinnedEntry
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PinnedAndRecommendedPane(
    pinnedApps: List<InstalledApp>,
    recentApps: List<InstalledApp>,
    recommendedFiles: List<ExplorerItem>,
    onAllAppsClick: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onRecommendedFileClick: (ExplorerItem) -> Unit,
    onOpenWindow: (DesktopWindowType) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val scope = rememberCoroutineScope()

    val entries = remember(pinnedApps) {
        buildList {
            add(StartPinnedEntry.BuiltIn("builtin_explorer", "File Explorer", DesktopWindowType.FILE_EXPLORER))
            add(StartPinnedEntry.BuiltIn("builtin_thispc", "This PC", DesktopWindowType.THIS_PC))
            add(StartPinnedEntry.BuiltIn("builtin_settings", "Settings", DesktopWindowType.SETTINGS_PERSONALIZE))
            pinnedApps.forEach { app ->
                add(StartPinnedEntry.UserApp("app_${app.appKey}_${app.activityName}", app.label, app))
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Pinned Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pinned",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
                color = winColors.textPrimary
            )
            StartHeaderPillButton(
                label = "All apps",
                onClick = onAllAppsClick,
                testTag = "start_all_apps_button"
            )
        }

        // Classic Windows 11 6x3 Paginated Grid with Right-Side Vertical Page Dots
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("start_pinned_apps_area")
        ) {
            val cols = if (maxWidth >= 340.dp) 6 else 4
            val rowsPerPage = 3
            val itemsPerPage = cols * rowsPerPage
            val pages = remember(entries, itemsPerPage) {
                entries.chunked(itemsPerPage).ifEmpty { listOf(emptyList()) }
            }
            val pagerState = rememberPagerState(pageCount = { pages.size })
            val showDots = pages.size > 1

            Row(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) { pageIdx ->
                    val pageItems = pages[pageIdx]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        for (rowIdx in 0 until rowsPerPage) {
                            val rowItems = pageItems.drop(rowIdx * cols).take(cols)
                            if (rowItems.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    for (colIdx in 0 until cols) {
                                        val entry = rowItems.getOrNull(colIdx)
                                        if (entry != null) {
                                            StartPinnedTile(
                                                entry = entry,
                                                compact = cols == 6,
                                                onOpenWindow = onOpenWindow,
                                                onAppClick = onAppClick,
                                                onAppLongPress = onAppLongPress,
                                                modifier = Modifier.weight(1f)
                                            )
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Authentic Windows 11 Vertical Pagination Dots on the right edge
                if (showDots) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(start = 6.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (i in pages.indices) {
                            val active = pagerState.currentPage == i
                            Box(
                                modifier = Modifier
                                    .padding(vertical = 3.dp)
                                    .size(width = 6.dp, height = if (active) 14.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) winColors.textPrimary.copy(alpha = 0.78f)
                                        else winColors.textSecondary.copy(alpha = 0.35f)
                                    )
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(i) }
                                    }
                                    .testTag("start_pinned_page_dot_$i")
                            )
                        }
                    }
                }
            }
        }

        // Recommended Section — Borderless Clean 2-Column List directly on Mica surface
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recommended",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp),
                color = winColors.textPrimary
            )
            StartHeaderPillButton(
                label = "More",
                onClick = { onOpenWindow(DesktopWindowType.FILE_EXPLORER) },
                testTag = "start_recommended_more_button"
            )
        }

        val filesToShow = recommendedFiles.take(4)
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .padding(bottom = 14.dp)
                .testTag("start_recommended_files_area")
        ) {
            if (filesToShow.isNotEmpty()) {
                filesToShow.chunked(2).forEach { rowFiles ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowFiles.forEach { file ->
                            val folderLabel = file.localRelativePath
                                ?.substringBeforeLast('/', "")
                                ?.ifBlank { "Local Disk (C:)" }
                                ?: "File"
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onRecommendedFileClick(file) }
                                    .padding(horizontal = 6.dp, vertical = 6.dp)
                                    .testTag("start_recommended_file_${file.name}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ExplorerItemIcon(item = file, size = 28.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = file.name,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Normal
                                        ),
                                        color = winColors.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$folderLabel • ${formatExplorerDate(file.lastModifiedMillis)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = winColors.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        if (rowFiles.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            } else {
                val itemsToShow = recentApps.take(2)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsToShow.forEach { app ->
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onAppClick(app) }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppIconImage(app = app, size = 28.dp)
                            Column {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    color = winColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Recently opened",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = winColors.textSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (itemsToShow.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onOpenWindow(DesktopWindowType.FILE_EXPLORER) }
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Win11FolderIcon(size = 28.dp)
                            Column {
                                Text(
                                    text = "Open File Explorer",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = winColors.textPrimary
                                )
                                Text(
                                    text = "Browse recent files & folders",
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StartPinnedTile(
    entry: StartPinnedEntry,
    compact: Boolean,
    onOpenWindow: (DesktopWindowType) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val iconSize = if (compact) 30.dp else 34.dp
    val clickModifier = when (entry) {
        is StartPinnedEntry.BuiltIn -> Modifier
            .clickable { onOpenWindow(entry.windowType) }
            .testTag("start_pin_${entry.windowType.name}")
        is StartPinnedEntry.UserApp -> Modifier
            .combinedClickable(
                onClick = { onAppClick(entry.app) },
                onLongClick = { onAppLongPress(entry.app) }
            )
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .then(clickModifier)
            .padding(vertical = 7.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (entry) {
            is StartPinnedEntry.BuiltIn -> WindowTypeIconView(type = entry.windowType, size = iconSize)
            is StartPinnedEntry.UserApp -> AppIconImage(app = entry.app, size = iconSize)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = entry.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (compact) 10.5.sp else 11.5.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Normal
            ),
            color = winColors.textPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StartHeaderPillButton(
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .background(winColors.cardSurface.copy(alpha = if (winColors.isDark) 0.55f else 0.85f))
            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 4.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            color = winColors.textPrimary
        )
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = winColors.textPrimary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SearchResultsPane(
    query: String,
    appResults: List<InstalledApp>,
    fileResults: List<ExplorerItem>,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit,
    onFileClick: (ExplorerItem) -> Unit,
    onOpenWindow: (DesktopWindowType) -> Unit
) {
    val winColors = LocalWin11Colors.current
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = if (query.isBlank()) {
                "Quick tools, files & apps"
            } else {
                "Best match (${appResults.size + fileResults.size})"
            },
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary,
            modifier = Modifier.padding(vertical = 6.dp)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (query.isBlank() || "file explorer".contains(query, true) || "files".contains(query, true) || "folder".contains(query, true)) {
                item(key = "tool_file_explorer") {
                    SearchSystemRow(
                        title = "File Explorer",
                        subtitle = "Browse folders, drives, and device storage",
                        icon = { Win11FolderIcon(size = 26.dp) },
                        onClick = { onOpenWindow(DesktopWindowType.FILE_EXPLORER) }
                    )
                }
            }
            if (query.isBlank() || "this pc".contains(query, true) || "storage".contains(query, true)) {
                item(key = "tool_this_pc") {
                    SearchSystemRow(
                        title = "This PC",
                        subtitle = "Browse drives, mounted folders & device storage",
                        icon = { Win11ThisPcIcon(size = 26.dp) },
                        onClick = { onOpenWindow(DesktopWindowType.THIS_PC) }
                    )
                }
            }
            if (query.isBlank() || "personalize".contains(query, true) || "wallpaper".contains(query, true) || "settings".contains(query, true)) {
                item(key = "tool_personalize") {
                    SearchSystemRow(
                        title = "Personalize & Settings",
                        subtitle = "Wallpapers, theme, taskbar alignment",
                        icon = { Win11SettingsIcon(size = 26.dp) },
                        onClick = { onOpenWindow(DesktopWindowType.SETTINGS_PERSONALIZE) }
                    )
                }
            }

            if (fileResults.isNotEmpty()) {
                item(key = "files_header") {
                    Text(
                        text = "Documents & Files",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.textSecondary,
                        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                    )
                }
                items(fileResults, key = { "file_${it.id}" }) { file ->
                    SearchSystemRow(
                        title = file.name,
                        subtitle = file.localRelativePath ?: "Recommended file",
                        icon = { ExplorerItemIcon(item = file, size = 26.dp) },
                        onClick = { onFileClick(file) }
                    )
                }
            }

            if (appResults.isEmpty() && fileResults.isEmpty()) {
                item(key = "empty_search") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No apps or files found matching \"$query\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = winColors.textSecondary
                        )
                    }
                }
            } else {
                items(appResults, key = { "${it.appKey}/${it.activityName}" }) { app ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .combinedClickable(
                                onClick = { onAppClick(app) },
                                onLongClick = { onAppLongPress(app) }
                            )
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AppIconImage(app = app, size = 28.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = winColors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "App",
                                style = MaterialTheme.typography.labelSmall,
                                color = winColors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchSystemRow(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = winColors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = winColors.textSecondary
            )
        }
    }
}
