package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.FileItemKind

enum class Win11FolderVariant {
    DEFAULT,
    DESKTOP,
    DOWNLOADS,
    DOCUMENTS,
    PICTURES,
    MUSIC,
    VIDEOS
}

@Composable
fun Win11HomeFluentIcon(modifier: Modifier = Modifier, size: Dp = 18.dp) {
    // Classic Windows 10 Quick access cyan-blue star
    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.48f
        val innerR = outerR * 0.43f
        val star = Path()
        for (i in 0 until 10) {
            val angleRad = Math.toRadians((-90.0 + i * 36.0))
            val r = if (i % 2 == 0) outerR else innerR
            val x = cx + (r * kotlin.math.cos(angleRad)).toFloat()
            val y = cy + (r * kotlin.math.sin(angleRad)).toFloat()
            if (i == 0) star.moveTo(x, y) else star.lineTo(x, y)
        }
        star.close()

        drawPath(
            path = star,
            brush = Brush.verticalGradient(
                listOf(Color(0xFF42C5FF), Color(0xFF0091EA))
            )
        )
        drawPath(
            path = star,
            color = Color(0xFF006FB9),
            style = Stroke(width = (this.size.minDimension * 0.055f).coerceAtLeast(0.8f), join = StrokeJoin.Round)
        )
    }
}

@Composable
fun Win11BadgedFolderIcon(
    variant: Win11FolderVariant = Win11FolderVariant.DEFAULT,
    size: Dp = 20.dp,
    modifier: Modifier = Modifier,
    showSyncBadge: Boolean = false
) {
    val folderBack = Color(0xFFE0B44A)
    val folderTop = Color(0xFFFFE58A)
    val folderBottom = Color(0xFFF3C655)
    val folderBorder = Color(0xFFD1A23A)

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Classic standing/slightly open Windows 10 golden-yellow back flap
        val backPath = Path().apply {
            moveTo(w * 0.08f, h * 0.14f)
            lineTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.44f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.86f)
            lineTo(w * 0.08f, h * 0.86f)
            close()
        }
        drawPath(backPath, color = folderBack)

        // Subtle inner white paper peek on yellow folder
        if (variant == Win11FolderVariant.DEFAULT || variant == Win11FolderVariant.DOCUMENTS) {
            drawRect(
                color = Color.White,
                topLeft = Offset(w * 0.20f, h * 0.20f),
                size = Size(w * 0.48f, h * 0.62f)
            )
        }

        // Front yellow folder wing (clean classic vertical-leaning silhouette matching screenshot)
        val frontPath = Path().apply {
            moveTo(w * 0.14f, h * 0.26f)
            lineTo(w * 0.78f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.88f)
            lineTo(w * 0.14f, h * 0.86f)
            close()
        }
        drawPath(
            path = frontPath,
            brush = Brush.verticalGradient(listOf(folderTop, folderBottom))
        )
        drawPath(
            path = frontPath,
            color = folderBorder,
            style = Stroke(width = (w * 0.025f).coerceAtLeast(0.7f), join = StrokeJoin.Round)
        )

        // Bright classic vertical highlight strip along left edge
        drawLine(
            color = Color.White.copy(alpha = 0.55f),
            start = Offset(w * 0.17f, h * 0.28f),
            end = Offset(w * 0.17f, h * 0.83f),
            strokeWidth = (w * 0.03f).coerceAtLeast(0.8f),
            cap = StrokeCap.Round
        )

        // Foreground category artwork (matching Windows 10 screenshot)
        when (variant) {
            Win11FolderVariant.DOWNLOADS -> {
                // Iconic solid blue downward arrow overlapping right-bottom corner
                val arrowPath = Path().apply {
                    moveTo(w * 0.52f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.30f)
                    lineTo(w * 0.76f, h * 0.56f)
                    lineTo(w * 0.94f, h * 0.56f)
                    lineTo(w * 0.64f, h * 0.92f)
                    lineTo(w * 0.34f, h * 0.56f)
                    lineTo(w * 0.52f, h * 0.56f)
                    close()
                }
                drawPath(
                    arrowPath,
                    brush = Brush.verticalGradient(listOf(Color(0xFF42A5F5), Color(0xFF1976D2)))
                )
                drawPath(
                    arrowPath,
                    color = Color(0xFF0D47A1),
                    style = Stroke(width = (w * 0.03f).coerceAtLeast(0.7f), join = StrokeJoin.Round)
                )
            }
            Win11FolderVariant.DOCUMENTS -> {
                // White document sheet with blue accent header & lines
                drawRect(Color.White, Offset(w * 0.34f, h * 0.34f), Size(w * 0.54f, h * 0.56f))
                drawRect(
                    Color(0xFF94A3B8),
                    Offset(w * 0.34f, h * 0.34f),
                    Size(w * 0.54f, h * 0.56f),
                    style = Stroke(width = (w * 0.03f).coerceAtLeast(0.7f))
                )
                drawRect(Color(0xFF2196F3), Offset(w * 0.40f, h * 0.42f), Size(w * 0.22f, h * 0.16f))
                val lw = (h * 0.04f).coerceAtLeast(1f)
                drawLine(Color(0xFF64748B), Offset(w * 0.66f, h * 0.45f), Offset(w * 0.82f, h * 0.45f), lw)
                drawLine(Color(0xFF64748B), Offset(w * 0.66f, h * 0.54f), Offset(w * 0.82f, h * 0.54f), lw)
                drawLine(Color(0xFF94A3B8), Offset(w * 0.40f, h * 0.66f), Offset(w * 0.82f, h * 0.66f), lw)
                drawLine(Color(0xFF94A3B8), Offset(w * 0.40f, h * 0.76f), Offset(w * 0.74f, h * 0.76f), lw)
            }
            Win11FolderVariant.PICTURES -> {
                // Framed sky/landscape photo overlapping right-bottom corner
                drawRect(Color.White, Offset(w * 0.30f, h * 0.44f), Size(w * 0.62f, h * 0.46f))
                drawRect(
                    Color(0xFF64748B),
                    Offset(w * 0.30f, h * 0.44f),
                    Size(w * 0.62f, h * 0.46f),
                    style = Stroke(width = (w * 0.025f).coerceAtLeast(0.7f))
                )
                // Sky
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF64B5F6), Color(0xFFBBDEFB))),
                    topLeft = Offset(w * 0.35f, h * 0.49f),
                    size = Size(w * 0.52f, h * 0.24f)
                )
                // Sea / hill strip
                drawRect(
                    color = Color(0xFF1E88E5),
                    topLeft = Offset(w * 0.35f, h * 0.73f),
                    size = Size(w * 0.52f, h * 0.12f)
                )
                // Soft mountain silhouette
                val mtn = Path().apply {
                    moveTo(w * 0.35f, h * 0.74f)
                    lineTo(w * 0.52f, h * 0.58f)
                    lineTo(w * 0.66f, h * 0.68f)
                    lineTo(w * 0.76f, h * 0.61f)
                    lineTo(w * 0.87f, h * 0.74f)
                    close()
                }
                drawPath(mtn, color = Color(0xFF388E3C))
            }
            Win11FolderVariant.MUSIC -> {
                // Classic dark album sleeve + music note
                drawRect(Color(0xFF1F2937), Offset(w * 0.38f, h * 0.30f), Size(w * 0.48f, h * 0.60f))
                drawRect(
                    Color.White.copy(alpha = 0.75f),
                    Offset(w * 0.42f, h * 0.34f),
                    Size(w * 0.14f, h * 0.52f)
                )
                drawCircle(Color(0xFF60CDFF), radius = w * 0.08f, center = Offset(w * 0.66f, h * 0.70f))
                drawLine(
                    Color(0xFF60CDFF),
                    Offset(w * 0.73f, h * 0.69f),
                    Offset(w * 0.73f, h * 0.44f),
                    (w * 0.06f).coerceAtLeast(1.2f),
                    StrokeCap.Round
                )
                drawLine(
                    Color(0xFF60CDFF),
                    Offset(w * 0.73f, h * 0.44f),
                    Offset(w * 0.82f, h * 0.48f),
                    (w * 0.06f).coerceAtLeast(1.2f),
                    StrokeCap.Round
                )
            }
            Win11FolderVariant.DESKTOP -> {
                // Blue monitor screen badge
                drawRoundRect(
                    Color(0xFF374151),
                    Offset(w * 0.34f, h * 0.44f),
                    Size(w * 0.56f, h * 0.38f),
                    CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawRect(
                    brush = Brush.linearGradient(listOf(Color(0xFF42A5F5), Color(0xFF0288D1))),
                    topLeft = Offset(w * 0.39f, h * 0.49f),
                    size = Size(w * 0.46f, h * 0.28f)
                )
                drawLine(
                    Color(0xFF4B5563),
                    Offset(w * 0.50f, h * 0.88f),
                    Offset(w * 0.74f, h * 0.88f),
                    (h * 0.06f).coerceAtLeast(1.2f),
                    StrokeCap.Round
                )
            }
            Win11FolderVariant.VIDEOS -> {
                drawRoundRect(
                    Color(0xFF312E81),
                    Offset(w * 0.34f, h * 0.44f),
                    Size(w * 0.54f, h * 0.42f),
                    CornerRadius(w * 0.05f, w * 0.05f)
                )
                val play = Path().apply {
                    moveTo(w * 0.53f, h * 0.54f)
                    lineTo(w * 0.73f, h * 0.65f)
                    lineTo(w * 0.53f, h * 0.76f)
                    close()
                }
                drawPath(play, color = Color.White)
            }
            Win11FolderVariant.DEFAULT -> Unit
        }

        // Optional green circular checkmark badge (like synced folders in screenshot)
        if (showSyncBadge) {
            val r = w * 0.18f
            val cx = w * 0.19f
            val cy = h * 0.80f
            drawCircle(Color.White, radius = r * 1.18f, center = Offset(cx, cy))
            drawCircle(Color(0xFF28A745), radius = r, center = Offset(cx, cy))
            val check = Path().apply {
                moveTo(cx - r * 0.48f, cy + r * 0.04f)
                lineTo(cx - r * 0.12f, cy + r * 0.40f)
                lineTo(cx + r * 0.50f, cy - r * 0.34f)
            }
            drawPath(
                check,
                color = Color.White,
                style = Stroke(width = (r * 0.34f).coerceAtLeast(1.2f), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun Win11DriveIcon(
    isOsDrive: Boolean = true,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // Top metallic perspective shell
        val topShell = Path().apply {
            moveTo(w * 0.14f, h * 0.42f)
            lineTo(w * 0.25f, h * 0.28f)
            lineTo(w * 0.75f, h * 0.28f)
            lineTo(w * 0.86f, h * 0.42f)
            close()
        }
        drawPath(
            topShell,
            brush = Brush.verticalGradient(listOf(Color(0xFFE6EDF5), Color(0xFFB4C0CE)))
        )

        // Front drive body
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFD5DEE8), Color(0xFF8C9AAD))),
            topLeft = Offset(w * 0.09f, h * 0.41f),
            size = Size(w * 0.82f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
        )

        // Dark front bay slot
        drawRoundRect(
            color = Color(0xFF2F3742),
            topLeft = Offset(w * 0.14f, h * 0.60f),
            size = Size(w * 0.72f, h * 0.11f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )

        // Tiny glowing green/blue LED indicator on right
        drawRoundRect(
            color = Color(0xFF4CD4A9),
            topLeft = Offset(w * 0.71f, h * 0.635f),
            size = Size(w * 0.10f, h * 0.04f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Subtle Windows 11 OS badge floating top-left for C: drive
        if (isOsDrive) {
            val badgeSize = w * 0.36f
            val bx = w * 0.04f
            val by = h * 0.10f
            val gap = badgeSize * 0.10f
            val t = (badgeSize - gap) / 2f
            val r = CornerRadius(w * 0.02f, w * 0.02f)
            drawRoundRect(Color(0xFF60CDFF), Offset(bx, by), Size(t, t), r)
            drawRoundRect(Color(0xFF2FA8F6), Offset(bx + t + gap, by), Size(t, t), r)
            drawRoundRect(Color(0xFF198BE6), Offset(bx, by + t + gap), Size(t, t), r)
            drawRoundRect(Color(0xFF0078D4), Offset(bx + t + gap, by + t + gap), Size(t, t), r)
        }
    }
}

@Composable
fun Win11FileFluentIcon(
    kind: FileItemKind,
    size: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val (accent, badgeTint, linesColor) = when (kind) {
        FileItemKind.TEXT -> Triple(Color(0xFF2FA8F6), Color(0xFF0078D4), Color(0xFF60A5FA))
        FileItemKind.IMAGE -> Triple(Color(0xFF22B573), Color(0xFF107C41), Color(0xFF4CD4A9))
        FileItemKind.AUDIO -> Triple(Color(0xFFFF7A45), Color(0xFFD84315), Color(0xFFFFAB91))
        FileItemKind.VIDEO -> Triple(Color(0xFF8B5CF6), Color(0xFF5B21B6), Color(0xFFC4B5FD))
        FileItemKind.PDF -> Triple(Color(0xFFEF4444), Color(0xFFC42B1C), Color(0xFFFCA5A5))
        FileItemKind.ARCHIVE -> Triple(Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFFFCD34D))
        FileItemKind.OTHER, FileItemKind.FOLDER -> Triple(Color(0xFF64748B), Color(0xFF475569), Color(0xFF94A3B8))
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val fold = w * 0.24f

        // Paper sheet with folded top-right corner
        val page = Path().apply {
            moveTo(w * 0.16f, h * 0.08f)
            lineTo(w * 0.84f - fold, h * 0.08f)
            lineTo(w * 0.84f, h * 0.08f + fold)
            lineTo(w * 0.84f, h * 0.92f)
            lineTo(w * 0.16f, h * 0.92f)
            close()
        }
        drawPath(page, color = Color(0xFFF8FAFC))
        drawPath(page, color = Color(0xFFCBD5E1), style = Stroke(width = (w * 0.045f).coerceAtLeast(1f)))

        // Folded corner flap
        val flap = Path().apply {
            moveTo(w * 0.84f - fold, h * 0.08f)
            lineTo(w * 0.84f - fold, h * 0.08f + fold)
            lineTo(w * 0.84f, h * 0.08f + fold)
            close()
        }
        drawPath(flap, color = Color(0xFFE2E8F0))

        // Colored header/type artwork inside sheet
        when (kind) {
            FileItemKind.IMAGE -> {
                drawRoundRect(
                    color = accent.copy(alpha = 0.22f),
                    topLeft = Offset(w * 0.24f, h * 0.34f),
                    size = Size(w * 0.52f, h * 0.44f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawCircle(Color(0xFFFACC15), radius = w * 0.06f, center = Offset(w * 0.62f, h * 0.46f))
                val mtn = Path().apply {
                    moveTo(w * 0.26f, h * 0.74f)
                    lineTo(w * 0.42f, h * 0.52f)
                    lineTo(w * 0.54f, h * 0.66f)
                    lineTo(w * 0.64f, h * 0.58f)
                    lineTo(w * 0.74f, h * 0.74f)
                    close()
                }
                drawPath(mtn, color = badgeTint)
            }
            FileItemKind.PDF -> {
                drawRoundRect(
                    color = accent,
                    topLeft = Offset(w * 0.14f, h * 0.54f),
                    size = Size(w * 0.72f, h * 0.24f),
                    cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
                )
                drawLine(Color.White, Offset(w * 0.26f, h * 0.66f), Offset(w * 0.74f, h * 0.66f), (h * 0.05f).coerceAtLeast(1.2f), StrokeCap.Round)
            }
            FileItemKind.ARCHIVE -> {
                // Zipper stripe down center
                drawRect(
                    color = accent,
                    topLeft = Offset(w * 0.44f, h * 0.08f),
                    size = Size(w * 0.12f, h * 0.64f)
                )
                drawRoundRect(
                    color = badgeTint,
                    topLeft = Offset(w * 0.40f, h * 0.60f),
                    size = Size(w * 0.20f, h * 0.16f),
                    cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                )
            }
            FileItemKind.VIDEO -> {
                drawRoundRect(
                    color = accent.copy(alpha = 0.20f),
                    topLeft = Offset(w * 0.24f, h * 0.36f),
                    size = Size(w * 0.52f, h * 0.40f),
                    cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                )
                val tri = Path().apply {
                    moveTo(w * 0.43f, h * 0.45f)
                    lineTo(w * 0.62f, h * 0.56f)
                    lineTo(w * 0.43f, h * 0.67f)
                    close()
                }
                drawPath(tri, color = badgeTint)
            }
            FileItemKind.AUDIO -> {
                drawCircle(badgeTint, radius = w * 0.09f, center = Offset(w * 0.42f, h * 0.69f))
                drawLine(badgeTint, Offset(w * 0.49f, h * 0.68f), Offset(w * 0.49f, h * 0.40f), (w * 0.07f).coerceAtLeast(1.4f), StrokeCap.Round)
                drawLine(badgeTint, Offset(w * 0.49f, h * 0.40f), Offset(w * 0.66f, h * 0.46f), (w * 0.07f).coerceAtLeast(1.4f), StrokeCap.Round)
            }
            else -> {
                val stroke = (h * 0.055f).coerceAtLeast(1.2f)
                drawLine(accent, Offset(w * 0.28f, h * 0.36f), Offset(w * 0.56f, h * 0.36f), stroke, StrokeCap.Round)
                drawLine(linesColor, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), stroke, StrokeCap.Round)
                drawLine(linesColor, Offset(w * 0.28f, h * 0.63f), Offset(w * 0.72f, h * 0.63f), stroke, StrokeCap.Round)
                drawLine(linesColor, Offset(w * 0.28f, h * 0.76f), Offset(w * 0.56f, h * 0.76f), stroke, StrokeCap.Round)
            }
        }
    }
}

@Composable
fun Win11FolderOrItemIcon(
    item: ExplorerItem,
    size: Dp,
    modifier: Modifier = Modifier
) {
    if (item.isDirectory) {
        Win11BadgedFolderIcon(
            variant = folderVariantForName(item.name),
            size = size,
            modifier = modifier
        )
    } else {
        Win11FileFluentIcon(kind = item.kind, size = size, modifier = modifier)
    }
}

@Composable
fun Win11LocationGlyph(
    location: ExplorerLocation,
    size: Dp = 16.dp,
    modifier: Modifier = Modifier
) {
    when (location) {
        ExplorerLocation.Home -> Win11HomeFluentIcon(size = size, modifier = modifier)
        ExplorerLocation.ThisPc -> Win11ThisPcIcon(size = size, modifier = modifier)
        ExplorerLocation.RecycleBin -> Win11RecycleBinIcon(size = size, modifier = modifier)
        is ExplorerLocation.LocalFolder -> {
            if (location.relativePath.isBlank()) {
                Win11DriveIcon(isOsDrive = true, size = size, modifier = modifier)
            } else {
                Win11BadgedFolderIcon(variant = folderVariantForName(location.title), size = size, modifier = modifier)
            }
        }
        is ExplorerLocation.SafFolder -> Win11BadgedFolderIcon(
            variant = Win11FolderVariant.DEFAULT,
            size = size,
            modifier = modifier,
            showSyncBadge = true
        )
    }
}

fun folderVariantForName(name: String): Win11FolderVariant = when (name.trim().lowercase()) {
    "desktop" -> Win11FolderVariant.DESKTOP
    "downloads", "download" -> Win11FolderVariant.DOWNLOADS
    "documents", "document" -> Win11FolderVariant.DOCUMENTS
    "pictures", "picture", "dcim", "photos" -> Win11FolderVariant.PICTURES
    "music", "audio" -> Win11FolderVariant.MUSIC
    "videos", "video", "movies" -> Win11FolderVariant.VIDEOS
    else -> Win11FolderVariant.DEFAULT
}
