package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.InstalledApp
import com.example.ui.theme.LocalWin11Colors

enum class StartAllAppsViewMode {
    LIST,
    GRID,
    CATEGORY
}

private data class StartAppCategoryGroup(
    val name: String,
    val apps: List<InstalledApp>
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Win11AllAppsPane(
    apps: List<InstalledApp>,
    viewMode: StartAllAppsViewMode,
    onViewModeChange: (StartAllAppsViewMode) -> Unit,
    onBackClick: () -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit
) {
    val winColors = LocalWin11Colors.current
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val categories = remember(apps) { classifyAppsIntoCategories(apps) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Row: All / Category Title + View Mode Switcher (List / Grid / Category) + Back
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = selectedCategory ?: "All apps",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = winColors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "(${if (selectedCategory != null) categories.firstOrNull { it.name == selectedCategory }?.apps?.size ?: 0 else apps.size})",
                    style = MaterialTheme.typography.labelSmall,
                    color = winColors.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Win11 24H2 View Mode Switcher
                if (selectedCategory == null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(winColors.cardSurface.copy(alpha = 0.45f))
                            .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
                            .padding(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        AllAppsModeIconBtn(
                            icon = Icons.AutoMirrored.Rounded.ViewList,
                            contentDescription = "List view",
                            active = viewMode == StartAllAppsViewMode.LIST,
                            testTag = "start_all_apps_mode_list",
                            onClick = { onViewModeChange(StartAllAppsViewMode.LIST) }
                        )
                        AllAppsModeIconBtn(
                            icon = Icons.Rounded.GridView,
                            contentDescription = "Grid view",
                            active = viewMode == StartAllAppsViewMode.GRID,
                            testTag = "start_all_apps_mode_grid",
                            onClick = { onViewModeChange(StartAllAppsViewMode.GRID) }
                        )
                        AllAppsModeIconBtn(
                            icon = Icons.Rounded.Category,
                            contentDescription = "Category view",
                            active = viewMode == StartAllAppsViewMode.CATEGORY,
                            testTag = "start_all_apps_mode_category",
                            onClick = { onViewModeChange(StartAllAppsViewMode.CATEGORY) }
                        )
                    }
                }

                // Back Pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(winColors.cardSurface.copy(alpha = 0.7f))
                        .border(1.dp, winColors.subtleBorder, RoundedCornerShape(6.dp))
                        .clickable {
                            if (selectedCategory != null) {
                                selectedCategory = null
                            } else {
                                onBackClick()
                            }
                        }
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = null,
                        tint = winColors.textPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (selectedCategory != null) "Categories" else "Back",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        color = winColors.textPrimary
                    )
                }
            }
        }

        // Animated content across List / Grid / Category (and category drill-down)
        val activeCategoryGroup = selectedCategory?.let { name -> categories.firstOrNull { it.name == name } }
        AnimatedContent(
            targetState = Pair(viewMode, activeCategoryGroup?.name),
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "all_apps_mode"
        ) { (mode, catName) ->
            val displayApps = if (catName != null) {
                categories.firstOrNull { it.name == catName }?.apps.orEmpty()
            } else {
                apps
            }

            when {
                catName != null || mode == StartAllAppsViewMode.GRID -> {
                    AllAppsGridView(
                        apps = displayApps,
                        onAppClick = onAppClick,
                        onAppLongPress = onAppLongPress
                    )
                }
                mode == StartAllAppsViewMode.CATEGORY -> {
                    AllAppsCategoryView(
                        categories = categories,
                        onCategoryClick = { selectedCategory = it.name },
                        onAppClick = onAppClick
                    )
                }
                else -> {
                    AllAppsAlphabeticalListView(
                        apps = displayApps,
                        onAppClick = onAppClick,
                        onAppLongPress = onAppLongPress
                    )
                }
            }
        }
    }
}

@Composable
private fun AllAppsModeIconBtn(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val winColors = LocalWin11Colors.current
    Box(
        modifier = Modifier
            .size(width = 26.dp, height = 24.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (active) winColors.explorerNavActive else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) winColors.accent else winColors.textSecondary,
            modifier = Modifier.size(14.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AllAppsAlphabeticalListView(
    apps: List<InstalledApp>,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val grouped = remember(apps) {
        apps.sortedBy { it.label.lowercase() }.groupBy { app ->
            val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
            if (ch.isLetter()) ch.toString() else "#"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        contentPadding = PaddingValues(bottom = 8.dp)
    ) {
        grouped.forEach { (letter, groupApps) ->
            item(key = "header_$letter") {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = winColors.accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
            items(groupApps, key = { "${it.packageName}/${it.activityName}" }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongPress(app) }
                        )
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppIconImage(app = app, size = 28.dp)
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = winColors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AllAppsGridView(
    apps: List<InstalledApp>,
    onAppClick: (InstalledApp) -> Unit,
    onAppLongPress: (InstalledApp) -> Unit
) {
    val winColors = LocalWin11Colors.current
    val sorted = remember(apps) { apps.sortedBy { it.label.lowercase() } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 340.dp) 5 else 4
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(sorted, key = { "${it.packageName}/${it.activityName}" }) { app ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .combinedClickable(
                            onClick = { onAppClick(app) },
                            onLongClick = { onAppLongPress(app) }
                        )
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AppIconImage(app = app, size = 32.dp)
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = app.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = winColors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun AllAppsCategoryView(
    categories: List<StartAppCategoryGroup>,
    onCategoryClick: (StartAppCategoryGroup) -> Unit,
    onAppClick: (InstalledApp) -> Unit
) {
    val winColors = LocalWin11Colors.current
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val cols = if (maxWidth >= 420.dp) 3 else 2
        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 10.dp)
        ) {
            items(categories, key = { it.name }) { category ->
                val previewApps = category.apps.take(4)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(winColors.cardSurface.copy(alpha = 0.50f))
                        .border(1.dp, winColors.subtleBorder, RoundedCornerShape(10.dp))
                        .clickable { onCategoryClick(category) }
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Authentic Win11 24H2 2x2 mini-icon cluster preview
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.18f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val rows = listOf(previewApps.take(2), previewApps.drop(2).take(2))
                        rows.forEach { rowApps ->
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                for (i in 0 until 2) {
                                    val app = rowApps.getOrNull(i)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(winColors.explorerNavActive.copy(alpha = if (app != null) 0.25f else 0.08f))
                                            .then(
                                                if (app != null) Modifier.clickable { onAppClick(app) } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (app != null) {
                                            AppIconImage(app = app, size = 26.dp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = winColors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${category.apps.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = winColors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

private fun classifyAppsIntoCategories(apps: List<InstalledApp>): List<StartAppCategoryGroup> {
    val buckets = linkedMapOf<String, MutableList<InstalledApp>>(
        "Productivity" to mutableListOf(),
        "Communication" to mutableListOf(),
        "Media & Photos" to mutableListOf(),
        "Utilities" to mutableListOf(),
        "System" to mutableListOf(),
        "More Apps" to mutableListOf()
    )

    apps.sortedBy { it.label.lowercase() }.forEach { app ->
        val haystack = "${app.label} ${app.packageName}".lowercase()
        val key = when {
            listOf("mail", "gmail", "outlook", "chat", "whatsapp", "telegram", "message", "sms", "dialer", "phone", "meet", "zoom", "teams", "discord", "contact", "social", "instagram", "facebook", "twitter", "x.").any { haystack.contains(it) } ->
                "Communication"
            listOf("photo", "gallery", "camera", "video", "youtube", "music", "spotify", "audio", "sound", "media", "vlc", "netflix", "tiktok", "recorder", "tv").any { haystack.contains(it) } ->
                "Media & Photos"
            listOf("doc", "sheet", "slide", "office", "word", "excel", "pdf", "note", "keep", "drive", "calendar", "browser", "chrome", "edge", "firefox", "task", "work", "translate", "map").any { haystack.contains(it) } ->
                "Productivity"
            listOf("calc", "clock", "alarm", "weather", "file", "manager", "zip", "scan", "tool", "keyboard", "download", "backup", "vpn", "compass", "measure").any { haystack.contains(it) } ->
                "Utilities"
            app.isSystemApp || listOf("settings", "play store", "vending", "android", "system", "security").any { haystack.contains(it) } ->
                "System"
            else -> "More Apps"
        }
        buckets.getValue(key).add(app)
    }

    return buckets.entries
        .filter { it.value.isNotEmpty() }
        .map { StartAppCategoryGroup(name = it.key, apps = it.value) }
}
