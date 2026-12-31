package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopIconSize
import com.example.model.DesktopPage
import com.example.model.DesktopShortcut
import com.example.ui.theme.LocalWin11Colors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11DesktopGrid(
    shortcuts: List<DesktopShortcut>,
    iconSize: DesktopIconSize,
    gridColumns: Int = 0,
    gridRows: Int = 0,
    desktopScale: Float = 1.0f,
    selectedShortcutId: String?,
    onDesktopTap: () -> Unit,
    onDesktopLongPress: () -> Unit,
    onShortcutTap: (DesktopShortcut) -> Unit,
    onShortcutLongPress: (DesktopShortcut) -> Unit,
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val clampedScale = desktopScale.coerceIn(0.75f, 1.40f)
    val canvasPadH = (12f * clampedScale).coerceIn(6f, 20f).dp
    val canvasPadV = (14f * clampedScale).coerceIn(6f, 22f).dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = null,
                indication = null,
                onClick = onDesktopTap,
                onLongClick = onDesktopLongPress
            )
            .padding(horizontal = canvasPadH, vertical = canvasPadV)
            .testTag("desktop_canvas")
    ) {
        val rowSpacing = (8f * clampedScale).coerceIn(4f, 14f).dp
        val colSpacing = (8f * clampedScale).coerceIn(4f, 14f).dp
        val baseCellWidth = (iconSize.cellWidthDp * clampedScale).dp
        val baseCellHeight = (iconSize.cellHeightDp * clampedScale).dp

        val effectiveCellWidth = if (gridColumns > 0) {
            ((maxWidth - colSpacing * (gridColumns - 1)) / gridColumns).coerceAtLeast(54.dp)
        } else {
            baseCellWidth
        }

        val rowsPerCol = if (gridRows > 0) {
            gridRows.coerceIn(3, 8)
        } else {
            ((maxHeight + rowSpacing) / (baseCellHeight + rowSpacing))
                .toInt()
                .coerceAtLeast(3)
        }

        val effectiveCellHeight = if (gridRows > 0) {
            ((maxHeight - rowSpacing * (rowsPerCol - 1)) / rowsPerCol)
                .coerceIn(58.dp, baseCellHeight * 1.35f)
        } else {
            baseCellHeight
        }

        val fitScale = minOf(
            clampedScale,
            (effectiveCellWidth.value / iconSize.cellWidthDp.toFloat()).coerceAtLeast(0.65f),
            (effectiveCellHeight.value / iconSize.cellHeightDp.toFloat()).coerceAtLeast(0.65f)
        )
        val renderedIconDp = (iconSize.iconDp * fitScale).coerceIn(24f, 76f).dp
        val baseFontSp = if (iconSize == DesktopIconSize.SMALL) 11f else 12f
        val renderedFontSp = (baseFontSp * fitScale.coerceIn(0.82f, 1.25f)).sp

        val columns = shortcuts.chunked(rowsPerCol)
        val totalGridWidth = if (columns.isEmpty()) {
            0.dp
        } else {
            effectiveCellWidth * columns.size + colSpacing * (columns.size - 1).coerceAtLeast(0)
        }
        val needsHorizontalScroll = totalGridWidth > maxWidth
        val horizontalScrollState = rememberScrollState()

        Row(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (needsHorizontalScroll) Modifier.horizontalScroll(horizontalScrollState) else Modifier
                ),
            horizontalArrangement = Arrangement.spacedBy(colSpacing),
            verticalAlignment = Alignment.Top
        ) {
            columns.forEach { columnItems ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(rowSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    columnItems.forEach { shortcut ->
                        val isSelected = shortcut.id == selectedShortcutId
                        DesktopShortcutTile(
                            shortcut = shortcut,
                            cellWidth = effectiveCellWidth,
                            cellHeight = effectiveCellHeight,
                            iconDp = renderedIconDp,
                            fontSp = renderedFontSp,
                            isSelected = isSelected,
                            selectionFill = winColors.selectionFill,
                            selectionBorder = winColors.selectionBorder,
                            onClick = { onShortcutTap(shortcut) },
                            onLongClick = { onShortcutLongPress(shortcut) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DesktopShortcutTile(
    shortcut: DesktopShortcut,
    cellWidth: androidx.compose.ui.unit.Dp,
    cellHeight: androidx.compose.ui.unit.Dp,
    iconDp: androidx.compose.ui.unit.Dp,
    fontSp: androidx.compose.ui.unit.TextUnit,
    isSelected: Boolean,
    selectionFill: Color,
    selectionBorder: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = Modifier
            .width(cellWidth)
            .height(cellHeight)
            .clip(shape)
            .background(if (isSelected) selectionFill else Color.Transparent, shape)
            .then(
                if (isSelected) Modifier.border(1.dp, selectionBorder, shape) else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("desktop_shortcut_${shortcut.id}"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            ShortcutIconView(
                shortcut = shortcut,
                size = iconDp
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = shortcut.label,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = fontSp,
                    shadow = Shadow(
                        color = Color(0xCC000000),
                        offset = Offset(0f, 1.5f),
                        blurRadius = 4f
                    )
                ),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun Win11DesktopPageIndicator(
    pages: List<DesktopPage>,
    activePageIndex: Int,
    onSelectPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (pages.size <= 1) return
    val winColors = LocalWin11Colors.current
    val pillShape = CircleShape
    val activeTitle = pages.getOrNull(activePageIndex)?.title ?: "Desktop ${activePageIndex + 1}"

    Surface(
        modifier = modifier
            .shadow(8.dp, pillShape)
            .border(1.dp, winColors.border, pillShape)
            .testTag("desktop_page_indicator"),
        shape = pillShape,
        color = winColors.micaSurface.copy(alpha = 0.86f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = activeTitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = winColors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 6.dp, end = 4.dp)
                    .testTag("desktop_page_active_title")
            )
            pages.forEachIndexed { index, page ->
                val selected = index == activePageIndex
                val dotWidth by animateDpAsState(
                    targetValue = if (selected) 20.dp else 7.dp,
                    label = "pageDotWidth"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (selected) winColors.accent else winColors.textSecondary.copy(alpha = 0.45f),
                    label = "pageDotColor"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectPage(index) }
                        .padding(horizontal = 4.dp, vertical = 8.dp)
                        .testTag("desktop_page_dot_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }
            if (pages.size < 8) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onAddPage)
                        .padding(4.dp)
                        .testTag("desktop_page_quick_add"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah halaman desktop",
                        tint = winColors.accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
