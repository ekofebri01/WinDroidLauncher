package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.WorkOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalWin11Colors

@Composable
fun Win11UserAvatar(
    avatarUri: String?,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(winColors.accent.copy(alpha = 0.18f))
            .border(1.dp, winColors.accent.copy(alpha = 0.38f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (!avatarUri.isNullOrBlank()) {
            AsyncImage(
                model = avatarUri,
                contentDescription = "User Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "User Avatar",
                tint = winColors.accent,
                modifier = Modifier.size(size * 0.6f)
            )
        }
    }
}

@Composable
fun Win11AccountFlyoutMenu(
    expanded: Boolean,
    userName: String,
    userAvatarUri: String?,
    hasWorkProfile: Boolean,
    isWorkProfilePaused: Boolean,
    fallbackHomeLabel: String?,
    onDismiss: () -> Unit,
    onEditNameClick: () -> Unit,
    onPickAvatarClick: () -> Unit,
    onClearAvatarClick: () -> Unit,
    onOpenAccountSettings: () -> Unit,
    onOpenSystemAccounts: () -> Unit,
    onOpenThisPc: () -> Unit,
    onToggleWorkProfilePaused: () -> Unit,
    onLockClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onSwitchToSystemHome: () -> Unit
) {
    val winColors = LocalWin11Colors.current

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = winColors.micaSurface,
        modifier = Modifier
            .width(284.dp)
            .testTag("start_account_flyout")
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            // Windows 11 Account Header Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(winColors.cardSurface.copy(alpha = if (winColors.isDark) 0.52f else 0.78f))
                    .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable {
                            onDismiss()
                            onPickAvatarClick()
                        }
                        .testTag("account_menu_avatar"),
                    contentAlignment = Alignment.Center
                ) {
                    Win11UserAvatar(avatarUri = userAvatarUri, size = 44.dp)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(winColors.micaSurface)
                            .border(1.dp, winColors.subtleBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhotoCamera,
                            contentDescription = "Change account picture",
                            tint = winColors.accent,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Local Account • Administrator",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = winColors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = {
                        onDismiss()
                        onEditNameClick()
                    },
                    modifier = Modifier.testTag("account_menu_edit_name")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Rename account",
                        tint = winColors.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            if (!userAvatarUri.isNullOrBlank()) {
                AccountFlyoutRow(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Remove account picture",
                    testTag = "account_menu_remove_avatar",
                    onClick = {
                        onDismiss()
                        onClearAvatarClick()
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
            Spacer(modifier = Modifier.height(4.dp))

            AccountFlyoutRow(
                icon = Icons.Rounded.ManageAccounts,
                label = "Change account settings",
                testTag = "account_menu_settings",
                onClick = {
                    onDismiss()
                    onOpenAccountSettings()
                }
            )
            AccountFlyoutRow(
                icon = Icons.Rounded.AccountCircle,
                label = "System accounts (Android)",
                testTag = "account_menu_system_accounts",
                onClick = {
                    onDismiss()
                    onOpenSystemAccounts()
                }
            )
            AccountFlyoutRow(
                icon = Icons.Rounded.Computer,
                label = "This PC & storage",
                testTag = "account_menu_this_pc",
                onClick = {
                    onDismiss()
                    onOpenThisPc()
                }
            )

            if (hasWorkProfile) {
                AccountFlyoutRow(
                    icon = if (isWorkProfilePaused) Icons.Rounded.WorkOff else Icons.Rounded.Work,
                    label = if (isWorkProfilePaused) "Resume Work Profile" else "Pause Work Profile",
                    trailingBadge = if (isWorkProfilePaused) "Paused" else "Active",
                    accentTrailing = isWorkProfilePaused,
                    testTag = "account_menu_work_profile",
                    onClick = {
                        onDismiss()
                        onToggleWorkProfilePaused()
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
            Spacer(modifier = Modifier.height(4.dp))

            AccountFlyoutRow(
                icon = Icons.Rounded.Lock,
                label = "Lock",
                testTag = "account_menu_lock",
                onClick = {
                    onDismiss()
                    onLockClick()
                }
            )
            AccountFlyoutRow(
                icon = Icons.AutoMirrored.Rounded.Logout,
                label = "Sign out",
                testTag = "account_menu_sign_out",
                onClick = {
                    onDismiss()
                    onSignOutClick()
                }
            )

            if (!fallbackHomeLabel.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(thickness = 1.dp, color = winColors.subtleBorder)
                Spacer(modifier = Modifier.height(4.dp))
                AccountFlyoutRow(
                    icon = Icons.AutoMirrored.Rounded.ExitToApp,
                    label = "Kembali ke $fallbackHomeLabel",
                    iconTint = winColors.accent,
                    testTag = "account_menu_switch_home",
                    onClick = {
                        onDismiss()
                        onSwitchToSystemHome()
                    }
                )
            }
        }
    }
}

@Composable
private fun AccountFlyoutRow(
    icon: ImageVector,
    label: String,
    testTag: String,
    trailingBadge: String? = null,
    accentTrailing: Boolean = false,
    iconTint: Color? = null,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint ?: winColors.textPrimary,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            color = winColors.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!trailingBadge.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        if (accentTrailing) winColors.accent.copy(alpha = 0.2f)
                        else winColors.cardSurface
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (accentTrailing) winColors.accent else winColors.textSecondary
                )
            }
        }
    }
}

@Composable
fun Win11EditAccountDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var draftName by remember(currentName) { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = winColors.micaSurface,
        title = {
            Text(
                text = "Edit Account Name",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = winColors.textPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Local Account • Administrator",
                    style = MaterialTheme.typography.labelSmall,
                    color = winColors.textSecondary
                )
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    label = { Text("Display name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_account_name_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(draftName.trim().ifEmpty { "Administrator" })
                    onDismiss()
                },
                modifier = Modifier.testTag("edit_account_name_save")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = winColors.textPrimary)
            }
        }
    )
}
