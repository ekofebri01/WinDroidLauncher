package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.model.DesktopGridCell
import com.example.model.DesktopIconSize
import com.example.model.DesktopPage
import com.example.model.DesktopShortcut
import com.example.ui.theme.LocalWin11Colors
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Resolves every shortcut on a desktop page to a unique (col, row) grid cell.
 * Shortcuts with saved positions are placed first (clamped to grid bounds);
 * unplaced or colliding shortcuts fill the first free cells in column-major order.
 */
internal fun resolveDesktopShortcutCells(
    shortcuts: List<DesktopShortcut>,
    savedPositions: Map<String, DesktopGridCell>,
    colCount: Int,
    rowCount: Int
): Map<String, DesktopGridCell> {
    val safeRows = rowCount.coerceAtLeast(1)
    val safeCols = colCount.coerceAtLeast(1)
    val result = LinkedHashMap<String, DesktopGridCell>(shortcuts.size)
    val occupied = HashSet<DesktopGridCell>(shortcuts.size)
    val unplaced = mutableListOf<DesktopShortcut>()

    // Pass 1: honor saved manual grid coordinates first
    shortcuts.forEach { shortcut ->
        val saved = savedPositions[shortcut.id]
        if (saved != null) {
            val clamped = DesktopGridCell(
                col = saved.col.coerceIn(0, safeCols - 1),
                row = saved.row.coerceIn(0, safeRows - 1)
            )
            if (occupied.add(clamped)) {
                result[shortcut.id] = clamped
            } else {
                unplaced.add(shortcut)
            }
        } else {
            unplaced.add(shortcut)
        }
    }

    // Pass 2: place remaining shortcuts into the first available cell (column-major)
    var scanCol = 0
    var scanRow = 0
    unplaced.forEach { shortcut ->
        while (occupied.contains(DesktopGridCell(scanCol, scanRow))) {
            scanRow++
            if (scanRow >= safeRows) {
                scanRow = 0
                scanCol++
            }
        }
        val cell = DesktopGridCell(scanCol, scanRow)
        occupied.add(cell)
        result[shortcut.id] = cell
    }

    return result
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11DesktopGrid(
    shortcuts: List<DesktopShortcut>,
    savedPositions: Map<String, DesktopGridCell> = emptyMap(),
    iconSize: DesktopIconSize,
    gridColumns: Int = 0,
    gridRows: Int = 0,
    desktopScale: Float = 1.0f,
    selectedShortcutId: String?,
    onDesktopTap: () -> Unit,
    onDesktopLongPress: () -> Unit,
    onShortcutTap: (DesktopShortcut) -> Unit,
    onShortcutLongPress: (DesktopShortcut) -> Unit,
    onMoveShortcutToCell: (
        shortcutId: String,
        targetCell: DesktopGridCell,
        currentResolvedPositions: Map<String, DesktopGridCell>
    ) -> Unit = { _, _, _ -> },
    onDraggingChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val winColors = LocalWin11Colors.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val clampedScale = desktopScale.coerceIn(0.75f, 1.40f)
    val canvasPadH = (12f * clampedScale).coerceIn(6f, 20f).dp
    val canvasPadV = (14f * clampedScale).coerceIn(6f, 22f).dp

    var draggingShortcutId by remember { mutableStateOf<String?>(null) }
    var dragOriginCell by remember { mutableStateOf<DesktopGridCell?>(null) }
    var hoveredCell by remember { mutableStateOf<DesktopGridCell?>(null) }
    var dragDeltaPx by remember { mutableStateOf(Offset.Zero) }
    var hasMovedPastSlop by remember { mutableStateOf(false) }

    val dragSlopPx = with(density) { 10.dp.toPx() }
    val currentOnTap by rememberUpdatedState(onShortcutTap)
    val currentOnLongPress by rememberUpdatedState(onShortcutLongPress)
    val currentOnMoveToCell by rememberUpdatedState(onMoveShortcutToCell)
    val currentOnDraggingChanged by rememberUpdatedState(onDraggingChanged)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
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

        val colsVisible = if (gridColumns > 0) {
            gridColumns.coerceIn(3, 8)
        } else {
            ((maxWidth + colSpacing) / (effectiveCellWidth + colSpacing))
                .toInt()
                .coerceAtLeast(2)
        }

        val minColsForItems = if (shortcuts.isEmpty()) {
            colsVisible
        } else {
            ceil(shortcuts.size.toFloat() / rowsPerCol.toFloat()).toInt().coerceAtLeast(1)
        }
        val gridColCount = maxOf(colsVisible, minColsForItems)

        val resolvedCells = remember(shortcuts, savedPositions, gridColCount, rowsPerCol) {
            resolveDesktopShortcutCells(
                shortcuts = shortcuts,
                savedPositions = savedPositions,
                colCount = gridColCount,
                rowCount = rowsPerCol
            )
        }
        val maxResolvedCol = resolvedCells.values.maxOfOrNull { it.col } ?: 0
        val renderedColCount = maxOf(gridColCount, maxResolvedCol + 1)

        val fitScale = minOf(
            clampedScale,
            (effectiveCellWidth.value / iconSize.cellWidthDp.toFloat()).coerceAtLeast(0.65f),
            (effectiveCellHeight.value / iconSize.cellHeightDp.toFloat()).coerceAtLeast(0.65f)
        )
        val renderedIconDp = (iconSize.iconDp * fitScale).coerceIn(24f, 76f).dp
        val baseFontSp = if (iconSize == DesktopIconSize.SMALL) 11f else 12f
        val renderedFontSp = (baseFontSp * fitScale.coerceIn(0.82f, 1.25f)).sp

        val cellWidthPx = with(density) { effectiveCellWidth.toPx() }
        val cellHeightPx = with(density) { effectiveCellHeight.toPx() }
        val colSpacingPx = with(density) { colSpacing.toPx() }
        val rowSpacingPx = with(density) { rowSpacing.toPx() }
        val stepXPx = cellWidthPx + colSpacingPx
        val stepYPx = cellHeightPx + rowSpacingPx

        val currentResolvedCells by rememberUpdatedState(resolvedCells)
        val currentGridColCount by rememberUpdatedState(renderedColCount)
        val currentRowsPerCol by rememberUpdatedState(rowsPerCol)
        val currentStepXPx by rememberUpdatedState(stepXPx)
        val currentStepYPx by rememberUpdatedState(stepYPx)
        val currentCellWidthPx by rememberUpdatedState(cellWidthPx)
        val currentCellHeightPx by rememberUpdatedState(cellHeightPx)

        val totalGridWidth = if (renderedColCount <= 0) {
            0.dp
        } else {
            effectiveCellWidth * renderedColCount + colSpacing * (renderedColCount - 1).coerceAtLeast(0)
        }
        val needsHorizontalScroll = totalGridWidth > maxWidth
        val horizontalScrollState = rememberScrollState()

        val canvasWidth = maxOf(maxWidth, totalGridWidth)
        val canvasHeight = maxOf(
            maxHeight,
            effectiveCellHeight * rowsPerCol + rowSpacing * (rowsPerCol - 1).coerceAtLeast(0)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(
                    state = horizontalScrollState,
                    enabled = needsHorizontalScroll
                )
        ) {
            Box(
                modifier = Modifier
                    .width(canvasWidth)
                    .height(canvasHeight)
            ) {
                // Layer 0: Sibling empty desktop surface beneath shortcuts so long-pressing an icon
                // never bubbles up to Desktop Options.
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .zIndex(0f)
                        .combinedClickable(
                            interactionSource = null,
                            indication = null,
                            onClick = onDesktopTap,
                            onLongClick = onDesktopLongPress
                        )
                        .testTag("desktop_background_surface")
                )

                // Layer 1: Snap-to-grid drop target highlight when actively dragging a shortcut
                Box(modifier = Modifier.fillMaxSize().zIndex(0.5f)) {
                    val activeTarget = hoveredCell
                    if (hasMovedPastSlop && draggingShortcutId != null && activeTarget != null) {
                        val targetX = (effectiveCellWidth + colSpacing) * activeTarget.col
                        val targetY = (effectiveCellHeight + rowSpacing) * activeTarget.row
                        val targetShape = RoundedCornerShape(10.dp)
                        val occupantExists = resolvedCells.entries.any {
                            it.key != draggingShortcutId && it.value == activeTarget
                        }
                        Box(
                            modifier = Modifier
                                .offset(x = targetX, y = targetY)
                                .width(effectiveCellWidth)
                                .height(effectiveCellHeight)
                                .clip(targetShape)
                                .background(
                                    color = if (occupantExists) {
                                        winColors.accent.copy(alpha = 0.22f)
                                    } else {
                                        winColors.selectionFill.copy(alpha = 0.34f)
                                    },
                                    shape = targetShape
                                )
                                .border(
                                    width = 1.5.dp,
                                    color = if (occupantExists) winColors.accent else winColors.selectionBorder,
                                    shape = targetShape
                                )
                                .semantics(mergeDescendants = true) {}
                                .testTag("desktop_drop_target")
                        )
                    }
                }

                // Layer 2: Render every shortcut at its resolved (col, row) cell inside its own Box
                // so overlay visibility changes above/below never reorder or detach pointerInput nodes
                Box(modifier = Modifier.fillMaxSize().zIndex(1f)) {
                    shortcuts.forEach { shortcut ->
                        val cell = resolvedCells[shortcut.id] ?: DesktopGridCell(0, 0)
                        val isSelected = shortcut.id == selectedShortcutId
                        val isBeingDragged = shortcut.id == draggingShortcutId
                        val isLifted = isBeingDragged && hasMovedPastSlop
                        val tileX = (effectiveCellWidth + colSpacing) * cell.col
                        val tileY = (effectiveCellHeight + rowSpacing) * cell.row

                        key(shortcut.id) {
                            val currentCell by rememberUpdatedState(cell)
                            val pressScale by animateFloatAsState(
                                targetValue = if (isBeingDragged && !hasMovedPastSlop) 1.05f else 1f,
                                animationSpec = spring(stiffness = 500f),
                                label = "shortcutPressScale"
                            )

                            Box(
                                modifier = Modifier
                                    .offset(x = tileX, y = tileY)
                                    .zIndex(if (isBeingDragged) 2f else 1f)
                                    .pointerInput(shortcut.id) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            val downPosition = down.position
                                            val downUptime = down.uptimeMillis
                                            val longPressMs = viewConfiguration.longPressTimeoutMillis
                                            var triggerChange: androidx.compose.ui.input.pointer.PointerInputChange? = null

                                            val preOutcome = withTimeoutOrNull(longPressMs) {
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == down.id }
                                                        ?: return@withTimeoutOrNull "CANCEL"
                                                    if (!change.pressed) {
                                                        if (change.uptimeMillis - downUptime >= longPressMs) {
                                                            change.consume()
                                                            return@withTimeoutOrNull "LONG_PRESS_UP"
                                                        }
                                                        change.consume()
                                                        return@withTimeoutOrNull "TAP"
                                                    }
                                                    if (change.uptimeMillis - downUptime >= longPressMs) {
                                                        triggerChange = change
                                                        return@withTimeoutOrNull "LONG_PRESS_MOVE"
                                                    }
                                                    if ((change.position - downPosition).getDistance() >
                                                        viewConfiguration.touchSlop
                                                    ) {
                                                        return@withTimeoutOrNull "SCROLL"
                                                    }
                                                }
                                            }
                                            when (preOutcome) {
                                                "TAP" -> {
                                                    currentOnTap(shortcut)
                                                    return@awaitEachGesture
                                                }
                                                "LONG_PRESS_UP" -> {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    currentOnLongPress(shortcut)
                                                    return@awaitEachGesture
                                                }
                                                "SCROLL", "CANCEL" -> return@awaitEachGesture
                                                else -> Unit
                                            }

                                            // Long-press active: start dragging or open context menu on stationary release
                                            down.consume()
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            val origin = currentCell
                                            draggingShortcutId = shortcut.id
                                            dragOriginCell = origin
                                            hoveredCell = origin
                                            dragDeltaPx = Offset.Zero
                                            hasMovedPastSlop = false
                                            currentOnDraggingChanged(true)

                                            var movedPastSlop = false
                                            var completedNormally = false

                                            fun handleDragChange(
                                                change: androidx.compose.ui.input.pointer.PointerInputChange
                                            ) {
                                                val totalDelta = change.position - downPosition
                                                dragDeltaPx = totalDelta
                                                if (!movedPastSlop && totalDelta.getDistance() >= dragSlopPx) {
                                                    movedPastSlop = true
                                                    hasMovedPastSlop = true
                                                }
                                                if (movedPastSlop) {
                                                    change.consume()
                                                    val centerX = origin.col * currentStepXPx +
                                                        currentCellWidthPx / 2f + totalDelta.x
                                                    val centerY = origin.row * currentStepYPx +
                                                        currentCellHeightPx / 2f + totalDelta.y
                                                    val nextTarget = DesktopGridCell(
                                                        col = (centerX / currentStepXPx).toInt()
                                                            .coerceIn(0, (currentGridColCount - 1).coerceAtLeast(0)),
                                                        row = (centerY / currentStepYPx).toInt()
                                                            .coerceIn(0, (currentRowsPerCol - 1).coerceAtLeast(0))
                                                    )
                                                    if (nextTarget != hoveredCell) {
                                                        hoveredCell = nextTarget
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                }
                                            }

                                            try {
                                                triggerChange?.let { handleDragChange(it) }
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val change = event.changes.firstOrNull { it.id == down.id }
                                                        ?: break
                                                    if (!change.pressed) {
                                                        change.consume()
                                                        completedNormally = true
                                                        break
                                                    }
                                                    handleDragChange(change)
                                                }
                                            } finally {
                                                val target = hoveredCell ?: origin
                                                val snapshot = currentResolvedCells

                                                draggingShortcutId = null
                                                dragOriginCell = null
                                                hoveredCell = null
                                                dragDeltaPx = Offset.Zero
                                                hasMovedPastSlop = false
                                                currentOnDraggingChanged(false)

                                                if (completedNormally) {
                                                    if (!movedPastSlop) {
                                                        currentOnLongPress(shortcut)
                                                    } else {
                                                        currentOnMoveToCell(shortcut.id, target, snapshot)
                                                    }
                                                }
                                            }
                                        }
                                    }
                            ) {
                                DesktopShortcutTile(
                                    shortcut = shortcut,
                                    cellWidth = effectiveCellWidth,
                                    cellHeight = effectiveCellHeight,
                                    iconDp = renderedIconDp,
                                    fontSp = renderedFontSp,
                                    isSelected = isSelected || isBeingDragged,
                                    selectionFill = winColors.selectionFill,
                                    selectionBorder = winColors.selectionBorder,
                                    modifier = Modifier
                                        .alpha(if (isLifted) 0.20f else 1f)
                                        .graphicsLayer {
                                            scaleX = pressScale
                                            scaleY = pressScale
                                        }
                                        .semantics(mergeDescendants = true) {
                                            onClick(label = shortcut.label) {
                                                currentOnTap(shortcut)
                                                true
                                            }
                                            onLongClick(label = "Menu ${shortcut.label}") {
                                                currentOnLongPress(shortcut)
                                                true
                                            }
                                        }
                                )
                            }
                        }
                }
                }

                // Layer 3: Floating drag ghost following the pointer above all grid items
                Box(modifier = Modifier.fillMaxSize().zIndex(20f)) {
                    val draggedShortcut = draggingShortcutId?.let { id ->
                        shortcuts.firstOrNull { it.id == id }
                    }
                    val originCell = dragOriginCell
                    if (hasMovedPastSlop && draggedShortcut != null && originCell != null) {
                    val baseXPx = originCell.col * stepXPx
                    val baseYPx = originCell.row * stepYPx
                    val ghostShape = RoundedCornerShape(10.dp)
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (baseXPx + dragDeltaPx.x).roundToInt(),
                                    y = (baseYPx + dragDeltaPx.y).roundToInt()
                                )
                            }
                            .width(effectiveCellWidth)
                            .height(effectiveCellHeight)
                            .zIndex(20f)
                            .graphicsLayer {
                                scaleX = 1.08f
                                scaleY = 1.08f
                                alpha = 0.92f
                            }
                            .shadow(14.dp, ghostShape)
                            .clip(ghostShape)
                            .background(winColors.micaSurface.copy(alpha = 0.55f), ghostShape)
                            .border(1.dp, winColors.selectionBorder, ghostShape)
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                            .semantics(mergeDescendants = true) {}
                            .testTag("desktop_drag_ghost"),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Top
                        ) {
                            ShortcutIconView(
                                shortcut = draggedShortcut,
                                size = renderedIconDp
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Text(
                                text = draggedShortcut.label,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = renderedFontSp,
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
                }
            }
        }
    }
}

@Composable
private fun DesktopShortcutTile(
    shortcut: DesktopShortcut,
    cellWidth: Dp,
    cellHeight: Dp,
    iconDp: Dp,
    fontSp: TextUnit,
    isSelected: Boolean,
    selectionFill: Color,
    selectionBorder: Color,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .width(cellWidth)
            .height(cellHeight)
            .clip(shape)
            .background(if (isSelected) selectionFill else Color.Transparent, shape)
            .then(
                if (isSelected) Modifier.border(1.dp, selectionBorder, shape) else Modifier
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
