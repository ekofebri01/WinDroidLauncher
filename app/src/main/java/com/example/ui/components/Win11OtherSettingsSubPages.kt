package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CenterFocusStrong
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.DesktopIconSize
import com.example.model.LauncherPreferences
import com.example.model.SettingsEnvironmentInfo
import com.example.model.SystemTelemetry
import com.example.model.WallpaperOption
import com.example.model.Win11SettingsSubPage
import com.example.model.WorkProfileStatus
import com.example.model.parentSection
import com.example.ui.theme.LocalWin11Colors
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

@Composable
fun Win11OtherSettingsSubPages(
    subPage: Win11SettingsSubPage,
    isWide: Boolean,
    preferences: LauncherPreferences,
    telemetry: SystemTelemetry,
    workProfileStatus: WorkProfileStatus,
    environmentInfo: SettingsEnvironmentInfo,
    currentTimeMillis: Long,
    onToggleDrawer: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: () -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onSetNightLightWarmth: (Float) -> Unit,
    onSetUserName: (String) -> Unit,
    onPickUserAvatar: () -> Unit,
    onClearUserAvatar: () -> Unit,
    onSignOutUser: () -> Unit,
    onToggleWorkProfilePaused: () -> Unit,
    onOpenAndroidAccountsSettings: () -> Unit,
    onSet24HourClock: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onOpenDateTimeSettings: () -> Unit,
    onOpenLanguageRegionSettings: () -> Unit,
    onOpenInputKeyboardSettings: () -> Unit,
    onOpenBatteryOptimizationSettings: () -> Unit,
    onOpenFocusDndSettings: () -> Unit,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onOpenSoundSettings: () -> Unit,
    onSetDesktopIconSize: (DesktopIconSize) -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onOpenCaptioningSettings: () -> Unit,
    onSetSafeHomeGuard: (Boolean) -> Unit,
    onOpenSecuritySettings: () -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryTitle = subPage.parentSection()?.label ?: "Settings"
    val pageTitle = when (subPage) {
        Win11SettingsSubPage.PERS_BACKGROUND -> "Background"
        Win11SettingsSubPage.PERS_COLORS -> "Colors & app mode"
        Win11SettingsSubPage.ACC_YOUR_INFO -> "Your info"
        Win11SettingsSubPage.ACC_EMAIL_SYNC -> "Email & accounts"
        Win11SettingsSubPage.TIME_DATE -> "Date & time"
        Win11SettingsSubPage.TIME_LANGUAGE_REGION -> "Language & region"
        Win11SettingsSubPage.TIME_TYPING -> "Typing"
        Win11SettingsSubPage.GAME_MODE -> "Game performance & battery"
        Win11SettingsSubPage.GAME_AUDIO -> "Game audio"
        Win11SettingsSubPage.ACCESS_VISION -> "Vision & readability"
        Win11SettingsSubPage.ACCESS_CAPTIONS -> "Captions & hearing"
        Win11SettingsSubPage.PRIV_SECURITY -> "Device security"
        Win11SettingsSubPage.PRIV_PERMISSIONS -> "Privacy & permissions"
        Win11SettingsSubPage.PRIV_LOCATION -> "Location"
        else -> ""
    }

    Win11ScrollableSubPageScaffold(
        categoryTitle = categoryTitle,
        pageTitle = pageTitle,
        subPageKey = subPage,
        isWide = isWide,
        onToggleDrawer = onToggleDrawer,
        onBackToCategory = { onNavigateSubPage(Win11SettingsSubPage.NONE) },
        categoryBreadcrumbTag = "other_breadcrumb_${subPage.parentSection()?.name?.lowercase() ?: "cat"}",
        rootTag = "settings_other_subpage",
        modifier = modifier
    ) {
        when (subPage) {
            Win11SettingsSubPage.PERS_BACKGROUND -> BackgroundSubPage(
                preferences = preferences,
                onSelectWallpaper = onSelectWallpaper,
                onPickCustomWallpaper = onPickCustomWallpaper
            )
            Win11SettingsSubPage.PERS_COLORS -> ColorsSubPage(
                preferences = preferences,
                onSetDarkTheme = onSetDarkTheme,
                onSetNightLightEnabled = onSetNightLightEnabled,
                onSetNightLightWarmth = onSetNightLightWarmth,
                onNavigateSubPage = onNavigateSubPage
            )
            Win11SettingsSubPage.ACC_YOUR_INFO -> YourInfoSubPage(
                preferences = preferences,
                onSetUserName = onSetUserName,
                onPickUserAvatar = onPickUserAvatar,
                onClearUserAvatar = onClearUserAvatar,
                onSignOutUser = onSignOutUser
            )
            Win11SettingsSubPage.ACC_EMAIL_SYNC -> EmailAccountsSubPage(
                workProfileStatus = workProfileStatus,
                onToggleWorkProfilePaused = onToggleWorkProfilePaused,
                onOpenAndroidAccountsSettings = onOpenAndroidAccountsSettings
            )
            Win11SettingsSubPage.TIME_DATE -> DateTimeSubPage(
                preferences = preferences,
                currentTimeMillis = currentTimeMillis,
                onSet24HourClock = onSet24HourClock,
                onSetShowSeconds = onSetShowSeconds,
                onOpenDateTimeSettings = onOpenDateTimeSettings
            )
            Win11SettingsSubPage.TIME_LANGUAGE_REGION -> LanguageRegionSubPage(
                currentTimeMillis = currentTimeMillis,
                onOpenLanguageRegionSettings = onOpenLanguageRegionSettings
            )
            Win11SettingsSubPage.TIME_TYPING -> TypingSubPage(
                environmentInfo = environmentInfo,
                onOpenInputKeyboardSettings = onOpenInputKeyboardSettings
            )
            Win11SettingsSubPage.GAME_MODE -> GameModeSubPage(
                telemetry = telemetry,
                onOpenBatteryOptimizationSettings = onOpenBatteryOptimizationSettings,
                onOpenFocusDndSettings = onOpenFocusDndSettings,
                onNavigateSubPage = onNavigateSubPage
            )
            Win11SettingsSubPage.GAME_AUDIO -> GameAudioSubPage(
                telemetry = telemetry,
                onToggleMute = onToggleMute,
                onMediaVolumeChange = onMediaVolumeChange,
                onOpenSoundSettings = onOpenSoundSettings
            )
            Win11SettingsSubPage.ACCESS_VISION -> AccessibilityVisionSubPage(
                preferences = preferences,
                onSetDesktopIconSize = onSetDesktopIconSize,
                onSetDarkTheme = onSetDarkTheme,
                onSetNightLightEnabled = onSetNightLightEnabled,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings
            )
            Win11SettingsSubPage.ACCESS_CAPTIONS -> AccessibilityCaptionsSubPage(
                onOpenCaptioningSettings = onOpenCaptioningSettings,
                onOpenAccessibilitySettings = onOpenAccessibilitySettings
            )
            Win11SettingsSubPage.PRIV_SECURITY -> PrivacySecuritySubPage(
                preferences = preferences,
                environmentInfo = environmentInfo,
                onSetSafeHomeGuard = onSetSafeHomeGuard,
                onOpenSecuritySettings = onOpenSecuritySettings
            )
            Win11SettingsSubPage.PRIV_PERMISSIONS -> PrivacyPermissionsSubPage(
                environmentInfo = environmentInfo,
                onOpenPrivacySettings = onOpenPrivacySettings
            )
            Win11SettingsSubPage.PRIV_LOCATION -> PrivacyLocationSubPage(
                environmentInfo = environmentInfo,
                onOpenLocationSettings = onOpenLocationSettings
            )
            else -> Unit
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackgroundSubPage(
    preferences: LauncherPreferences,
    onSelectWallpaper: (WallpaperOption) -> Unit,
    onPickCustomWallpaper: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val presets = listOf(
        Triple(WallpaperOption.BLOOM_DARK, "Bloom Dark", R.drawable.img_win11_bloom_dark),
        Triple(WallpaperOption.BLOOM_LIGHT, "Bloom Light", R.drawable.img_win11_bloom_light),
        Triple(WallpaperOption.CAPTURED_FLOW, "Captured Flow", R.drawable.img_win11_captured_flow)
    )
    Win11SubPageCard(testTag = "pers_bg_preview_card") {
        Text(
            text = "Current desktop wallpaper: ${preferences.wallpaperOption.displayName}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        if (preferences.wallpaperOption == WallpaperOption.CUSTOM_URI && !preferences.customWallpaperUri.isNullOrBlank()) {
            AsyncImage(
                model = preferences.customWallpaperUri,
                contentDescription = "Active custom wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            val resId = when (preferences.wallpaperOption) {
                WallpaperOption.BLOOM_DARK, WallpaperOption.CUSTOM_URI -> R.drawable.img_win11_bloom_dark
                WallpaperOption.BLOOM_LIGHT -> R.drawable.img_win11_bloom_light
                WallpaperOption.CAPTURED_FLOW -> R.drawable.img_win11_captured_flow
            }
            Image(
                painter = painterResource(id = resId),
                contentDescription = "Active Windows wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
        Win11SubPageDivider()
        Text(
            text = "Choose a Windows theme wallpaper",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            presets.forEach { (option, title, _) ->
                val selected = preferences.wallpaperOption == option
                FilterChip(
                    selected = selected,
                    onClick = { onSelectWallpaper(option) },
                    label = { Text(title) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = winColors.accent.copy(alpha = 0.20f),
                        selectedLabelColor = winColors.accent
                    ),
                    modifier = Modifier.testTag("pers_bg_preset_${option.name.lowercase()}")
                )
            }
        }
        Button(
            onClick = onPickCustomWallpaper,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("pers_bg_pick_photo_button")
        ) {
            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Browse Android Photos")
        }
    }
}

@Composable
private fun ColorsSubPage(
    preferences: LauncherPreferences,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onSetNightLightWarmth: (Float) -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "pers_colors_card") {
        Win11SubPageToggleRow(
            icon = Icons.Rounded.DarkMode,
            title = "Dark mode",
            subtitle = "Use dark Mica surfaces across taskbar, Start, and Settings",
            checked = preferences.isDarkTheme,
            onCheckedChange = onSetDarkTheme,
            testTag = "pers_colors_dark_switch"
        )
        Win11SubPageDivider()
        Win11SubPageToggleRow(
            icon = Icons.Rounded.Palette,
            title = "Night light warm tint",
            subtitle = "Apply warmer amber colors to reduce blue light",
            checked = preferences.nightLightEnabled,
            onCheckedChange = onSetNightLightEnabled,
            testTag = "pers_colors_night_light_switch"
        )
        if (preferences.nightLightEnabled) {
            Text(
                text = "Strength: ${(preferences.nightLightWarmth * 100).roundToInt()}%",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
            Slider(
                value = preferences.nightLightWarmth,
                onValueChange = onSetNightLightWarmth,
                valueRange = 0.10f..0.85f,
                colors = SliderDefaults.colors(thumbColor = winColors.accent, activeTrackColor = winColors.accent),
                modifier = Modifier.testTag("pers_colors_warmth_slider")
            )
        }
        Win11SubPageDivider()
        OutlinedButton(
            onClick = { onNavigateSubPage(Win11SettingsSubPage.DISPLAY) },
            modifier = Modifier.testTag("pers_colors_jump_display")
        ) {
            Text("Open System > Display Settings")
        }
    }
}

@Composable
private fun YourInfoSubPage(
    preferences: LauncherPreferences,
    onSetUserName: (String) -> Unit,
    onPickUserAvatar: () -> Unit,
    onClearUserAvatar: () -> Unit,
    onSignOutUser: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var nameDraft by remember(preferences.userName) { mutableStateOf(preferences.userName) }
    Win11SubPageCard(testTag = "acc_your_info_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Win11UserAvatar(avatarUri = preferences.userAvatarUri, size = 54.dp)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preferences.userName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Local Administrator",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
        }
        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onPickUserAvatar,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("acc_info_avatar_button")
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Choose Photo")
            }
            if (!preferences.userAvatarUri.isNullOrBlank()) {
                OutlinedButton(
                    onClick = onClearUserAvatar,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("acc_info_avatar_reset")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset")
                }
            }
        }
        Win11SubPageDivider()
        OutlinedTextField(
            value = nameDraft,
            onValueChange = { nameDraft = it },
            label = { Text("Account display name") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("acc_info_name_input")
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val cleaned = nameDraft.trim()
                    if (cleaned.isNotEmpty()) onSetUserName(cleaned)
                },
                enabled = nameDraft.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("acc_info_name_save")
            ) {
                Text("Save Name")
            }
            OutlinedButton(
                onClick = onSignOutUser,
                modifier = Modifier
                    .weight(1f)
                    .testTag("acc_info_sign_out_button")
            ) {
                Text("Sign out")
            }
        }
    }
}

@Composable
private fun EmailAccountsSubPage(
    workProfileStatus: WorkProfileStatus,
    onToggleWorkProfilePaused: () -> Unit,
    onOpenAndroidAccountsSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "acc_sync_work_card") {
        Text(
            text = "Work & Android accounts",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Work,
            label = "Android Work Profile",
            value = when {
                !workProfileStatus.hasWorkProfile -> "Not configured on device"
                workProfileStatus.isPaused -> "Paused"
                else -> "Active"
            }
        )
        if (workProfileStatus.hasWorkProfile) {
            OutlinedButton(
                onClick = onToggleWorkProfilePaused,
                modifier = Modifier.testTag("acc_sync_work_toggle")
            ) {
                Text(if (workProfileStatus.isPaused) "Resume Work Profile" else "Pause Work Profile")
            }
        }
        Win11SubPageDivider()
        Button(
            onClick = onOpenAndroidAccountsSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("acc_sync_system_button")
        ) {
            Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Manage Google & Sync Accounts")
        }
    }
}

@Composable
private fun DateTimeSubPage(
    preferences: LauncherPreferences,
    currentTimeMillis: Long,
    onSet24HourClock: (Boolean) -> Unit,
    onSetShowSeconds: (Boolean) -> Unit,
    onOpenDateTimeSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val timePattern = when {
        preferences.use24HourClock && preferences.showSecondsInClock -> "HH:mm:ss"
        preferences.use24HourClock -> "HH:mm"
        preferences.showSecondsInClock -> "hh:mm:ss a"
        else -> "hh:mm a"
    }
    val formattedTime = remember(currentTimeMillis, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val formattedDate = remember(currentTimeMillis) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault()).format(Date(currentTimeMillis))
    }
    val tz = TimeZone.getDefault()

    Win11SubPageCard(testTag = "time_date_card") {
        Text(
            text = formattedTime,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = winColors.textPrimary
        )
        Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.Schedule,
            label = "Time zone",
            value = "${tz.displayName} (${tz.id})"
        )
        Win11SubPageDivider()
        Win11SubPageToggleRow(
            icon = Icons.Rounded.Schedule,
            title = "Use 24-hour clock format",
            subtitle = "Applies to taskbar tray clock and lock screen",
            checked = preferences.use24HourClock,
            onCheckedChange = onSet24HourClock,
            testTag = "time_24h_switch"
        )
        Win11SubPageToggleRow(
            icon = Icons.Rounded.Schedule,
            title = "Show seconds in taskbar clock",
            subtitle = "Display live seconds next to hours and minutes",
            checked = preferences.showSecondsInClock,
            onCheckedChange = onSetShowSeconds,
            testTag = "time_seconds_switch"
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenDateTimeSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("time_date_system_button")
        ) {
            Text("Android Date & Time Settings")
        }
    }
}

@Composable
private fun LanguageRegionSubPage(
    currentTimeMillis: Long,
    onOpenLanguageRegionSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val locale = Locale.getDefault()
    val sampleCurrency = remember(locale) {
        runCatching { NumberFormat.getCurrencyInstance(locale).format(12500.5) }.getOrDefault("12,500.50")
    }
    val sampleDate = remember(currentTimeMillis, locale) {
        SimpleDateFormat("d MMM yyyy", locale).format(Date(currentTimeMillis))
    }

    Win11SubPageCard(testTag = "time_lang_card") {
        Text(
            text = "Device language & regional formats",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Win11SubPageInfoRow(icon = Icons.Rounded.Language, label = "Display language", value = locale.displayLanguage)
        Win11SubPageInfoRow(icon = Icons.Rounded.Language, label = "Country / Region", value = locale.displayCountry.ifBlank { locale.toLanguageTag() })
        Win11SubPageInfoRow(icon = Icons.Rounded.Schedule, label = "Regional date format", value = sampleDate)
        Win11SubPageInfoRow(icon = Icons.Rounded.Language, label = "Currency format", value = sampleCurrency)
        Win11SubPageDivider()
        Button(
            onClick = onOpenLanguageRegionSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("time_lang_system_button")
        ) {
            Text("Change Android Language & Region")
        }
    }
}

@Composable
private fun TypingSubPage(
    environmentInfo: SettingsEnvironmentInfo,
    onOpenInputKeyboardSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "time_typing_card") {
        Text(
            text = "Installed keyboards & input methods",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        if (environmentInfo.enabledInputMethods.isEmpty()) {
            Text(
                text = "Standard system keyboard active",
                style = MaterialTheme.typography.bodySmall,
                color = winColors.textSecondary
            )
        } else {
            environmentInfo.enabledInputMethods.forEach { ime ->
                Win11SubPageInfoRow(icon = Icons.Rounded.Keyboard, label = "Input method", value = ime)
            }
        }
        Win11SubPageDivider()
        Button(
            onClick = onOpenInputKeyboardSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("time_typing_system_button")
        ) {
            Text("Open Android Keyboard Settings")
        }
    }
}

@Composable
private fun GameModeSubPage(
    telemetry: SystemTelemetry,
    onOpenBatteryOptimizationSettings: () -> Unit,
    onOpenFocusDndSettings: () -> Unit,
    onNavigateSubPage: (Win11SettingsSubPage) -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "game_mode_card") {
        Text(
            text = "Performance & gaming readiness",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Win11SubPageInfoRow(icon = Icons.Rounded.Speed, label = "Display refresh rate", value = "${telemetry.refreshRateHz} Hz")
        Win11SubPageInfoRow(icon = Icons.Rounded.Memory, label = "Available memory", value = "${telemetry.availableRamMb} MB")
        Win11SubPageInfoRow(
            icon = Icons.Rounded.BatteryChargingFull,
            label = "Battery status",
            value = "${telemetry.batteryPercent}%" + if (telemetry.isCharging) " (Charging)" else ""
        )
        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenBatteryOptimizationSettings,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("game_mode_battery_button")
            ) {
                Text("Unrestricted Battery")
            }
            OutlinedButton(
                onClick = onOpenFocusDndSettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("game_mode_dnd_button")
            ) {
                Icon(Icons.Rounded.CenterFocusStrong, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Do Not Disturb")
            }
        }
        OutlinedButton(
            onClick = { onNavigateSubPage(Win11SettingsSubPage.ADVANCED_DISPLAY) },
            modifier = Modifier.testTag("game_mode_display_button")
        ) {
            Text("Inspect Refresh Rate & HDR")
        }
    }
}

@Composable
private fun GameAudioSubPage(
    telemetry: SystemTelemetry,
    onToggleMute: () -> Unit,
    onMediaVolumeChange: (Int) -> Unit,
    onOpenSoundSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "game_audio_card") {
        Text(
            text = "Game audio & output level",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (telemetry.isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = winColors.accent,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Media volume: ${telemetry.mediaVolume} / ${telemetry.maxMediaVolume}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = winColors.textPrimary
                )
            }
            OutlinedButton(
                onClick = onToggleMute,
                modifier = Modifier.testTag("game_audio_mute_button")
            ) {
                Text(if (telemetry.isMuted) "Unmute" else "Mute")
            }
        }
        Slider(
            value = telemetry.mediaVolume.toFloat(),
            onValueChange = { onMediaVolumeChange(it.roundToInt()) },
            valueRange = 0f..telemetry.maxMediaVolume.toFloat().coerceAtLeast(1f),
            colors = SliderDefaults.colors(thumbColor = winColors.accent, activeTrackColor = winColors.accent),
            modifier = Modifier.testTag("game_audio_volume_slider")
        )
        Button(
            onClick = onOpenSoundSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("game_audio_system_button")
        ) {
            Text("Open Android Sound Settings")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccessibilityVisionSubPage(
    preferences: LauncherPreferences,
    onSetDesktopIconSize: (DesktopIconSize) -> Unit,
    onSetDarkTheme: (Boolean) -> Unit,
    onSetNightLightEnabled: (Boolean) -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "access_vision_card") {
        Text(
            text = "Desktop icon & label size",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DesktopIconSize.entries.forEach { sizeOption ->
                FilterChip(
                    selected = preferences.desktopIconSize == sizeOption,
                    onClick = { onSetDesktopIconSize(sizeOption) },
                    label = { Text(sizeOption.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = winColors.accent.copy(alpha = 0.20f),
                        selectedLabelColor = winColors.accent
                    ),
                    modifier = Modifier.testTag("access_size_${sizeOption.name.lowercase()}")
                )
            }
        }
        Win11SubPageDivider()
        Win11SubPageToggleRow(
            icon = Icons.Rounded.DarkMode,
            title = "High-contrast dark Mica theme",
            subtitle = "Switch between Dark and Light Windows 11 surfaces",
            checked = preferences.isDarkTheme,
            onCheckedChange = onSetDarkTheme,
            testTag = "access_dark_switch"
        )
        Win11SubPageToggleRow(
            icon = Icons.Rounded.DisplaySettings,
            title = "Night light eye comfort",
            subtitle = "Reduces blue light intensity across the desktop",
            checked = preferences.nightLightEnabled,
            onCheckedChange = onSetNightLightEnabled,
            testTag = "access_night_light_switch"
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenAccessibilitySettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("access_vision_system_button")
        ) {
            Icon(Icons.Rounded.AccessibilityNew, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("TalkBack, Font Size & Accessibility")
        }
    }
}

@Composable
private fun AccessibilityCaptionsSubPage(
    onOpenCaptioningSettings: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "access_captions_card") {
        Text(
            text = "Captions & hearing support",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Text(
            text = "Customize system closed captions, text size, contrast style, and hearing accessibility features in Android.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Win11SubPageDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onOpenCaptioningSettings,
                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                modifier = Modifier
                    .weight(1f)
                    .testTag("access_captions_system_button")
            ) {
                Icon(Icons.Rounded.ClosedCaption, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Caption Preferences")
            }
            OutlinedButton(
                onClick = onOpenAccessibilitySettings,
                modifier = Modifier
                    .weight(1f)
                    .testTag("access_captions_all_button")
            ) {
                Text("Accessibility")
            }
        }
    }
}

@Composable
private fun PrivacySecuritySubPage(
    preferences: LauncherPreferences,
    environmentInfo: SettingsEnvironmentInfo,
    onSetSafeHomeGuard: (Boolean) -> Unit,
    onOpenSecuritySettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "priv_security_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Device lock & launcher guard",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = if (environmentInfo.isDeviceSecure) "Screen lock (PIN/pattern/biometric) protected" else "No device screen lock configured",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = if (environmentInfo.isDeviceSecure) "Protected" else "Unsecured",
                isActive = environmentInfo.isDeviceSecure
            )
        }
        Win11SubPageDivider()
        Win11SubPageToggleRow(
            icon = Icons.Rounded.Home,
            title = "Safe Home switch confirmation",
            subtitle = "Require confirmation dialog before switching default Home launcher",
            checked = preferences.safeHomeGuardEnabled,
            onCheckedChange = onSetSafeHomeGuard,
            testTag = "priv_safe_home_switch"
        )
        Win11SubPageDivider()
        Button(
            onClick = onOpenSecuritySettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("priv_security_system_button")
        ) {
            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Android Security & Screen Lock")
        }
    }
}

@Composable
private fun PrivacyPermissionsSubPage(
    environmentInfo: SettingsEnvironmentInfo,
    onOpenPrivacySettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "priv_permissions_card") {
        Text(
            text = "Launcher permission audit",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.textPrimary
        )
        Text(
            text = "Live Android permission status used by Win11 Launcher features.",
            style = MaterialTheme.typography.bodySmall,
            color = winColors.textSecondary
        )
        Win11SubPageDivider()
        environmentInfo.permissionAudit.forEach { perm ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = perm.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = winColors.textPrimary
                    )
                    Text(
                        text = perm.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = winColors.textSecondary
                    )
                }
                Win11StatusBadge(text = perm.statusLabel, isActive = perm.isGranted)
            }
        }
        Win11SubPageDivider()
        Button(
            onClick = onOpenPrivacySettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("priv_permissions_system_button")
        ) {
            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Open Android Privacy Dashboard")
        }
    }
}

@Composable
private fun PrivacyLocationSubPage(
    environmentInfo: SettingsEnvironmentInfo,
    onOpenLocationSettings: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Win11SubPageCard(testTag = "priv_location_card") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Device location services",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary
                )
                Text(
                    text = "Used by Android to expose Wi-Fi SSID names and nearby scan results",
                    style = MaterialTheme.typography.bodySmall,
                    color = winColors.textSecondary
                )
            }
            Win11StatusBadge(
                text = if (environmentInfo.isLocationEnabled) "On" else "Off",
                isActive = environmentInfo.isLocationEnabled
            )
        }
        Win11SubPageDivider()
        Win11SubPageInfoRow(
            icon = Icons.Rounded.LocationOn,
            label = "GPS & Network Location",
            value = if (environmentInfo.isLocationEnabled) "Enabled" else "Disabled"
        )
        Button(
            onClick = onOpenLocationSettings,
            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
            modifier = Modifier.testTag("priv_location_system_button")
        ) {
            Text("Open Android Location Settings")
        }
    }
}
