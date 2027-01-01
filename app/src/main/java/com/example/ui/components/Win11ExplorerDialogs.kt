package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.model.ExplorerItem
import com.example.model.ExplorerPreviewState
import com.example.model.ExplorerPropertiesInfo
import com.example.ui.theme.LocalWin11Colors
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExplorerItemIcon(
    item: ExplorerItem,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Win11FolderOrItemIcon(item = item, size = size, modifier = modifier)
}

@Composable
fun ExplorerNameInputDialog(
    title: String,
    label: String,
    initialValue: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var text by remember { mutableStateOf(initialValue) }
    val shape = RoundedCornerShape(12.dp)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = shape,
            color = winColors.micaSurface,
            modifier = Modifier.border(1.dp, winColors.border, shape)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = winColors.textPrimary
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(label) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = winColors.textSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                        colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft)
                    ) {
                        Text(confirmText)
                    }
                }
            }
        }
    }
}

@Composable
fun ExplorerPropertiesDialog(
    properties: ExplorerPropertiesInfo,
    onCopyPath: () -> Unit,
    onDismiss: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(12.dp)
    val bytesText = NumberFormat.getNumberInstance(Locale.getDefault()).format(properties.sizeBytes)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = shape,
            color = winColors.micaSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, winColors.border, shape)
                .testTag("explorer_properties_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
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
                        if (properties.isDirectory) {
                            Win11BadgedFolderIcon(variant = folderVariantForName(properties.name), size = 28.dp)
                        } else {
                            Icon(Icons.Rounded.Folder, contentDescription = null, tint = winColors.accent, modifier = Modifier.size(26.dp))
                        }
                        Text(
                            text = "${properties.name} Properties",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = winColors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = winColors.subtleBorder)

                PropRow("Type", properties.kindLabel)
                PropRow("Location", properties.locationLabel)
                PropRow("Full path", properties.fullPath)
                PropRow(
                    "Size",
                    "${formatExplorerBytes(properties.sizeBytes, false)} ($bytesText bytes)"
                )
                if (properties.isDirectory) {
                    PropRow("Contains", "${properties.containsFiles} Files, ${properties.containsFolders} Folders")
                }
                if (properties.lastModifiedMillis > 0L) {
                    PropRow("Modified", formatExplorerDate(properties.lastModifiedMillis))
                }
                if (properties.mimeType.isNotBlank()) {
                    PropRow("MIME type", properties.mimeType)
                }
                PropRow(
                    "Attributes",
                    buildList {
                        add(if (properties.isWritable) "Read / Write" else "Read-only")
                        if (properties.isHidden) add("Hidden")
                    }.joinToString(", ")
                )

                HorizontalDivider(color = winColors.subtleBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(onClick = onCopyPath) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy path")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft)
                    ) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
private fun PropRow(label: String, value: String) {
    val winColors = LocalWin11Colors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            color = winColors.textSecondary,
            modifier = Modifier.width(82.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = winColors.textPrimary,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ExplorerPreviewDialog(
    preview: ExplorerPreviewState,
    onDismiss: () -> Unit,
    onSaveText: (String) -> Unit,
    onOpenExternally: (ExplorerItem) -> Unit,
    onSetAsWallpaper: (ExplorerItem) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var textDraft by remember(preview.item.id) { mutableStateOf(preview.textContent.orEmpty()) }
    val shape = RoundedCornerShape(14.dp)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = shape,
            color = winColors.micaSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, winColors.border, shape)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        ExplorerItemIcon(item = preview.item, size = 24.dp)
                        Text(
                            text = preview.item.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = winColors.textPrimary, modifier = Modifier.size(18.dp))
                    }
                }

                HorizontalDivider(color = winColors.subtleBorder)

                if (preview.imageUriString != null) {
                    AsyncImage(
                        model = preview.imageUriString,
                        contentDescription = preview.item.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp, max = 320.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onOpenExternally(preview.item) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open App")
                        }
                        Button(
                            onClick = { onSetAsWallpaper(preview.item) },
                            colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Wallpaper")
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = textDraft,
                        onValueChange = { textDraft = it },
                        readOnly = !preview.isEditableText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(onClick = { onOpenExternally(preview.item) }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open App")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (preview.isEditableText) {
                            Button(
                                onClick = { onSaveText(textDraft) },
                                colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft)
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun formatExplorerBytes(bytes: Long, isDirectory: Boolean): String {
    if (isDirectory) return "$bytes items"
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.getDefault(), "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.getDefault(), "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.getDefault(), "%.2f GB", gb)
}

fun formatExplorerDate(millis: Long): String {
    if (millis <= 0L) return "—"
    return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(millis))
}
