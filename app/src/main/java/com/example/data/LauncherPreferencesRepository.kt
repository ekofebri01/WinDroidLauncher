package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DesktopGridCell
import com.example.model.DesktopIconSize
import com.example.model.DesktopPage
import com.example.model.DesktopWidget
import com.example.model.DisplayOrientationMode
import com.example.model.LauncherPreferences
import com.example.model.NearbySharingMode
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarIconSize
import com.example.model.TaskbarSearchMode
import com.example.model.TaskbarStyle
import com.example.model.WallpaperOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(name = "win11_launcher_prefs")

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val WALLPAPER_OPTION = stringPreferencesKey("wallpaper_option")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val DESKTOP_ICON_SIZE = stringPreferencesKey("desktop_icon_size")
        val TASKBAR_ALIGNMENT = stringPreferencesKey("taskbar_alignment")
        val TASKBAR_HEIGHT_DP = intPreferencesKey("taskbar_height_dp")
        val TASKBAR_STYLE = stringPreferencesKey("taskbar_style")
        val TASKBAR_ICON_SIZE = stringPreferencesKey("taskbar_icon_size")
        val TASKBAR_OPACITY = floatPreferencesKey("taskbar_opacity")
        val TASKBAR_SHOW_DIVIDER = booleanPreferencesKey("taskbar_show_divider")
        val TASKBAR_SHOW_ACTIVE_INDICATOR = booleanPreferencesKey("taskbar_show_active_indicator")
        val TASKBAR_SEARCH_MODE = stringPreferencesKey("taskbar_search_mode")
        val SHOW_TASK_VIEW_IN_TASKBAR = booleanPreferencesKey("show_task_view_in_taskbar")
        val SHOW_FILE_EXPLORER_IN_TASKBAR = booleanPreferencesKey("show_file_explorer_in_taskbar")
        val SHOW_PINNED_APPS_IN_TASKBAR = booleanPreferencesKey("show_pinned_apps_in_taskbar")
        val SHOW_HIDDEN_TRAY_IN_TASKBAR = booleanPreferencesKey("show_hidden_tray_in_taskbar")
        val SHOW_TRAY_NETWORK = booleanPreferencesKey("show_tray_network")
        val SHOW_TRAY_VOLUME = booleanPreferencesKey("show_tray_volume")
        val SHOW_TRAY_BATTERY = booleanPreferencesKey("show_tray_battery")
        val SHOW_TRAY_BATTERY_PERCENT = booleanPreferencesKey("show_tray_battery_percent")
        val SHOW_TRAY_CLOCK = booleanPreferencesKey("show_tray_clock")
        val SHOW_TRAY_DATE = booleanPreferencesKey("show_tray_date")
        val SHOW_TRAY_NOTIFICATION_DOT = booleanPreferencesKey("show_tray_notification_dot")
        val SHOW_DESKTOP_BUTTON_IN_TASKBAR = booleanPreferencesKey("show_desktop_button_in_taskbar")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_SECONDS_CLOCK = booleanPreferencesKey("show_seconds_clock")
        val HIDE_SYSTEM_STATUS_BAR = booleanPreferencesKey("hide_system_status_bar")
        val HIDE_SYSTEM_NAV_BAR = booleanPreferencesKey("hide_system_nav_bar")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_AVATAR_URI = stringPreferencesKey("user_avatar_uri")
        val PINNED_START_PACKAGES = stringPreferencesKey("pinned_start_packages")
        val PINNED_TASKBAR_PACKAGES = stringPreferencesKey("pinned_taskbar_packages")
        val DESKTOP_APP_PACKAGES = stringPreferencesKey("desktop_app_packages")
        val RECENT_APP_PACKAGES = stringPreferencesKey("recent_app_packages")
        val HIDDEN_DEFAULT_SHORTCUTS = stringSetPreferencesKey("hidden_default_shortcuts")
        val SORT_ALPHABETICALLY = booleanPreferencesKey("sort_alphabetically")
        val SAFE_HOME_GUARD = booleanPreferencesKey("safe_home_guard")
        val GITHUB_REPO_SLUG = stringPreferencesKey("github_repo_slug")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val PENDING_UPDATE_CLEANUP_PATH = stringPreferencesKey("pending_update_cleanup_path")
        val DESKTOP_SHORTCUT_ORDER = stringPreferencesKey("desktop_shortcut_order")
        val DESKTOP_WIDGETS = stringPreferencesKey("desktop_widgets")
        val NIGHT_LIGHT_ENABLED = booleanPreferencesKey("night_light_enabled")
        val NIGHT_LIGHT_WARMTH = floatPreferencesKey("night_light_warmth")
        val DISPLAY_ORIENTATION = stringPreferencesKey("display_orientation")
        val DESKTOP_GRID_COLUMNS = intPreferencesKey("desktop_grid_columns")
        val DESKTOP_GRID_ROWS = intPreferencesKey("desktop_grid_rows")
        val DESKTOP_SCALE = floatPreferencesKey("desktop_scale")
        val DESKTOP_PAGES = stringPreferencesKey("desktop_pages")
        val ACTIVE_DESKTOP_PAGE = intPreferencesKey("active_desktop_page")
        val DESKTOP_SHORTCUT_PAGES = stringPreferencesKey("desktop_shortcut_pages")
        val DESKTOP_SHORTCUT_POSITIONS = stringPreferencesKey("desktop_shortcut_positions")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val UPDATE_ALERTS_ENABLED = booleanPreferencesKey("update_alerts_enabled")
        val FOCUS_HIDE_NOTIFICATION_DOT = booleanPreferencesKey("focus_hide_notification_dot")
        val NEARBY_SHARING_MODE = stringPreferencesKey("nearby_sharing_mode")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.launcherDataStore.data.map { prefs ->
        LauncherPreferences(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            wallpaperOption = prefs[Keys.WALLPAPER_OPTION]?.let { name ->
                WallpaperOption.entries.firstOrNull { it.name == name }
            } ?: WallpaperOption.BLOOM_DARK,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
            desktopIconSize = prefs[Keys.DESKTOP_ICON_SIZE]?.let { name ->
                DesktopIconSize.entries.firstOrNull { it.name == name }
            } ?: DesktopIconSize.MEDIUM,
            taskbarAlignment = prefs[Keys.TASKBAR_ALIGNMENT]?.let { name ->
                TaskbarAlignment.entries.firstOrNull { it.name == name }
            } ?: TaskbarAlignment.CENTER,
            taskbarHeightDp = (prefs[Keys.TASKBAR_HEIGHT_DP] ?: 54).coerceIn(44, 72),
            taskbarStyle = prefs[Keys.TASKBAR_STYLE]?.let { name ->
                TaskbarStyle.entries.firstOrNull { it.name == name }
            } ?: TaskbarStyle.DOCKED,
            taskbarIconSize = prefs[Keys.TASKBAR_ICON_SIZE]?.let { name ->
                TaskbarIconSize.entries.firstOrNull { it.name == name }
            } ?: TaskbarIconSize.MEDIUM,
            taskbarOpacity = (prefs[Keys.TASKBAR_OPACITY] ?: 0.90f).coerceIn(0.45f, 1.0f),
            taskbarShowDivider = prefs[Keys.TASKBAR_SHOW_DIVIDER] ?: true,
            taskbarShowActiveIndicator = prefs[Keys.TASKBAR_SHOW_ACTIVE_INDICATOR] ?: true,
            taskbarSearchMode = prefs[Keys.TASKBAR_SEARCH_MODE]?.let { name ->
                TaskbarSearchMode.entries.firstOrNull { it.name == name }
            } ?: TaskbarSearchMode.AUTO,
            showTaskViewInTaskbar = prefs[Keys.SHOW_TASK_VIEW_IN_TASKBAR] ?: true,
            showFileExplorerInTaskbar = prefs[Keys.SHOW_FILE_EXPLORER_IN_TASKBAR] ?: true,
            showPinnedAppsInTaskbar = prefs[Keys.SHOW_PINNED_APPS_IN_TASKBAR] ?: true,
            showHiddenTrayInTaskbar = prefs[Keys.SHOW_HIDDEN_TRAY_IN_TASKBAR] ?: true,
            showTrayNetwork = prefs[Keys.SHOW_TRAY_NETWORK] ?: true,
            showTrayVolume = prefs[Keys.SHOW_TRAY_VOLUME] ?: true,
            showTrayBattery = prefs[Keys.SHOW_TRAY_BATTERY] ?: true,
            showTrayBatteryPercent = prefs[Keys.SHOW_TRAY_BATTERY_PERCENT] ?: true,
            showTrayClock = prefs[Keys.SHOW_TRAY_CLOCK] ?: true,
            showTrayDate = prefs[Keys.SHOW_TRAY_DATE] ?: true,
            showTrayNotificationDot = prefs[Keys.SHOW_TRAY_NOTIFICATION_DOT] ?: true,
            showDesktopButtonInTaskbar = prefs[Keys.SHOW_DESKTOP_BUTTON_IN_TASKBAR] ?: true,
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: true,
            showSecondsInClock = prefs[Keys.SHOW_SECONDS_CLOCK] ?: false,
            hideSystemStatusBar = prefs[Keys.HIDE_SYSTEM_STATUS_BAR] ?: false,
            hideSystemNavBar = prefs[Keys.HIDE_SYSTEM_NAV_BAR] ?: false,
            userName = prefs[Keys.USER_NAME]?.takeIf { it.isNotBlank() } ?: "Administrator",
            userAvatarUri = prefs[Keys.USER_AVATAR_URI]?.takeIf { it.isNotBlank() },
            pinnedStartPackages = decodeList(prefs[Keys.PINNED_START_PACKAGES]),
            pinnedTaskbarPackages = decodeList(prefs[Keys.PINNED_TASKBAR_PACKAGES]),
            desktopAppPackages = decodeList(prefs[Keys.DESKTOP_APP_PACKAGES]),
            recentAppPackages = decodeList(prefs[Keys.RECENT_APP_PACKAGES]),
            hiddenDefaultShortcuts = prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] ?: emptySet(),
            sortAlphabetically = prefs[Keys.SORT_ALPHABETICALLY] ?: false,
            safeHomeGuardEnabled = prefs[Keys.SAFE_HOME_GUARD] ?: true,
            githubRepoSlug = prefs[Keys.GITHUB_REPO_SLUG] ?: "",
            autoCheckUpdates = prefs[Keys.AUTO_CHECK_UPDATES] ?: true,
            desktopShortcutOrder = decodeList(prefs[Keys.DESKTOP_SHORTCUT_ORDER]),
            desktopWidgets = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS]),
            nightLightEnabled = prefs[Keys.NIGHT_LIGHT_ENABLED] ?: false,
            nightLightWarmth = (prefs[Keys.NIGHT_LIGHT_WARMTH] ?: 0.35f).coerceIn(0.10f, 0.75f),
            displayOrientation = prefs[Keys.DISPLAY_ORIENTATION]?.let { name ->
                DisplayOrientationMode.entries.firstOrNull { it.name == name }
            } ?: DisplayOrientationMode.AUTO,
            desktopGridColumns = (prefs[Keys.DESKTOP_GRID_COLUMNS] ?: 0).let {
                if (it == 0) 0 else it.coerceIn(3, 8)
            },
            desktopGridRows = (prefs[Keys.DESKTOP_GRID_ROWS] ?: 0).let {
                if (it == 0) 0 else it.coerceIn(3, 8)
            },
            desktopScale = (prefs[Keys.DESKTOP_SCALE] ?: 1.0f).coerceIn(0.75f, 1.40f),
            desktopPages = decodePages(prefs[Keys.DESKTOP_PAGES]),
            activeDesktopPage = (prefs[Keys.ACTIVE_DESKTOP_PAGE] ?: 0)
                .coerceIn(0, (decodePages(prefs[Keys.DESKTOP_PAGES]).size - 1).coerceAtLeast(0)),
            desktopShortcutPages = decodeShortcutPages(prefs[Keys.DESKTOP_SHORTCUT_PAGES]),
            desktopShortcutPositions = decodeShortcutPositions(prefs[Keys.DESKTOP_SHORTCUT_POSITIONS]),
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            updateAlertsEnabled = prefs[Keys.UPDATE_ALERTS_ENABLED] ?: true,
            focusHideNotificationDot = prefs[Keys.FOCUS_HIDE_NOTIFICATION_DOT] ?: true,
            nearbySharingMode = prefs[Keys.NEARBY_SHARING_MODE]?.let { name ->
                NearbySharingMode.entries.firstOrNull { it.name == name }
            } ?: NearbySharingMode.MY_DEVICES
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.launcherDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setWallpaper(option: WallpaperOption, customUri: String? = null) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_OPTION] = option.name
            if (customUri != null) {
                prefs[Keys.CUSTOM_WALLPAPER_URI] = customUri
            }
            if (option == WallpaperOption.BLOOM_LIGHT) {
                prefs[Keys.IS_DARK_THEME] = false
            } else if (option == WallpaperOption.BLOOM_DARK) {
                prefs[Keys.IS_DARK_THEME] = true
            }
        }
    }

    suspend fun setDesktopIconSize(size: DesktopIconSize) {
        context.launcherDataStore.edit { it[Keys.DESKTOP_ICON_SIZE] = size.name }
    }

    suspend fun setDesktopGridColumns(columns: Int) {
        context.launcherDataStore.edit {
            it[Keys.DESKTOP_GRID_COLUMNS] = if (columns <= 0) 0 else columns.coerceIn(3, 8)
        }
    }

    suspend fun setDesktopGridRows(rows: Int) {
        context.launcherDataStore.edit {
            it[Keys.DESKTOP_GRID_ROWS] = if (rows <= 0) 0 else rows.coerceIn(3, 8)
        }
    }

    suspend fun setDesktopScale(scale: Float) {
        context.launcherDataStore.edit {
            it[Keys.DESKTOP_SCALE] = scale.coerceIn(0.75f, 1.40f)
        }
    }

    suspend fun resetDesktopLayoutDefaults() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_ICON_SIZE] = DesktopIconSize.MEDIUM.name
            prefs[Keys.DESKTOP_GRID_COLUMNS] = 0
            prefs[Keys.DESKTOP_GRID_ROWS] = 0
            prefs[Keys.DESKTOP_SCALE] = 1.0f
            prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] = emptySet()
            prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
        }
    }

    suspend fun resetDesktopPages() {
        context.launcherDataStore.edit { prefs ->
            prefs.remove(Keys.DESKTOP_PAGES)
            prefs[Keys.ACTIVE_DESKTOP_PAGE] = 0
            prefs.remove(Keys.DESKTOP_SHORTCUT_PAGES)
            prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setUpdateAlertsEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.UPDATE_ALERTS_ENABLED] = enabled }
    }

    suspend fun setFocusHideNotificationDot(hide: Boolean) {
        context.launcherDataStore.edit { it[Keys.FOCUS_HIDE_NOTIFICATION_DOT] = hide }
    }

    suspend fun setNearbySharingMode(mode: NearbySharingMode) {
        context.launcherDataStore.edit { it[Keys.NEARBY_SHARING_MODE] = mode.name }
    }

    suspend fun setActiveDesktopPage(index: Int) {
        context.launcherDataStore.edit { prefs ->
            val pages = decodePages(prefs[Keys.DESKTOP_PAGES])
            prefs[Keys.ACTIVE_DESKTOP_PAGE] = index.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
        }
    }

    suspend fun addDesktopPage(title: String? = null): Int {
        var createdIndex = 0
        context.launcherDataStore.edit { prefs ->
            val current = decodePages(prefs[Keys.DESKTOP_PAGES]).toMutableList()
            if (current.size >= 8) {
                createdIndex = current.lastIndex
                prefs[Keys.ACTIVE_DESKTOP_PAGE] = createdIndex
                return@edit
            }
            val nextNumber = current.size + 1
            val cleanTitle = title?.trim()?.takeIf { it.isNotEmpty() } ?: "Desktop $nextNumber"
            val newId = "desktop_${System.currentTimeMillis()}_$nextNumber"
            current.add(DesktopPage(id = newId, title = cleanTitle))
            createdIndex = current.lastIndex
            prefs[Keys.DESKTOP_PAGES] = encodePages(current)
            prefs[Keys.ACTIVE_DESKTOP_PAGE] = createdIndex
        }
        return createdIndex
    }

    suspend fun renameDesktopPage(index: Int, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            val current = decodePages(prefs[Keys.DESKTOP_PAGES]).toMutableList()
            if (index !in current.indices) return@edit
            current[index] = current[index].copy(title = trimmed)
            prefs[Keys.DESKTOP_PAGES] = encodePages(current)
        }
    }

    suspend fun removeDesktopPage(index: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = decodePages(prefs[Keys.DESKTOP_PAGES]).toMutableList()
            if (current.size <= 1 || index !in current.indices) return@edit
            current.removeAt(index)
            prefs[Keys.DESKTOP_PAGES] = encodePages(current)

            // Migrate shortcuts from removed page to Desktop 1 (index 0) and shift later pages down
            val rawShortcutPages = decodeShortcutPages(prefs[Keys.DESKTOP_SHORTCUT_PAGES])
            val migratedIds = rawShortcutPages.filterValues { it == index }.keys
            val shortcutPages = rawShortcutPages
                .mapValues { (_, page) ->
                    when {
                        page == index -> 0
                        page > index -> (page - 1).coerceAtLeast(0)
                        else -> page
                    }
                }
            prefs[Keys.DESKTOP_SHORTCUT_PAGES] = encodeShortcutPages(shortcutPages)

            // Drop saved grid cells for migrated shortcuts so they don't overlap existing Desktop 1 icons
            if (migratedIds.isNotEmpty()) {
                val positions = decodeShortcutPositions(prefs[Keys.DESKTOP_SHORTCUT_POSITIONS]).toMutableMap()
                migratedIds.forEach { positions.remove(it) }
                if (positions.isEmpty()) prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
                else prefs[Keys.DESKTOP_SHORTCUT_POSITIONS] = encodeShortcutPositions(positions)
            }

            // Migrate widgets from removed page to Desktop 1 (index 0) and shift later pages down
            val updatedWidgets = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS]).map { widget ->
                when {
                    widget.pageIndex == index -> widget.copy(pageIndex = 0)
                    widget.pageIndex > index -> widget.copy(pageIndex = (widget.pageIndex - 1).coerceAtLeast(0))
                    else -> widget
                }
            }
            prefs[Keys.DESKTOP_WIDGETS] = encodeWidgets(updatedWidgets)

            val prevActive = prefs[Keys.ACTIVE_DESKTOP_PAGE] ?: 0
            val nextActive = when {
                prevActive == index -> (index - 1).coerceAtLeast(0)
                prevActive > index -> (prevActive - 1).coerceAtLeast(0)
                else -> prevActive
            }.coerceIn(0, (current.size - 1).coerceAtLeast(0))
            prefs[Keys.ACTIVE_DESKTOP_PAGE] = nextActive
        }
    }

    suspend fun moveShortcutToPage(shortcutId: String, targetPageIndex: Int) {
        context.launcherDataStore.edit { prefs ->
            val pages = decodePages(prefs[Keys.DESKTOP_PAGES])
            val clamped = targetPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            val map = decodeShortcutPages(prefs[Keys.DESKTOP_SHORTCUT_PAGES]).toMutableMap()
            if (clamped == 0) {
                map.remove(shortcutId)
            } else {
                map[shortcutId] = clamped
            }
            prefs[Keys.DESKTOP_SHORTCUT_PAGES] = encodeShortcutPages(map)

            // Clear old grid cell so the shortcut auto-places into the first free slot on target page
            val positions = decodeShortcutPositions(prefs[Keys.DESKTOP_SHORTCUT_POSITIONS]).toMutableMap()
            if (positions.remove(shortcutId) != null) {
                if (positions.isEmpty()) prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
                else prefs[Keys.DESKTOP_SHORTCUT_POSITIONS] = encodeShortcutPositions(positions)
            }
        }
    }

    suspend fun updateShortcutGridPositions(
        updates: Map<String, DesktopGridCell>,
        disableAlphabeticalSort: Boolean = true
    ) {
        if (updates.isEmpty()) return
        context.launcherDataStore.edit { prefs ->
            val positions = decodeShortcutPositions(prefs[Keys.DESKTOP_SHORTCUT_POSITIONS]).toMutableMap()
            updates.forEach { (id, cell) ->
                positions[id] = DesktopGridCell(
                    col = cell.col.coerceAtLeast(0),
                    row = cell.row.coerceAtLeast(0)
                )
            }
            prefs[Keys.DESKTOP_SHORTCUT_POSITIONS] = encodeShortcutPositions(positions)
            if (disableAlphabeticalSort) {
                prefs[Keys.SORT_ALPHABETICALLY] = false
            }
        }
    }

    suspend fun clearShortcutGridPositions() {
        context.launcherDataStore.edit { prefs ->
            prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
        }
    }

    suspend fun moveWidgetToPage(appWidgetId: Int, targetPageIndex: Int) {
        context.launcherDataStore.edit { prefs ->
            val pages = decodePages(prefs[Keys.DESKTOP_PAGES])
            val clamped = targetPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            val updated = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS]).map { widget ->
                if (widget.appWidgetId == appWidgetId) widget.copy(pageIndex = clamped) else widget
            }
            prefs[Keys.DESKTOP_WIDGETS] = encodeWidgets(updated)
        }
    }

    suspend fun setTaskbarAlignment(alignment: TaskbarAlignment) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_ALIGNMENT] = alignment.name }
    }

    suspend fun setTaskbarHeightDp(heightDp: Int) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_HEIGHT_DP] = heightDp.coerceIn(44, 72) }
    }

    suspend fun setTaskbarStyle(style: TaskbarStyle) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_STYLE] = style.name }
    }

    suspend fun setTaskbarIconSize(iconSize: TaskbarIconSize) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_ICON_SIZE] = iconSize.name }
    }

    suspend fun setTaskbarOpacity(opacity: Float) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_OPACITY] = opacity.coerceIn(0.45f, 1.0f) }
    }

    suspend fun setTaskbarShowDivider(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_SHOW_DIVIDER] = show }
    }

    suspend fun setTaskbarShowActiveIndicator(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_SHOW_ACTIVE_INDICATOR] = show }
    }

    suspend fun setTaskbarSearchMode(mode: TaskbarSearchMode) {
        context.launcherDataStore.edit { it[Keys.TASKBAR_SEARCH_MODE] = mode.name }
    }

    suspend fun setShowTaskViewInTaskbar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TASK_VIEW_IN_TASKBAR] = show }
    }

    suspend fun setShowFileExplorerInTaskbar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_FILE_EXPLORER_IN_TASKBAR] = show }
    }

    suspend fun setShowPinnedAppsInTaskbar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_PINNED_APPS_IN_TASKBAR] = show }
    }

    suspend fun setShowHiddenTrayInTaskbar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_HIDDEN_TRAY_IN_TASKBAR] = show }
    }

    suspend fun setShowTrayNetwork(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_NETWORK] = show }
    }

    suspend fun setShowTrayVolume(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_VOLUME] = show }
    }

    suspend fun setShowTrayBattery(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_BATTERY] = show }
    }

    suspend fun setShowTrayBatteryPercent(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_BATTERY_PERCENT] = show }
    }

    suspend fun setShowTrayClock(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_CLOCK] = show }
    }

    suspend fun setShowTrayDate(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_DATE] = show }
    }

    suspend fun setShowTrayNotificationDot(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_TRAY_NOTIFICATION_DOT] = show }
    }

    suspend fun setShowDesktopButtonInTaskbar(show: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_DESKTOP_BUTTON_IN_TASKBAR] = show }
    }

    suspend fun resetTaskbarSettingsToDefault() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.TASKBAR_ALIGNMENT] = TaskbarAlignment.CENTER.name
            prefs[Keys.TASKBAR_HEIGHT_DP] = 54
            prefs[Keys.TASKBAR_STYLE] = TaskbarStyle.DOCKED.name
            prefs[Keys.TASKBAR_ICON_SIZE] = TaskbarIconSize.MEDIUM.name
            prefs[Keys.TASKBAR_OPACITY] = 0.90f
            prefs[Keys.TASKBAR_SHOW_DIVIDER] = true
            prefs[Keys.TASKBAR_SHOW_ACTIVE_INDICATOR] = true
            prefs[Keys.TASKBAR_SEARCH_MODE] = TaskbarSearchMode.AUTO.name
            prefs[Keys.SHOW_TASK_VIEW_IN_TASKBAR] = true
            prefs[Keys.SHOW_FILE_EXPLORER_IN_TASKBAR] = true
            prefs[Keys.SHOW_PINNED_APPS_IN_TASKBAR] = true
            prefs[Keys.SHOW_HIDDEN_TRAY_IN_TASKBAR] = true
            prefs[Keys.SHOW_TRAY_NETWORK] = true
            prefs[Keys.SHOW_TRAY_VOLUME] = true
            prefs[Keys.SHOW_TRAY_BATTERY] = true
            prefs[Keys.SHOW_TRAY_BATTERY_PERCENT] = true
            prefs[Keys.SHOW_TRAY_CLOCK] = true
            prefs[Keys.SHOW_TRAY_DATE] = true
            prefs[Keys.SHOW_TRAY_NOTIFICATION_DOT] = true
            prefs[Keys.SHOW_DESKTOP_BUTTON_IN_TASKBAR] = true
        }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.launcherDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24h }
    }

    suspend fun setShowSecondsInClock(showSeconds: Boolean) {
        context.launcherDataStore.edit { it[Keys.SHOW_SECONDS_CLOCK] = showSeconds }
    }

    suspend fun setHideSystemStatusBar(hide: Boolean) {
        context.launcherDataStore.edit { it[Keys.HIDE_SYSTEM_STATUS_BAR] = hide }
    }

    suspend fun setHideSystemNavBar(hide: Boolean) {
        context.launcherDataStore.edit { it[Keys.HIDE_SYSTEM_NAV_BAR] = hide }
    }

    suspend fun setNightLightEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.NIGHT_LIGHT_ENABLED] = enabled }
    }

    suspend fun setNightLightWarmth(warmth: Float) {
        context.launcherDataStore.edit {
            it[Keys.NIGHT_LIGHT_WARMTH] = warmth.coerceIn(0.10f, 0.75f)
        }
    }

    suspend fun setDisplayOrientation(mode: DisplayOrientationMode) {
        context.launcherDataStore.edit { it[Keys.DISPLAY_ORIENTATION] = mode.name }
    }

    suspend fun setUserName(name: String) {
        context.launcherDataStore.edit {
            it[Keys.USER_NAME] = name.trim().ifEmpty { "Administrator" }
        }
    }

    suspend fun setUserAvatarUri(uri: String?) {
        context.launcherDataStore.edit {
            if (uri.isNullOrBlank()) {
                it.remove(Keys.USER_AVATAR_URI)
            } else {
                it[Keys.USER_AVATAR_URI] = uri
            }
        }
    }

    suspend fun setSortAlphabetically(sort: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SORT_ALPHABETICALLY] = sort
            if (sort) {
                prefs.remove(Keys.DESKTOP_SHORTCUT_POSITIONS)
            }
        }
    }

    suspend fun setSafeHomeGuard(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.SAFE_HOME_GUARD] = enabled }
    }

    suspend fun setGitHubRepoSlug(slug: String) {
        context.launcherDataStore.edit { it[Keys.GITHUB_REPO_SLUG] = slug }
    }

    suspend fun setAutoCheckUpdates(enabled: Boolean) {
        context.launcherDataStore.edit { it[Keys.AUTO_CHECK_UPDATES] = enabled }
    }

    val pendingUpdateCleanupFlow: Flow<String?> = context.launcherDataStore.data.map { prefs ->
        prefs[Keys.PENDING_UPDATE_CLEANUP_PATH]
    }

    suspend fun setPendingUpdateCleanupPath(path: String?) {
        context.launcherDataStore.edit { prefs ->
            if (path.isNullOrBlank()) prefs.remove(Keys.PENDING_UPDATE_CLEANUP_PATH)
            else prefs[Keys.PENDING_UPDATE_CLEANUP_PATH] = path
        }
    }

    suspend fun togglePinToStart(packageName: String, fallbackSeed: List<String>) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_START_PACKAGES]).ifEmpty { fallbackSeed }.toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                current.add(0, packageName)
            }
            prefs[Keys.PINNED_START_PACKAGES] = encodeList(current)
        }
    }

    suspend fun togglePinToTaskbar(packageName: String, fallbackSeed: List<String>) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.PINNED_TASKBAR_PACKAGES]).ifEmpty { fallbackSeed }.toMutableList()
            if (current.contains(packageName)) {
                current.remove(packageName)
            } else {
                if (current.size >= 6) current.removeAt(current.lastIndex)
                current.add(packageName)
            }
            prefs[Keys.PINNED_TASKBAR_PACKAGES] = encodeList(current)
        }
    }

    suspend fun toggleDesktopApp(packageName: String, targetPageIndex: Int = 0) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.DESKTOP_APP_PACKAGES]).toMutableList()
            val shortcutPages = decodeShortcutPages(prefs[Keys.DESKTOP_SHORTCUT_PAGES]).toMutableMap()
            val shortcutId = "app_$packageName"
            if (current.contains(packageName)) {
                current.remove(packageName)
                shortcutPages.remove(shortcutId)
            } else {
                current.add(packageName)
                val pages = decodePages(prefs[Keys.DESKTOP_PAGES])
                val clamped = targetPageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                if (clamped > 0) {
                    shortcutPages[shortcutId] = clamped
                } else {
                    shortcutPages.remove(shortcutId)
                }
            }
            prefs[Keys.DESKTOP_APP_PACKAGES] = encodeList(current)
            prefs[Keys.DESKTOP_SHORTCUT_PAGES] = encodeShortcutPages(shortcutPages)
        }
    }

    suspend fun hideDefaultShortcut(shortcutId: String) {
        context.launcherDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] ?: emptySet()).toMutableSet()
            current.add(shortcutId)
            prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] = current
        }
    }

    suspend fun setDefaultShortcutVisible(shortcutId: String, visible: Boolean) {
        context.launcherDataStore.edit { prefs ->
            val current = (prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] ?: emptySet()).toMutableSet()
            if (visible) current.remove(shortcutId) else current.add(shortcutId)
            prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] = current
        }
    }

    suspend fun restoreDefaultShortcuts() {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_DEFAULT_SHORTCUTS] = emptySet()
        }
    }

    suspend fun recordRecentApp(packageName: String) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeList(prefs[Keys.RECENT_APP_PACKAGES]).toMutableList()
            current.remove(packageName)
            current.add(0, packageName)
            prefs[Keys.RECENT_APP_PACKAGES] = encodeList(current.take(8))
        }
    }

    suspend fun setDesktopShortcutOrder(order: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DESKTOP_SHORTCUT_ORDER] = encodeList(order)
        }
    }

    suspend fun addDesktopWidget(widget: DesktopWidget) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS])
                .filterNot { it.appWidgetId == widget.appWidgetId }
            prefs[Keys.DESKTOP_WIDGETS] = encodeWidgets(current + widget)
        }
    }

    suspend fun updateDesktopWidgetBounds(
        appWidgetId: Int,
        xDp: Float,
        yDp: Float,
        widthDp: Float,
        heightDp: Float
    ) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS])
            val updated = current.map { widget ->
                if (widget.appWidgetId == appWidgetId) {
                    widget.copy(
                        xDp = xDp,
                        yDp = yDp,
                        widthDp = widthDp,
                        heightDp = heightDp
                    )
                } else {
                    widget
                }
            }
            prefs[Keys.DESKTOP_WIDGETS] = encodeWidgets(updated)
        }
    }

    suspend fun removeDesktopWidget(appWidgetId: Int) {
        context.launcherDataStore.edit { prefs ->
            val current = decodeWidgets(prefs[Keys.DESKTOP_WIDGETS])
                .filterNot { it.appWidgetId == appWidgetId }
            prefs[Keys.DESKTOP_WIDGETS] = encodeWidgets(current)
        }
    }

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split("|").filter { it.isNotBlank() }
    }

    private fun encodeList(items: List<String>): String =
        items.distinct().joinToString("|")

    private fun decodeWidgets(raw: String?): List<DesktopWidget> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optInt("id", -1)
                    if (id < 0) continue
                    add(
                        DesktopWidget(
                            appWidgetId = id,
                            providerPackage = obj.optString("pkg", ""),
                            providerClass = obj.optString("cls", ""),
                            label = obj.optString("label", "Widget"),
                            xDp = obj.optDouble("x", 24.0).toFloat(),
                            yDp = obj.optDouble("y", 24.0).toFloat(),
                            widthDp = obj.optDouble("w", 240.0).toFloat(),
                            heightDp = obj.optDouble("h", 150.0).toFloat(),
                            minWidthDp = obj.optInt("minW", 96),
                            minHeightDp = obj.optInt("minH", 72),
                            pageIndex = obj.optInt("page", 0).coerceAtLeast(0)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeWidgets(widgets: List<DesktopWidget>): String {
        val arr = JSONArray()
        widgets.forEach { w ->
            val obj = JSONObject().apply {
                put("id", w.appWidgetId)
                put("pkg", w.providerPackage)
                put("cls", w.providerClass)
                put("label", w.label)
                put("x", w.xDp.toDouble())
                put("y", w.yDp.toDouble())
                put("w", w.widthDp.toDouble())
                put("h", w.heightDp.toDouble())
                put("minW", w.minWidthDp)
                put("minH", w.minHeightDp)
                put("page", w.pageIndex)
            }
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun decodePages(raw: String?): List<DesktopPage> {
        val defaultPages = listOf(DesktopPage(id = "desktop_1", title = "Desktop 1"))
        if (raw.isNullOrBlank()) return defaultPages
        return runCatching {
            val arr = JSONArray(raw)
            val parsed = buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id", "").ifBlank { "desktop_${i + 1}" }
                    val title = obj.optString("title", "").ifBlank { "Desktop ${i + 1}" }
                    add(DesktopPage(id = id, title = title))
                }
            }
            parsed.ifEmpty { defaultPages }
        }.getOrDefault(defaultPages)
    }

    private fun encodePages(pages: List<DesktopPage>): String {
        val arr = JSONArray()
        pages.forEach { page ->
            arr.put(
                JSONObject().apply {
                    put("id", page.id)
                    put("title", page.title)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeShortcutPages(raw: String?): Map<String, Int> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val page = obj.optInt(key, 0)
                    if (page > 0) put(key, page)
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeShortcutPages(map: Map<String, Int>): String {
        if (map.isEmpty()) return ""
        val obj = JSONObject()
        map.forEach { (id, page) ->
            if (page > 0) obj.put(id, page)
        }
        return obj.toString()
    }

    private fun decodeShortcutPositions(raw: String?): Map<String, DesktopGridCell> {
        if (raw.isNullOrBlank()) return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val pair = obj.optString(key, "").split(",")
                    if (pair.size == 2) {
                        val col = pair[0].toIntOrNull()
                        val row = pair[1].toIntOrNull()
                        if (col != null && row != null && col >= 0 && row >= 0) {
                            put(key, DesktopGridCell(col = col, row = row))
                        }
                    }
                }
            }
        }.getOrDefault(emptyMap())
    }

    private fun encodeShortcutPositions(map: Map<String, DesktopGridCell>): String {
        if (map.isEmpty()) return ""
        val obj = JSONObject()
        map.forEach { (id, cell) ->
            if (cell.col >= 0 && cell.row >= 0) {
                obj.put(id, "${cell.col},${cell.row}")
            }
        }
        return obj.toString()
    }
}
