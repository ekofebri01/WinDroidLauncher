package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.DesktopIconSize
import com.example.model.LauncherPreferences
import com.example.ui.theme.LocalWin11Colors
import kotlin.math.roundToInt

private data class DefaultDesktopIconOption(
    val id: String,
    val title: String,
    val subtitle: String
)

private val DefaultDesktopIconOptions = listOf(
    DefaultDesktopIconOption("sys_this_pc", "This PC", "Akses drive dan info perangkat"),
    DefaultDesktopIconOption("sys_user_files", "File Explorer", "Folder pribadi & dokumen"),
    DefaultDesktopIconOption("sys_browser", "Edge", "Browser default perangkat"),
    DefaultDesktopIconOption("sys_personalize", "Personalize (Pengaturan)", "Bisa disembunyikan dari desktop"),
    DefaultDesktopIconOption("sys_recycle_bin", "Recycle Bin", "Daftar & pengelola aplikasi")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Win11DesktopLayoutDialog(
    preferences: LauncherPreferences,
    shortcutCountsByPage: List<Int> = emptyList(),
    widgetCountsByPage: List<Int> = emptyList(),
    onSelectDesktopPage: (Int) -> Unit = {},
    onAddDesktopPage: () -> Unit = {},
    onRenameDesktopPage: (Int, String) -> Unit = { _, _ -> },
    onRemoveDesktopPage: (Int) -> Unit = {},
    onSetGridColumns: (Int) -> Unit,
    onSetGridRows: (Int) -> Unit,
    onSetDesktopScale: (Float) -> Unit,
    onSetIconSize: (DesktopIconSize) -> Unit,
    onSetDefaultShortcutVisible: (String, Boolean) -> Unit,
    onResetDefaults: () -> Unit,
    onDismiss: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(14.dp)
    var editingPageIndex by remember { mutableStateOf<Int?>(null) }
    var editingPageTitle by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .widthIn(min = 300.dp, max = 460.dp)
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .shadow(24.dp, shape)
                .border(1.dp, winColors.border, shape)
                .testTag("win11_desktop_layout_dialog"),
            shape = shape,
            color = winColors.micaSurface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = winColors.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Grid, Ukuran & Ikon Desktop",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = winColors.textPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("desktop_layout_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup pengaturan desktop",
                            tint = winColors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                HorizontalDivider(color = winColors.subtleBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 0. Halaman Desktop
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LayoutSectionLabel("Halaman Desktop (${preferences.desktopPages.size}/8)")
                        if (preferences.desktopPages.size < 8) {
                            OutlinedButton(
                                onClick = onAddDesktopPage,
                                modifier = Modifier.testTag("desktop_layout_add_page_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tambah Halaman")
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        preferences.desktopPages.forEachIndexed { index, page ->
                            val isActive = index == preferences.activeDesktopPage
                            val iconCount = shortcutCountsByPage.getOrElse(index) { 0 }
                            val widgetCount = widgetCountsByPage.getOrElse(index) { 0 }
                            val rowShape = RoundedCornerShape(8.dp)

                            if (editingPageIndex == index) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(rowShape)
                                        .background(winColors.cardSurface)
                                        .border(1.dp, winColors.accent, rowShape)
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    OutlinedTextField(
                                        value = editingPageTitle,
                                        onValueChange = { editingPageTitle = it },
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("desktop_layout_rename_input_$index")
                                    )
                                    IconButton(
                                        onClick = {
                                            val clean = editingPageTitle.trim()
                                            if (clean.isNotEmpty()) {
                                                onRenameDesktopPage(index, clean)
                                            }
                                            editingPageIndex = null
                                        },
                                        modifier = Modifier.testTag("desktop_layout_rename_save_$index")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Simpan nama halaman",
                                            tint = winColors.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .clip(rowShape)
                                        .background(
                                            if (isActive) winColors.accent.copy(alpha = 0.16f) else winColors.cardSurface
                                        )
                                        .border(
                                            width = if (isActive) 1.5.dp else 1.dp,
                                            color = if (isActive) winColors.accent else winColors.subtleBorder,
                                            shape = rowShape
                                        )
                                        .clickable { onSelectDesktopPage(index) }
                                        .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                        .testTag("desktop_layout_page_row_$index"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isActive) "${page.title} (Aktif)" else page.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Medium
                                            ),
                                            color = if (isActive) winColors.accent else winColors.textPrimary
                                        )
                                        Text(
                                            text = "$iconCount ikon • $widgetCount widget",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                            color = winColors.textSecondary
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingPageIndex = index
                                            editingPageTitle = page.title
                                        },
                                        modifier = Modifier.testTag("desktop_layout_rename_page_$index")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Edit,
                                            contentDescription = "Ubah nama ${page.title}",
                                            tint = winColors.textSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    if (preferences.desktopPages.size > 1) {
                                        IconButton(
                                            onClick = { onRemoveDesktopPage(index) },
                                            modifier = Modifier.testTag("desktop_layout_remove_page_$index")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Hapus ${page.title}",
                                                tint = Color(0xFFFF7B72),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = winColors.subtleBorder)

                    // 1. Jumlah Grid Desktop
                    LayoutSectionLabel("Jumlah Grid Desktop")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val presets = listOf(
                            Triple("Auto", 0, 0) to "desktop_grid_preset_auto",
                            Triple("4 × 5", 4, 5) to "desktop_grid_preset_4x5",
                            Triple("5 × 6", 5, 6) to "desktop_grid_preset_5x6",
                            Triple("6 × 7", 6, 7) to "desktop_grid_preset_6x7"
                        )
                        presets.forEach { (preset, tag) ->
                            val (label, cols, rows) = preset
                            val selected = preferences.desktopGridColumns == cols &&
                                preferences.desktopGridRows == rows
                            LayoutChoiceChip(
                                label = label,
                                selected = selected,
                                testTag = tag,
                                onClick = {
                                    onSetGridColumns(cols)
                                    onSetGridRows(rows)
                                }
                            )
                        }
                    }

                    GridStepperRow(
                        label = "Kolom grid",
                        valueText = if (preferences.desktopGridColumns == 0) "Auto" else "${preferences.desktopGridColumns} kolom",
                        canDecrease = preferences.desktopGridColumns != 0,
                        canIncrease = preferences.desktopGridColumns < 8,
                        valueTestTag = "desktop_grid_cols_value",
                        minusTestTag = "desktop_grid_cols_minus",
                        plusTestTag = "desktop_grid_cols_plus",
                        onDecrease = {
                            val next = when {
                                preferences.desktopGridColumns <= 3 -> 0
                                else -> preferences.desktopGridColumns - 1
                            }
                            onSetGridColumns(next)
                        },
                        onIncrease = {
                            val next = when {
                                preferences.desktopGridColumns == 0 -> 3
                                else -> (preferences.desktopGridColumns + 1).coerceAtMost(8)
                            }
                            onSetGridColumns(next)
                        }
                    )

                    GridStepperRow(
                        label = "Baris per kolom",
                        valueText = if (preferences.desktopGridRows == 0) "Auto" else "${preferences.desktopGridRows} baris",
                        canDecrease = preferences.desktopGridRows != 0,
                        canIncrease = preferences.desktopGridRows < 8,
                        valueTestTag = "desktop_grid_rows_value",
                        minusTestTag = "desktop_grid_rows_minus",
                        plusTestTag = "desktop_grid_rows_plus",
                        onDecrease = {
                            val next = when {
                                preferences.desktopGridRows <= 3 -> 0
                                else -> preferences.desktopGridRows - 1
                            }
                            onSetGridRows(next)
                        },
                        onIncrease = {
                            val next = when {
                                preferences.desktopGridRows == 0 -> 3
                                else -> (preferences.desktopGridRows + 1).coerceAtMost(8)
                            }
                            onSetGridRows(next)
                        }
                    )

                    HorizontalDivider(color = winColors.subtleBorder)

                    // 2. Ukuran Desktop & Ikon
                    val scalePercent = (preferences.desktopScale * 100f).roundToInt()
                    LayoutSectionLabel("Ukuran Desktop ($scalePercent%)")

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DesktopIconSize.entries.forEach { size ->
                            LayoutChoiceChip(
                                label = size.label,
                                selected = preferences.desktopIconSize == size,
                                testTag = "desktop_icon_size_chip_${size.name}",
                                onClick = { onSetIconSize(size) }
                            )
                        }
                    }

                    Slider(
                        value = preferences.desktopScale,
                        onValueChange = { onSetDesktopScale(it) },
                        valueRange = 0.75f..1.40f,
                        colors = SliderDefaults.colors(
                            thumbColor = winColors.accent,
                            activeTrackColor = winColors.accent,
                            inactiveTrackColor = winColors.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("desktop_scale_slider")
                    )

                    HorizontalDivider(color = winColors.subtleBorder)

                    // 3. Tampilkan / Sembunyikan Ikon Desktop
                    LayoutSectionLabel("Ikon di Desktop")
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DefaultDesktopIconOptions.forEach { option ->
                            val isVisible = !preferences.hiddenDefaultShortcuts.contains(option.id)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(winColors.cardSurface)
                                    .border(1.dp, winColors.subtleBorder, RoundedCornerShape(8.dp))
                                    .clickable { onSetDefaultShortcutVisible(option.id, !isVisible) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = option.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = winColors.textPrimary
                                    )
                                    Text(
                                        text = option.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = winColors.textSecondary
                                    )
                                }
                                Switch(
                                    checked = isVisible,
                                    onCheckedChange = { checked ->
                                        onSetDefaultShortcutVisible(option.id, checked)
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = winColors.micaSurface,
                                        checkedTrackColor = winColors.accent
                                    ),
                                    modifier = Modifier.testTag("desktop_icon_toggle_${option.id}")
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = winColors.subtleBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onResetDefaults,
                        modifier = Modifier.testTag("desktop_layout_reset_button")
                    ) {
                        Text("Reset")
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = winColors.accentSoft),
                        modifier = Modifier.testTag("desktop_layout_done_button")
                    ) {
                        Text(
                            text = "Selesai",
                            color = if (winColors.isDark) Color.White else Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LayoutSectionLabel(text: String) {
    val winColors = LocalWin11Colors.current
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        ),
        color = winColors.textPrimary
    )
}

@Composable
private fun LayoutChoiceChip(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(if (selected) winColors.accent.copy(alpha = 0.22f) else winColors.cardSurface)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) winColors.accent else winColors.subtleBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = if (selected) winColors.accent else winColors.textPrimary
        )
    }
}

@Composable
private fun GridStepperRow(
    label: String,
    valueText: String,
    canDecrease: Boolean,
    canIncrease: Boolean,
    valueTestTag: String,
    minusTestTag: String,
    plusTestTag: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    val shape = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(shape)
            .background(winColors.cardSurface)
            .border(1.dp, winColors.subtleBorder, shape)
            .padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
            color = winColors.textPrimary,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDecrease,
            enabled = canDecrease,
            modifier = Modifier.testTag(minusTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.Remove,
                contentDescription = "Kurangi $label",
                tint = if (canDecrease) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = valueText,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = winColors.accent,
            modifier = Modifier.testTag(valueTestTag)
        )
        Spacer(modifier = Modifier.width(2.dp))
        IconButton(
            onClick = onIncrease,
            enabled = canIncrease,
            modifier = Modifier.testTag(plusTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Tambah $label",
                tint = if (canIncrease) winColors.textPrimary else winColors.textSecondary.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
