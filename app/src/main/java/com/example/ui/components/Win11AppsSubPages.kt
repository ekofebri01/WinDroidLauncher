package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HomeLauncherStatus
import com.example.model.InstalledApp
import com.example.model.LauncherPreferences
import com.example.model.SettingsEnvironmentInfo
import com.example.model.Win11SettingsSubPage
import com.example.model.WorkProfileStatus
import com.example.ui.theme.LocalWin11Colors

private enum class InstalledAppsFilter(val label: String) {
    ALL("All"),
    DESKTOP("On Desktop"),
    START_PINNED("Pinned to Start"),
    WORK_PROFILE("Work Profile")
}

@Composable
fun Win11AppsSubPages(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    preferences: LauncherPreferences,
    installedApps: List<InstalledApp>,
    workProfileStatus: WorkProfileStatus,
    homeLauncherStatus: HomeLauncherStatus,
    environmentInfo: SettingsEnvironmentInfo,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleDesktopApp: (String) -> Unit,
    onTogglePinStart: (String) -> Unit,
    onTogglePinTaskbar: (String) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onOpenAppInfoByPackage: (String) -> Unit,
    onOpenAllAppsSettings: () -> Unit,
    onRequestSafeHomeSwitch: () -> Unit,
    onSetSafeHomeGuard: (Boolean) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onOpenFallbackLauncher: (InstalledApp) -> Unit,
    onOpenDefaultAppsSettings: () -> Unit,
    onToggleWorkProfilePaused: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (subPage) {
        Win11SettingsSubPage.APPS_INSTALLED -> InstalledAppsSubPage(
            isWide = isWide,
            preferences = preferences,
            installedApps = installedApps,
            workProfileStatus = workProfileStatus,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
            onLaunchApp = onLaunchApp,
            onToggleDesktopApp = onToggleDesktopApp,
            onTogglePinStart = onTogglePinStart,
            onTogglePinTaskbar = onTogglePinTaskbar,
            onOpenAppInfo = onOpenAppInfo,
            onToggleWorkProfilePaused = onToggleWorkProfilePaused,
            modifier = modifier
        )

        Win11SettingsSubPage.APPS_ANDROID_SETTINGS -> AndroidAppSettingsSubPage(
            isWide = isWide,
            installedApps = installedApps,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
            onOpenAppInfo = onOpenAppInfo,
            onOpenAllAppsSettings = onOpenAllAppsSettings,
            modifier = modifier
        )

        Win11SettingsSubPage.APPS_DEFAULT_HOME -> DefaultHomeSubPage(
            isWide = isWide,
            preferences = preferences,
            homeLauncherStatus = homeLauncherStatus,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
            onRequestSafeHomeSwitch = onRequestSafeHomeSwitch,
            onSetSafeHomeGuard = onSetSafeHomeGuard,
            onOpenHomeLauncherSettings = onOpenHomeLauncherSettings,
            onOpenFallbackLauncher = onOpenFallbackLauncher,
            modifier = modifier
        )

        Win11SettingsSubPage.APPS_DEFAULT_APPS -> DefaultAppsSubPage(
            isWide = isWide,
            environmentInfo = environmentInfo,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
            onOpenDefaultAppsSettings = onOpenDefaultAppsSettings,
            onOpenAppInfoByPackage = onOpenAppInfoByPackage,
            onNavigateSubPage = onNavigateSubPage,
            modifier = modifier
        )

        else -> Unit
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstalledAppsSubPage(
    isWide: Boolean,
    preferences: LauncherPreferences,
    installedApps: List<InstalledApp>,
    workProfileStatus: WorkProfileStatus,
    onToggleDrawer: () -> Unit,
    onBackToCategory: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onToggleDesktopApp: (String) -> Unit,
    onTogglePinStart: (String) -> Unit,
    onTogglePinTaskbar: (String) -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onToggleWorkProfilePaused: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(InstalledAppsFilter.ALL) }
    val hasWorkApps = remember(installedApps, workProfileStatus) {
        workProfileStatus.hasWorkProfile || installedApps.any { it.isWorkProfile }
    }

    val filteredApps = remember(
        installedApps,
        searchQuery,
        activeFilter,
        preferences.desktopAppPackages,
        preferences.pinnedStartPackages
    ) {
        val q = searchQuery.trim()
        installedApps.filter { app ->
            val matchesFilter = when (activeFilter) {
                InstalledAppsFilter.ALL -> true
                InstalledAppsFilter.DESKTOP -> preferences.desktopAppPackages.contains(app.appKey)
                InstalledAppsFilter.START_PINNED -> preferences.pinnedStartPackages.contains(app.appKey)
                InstalledAppsFilter.WORK_PROFILE -> app.isWorkProfile
            }
            val matchesQuery = q.isEmpty() ||
                app.label.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    Column(
        modifier = modifier
            .padding(horizontal = if (isWide) 20.dp else 14.dp)
            .testTag("settings_apps_installed_subpage")
    ) {
        Win11SubPageBreadcrumbHeader(
            categoryTitle = "Apps",
            pageTitle = "Installed apps",
            isWide = isWide,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = onBackToCategory,
            categoryBreadcrumbTag = "apps_breadcrumb_apps"
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("apps_installed_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item(key = "toolbar") {
                Win11SubPageCard(testTag = "apps_installed_toolbar_card") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${filteredApps.size} of ${installedApps.size} apps",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = winColors.textPrimary
                            )
                            Text(
                                text = "Launch, pin to Desktop/Start/Taskbar, or inspect Android app details",
                                style = MaterialTheme.typography.bodySmall,
                                color = winColors.textSecondary
                            )
                        }
                        if (workProfileStatus.hasWorkProfile) {
                            OutlinedButton(
                                onClick = onToggleWorkProfilePaused,
                                modifier = Modifier.testTag("apps_work_profile_toggle")
                            ) {
                                Icon(Icons.Rounded.Work, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (workProfileStatus.isPaused) "Resume Work" else "Pause Work")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search installed apps or packages") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apps_installed_search")
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val options = if (hasWorkApps) {
                            InstalledAppsFilter.entries
                        } else {
                            InstalledAppsFilter.entries.filterNot { it == InstalledAppsFilter.WORK_PROFILE }
                        }
                        options.forEach { option ->
                            val selected = activeFilter == option
                            FilterChip(
                                selected = selected,
                                onClick = { activeFilter = option },
                                label = { Text(option.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = winColors.accent.copy(alpha = 0.20f),
                                    selectedLabelColor = winColors.accent
                                ),
                                modifier = Modifier.testTag("apps_filter_${option.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (filteredApps.isEmpty()) {
                item(key = "empty") {
                    Win11SubPageCard(testTag = "apps_installed_empty") {
                        Text(
                            text = "No matching apps found",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = winColors.textPrimary
                        )
                        Text(
                            text = "Try clearing your filter or search term.",
                            style = MaterialTheme.typography.bodySmall,
                            color = winColors.textSecondary
                        )
                    }
                }
            } else {
                items(
                    items = filteredApps,
                    key = { "${it.appKey}/${it.activityName}" }
                ) { app ->
                    val isDesktop = preferences.desktopAppPackages.contains(app.appKey)
                    val isStart = preferences.pinnedStartPackages.contains(app.appKey)
                    val isTaskbar = preferences.pinnedTaskbarPackages.contains(app.appKey)
                    val shape = RoundedCornerShape(10.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .clip(shape)
                            .background(winColors.cardSurface)
                            .border(1.dp, winColors.subtleBorder, shape)
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("apps_item_${app.appKey}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppIconImage(app = app, size = 34.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = winColors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (app.isWorkProfile) {
                                    Win11StatusBadge(text = "Work", isActive = true)
                                }
                            }
                            Text(
                                text = app.packageName,
                                style = MaterialTheme.typography.labelSmall,
                                color = winColors.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onToggleDesktopApp(app.appKey) },
                            modifier = Modifier.testTag("apps_pin_desktop_${app.appKey}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Computer,
                                contentDescription = if (isDesktop) "Remove from Desktop" else "Add to Desktop",
                                tint = if (isDesktop) winColors.accent else winColors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onTogglePinStart(app.appKey) },
                            modifier = Modifier.testTag("apps_pin_start_${app.appKey}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = if (isStart) "Unpin from Start" else "Pin to Start",
                                tint = if (isStart) winColors.accent else winColors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onTogglePinTaskbar(app.appKey) },
                            modifier = Modifier.testTag("apps_pin_taskbar_${app.appKey}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ViewWeek,
                                contentDescription = if (isTaskbar) "Unpin from Taskbar" else "Pin to Taskbar",
                                tint = if (isTaskbar) winColors.accent else winColors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onOpenAppInfo(app) },
                            modifier = Modifier.testTag("apps_info_${app.appKey}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "App info and uninstall",
                                tint = winColors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.size(8.dp))
                }
            }
        }
    }
}

@Composable
private fun AndroidAppSettingsSubPage(
    isWide: Boolean,
    installedApps: List<InstalledApp>,
    onToggleDrawer: () -> Unit,
    onBackToCategory: () -> Unit,
    onOpenAppInfo: (InstalledApp) -> Unit,
    onOpenAllAppsSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(installedApps, query) {
        val q = query.trim()
        if (q.isEmpty()) installedApps else installedApps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = modifier
            .padding(horizontal = if (isWide) 20.dp else 14.dp)
            .testTag("settings_apps_android_subpage")
    ) {
        Win11SubPageBreadcrumbHeader(
            categoryTitle = "Apps",
            pageTitle = "Android app settings",
            isWide = isWide,
            onToggleDrawer = onToggleDrawer,
            onBackToCategory = onBackToCategory,
            categoryBreadcrumbTag = "apps_breadcrumb_apps"
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            item(key = "hero") {
                Win11SubPageCard(testTag = "apps_android_hero_card") {
                    Text(
                        text = "Storage, permissions, force stop & uninstall",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = "Select any app below to jump straight to its Android App Info page, or open Android's full application manager.",
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                    Button(
                        onClick = onOpenAllAppsSettings,
                        colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                        modifier = Modifier.testTag("apps_open_all_android_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Open Android All Apps")
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Filter apps to inspect") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apps_android_search")
                    )
                }
            }

            items(filtered, key = { "${it.appKey}/${it.activityName}" }) { app ->
                val shape = RoundedCornerShape(10.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .clip(shape)
                        .background(winColors.cardSurface)
                        .border(1.dp, winColors.subtleBorder, shape)
                        .clickable { onOpenAppInfo(app) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("apps_android_item_${app.appKey}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AppIconImage(app = app, size = 30.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            style = MaterialTheme.typography.labelSmall,
                            color = winColors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Open Android app settings",
                        tint = winColors.accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DefaultHomeSubPage(
    isWide: Boolean,
    preferences: LauncherPreferences,
    homeLauncherStatus: HomeLauncherStatus,
    onToggleDrawer: () -> Unit,
    onBackToCategory: () -> Unit,
    onRequestSafeHomeSwitch: () -> Unit,
    onSetSafeHomeGuard: (Boolean) -> Unit,
    onOpenHomeLauncherSettings: () -> Unit,
    onOpenFallbackLauncher: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Win11ScrollableSubPageScaffold(
        categoryTitle = "Apps",
        pageTitle = "Default home launcher",
        subPageKey = Win11SettingsSubPage.APPS_DEFAULT_HOME,
        isWide = isWide,
        onToggleDrawer = onToggleDrawer,
        onBackToCategory = onBackToCategory,
        categoryBreadcrumbTag = "apps_breadcrumb_apps",
        rootTag = "settings_apps_home_subpage",
        modifier = modifier
    ) {
        Win11SubPageCard(testTag = "apps_home_status_card") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = winColors.accent,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Current Home launcher",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textPrimary
                        )
                        Text(
                            text = homeLauncherStatus.currentDefaultHomeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = winColors.textSecondary
                        )
                    }
                }
                Win11StatusBadge(
                    text = if (homeLauncherStatus.isDefaultHome) "Active" else "Preview",
                    isActive = homeLauncherStatus.isDefaultHome
                )
            }
            Win11SubPageDivider()
            Win11SubPageToggleRow(
                icon = Icons.Rounded.Security,
                title = "Safe Home switch guard",
                subtitle = "Ask confirmation before changing Android's default Home app",
                checked = preferences.safeHomeGuardEnabled,
                onCheckedChange = onSetSafeHomeGuard,
                testTag = "apps_safe_home_guard_switch"
            )
            Win11SubPageDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRequestSafeHomeSwitch,
                    colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apps_home_choose_button")
                ) {
                    Text(if (homeLauncherStatus.isDefaultHome) "Change Home" else "Set as Default Home")
                }
                OutlinedButton(
                    onClick = onOpenHomeLauncherSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("apps_home_system_button")
                ) {
                    Text("Android Settings")
                }
            }
        }

        if (homeLauncherStatus.otherHomeLaunchers.isNotEmpty()) {
            Win11SubPageCard(testTag = "apps_home_other_launchers_card") {
                Text(
                    text = "Other home launchers on this device",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                homeLauncherStatus.otherHomeLaunchers.forEach { launcher ->
                    OutlinedButton(
                        onClick = { onOpenFallbackLauncher(launcher) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apps_home_fallback_${launcher.packageName}")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open ${launcher.label}")
                    }
                }
            }
        }
    }
}

@Composable
private fun DefaultAppsSubPage(
    isWide: Boolean,
    environmentInfo: SettingsEnvironmentInfo,
    onToggleDrawer: () -> Unit,
    onBackToCategory: () -> Unit,
    onOpenDefaultAppsSettings: () -> Unit,
    onOpenAppInfoByPackage: (String) -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Win11ScrollableSubPageScaffold(
        categoryTitle = "Apps",
        pageTitle = "Default apps",
        subPageKey = Win11SettingsSubPage.APPS_DEFAULT_APPS,
        isWide = isWide,
        onToggleDrawer = onToggleDrawer,
        onBackToCategory = onBackToCategory,
        categoryBreadcrumbTag = "apps_breadcrumb_apps",
        rootTag = "settings_apps_defaults_subpage",
        modifier = modifier
    ) {
        Win11SubPageCard(testTag = "apps_defaults_hero_card") {
            Text(
                text = "Set defaults for applications",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = winColors.textPrimary
            )
            Text(
                text = "Current Android handlers resolved for web links, calls, messaging, camera, assistant, and Home.",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
            Button(
                onClick = onOpenDefaultAppsSettings,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier.testTag("apps_defaults_system_button")
            ) {
                Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Change Default Apps in Android")
            }
        }

        environmentInfo.defaultApps.forEach { entry ->
            Win11SubPageActionRow(
                icon = if (entry.categoryId == "home") Icons.Rounded.Home else Icons.Rounded.Apps,
                title = entry.categoryTitle,
                subtitle = entry.packageName?.let { "${entry.appLabel} ($it)" } ?: entry.appLabel,
                badge = if (entry.isConfigured) "Set" else "Unset",
                onClick = {
                    if (entry.categoryId == "home") {
                        onNavigateSubPage(Win11SettingsSubPage.APPS_DEFAULT_HOME)
                    } else if (!entry.packageName.isNullOrBlank()) {
                        onOpenAppInfoByPackage(entry.packageName)
                    } else {
                        onOpenDefaultAppsSettings()
                    }
                },
                testTag = "apps_default_row_${entry.categoryId}"
            )
        }
    }
}
