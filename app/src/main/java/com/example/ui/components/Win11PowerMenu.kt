package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.PowerAction
import com.example.ui.theme.LocalWin11Colors

private fun PowerAction.icon(): ImageVector = when (this) {
    PowerAction.SHUTDOWN -> Icons.Rounded.PowerSettingsNew
    PowerAction.RESTART -> Icons.Rounded.RestartAlt
    PowerAction.RECOVERY -> Icons.Rounded.Build
    PowerAction.BOOTLOADER -> Icons.Rounded.Memory
    PowerAction.DOWNLOAD -> Icons.Rounded.Download
    PowerAction.SOFT_REBOOT -> Icons.Rounded.Speed
    PowerAction.SAFE_MODE -> Icons.Rounded.Security
}

@Composable
fun Win11PowerMenuDropdown(
    expanded: Boolean,
    isRootDetected: Boolean,
    fallbackHomeLabel: String?,
    onDismiss: () -> Unit,
    onLockClick: () -> Unit,
    onPowerActionSelect: (PowerAction) -> Unit,
    onRefreshClick: () -> Unit,
    onHomeSettingsClick: () -> Unit,
    onSwitchToSystemHome: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    var showAdvanced by remember(expanded) { mutableStateOf(false) }

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = winColors.micaSurface,
        modifier = Modifier
            .width(268.dp)
            .border(1.dp, winColors.border, RoundedCornerShape(10.dp))
            .testTag("start_power_menu")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            PowerMenuRow(
                icon = Icons.Rounded.Lock,
                label = "Lock",
                iconTint = winColors.textPrimary,
                testTag = "power_menu_lock",
                onClick = onLockClick
            )
            PowerMenuRow(
                icon = PowerAction.SHUTDOWN.icon(),
                label = PowerAction.SHUTDOWN.label,
                iconTint = MaterialTheme.colorScheme.error,
                testTag = "power_menu_shutdown",
                onClick = { onPowerActionSelect(PowerAction.SHUTDOWN) }
            )
            PowerMenuRow(
                icon = PowerAction.RESTART.icon(),
                label = PowerAction.RESTART.label,
                iconTint = winColors.textPrimary,
                testTag = "power_menu_restart",
                onClick = { onPowerActionSelect(PowerAction.RESTART) }
            )

            // Collapsible Advanced Reboot (optional root)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { showAdvanced = !showAdvanced }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("power_menu_advanced_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Build,
                    contentDescription = null,
                    tint = winColors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Advanced reboot",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    ),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                RootStatusChip(isRootDetected = isRootDetected)
                Icon(
                    imageVector = if (showAdvanced) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (showAdvanced) "Tutup Advanced reboot" else "Buka Advanced reboot",
                    tint = winColors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            AnimatedVisibility(
                visible = showAdvanced,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp, bottom = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(winColors.cardSurface.copy(alpha = 0.6f))
                        .padding(vertical = 2.dp)
                ) {
                    val advancedActions = listOf(
                        PowerAction.RECOVERY to "power_menu_recovery",
                        PowerAction.BOOTLOADER to "power_menu_bootloader",
                        PowerAction.DOWNLOAD to "power_menu_download",
                        PowerAction.SOFT_REBOOT to "power_menu_soft_reboot",
                        PowerAction.SAFE_MODE to "power_menu_safe_mode"
                    )
                    advancedActions.forEach { (action, tag) ->
                        PowerMenuRow(
                            icon = action.icon(),
                            label = action.label,
                            iconTint = winColors.accent,
                            compact = true,
                            testTag = tag,
                            onClick = { onPowerActionSelect(action) }
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = winColors.subtleBorder,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )

            PowerMenuRow(
                icon = Icons.Rounded.Refresh,
                label = "Refresh apps",
                iconTint = winColors.textSecondary,
                testTag = "power_menu_refresh_apps",
                onClick = onRefreshClick
            )
            PowerMenuRow(
                icon = Icons.Rounded.Apps,
                label = "Default Home App (Aman)",
                iconTint = winColors.textSecondary,
                testTag = "power_menu_default_home",
                onClick = onHomeSettingsClick
            )
            if (!fallbackHomeLabel.isNullOrBlank()) {
                PowerMenuRow(
                    icon = Icons.AutoMirrored.Rounded.ExitToApp,
                    label = "Kembali ke $fallbackHomeLabel",
                    iconTint = winColors.accent,
                    testTag = "power_menu_fallback_home",
                    onClick = onSwitchToSystemHome
                )
            }
        }
    }
}

@Composable
private fun PowerMenuRow(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    testTag: String,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = 6.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(if (compact) 17.dp else 18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = if (compact) 12.5.sp else 13.sp,
                fontWeight = FontWeight.Normal
            ),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun RootStatusChip(isRootDetected: Boolean) {
    val winColors = LocalWin11Colors.current
    val dotColor = if (isRootDetected) MaterialTheme.colorScheme.tertiary else winColors.textSecondary
    val bgColor = if (isRootDetected) {
        winColors.accent.copy(alpha = 0.14f)
    } else {
        winColors.cardSurface
    }
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .border(1.dp, winColors.subtleBorder, CircleShape)
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .testTag("power_root_status_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = if (isRootDetected) "Root" else "Non-root",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (isRootDetected) winColors.textPrimary else winColors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun Win11PowerConfirmDialog(
    action: PowerAction,
    isRootDetected: Boolean,
    isExecuting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val isDestructive = action == PowerAction.SHUTDOWN
    val shape = RoundedCornerShape(12.dp)

    Dialog(
        onDismissRequest = { if (!isExecuting) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isExecuting,
            dismissOnClickOutside = !isExecuting
        )
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .shadow(24.dp, shape)
                .border(1.dp, winColors.border, shape)
                .testTag("power_confirm_dialog"),
            shape = shape,
            color = winColors.micaSurface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isDestructive) MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                else winColors.accent.copy(alpha = 0.14f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = action.icon(),
                            contentDescription = null,
                            tint = if (isDestructive) MaterialTheme.colorScheme.error else winColors.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Konfirmasi ${action.label}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        RootStatusChip(isRootDetected = isRootDetected)
                    }
                }

                Text(
                    text = action.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                    color = winColors.textSecondary
                )

                if (!isRootDetected) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = winColors.cardSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = if (action.isAdvancedRoot) {
                                "Biner su tidak terdeteksi. Mode ini memerlukan perangkat root (Magisk / KernelSU / APatch)."
                            } else {
                                "Tanpa root atau layanan Aksesibilitas, Android membatasi aksi ini. Jika gagal, tahan tombol Power fisik perangkat Anda."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                            color = winColors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isExecuting,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("power_confirm_cancel")
                    ) {
                        Text("Batal", color = winColors.textPrimary)
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = !isExecuting,
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDestructive) MaterialTheme.colorScheme.error else winColors.accent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("power_confirm_proceed")
                    ) {
                        if (isExecuting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Memproses...")
                        } else {
                            Text(action.confirmButtonLabel)
                        }
                    }
                }
            }
        }
    }
}
