package com.example

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import com.example.data.GitHubUpdateRepository
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun githubRepoSlugNormalization_handlesFormatsSafely() {
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("openai/win11-launcher")
        )
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("https://github.com/openai/win11-launcher.git")
        )
        assertEquals(
            "openai/win11-launcher",
            GitHubUpdateRepository.normalizeGitHubRepoSlug("github.com/openai/win11-launcher/")
        )
        assertNull(GitHubUpdateRepository.normalizeGitHubRepoSlug("invalid-repo"))
        assertNull(GitHubUpdateRepository.normalizeGitHubRepoSlug("   "))
    }

    @Test
    fun semanticVersionComparison_detectsNewerReleases() {
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("1.0", "v1.1.0") > 0)
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("1.2.3", "v2.0") > 0)
        assertEquals(0, GitHubUpdateRepository.compareSemanticVersions("1.0.0", "v1.0"))
        assertTrue(GitHubUpdateRepository.compareSemanticVersions("2.0.0", "v1.9.9") < 0)
    }

    @Test
    fun workProfileAppKey_isUniqueAndBackwardCompatible() {
        val personal = com.example.model.InstalledApp(
            packageName = "com.example.mail",
            activityName = ".MainActivity",
            label = "Mail",
            icon = null,
            isWorkProfile = false,
            userSerialNumber = 0L
        )
        val work = com.example.model.InstalledApp(
            packageName = "com.example.mail",
            activityName = ".MainActivity",
            label = "Mail",
            icon = null,
            isWorkProfile = true,
            userSerialNumber = 10L
        )
        val secondWorkProfile = work.copy(userSerialNumber = 11L)

        assertEquals("com.example.mail", personal.appKey)
        assertEquals("work:10:com.example.mail", work.appKey)
        assertNotEquals(personal.appKey, work.appKey)
        assertNotEquals(work.appKey, secondWorkProfile.appKey)

        val map = listOf(personal, work, secondWorkProfile).associateBy { it.appKey }
        assertEquals(3, map.size)
        assertSame(personal, map["com.example.mail"])
        assertSame(work, map["work:10:com.example.mail"])
    }

    @Test
    fun wifiNetworkDedupeAndFilter_keepsStrongestAndConnectedFirst() {
        val raw = listOf(
            com.example.model.WifiNetworkItem("HomeWiFi", "aa:1", signalLevel = 2, isConnected = false),
            com.example.model.WifiNetworkItem("HomeWiFi", "aa:2", signalLevel = 4, isConnected = false),
            com.example.model.WifiNetworkItem("OfficeNet", "bb:1", signalLevel = 1, isConnected = true),
            com.example.model.WifiNetworkItem("CafeGuest", "cc:1", signalLevel = 3, isConnected = false),
            com.example.model.WifiNetworkItem("   ", "dd:1", signalLevel = 4, isConnected = false)
        )
        val sorted = com.example.data.SystemRepository.dedupeAndSortWifiNetworks(raw)
        assertEquals(listOf("OfficeNet", "HomeWiFi", "CafeGuest"), sorted.map { it.ssid })
        assertEquals(4, sorted.first { it.ssid == "HomeWiFi" }.signalLevel)

        val filtered = com.example.data.SystemRepository.dedupeAndSortWifiNetworks(raw, query = "cafe")
        assertEquals(listOf("CafeGuest"), filtered.map { it.ssid })
    }

    @Test
    fun bluetoothDeviceMerge_dedupesAndFiltersByNameOrCategory() {
        val paired = listOf(
            com.example.model.BluetoothDeviceItem("WH-1000XM5", "AA:BB:CC:11:22:33", "Audio device", isPaired = true)
        )
        val discovered = listOf(
            com.example.model.BluetoothDeviceItem("WH-1000XM5 dup", "aa:bb:cc:11:22:33", "Audio device", isPaired = false),
            com.example.model.BluetoothDeviceItem("Keychron K2", "11:22:33:44:55:66", "Keyboard / Mouse", isPaired = false),
            com.example.model.BluetoothDeviceItem("Keychron K2 dup", "11:22:33:44:55:66", "Keyboard / Mouse", isPaired = false)
        )
        val merged = com.example.data.SystemRepository.mergeBluetoothDevices(paired, discovered)
        assertEquals(2, merged.size)
        assertEquals("WH-1000XM5", merged[0].name)
        assertTrue(merged[0].isPaired)
        assertEquals("Keychron K2", merged[1].name)
        assertFalse(merged[1].isPaired)

        val filtered = com.example.data.SystemRepository.mergeBluetoothDevices(paired, discovered, query = "keyboard")
        assertEquals(listOf("Keychron K2"), filtered.map { it.name })
    }

    @Test
    fun windowsSettingsSearch_filtersAcrossSectionsTitleSubtitleAndKeywords() {
        assertEquals(11, com.example.model.Win11SettingsSection.entries.size)

        val entries = listOf(
            com.example.ui.components.Win11SettingsEntry(
                id = "sys_display",
                section = com.example.model.Win11SettingsSection.SYSTEM,
                title = "Display",
                subtitle = "Monitors, brightness, night light",
                icon = androidx.compose.material.icons.Icons.Rounded.Settings,
                keywords = "screen resolution"
            ),
            com.example.ui.components.Win11SettingsEntry(
                id = "net_vpn",
                section = com.example.model.Win11SettingsSection.NETWORK,
                title = "VPN",
                subtitle = "Virtual private networks",
                icon = androidx.compose.material.icons.Icons.Rounded.Settings,
                keywords = "tunnel privacy"
            ),
            com.example.ui.components.Win11SettingsEntry(
                id = "upd_check",
                section = com.example.model.Win11SettingsSection.WINDOWS_UPDATE,
                title = "Check for launcher updates",
                subtitle = "GitHub releases",
                icon = androidx.compose.material.icons.Icons.Rounded.Settings,
                keywords = "version"
            )
        )

        assertEquals(3, com.example.ui.components.filterWin11SettingsEntries(entries, "  ").size)
        assertEquals(
            listOf("sys_display"),
            com.example.ui.components.filterWin11SettingsEntries(entries, "brightness").map { it.id }
        )
        assertEquals(
            listOf("net_vpn"),
            com.example.ui.components.filterWin11SettingsEntries(entries, "Network & internet").map { it.id }
        )
        assertEquals(
            listOf("upd_check"),
            com.example.ui.components.filterWin11SettingsEntries(entries, "github").map { it.id }
        )
    }
}
