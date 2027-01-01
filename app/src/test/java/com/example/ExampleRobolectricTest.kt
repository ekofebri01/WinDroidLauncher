package com.example

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.test.core.app.ApplicationProvider
import com.example.data.GitHubUpdateRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.DesktopIconSize
import com.example.model.DesktopWidget
import com.example.model.DisplayOrientationMode
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Win11 Launcher", appName)
    }

    private fun passBootAndLogin() {
        composeRule.waitForIdle()
        ShadowLooper.idleMainLooper(2_200L, TimeUnit.MILLISECONDS)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_sign_in_button"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("win11_sign_in_button").performClick()
        ShadowLooper.idleMainLooper(600L, TimeUnit.MILLISECONDS)
        composeRule.waitUntil(timeoutMillis = 4_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_login_screen"))
                .fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_taskbar"))
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
    }

    @Test
    fun `taskbar and desktop shortcuts render and open floating resizable file explorer`() {
        passBootAndLogin()
        composeRule.onNodeWithTag("win11_taskbar").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_system_tray").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_wifi_indicator", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tray_battery_status", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").assertIsDisplayed()
        composeRule.onNodeWithTag("taskbar_file_explorer_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_clock_date_button").assertIsDisplayed()

        // Verify system tray is positioned on the right side of the taskbar
        val taskbarBounds = composeRule.onNodeWithTag("win11_taskbar").getBoundsInRoot()
        val trayBounds = composeRule.onNodeWithTag("win11_system_tray").getBoundsInRoot()
        assertTrue(
            "Expected system tray to sit on the right side of the taskbar",
            trayBounds.left > taskbarBounds.left && trayBounds.right <= taskbarBounds.right
        )

        // Open Start Menu -> verify Search bar, Pinned apps, Recommended files & Retract
        composeRule.onNodeWithTag("taskbar_start_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_start_menu").assertIsDisplayed()
        composeRule.onNodeWithTag("start_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("start_pinned_apps_area").assertIsDisplayed()
        composeRule.onNodeWithTag("start_recommended_files_area").assertIsDisplayed()
        composeRule.onNodeWithText("Pinned").assertIsDisplayed()
        composeRule.onNodeWithText("Recommended").assertIsDisplayed()
        composeRule.onNodeWithText("Welcome to Win11.txt").assertIsDisplayed()

        // Search inside Start Menu for a recommended file
        composeRule.onNodeWithTag("start_search_input").performTextInput("Welcome")
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Welcome to Win11.txt").assertIsDisplayed()

        // Retract Start Menu via Start button toggle
        composeRule.onNodeWithTag("taskbar_start_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_start_menu").assertDoesNotExist()

        // Open Quick Settings from System Tray
        composeRule.onNodeWithTag("tray_quick_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_quick_settings").assertIsDisplayed()

        // Open Calendar Flyout from Clock & Date
        composeRule.onNodeWithTag("tray_clock_date_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_calendar_flyout").assertIsDisplayed()

        // Open File Explorer directly from Taskbar as a floating window
        composeRule.onNodeWithTag("taskbar_file_explorer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_FILE_EXPLORER").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_file_explorer").assertIsDisplayed()
        composeRule.onNodeWithText("Quick access").assertIsDisplayed()

        // Verify all three top-right caption buttons (Minimize, Cascade/Maximize, Close) are displayed
        composeRule.onNodeWithTag("window_minimize_FILE_EXPLORER").assertIsDisplayed()
        composeRule.onNodeWithTag("window_maximize_FILE_EXPLORER").assertIsDisplayed()
        composeRule.onNodeWithTag("window_close_FILE_EXPLORER").assertIsDisplayed()
        composeRule.onNodeWithTag("window_resize_br_FILE_EXPLORER").assertIsDisplayed()

        // Verify floating window is smaller than root desktop and can be resized
        val initialBounds = composeRule.onNodeWithTag("window_FILE_EXPLORER").getBoundsInRoot()
        composeRule.onNodeWithTag("window_resize_br_FILE_EXPLORER").performTouchInput {
            swipe(
                start = center,
                end = Offset(center.x - 40f, center.y - 40f),
                durationMillis = 150
            )
        }
        composeRule.waitForIdle()
        val resizedBounds = composeRule.onNodeWithTag("window_FILE_EXPLORER").getBoundsInRoot()
        assertTrue(
            "Expected window size to shrink after dragging resize handle",
            resizedBounds.right < initialBounds.right || resizedBounds.bottom < initialBounds.bottom
        )

        // Verify dragging the title bar moves the floating window
        composeRule.onNodeWithTag("window_title_bar_FILE_EXPLORER").performTouchInput {
            swipe(
                start = Offset(centerLeft.x + 40f, center.y),
                end = Offset(centerLeft.x + 80f, center.y + 30f),
                durationMillis = 150
            )
        }
        composeRule.waitForIdle()
        val movedBounds = composeRule.onNodeWithTag("window_FILE_EXPLORER").getBoundsInRoot()
        assertTrue(
            "Expected window position to change after dragging title bar",
            movedBounds.left != resizedBounds.left || movedBounds.top != resizedBounds.top
        )

        // Toggle Maximize and then Cascade / Restore back
        composeRule.onNodeWithTag("window_maximize_FILE_EXPLORER").performClick()
        composeRule.waitForIdle()
        val maximizedBounds = composeRule.onNodeWithTag("window_FILE_EXPLORER").getBoundsInRoot()
        assertTrue(
            "Expected maximized window to expand wider than floating size",
            (maximizedBounds.right - maximizedBounds.left) > (movedBounds.right - movedBounds.left)
        )

        composeRule.onNodeWithTag("window_maximize_FILE_EXPLORER").performClick()
        composeRule.waitForIdle()
        val restoredBounds = composeRule.onNodeWithTag("window_FILE_EXPLORER").getBoundsInRoot()
        assertTrue(
            "Expected cascade/restore to shrink window back to floating size",
            (restoredBounds.right - restoredBounds.left) < (maximizedBounds.right - maximizedBounds.left)
        )

        // Open a new tab inside File Explorer
        composeRule.onNodeWithTag("explorer_new_tab_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("explorer_tab_1").assertIsDisplayed()

        // Navigate File Explorer to This PC via desktop shortcut
        composeRule.onNodeWithTag("window_minimize_FILE_EXPLORER").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_file_explorer").assertIsDisplayed()
        composeRule.onNodeWithText("Devices and drives").assertIsDisplayed()

        // Close window via top-right close button
        composeRule.onNodeWithTag("window_close_FILE_EXPLORER").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_FILE_EXPLORER").assertDoesNotExist()
    }

    private fun openSettingsCategory(tag: String) {
        val hasDrawerButton = composeRule
            .onAllNodes(androidx.compose.ui.test.hasTestTag("settings_drawer_button"))
            .fetchSemanticsNodes().isNotEmpty()
        if (hasDrawerButton) {
            composeRule.onNodeWithTag("settings_drawer_button").performClick()
            composeRule.waitForIdle()
        }
        composeRule.onNodeWithTag(tag).performScrollTo().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `windows 11 settings hero rename, safe home dialog, and github update work cleanly`() {
        passBootAndLogin()

        // Open Settings window from desktop shortcut (opens Personalization), switch to System & verify Hero Card
        composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_SETTINGS_PERSONALIZE").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_settings_window").assertIsDisplayed()

        openSettingsCategory("settings_tab_SYSTEM")
        composeRule.onNodeWithTag("settings_system_hero_card").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_hero_avatar_button").assertIsDisplayed()

        // Inline Rename on System Hero Card
        composeRule.onNodeWithTag("settings_hero_rename_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_hero_rename_input").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_hero_rename_save").performClick()
        composeRule.waitForIdle()

        // Navigate to Apps -> Default home launcher subpage -> open Safe Home Chooser Dialog
        openSettingsCategory("settings_tab_APPS")
        composeRule.onNodeWithTag("settings_row_apps_home").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("apps_home_status_card").assertIsDisplayed()
        composeRule.onNodeWithTag("apps_home_choose_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("safe_home_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("safe_home_confirm_button").assertIsDisplayed()
        composeRule.onNodeWithTag("safe_home_preview_button").assertIsDisplayed()

        // Stay in safe preview mode to dismiss
        composeRule.onNodeWithTag("safe_home_preview_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("safe_home_dialog").assertDoesNotExist()

        // Navigate to Windows Update tab & verify GitHub update rows
        openSettingsCategory("settings_tab_WINDOWS_UPDATE")
        composeRule.onNodeWithTag("settings_row_upd_check").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_row_upd_repo").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `widget button is removed from taskbar and taskbar personalization updates height and components`() {
        passBootAndLogin()

        // Widget button is removed from taskbar
        composeRule.onNodeWithTag("taskbar_widgets_button").assertDoesNotExist()
        composeRule.onNodeWithTag("taskbar_task_view_button").assertIsDisplayed()

        val initialBarBounds = composeRule.onNodeWithTag("win11_taskbar").getBoundsInRoot()
        val initialBarHeight = initialBarBounds.bottom - initialBarBounds.top

        // Open Settings (Personalization) -> open Taskbar Settings window
        composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_row_pers_taskbar").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()

        // Change height preset to Tall (64 dp)
        composeRule.onNodeWithTag("selector_height_preset_64").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            val bounds = composeRule.onNodeWithTag("win11_taskbar").getBoundsInRoot()
            (bounds.bottom - bounds.top) > initialBarHeight
        }

        // Toggle Task View component visibility off
        composeRule.onNodeWithTag("selector_toggle_task_view").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("taskbar_task_view_button"))
                .fetchSemanticsNodes().isEmpty()
        }

        // Toggle Network indicator off
        composeRule.onNodeWithTag("selector_toggle_network").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(
                androidx.compose.ui.test.hasTestTag("tray_wifi_indicator"),
                useUnmergedTree = true
            ).fetchSemanticsNodes().isEmpty()
        }

        // Reset taskbar defaults restores components
        composeRule.onNodeWithTag("selector_reset_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("taskbar_task_view_button"))
                .fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodes(
                    androidx.compose.ui.test.hasTestTag("tray_wifi_indicator"),
                    useUnmergedTree = true
                ).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun `downloaded update apk file is deleted after cleanup`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val dummyApk = File(updatesDir, "win11_update_v2.0.0.apk").apply {
            writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 1, 2, 3))
        }
        assertTrue(dummyApk.exists())

        val cleaned = GitHubUpdateRepository().cleanupUpdateFiles(context, dummyApk.absolutePath)
        assertTrue(cleaned)
        assertFalse(dummyApk.exists())
    }

    @Test
    fun `floating taskbar and panel settings window lets user toggle navbar and panels independently`() {
        passBootAndLogin()

        // Open Settings (Personalization) -> verify resize handle -> open Taskbar & Panel Settings window
        composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_SETTINGS_PERSONALIZE").assertIsDisplayed()
        composeRule.onNodeWithTag("window_resize_br_SETTINGS_PERSONALIZE").assertIsDisplayed()

        composeRule.onNodeWithTag("settings_row_pers_taskbar").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Verify Taskbar & Panel Settings opens inside a floating Win11WindowFrame
        composeRule.onNodeWithTag("window_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("window_minimize_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("window_maximize_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("window_close_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("window_resize_br_TASKBAR_PANEL_SETTINGS").assertIsDisplayed()
        composeRule.onNodeWithTag("taskbar_panel_settings_content").assertIsDisplayed()

        // Toggle Hide Navbar inside the floating window
        composeRule.onNodeWithTag("selector_toggle_hide_navbar").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("selector_toggle_hide_navbar").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Toggle Task View off and verify taskbar hides Task View
        composeRule.onNodeWithTag("selector_toggle_task_view").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("taskbar_task_view_button"))
                .fetchSemanticsNodes().isEmpty()
        }

        // Toggle Show Desktop off and verify taskbar hides Show Desktop sliver
        composeRule.onNodeWithTag("selector_toggle_show_desktop").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("tray_show_desktop_button"))
                .fetchSemanticsNodes().isEmpty()
        }

        // Reset defaults inside floating window and close via caption Close button
        composeRule.onNodeWithTag("selector_reset_button").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("taskbar_task_view_button"))
                .fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("tray_show_desktop_button"))
                    .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("window_close_TASKBAR_PANEL_SETTINGS").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_TASKBAR_PANEL_SETTINGS").assertDoesNotExist()
    }

    @Test
    fun `windows 11 system tray shows fluent indicators and flyouts`() {
        passBootAndLogin()

        // Verify all Windows 11 System Tray clusters are displayed
        composeRule.onNodeWithTag("tray_hidden_icons_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_wifi_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_sound_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_battery_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_quick_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_wifi_indicator", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tray_volume_indicator", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tray_battery_status", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tray_clock_date_button").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_notification_bell", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("tray_show_desktop_button").assertIsDisplayed()

        // Open Hidden Tray Flyout from chevron (^)
        composeRule.onNodeWithTag("tray_hidden_icons_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_hidden_tray_flyout").assertIsDisplayed()

        // Open standalone Wi-Fi Flyout directly from the separate Wi-Fi taskbar button
        composeRule.onNodeWithTag("tray_wifi_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_wifi_flyout").assertIsDisplayed()
        composeRule.onNodeWithTag("qs_wifi_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_quick_settings").assertDoesNotExist()

        // Open standalone Sound Mixer Flyout directly from the separate Sound taskbar button
        composeRule.onNodeWithTag("tray_sound_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_sound_flyout").assertIsDisplayed()
        composeRule.onNodeWithTag("qs_sound_mixer_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_wifi_flyout").assertDoesNotExist()
        composeRule.onNodeWithTag("win11_quick_settings").assertDoesNotExist()

        // Open standalone Battery Flyout directly from the separate Battery taskbar button
        composeRule.onNodeWithTag("tray_battery_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_battery_flyout").assertIsDisplayed()
        composeRule.onNodeWithTag("battery_flyout_percent").assertIsDisplayed()
        composeRule.onNodeWithTag("battery_flyout_settings_button").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_sound_flyout").assertDoesNotExist()
        composeRule.onNodeWithTag("win11_quick_settings").assertDoesNotExist()

        // Open Quick Settings Flyout from the compact Quick Settings taskbar button
        composeRule.onNodeWithTag("tray_quick_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_quick_settings").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_battery_flyout").assertDoesNotExist()
        composeRule.onNodeWithTag("quick_settings_tray_customize").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_settings_personalize_button").assertIsDisplayed()

        // Open Calendar & Notifications Flyout and test collapsible calendar toggle
        composeRule.onNodeWithTag("tray_clock_date_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_calendar_flyout").assertIsDisplayed()
        composeRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeRule.onNodeWithTag("calendar_collapse_toggle").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `desktop app widget can be added via picker, resized freely, and removed`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()

        // 1. Open Settings (Personalization) -> tap Desktop widgets row
        composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_row_pers_widgets").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("win11_widget_picker_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_picker_search").assertIsDisplayed()

        // Close dialog & Personalize window
        composeRule.onNodeWithContentDescription("Tutup pemilih widget").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("window_close_SETTINGS_PERSONALIZE").performClick()
        composeRule.waitForIdle()

        // 2. Persist a DesktopWidget directly to DataStore and verify it renders on Desktop
        val testWidget = DesktopWidget(
            appWidgetId = 77,
            providerPackage = "com.example.clock",
            providerClass = "ClockWidgetProvider",
            label = "Jam Analog",
            xDp = 120f,
            yDp = 32f,
            widthDp = 220f,
            heightDp = 140f,
            minWidthDp = 96,
            minHeightDp = 72
        )
        runBlocking {
            LauncherPreferencesRepository(context).addDesktopWidget(testWidget)
        }

        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_widget_77"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("desktop_widget_77").assertIsDisplayed()
        composeRule.onNodeWithText("Jam Analog").assertIsDisplayed()

        // 3. Verify corner trigger badge is removed and enter edit mode via long-press
        composeRule.onNodeWithTag("widget_edit_trigger_77").assertDoesNotExist()
        composeRule.onNodeWithTag("desktop_widget_77").performTouchInput { longClick() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("widget_size_label_77").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_br_77").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_right_77").assertIsDisplayed()
        composeRule.onNodeWithTag("widget_resize_bottom_77").assertIsDisplayed()

        // 4. Drag bottom-right resize handle outward to enlarge widget
        val beforeResize = composeRule.onNodeWithTag("desktop_widget_77").getBoundsInRoot()
        composeRule.onNodeWithTag("widget_resize_br_77").performTouchInput {
            swipe(
                start = center,
                end = Offset(center.x + 80f, center.y + 60f),
                durationMillis = 150
            )
        }
        composeRule.waitForIdle()
        val afterResize = composeRule.onNodeWithTag("desktop_widget_77").getBoundsInRoot()
        assertTrue(
            "Expected desktop widget bounds to grow after dragging resize handle",
            (afterResize.right - afterResize.left) > (beforeResize.right - beforeResize.left) ||
                (afterResize.bottom - afterResize.top) > (beforeResize.bottom - beforeResize.top)
        )

        // 5. Remove widget cleanly
        composeRule.onNodeWithTag("widget_remove_77").performClick()
        composeRule.waitUntil(timeoutMillis = 3_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_widget_77"))
                .fetchSemanticsNodes().isEmpty()
        }
    }

    @Test
    fun `system display subpage renders windows 11 controls, night light overlay, and related pages`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        try {
            // Open Settings -> System -> Display
            composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performClick()
            composeRule.waitForIdle()
            openSettingsCategory("settings_tab_SYSTEM")
            composeRule.onNodeWithTag("settings_row_sys_display").performScrollTo().performClick()
            composeRule.waitForIdle()

            // Verify System > Display breadcrumb and core cards
            composeRule.onNodeWithTag("settings_display_subpage").assertIsDisplayed()
            composeRule.onNodeWithTag("display_breadcrumb_system").assertIsDisplayed()
            composeRule.onNodeWithTag("display_breadcrumb_current").assertIsDisplayed()
            composeRule.onNodeWithTag("display_brightness_card").assertIsDisplayed()
            composeRule.onNodeWithTag("display_night_light_card").assertIsDisplayed()
            composeRule.onNodeWithTag("display_hdr_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_scale_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_resolution_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_orientation_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_multiple_card").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_related_advanced").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("display_related_graphics").performScrollTo().assertIsDisplayed()

            // Related support help section must be omitted
            composeRule.onNodeWithText("Related support").assertDoesNotExist()

            // Toggle Night Light on and verify overlay + warmth slider appear
            composeRule.onNodeWithTag("display_night_light_switch").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("night_light_overlay"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("display_night_light_warmth").performScrollTo().assertIsDisplayed()

            // Open Scale dropdown and pick 125% (Large)
            composeRule.onNodeWithTag("display_scale_dropdown").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("125% (Large)"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("125% (Large)").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(
                    androidx.compose.ui.test.hasTestTag("display_scale_dropdown") and
                        androidx.compose.ui.test.hasText("125% (Large)")
                ).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("display_scale_dropdown").performScrollTo().assertIsDisplayed()

            // Open Display orientation dropdown and pick Portrait
            composeRule.onNodeWithTag("display_orientation_dropdown").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("Portrait"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithText("Portrait").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(
                    androidx.compose.ui.test.hasTestTag("display_orientation_dropdown") and
                        androidx.compose.ui.test.hasText("Portrait")
                ).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("display_orientation_dropdown").performScrollTo().assertIsDisplayed()

            // Navigate into Related settings -> Advanced display and then back via title bar
            composeRule.onNodeWithTag("display_related_advanced").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("display_advanced_info_card").assertIsDisplayed()
            composeRule.onNodeWithText("Refresh rate").assertIsDisplayed()

            composeRule.onNodeWithTag("settings_title_back_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("display_brightness_card").assertIsDisplayed()

            // Back again returns to System root
            composeRule.onNodeWithTag("settings_title_back_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_system_hero_card").assertIsDisplayed()
        } finally {
            runBlocking {
                repo.setNightLightEnabled(false)
                repo.setDesktopIconSize(DesktopIconSize.MEDIUM)
                repo.setDisplayOrientation(DisplayOrientationMode.AUTO)
            }
        }
    }

    @Test
    fun `desktop grid count, desktop size, and hiding settings icon work from dialog and context menu`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()

        try {
            // 1. Long-press Personalize (Settings) desktop icon -> verify "Hide from Desktop" is available
            composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").performTouchInput { longClick() }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Hide from Desktop").assertIsDisplayed()
            composeRule.onNodeWithText("Hide from Desktop").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_personalize"))
                    .fetchSemanticsNodes().isEmpty()
            }

            // 2. Open Desktop Layout Dialog via Start -> Settings -> Personalization
            composeRule.onNodeWithTag("taskbar_start_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("start_settings_button").performClick()
            composeRule.waitForIdle()
            openSettingsCategory("settings_tab_PERSONALIZATION")
            composeRule.onNodeWithTag("settings_row_pers_desktop_layout").performScrollTo().performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("win11_desktop_layout_dialog").assertIsDisplayed()

            // 3. Apply 4x5 grid preset and step column count up to 5
            composeRule.onNodeWithTag("desktop_grid_preset_4x5").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("4 kolom"))
                    .fetchSemanticsNodes().isNotEmpty() &&
                    composeRule.onAllNodes(androidx.compose.ui.test.hasText("5 baris"))
                        .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("desktop_grid_cols_value").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_grid_rows_value").performScrollTo().assertIsDisplayed()

            composeRule.onNodeWithTag("desktop_grid_cols_plus").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("5 kolom"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("desktop_grid_cols_value").performScrollTo().assertIsDisplayed()

            // 4. Switch icon size chip to Large
            composeRule.onNodeWithTag("desktop_icon_size_chip_LARGE").performScrollTo().performClick()
            composeRule.waitForIdle()

            // 5. Reset defaults restores Personalize icon on desktop and resets grid to Auto
            composeRule.onNodeWithTag("desktop_layout_reset_button").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_personalize"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("desktop_layout_done_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("win11_desktop_layout_dialog").assertDoesNotExist()
            composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").assertIsDisplayed()
        } finally {
            runBlocking {
                LauncherPreferencesRepository(context).resetDesktopLayoutDefaults()
            }
        }
    }

    @Test
    fun `windows 11 boot loading screen transitions to login screen and signs in to desktop`() {
        // Starts directly on the black Windows 11 boot loading overlay
        composeRule.onNodeWithTag("win11_boot_screen").assertIsDisplayed()

        // After ~2s, transitions to the pre-desktop Sign-In screen
        ShadowLooper.idleMainLooper(2_200L, TimeUnit.MILLISECONDS)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_login_screen"))
                .fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_boot_screen"))
                    .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("win11_login_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("win11_login_username", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("win11_sign_in_button").assertIsDisplayed()

        // Tap Sign in -> enters desktop
        composeRule.onNodeWithTag("win11_sign_in_button").performClick()
        ShadowLooper.idleMainLooper(600L, TimeUnit.MILLISECONDS)
        composeRule.waitUntil(timeoutMillis = 4_000L) {
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_login_screen"))
                .fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("win11_taskbar"))
                    .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("win11_taskbar").assertIsDisplayed()
    }

    @Test
    fun `multi page virtual desktops can be added, switched, populated separately, renamed, and removed`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        try {
            // Initially 1 page: page indicator is hidden and default shortcuts sit on Desktop 1
            composeRule.onNodeWithTag("desktop_page_indicator").assertDoesNotExist()
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").assertIsDisplayed()

            // 1. Open Task View -> add "New desktop" (creates Desktop 2 and switches to it)
            composeRule.onNodeWithTag("taskbar_task_view_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("task_view_desktops_strip").assertIsDisplayed()
            composeRule.onNodeWithTag("task_view_new_desktop_button").performClick()

            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_page_indicator"))
                    .fetchSemanticsNodes().isNotEmpty() &&
                    composeRule.onAllNodes(androidx.compose.ui.test.hasText("Desktop 2"))
                        .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNodeWithTag("desktop_page_dot_0").assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_page_dot_1").assertIsDisplayed()

            // Desktop 2 starts clean without Desktop 1's shortcuts visible
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").assertIsNotDisplayed()
            composeRule.onNode(
                androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_this_pc") and
                    androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("desktop_page_1"))
            ).assertDoesNotExist()

            // 2. Tap page dot 0 to switch back to Desktop 1
            composeRule.onNodeWithTag("desktop_page_dot_0").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("Desktop 1"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").assertIsDisplayed()

            // 3. Long-press "This PC" shortcut -> move it to Desktop 2
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performTouchInput { longClick() }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Pindah ke Desktop 2").performScrollTo().performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(
                    androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_this_pc") and
                        androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("desktop_page_0"))
                ).fetchSemanticsNodes().isEmpty()
            }

            // Switch to Desktop 2 via dot and verify "This PC" is now on Desktop 2
            composeRule.onNodeWithTag("desktop_page_dot_1").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(
                    androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_this_pc") and
                        androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("desktop_page_1"))
                ).fetchSemanticsNodes().isNotEmpty()
            }
            composeRule.onNode(
                androidx.compose.ui.test.hasTestTag("desktop_shortcut_sys_this_pc") and
                    androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("desktop_page_1"))
            ).assertIsDisplayed()

            // 4. Open Desktop Layout dialog via desktop long-press on Desktop 2 -> rename Desktop 2, then delete it
            composeRule.onNode(
                androidx.compose.ui.test.hasTestTag("desktop_canvas") and
                    androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("desktop_page_1"))
            ).performTouchInput { longClick() }
            composeRule.waitForIdle()
            composeRule.onNodeWithText("Grid, ukuran & halaman desktop...").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("win11_desktop_layout_dialog").assertIsDisplayed()

            composeRule.onNodeWithTag("desktop_layout_rename_page_1").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("desktop_layout_rename_input_1").performClick()
            composeRule.onNodeWithTag("desktop_layout_rename_input_1").performTextReplacement("Desktop 2 Kerja")
            composeRule.onNodeWithTag("desktop_layout_rename_save_1").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasText("Desktop 2 Kerja (Aktif)"))
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // Remove the second page -> shortcuts migrate safely back to Desktop 1
            composeRule.onNodeWithTag("desktop_layout_remove_page_1").performClick()
            composeRule.waitUntil(timeoutMillis = 3_000L) {
                composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("desktop_layout_page_row_1"))
                    .fetchSemanticsNodes().isEmpty()
            }
            composeRule.onNodeWithTag("desktop_layout_done_button").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("desktop_page_indicator").assertDoesNotExist()
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").assertIsDisplayed()
        } finally {
            runBlocking {
                repo.resetDesktopPages()
                repo.resetDesktopLayoutDefaults()
            }
        }
    }

    @Test
    fun `windows 11 settings system subpages open inside launcher for sound through about`() {
        passBootAndLogin()

        // Open Settings > System
        composeRule.onNodeWithTag("taskbar_start_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_system_hero_card").assertIsDisplayed()

        val checks = listOf(
            "settings_row_sys_sound" to "sound_output_card",
            "settings_row_sys_notifications" to "notifications_main_card",
            "settings_row_sys_focus" to "focus_session_card",
            "settings_row_sys_power" to "power_hero_card",
            "settings_row_sys_storage" to "storage_hero_card",
            "settings_row_sys_cast" to "nearby_sharing_card",
            "settings_row_sys_about" to "about_device_card"
        )

        checks.forEach { (rowTag, cardTag) ->
            composeRule.onNodeWithTag(rowTag).performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_system_subpage").assertIsDisplayed()
            composeRule.onNodeWithTag(cardTag).assertIsDisplayed()
            composeRule.onNodeWithTag("system_breadcrumb_system").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_system_hero_card").assertIsDisplayed()
        }

        // Verify Focus timer duration switch works cleanly inside Focus sub-page
        composeRule.onNodeWithTag("settings_row_sys_focus").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("focus_duration_15").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("15:00").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_title_back_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_system_hero_card").assertIsDisplayed()
    }

    @Test
    fun `desktop shortcut long press and drag snaps to empty cell and swaps on occupied cell`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        try {
            val density = context.resources.displayMetrics.density
            val thisPcInitial = composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").getBoundsInRoot()
            val personalizeInitial = composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").getBoundsInRoot()
            val cellStepXPx = ((thisPcInitial.right - thisPcInitial.left).value + 8f) * density

            // 1. Long-press and drag "This PC" two columns to the right into an empty cell
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performTouchInput {
                down(center)
                advanceEventTime(600L)
                moveBy(Offset(x = cellStepXPx * 2f, y = 0f))
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("desktop_drop_target").assertIsDisplayed()
            composeRule.onNodeWithTag("desktop_drag_ghost").assertIsDisplayed()

            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performTouchInput {
                up()
            }

            composeRule.waitUntil(timeoutMillis = 3_000L) {
                val moved = composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").getBoundsInRoot()
                moved.left > thisPcInitial.right
            }

            // Neighbor shortcut stays anchored in its original column instead of shifting up
            val personalizeAfterMove = composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").getBoundsInRoot()
            assertEquals(personalizeInitial.left.value, personalizeAfterMove.left.value, 1f)
            assertEquals(personalizeInitial.top.value, personalizeAfterMove.top.value, 1f)

            // 2. Drag "This PC" directly onto "Personalize" cell to verify swap
            val thisPcBeforeSwap = composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").getBoundsInRoot()
            val dxPx = (personalizeAfterMove.centerX() - thisPcBeforeSwap.centerX()) * density
            val dyPx = (personalizeAfterMove.centerY() - thisPcBeforeSwap.centerY()) * density

            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performTouchInput {
                down(center)
                advanceEventTime(600L)
                moveBy(Offset(x = dxPx, y = dyPx))
                up()
            }

            composeRule.waitUntil(timeoutMillis = 3_000L) {
                val thisPcAfterSwap = composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").getBoundsInRoot()
                val personalizeAfterSwap = composeRule.onNodeWithTag("desktop_shortcut_sys_personalize").getBoundsInRoot()
                kotlin.math.abs(thisPcAfterSwap.left.value - personalizeInitial.left.value) < 4f &&
                    kotlin.math.abs(thisPcAfterSwap.top.value - personalizeInitial.top.value) < 4f &&
                    kotlin.math.abs(personalizeAfterSwap.left.value - thisPcBeforeSwap.left.value) < 4f &&
                    kotlin.math.abs(personalizeAfterSwap.top.value - thisPcBeforeSwap.top.value) < 4f
            }
        } finally {
            runBlocking {
                repo.clearShortcutGridPositions()
            }
        }
    }

    @Test
    fun `all settings categories open windows 11 subpages and installed apps manager is merged cleanly`() {
        passBootAndLogin()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = LauncherPreferencesRepository(context)

        try {
            // 1. Verify legacy standalone "builtin_apps" Start Menu pin is removed
            composeRule.onNodeWithTag("taskbar_start_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("start_pinned_builtin_apps").assertDoesNotExist()

            // 2. Open Settings from Start Menu -> test Apps > Installed apps, Android app settings, Default home, Default apps
            composeRule.onNodeWithTag("start_settings_button").performClick()
            composeRule.waitForIdle()
            openSettingsCategory("settings_tab_APPS")

            composeRule.onNodeWithTag("settings_row_apps_installed").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_apps_installed_subpage").assertIsDisplayed()
            composeRule.onNodeWithTag("apps_installed_search").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("apps_filter_all").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("apps_filter_desktop").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("apps_filter_start_pinned").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("apps_breadcrumb_apps").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_row_apps_android").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_apps_android_subpage").assertIsDisplayed()
            composeRule.onNodeWithTag("settings_title_back_button").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_row_apps_home").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("apps_home_status_card").assertIsDisplayed()
            composeRule.onNodeWithTag("apps_home_choose_button").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("settings_title_back_button").performClick()
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("settings_row_apps_defaults").performScrollTo().performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("apps_defaults_hero_card").assertIsDisplayed()
            composeRule.onNodeWithTag("apps_default_row_browser").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("apps_default_row_home").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("settings_title_back_button").performClick()
            composeRule.waitForIdle()

            // Helper to check each category's subpages and navigate back via back button
            fun verifyCategorySubPages(tabTag: String, rowToAssertTag: List<Pair<String, String>>) {
                openSettingsCategory(tabTag)
                rowToAssertTag.forEach { (rowTag, targetTag) ->
                    composeRule.onNodeWithTag(rowTag).performScrollTo().performClick()
                    composeRule.waitForIdle()
                    composeRule.onNodeWithTag(targetTag).performScrollTo().assertIsDisplayed()
                    composeRule.onNodeWithTag("settings_title_back_button").performClick()
                    composeRule.waitForIdle()
                }
            }

            // 3. Bluetooth & devices
            verifyCategorySubPages(
                tabTag = "settings_tab_BLUETOOTH",
                rowToAssertTag = listOf(
                    "settings_row_bt_devices" to "bt_paired_devices_card",
                    "settings_row_bt_cast" to "bt_displays_card",
                    "settings_row_bt_keyboard" to "bt_input_card",
                    "settings_row_bt_system" to "bt_hardware_card"
                )
            )

            // 4. Network & internet
            verifyCategorySubPages(
                tabTag = "settings_tab_NETWORK",
                rowToAssertTag = listOf(
                    "settings_row_net_wifi" to "net_wifi_card",
                    "settings_row_net_cellular" to "net_cellular_card",
                    "settings_row_net_airplane" to "net_airplane_card",
                    "settings_row_net_hotspot" to "net_hotspot_card",
                    "settings_row_net_vpn" to "net_vpn_card"
                )
            )

            // 5. Personalization (Background & Colors subpages + existing modal rows)
            verifyCategorySubPages(
                tabTag = "settings_tab_PERSONALIZATION",
                rowToAssertTag = listOf(
                    "settings_row_pers_themes" to "pers_bg_preview_card",
                    "settings_row_pers_colors" to "pers_colors_card"
                )
            )
            composeRule.onNodeWithTag("settings_row_pers_taskbar").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("settings_row_pers_widgets").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithTag("settings_row_pers_desktop_layout").performScrollTo().assertIsDisplayed()

            // 6. Accounts
            verifyCategorySubPages(
                tabTag = "settings_tab_ACCOUNTS",
                rowToAssertTag = listOf(
                    "settings_row_acc_info" to "acc_your_info_card",
                    "settings_row_acc_sync" to "acc_sync_work_card"
                )
            )

            // 7. Time & language (including 24-hour switch toggle inside Date & time)
            verifyCategorySubPages(
                tabTag = "settings_tab_TIME_LANGUAGE",
                rowToAssertTag = listOf(
                    "settings_row_time_date" to "time_24h_switch",
                    "settings_row_time_lang" to "time_lang_card",
                    "settings_row_time_typing" to "time_typing_card"
                )
            )

            // 8. Gaming
            verifyCategorySubPages(
                tabTag = "settings_tab_GAMING",
                rowToAssertTag = listOf(
                    "settings_row_game_perf" to "game_mode_card",
                    "settings_row_game_audio" to "game_audio_card"
                )
            )

            // 9. Accessibility
            verifyCategorySubPages(
                tabTag = "settings_tab_ACCESSIBILITY",
                rowToAssertTag = listOf(
                    "settings_row_acc_vision" to "access_vision_card",
                    "settings_row_acc_captions" to "access_captions_card"
                )
            )

            // 10. Privacy & security
            verifyCategorySubPages(
                tabTag = "settings_tab_PRIVACY_SECURITY",
                rowToAssertTag = listOf(
                    "settings_row_priv_security" to "priv_security_card",
                    "settings_row_priv_dashboard" to "priv_permissions_card",
                    "settings_row_priv_location" to "priv_location_card"
                )
            )

            // 11. Close Settings, open This PC -> tap "Apps (...)" -> routes to Settings > Apps > Installed apps
            composeRule.onNodeWithTag("window_close_SETTINGS_PERSONALIZE").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("desktop_shortcut_sys_this_pc").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("explorer_this_pc_list")
                .performScrollToNode(androidx.compose.ui.test.hasTestTag("explorer_apps_button"))
            composeRule.onNodeWithTag("explorer_apps_button").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("settings_apps_installed_subpage").assertIsDisplayed()
        } finally {
            runBlocking {
                repo.setDarkTheme(true)
                repo.setNightLightEnabled(false)
            }
        }
    }

    private fun androidx.compose.ui.unit.DpRect.centerX(): Float =
        ((left + right).value / 2f)

    private fun androidx.compose.ui.unit.DpRect.centerY(): Float =
        ((top + bottom).value / 2f)
}

