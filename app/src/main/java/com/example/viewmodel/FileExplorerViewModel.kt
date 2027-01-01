package com.example.viewmodel

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FileExplorerRepository
import com.example.model.ClipboardMode
import com.example.model.ExplorerClipboard
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.ExplorerPreviewState
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerTab
import com.example.model.ExplorerViewMode
import com.example.model.FileExplorerState
import com.example.model.FileItemKind
import com.example.model.MountedSafFolder
import com.example.model.SafBreadcrumb
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FileExplorerViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = FileExplorerRepository(application)

    private val _state = MutableStateFlow(
        FileExplorerState(storageStatus = repo.getStorageStatus())
    )
    val state: StateFlow<FileExplorerState> = _state.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    @Volatile
    private var userMutatedDisplayPrefs = false

    init {
        viewModelScope.launch {
            val initialPrefs = repo.loadInitialPrefs()
            _state.update { current ->
                if (userMutatedDisplayPrefs) {
                    current.copy(
                        mountedSafFolders = initialPrefs.mountedSafFolders,
                        storageStatus = repo.getStorageStatus()
                    )
                } else {
                    current.copy(
                        mountedSafFolders = initialPrefs.mountedSafFolders,
                        sortBy = initialPrefs.sortBy,
                        sortAscending = initialPrefs.sortAscending,
                        viewMode = initialPrefs.viewMode,
                        showDetailsPane = initialPrefs.showDetailsPane,
                        showHiddenFiles = initialPrefs.showHiddenFiles,
                        compactView = initialPrefs.compactView,
                        showItemCheckBoxes = initialPrefs.showItemCheckBoxes,
                        storageStatus = repo.getStorageStatus()
                    )
                }
            }
            refreshCurrentTab()

            repo.mountedFoldersFlow.collect { mounted ->
                _state.update { it.copy(mountedSafFolders = mounted) }
            }
        }
    }

    fun onAppResumed() {
        val prevStatus = _state.value.storageStatus
        val nextStatus = repo.getStorageStatus()
        _state.update { it.copy(storageStatus = nextStatus) }
        if (prevStatus.hasAllFilesAccess != nextStatus.hasAllFilesAccess ||
            prevStatus.isRealInternalRootActive != nextStatus.isRealInternalRootActive
        ) {
            refreshCurrentTab()
        }
    }

    fun openLocationInActiveOrNewTab(location: ExplorerLocation) {
        val current = _state.value
        val existingIdx = current.tabs.indexOfFirst { it.location == location }
        if (existingIdx >= 0) {
            _state.update { it.copy(activeTabIndex = existingIdx, selectedIds = emptySet(), searchQuery = "") }
        } else if (current.activeTab.location == ExplorerLocation.Home || current.tabs.size >= 5) {
            navigateTo(location)
            return
        } else {
            val newTab = ExplorerTab(
                id = "tab_${System.nanoTime()}",
                location = location
            )
            val updatedTabs = current.tabs + newTab
            _state.update {
                it.copy(
                    tabs = updatedTabs,
                    activeTabIndex = updatedTabs.lastIndex,
                    selectedIds = emptySet(),
                    searchQuery = ""
                )
            }
        }
        refreshCurrentTab()
    }

    fun addNewTab(location: ExplorerLocation = ExplorerLocation.Home) {
        _state.update { current ->
            if (current.tabs.size >= 6) return@update current
            val newTab = ExplorerTab(id = "tab_${System.nanoTime()}", location = location)
            val updated = current.tabs + newTab
            current.copy(
                tabs = updated,
                activeTabIndex = updated.lastIndex,
                selectedIds = emptySet(),
                searchQuery = ""
            )
        }
        refreshCurrentTab()
    }

    fun openFolderInNewTab(item: ExplorerItem) {
        if (!item.isDirectory) return
        val targetLoc = folderItemToLocation(item) ?: return
        addNewTab(targetLoc)
    }

    fun selectTab(index: Int) {
        _state.update { current ->
            if (index !in current.tabs.indices) return@update current
            current.copy(activeTabIndex = index, selectedIds = emptySet(), searchQuery = "")
        }
        refreshCurrentTab()
    }

    fun closeTab(index: Int) {
        _state.update { current ->
            if (current.tabs.size <= 1) {
                val reset = ExplorerTab(id = "tab_home", location = ExplorerLocation.Home)
                return@update current.copy(tabs = listOf(reset), activeTabIndex = 0, selectedIds = emptySet())
            }
            val updated = current.tabs.toMutableList().apply { removeAt(index) }
            val nextIdx = current.activeTabIndex.coerceAtMost(updated.lastIndex)
            current.copy(tabs = updated, activeTabIndex = nextIdx, selectedIds = emptySet())
        }
        refreshCurrentTab()
    }

    fun navigateTo(location: ExplorerLocation) {
        _state.update { current ->
            val idx = current.activeTabIndex
            val tab = current.activeTab
            if (tab.location == location) return@update current
            val updatedTab = tab.copy(
                location = location,
                backStack = tab.backStack + tab.location,
                forwardStack = emptyList()
            )
            val updatedTabs = current.tabs.toMutableList().apply { set(idx, updatedTab) }
            current.copy(tabs = updatedTabs, selectedIds = emptySet(), searchQuery = "")
        }
        refreshCurrentTab()
    }

    fun navigateBack() {
        _state.update { current ->
            val idx = current.activeTabIndex
            val tab = current.activeTab
            val prev = tab.backStack.lastOrNull() ?: return@update current
            val updatedTab = tab.copy(
                location = prev,
                backStack = tab.backStack.dropLast(1),
                forwardStack = tab.forwardStack + tab.location
            )
            val updatedTabs = current.tabs.toMutableList().apply { set(idx, updatedTab) }
            current.copy(tabs = updatedTabs, selectedIds = emptySet(), searchQuery = "")
        }
        refreshCurrentTab()
    }

    fun navigateForward() {
        _state.update { current ->
            val idx = current.activeTabIndex
            val tab = current.activeTab
            val next = tab.forwardStack.lastOrNull() ?: return@update current
            val updatedTab = tab.copy(
                location = next,
                backStack = tab.backStack + tab.location,
                forwardStack = tab.forwardStack.dropLast(1)
            )
            val updatedTabs = current.tabs.toMutableList().apply { set(idx, updatedTab) }
            current.copy(tabs = updatedTabs, selectedIds = emptySet(), searchQuery = "")
        }
        refreshCurrentTab()
    }

    fun navigateUp() {
        when (val loc = _state.value.activeTab.location) {
            ExplorerLocation.Home -> Unit
            ExplorerLocation.ThisPc -> navigateTo(ExplorerLocation.Home)
            ExplorerLocation.RecycleBin -> navigateTo(ExplorerLocation.Home)
            is ExplorerLocation.LocalFolder -> {
                val rel = loc.relativePath.trim('/')
                if (rel.isBlank()) {
                    navigateTo(ExplorerLocation.ThisPc)
                } else {
                    val parent = rel.substringBeforeLast('/', "")
                    val title = if (parent.isBlank()) "Local Disk (C:)" else parent.substringAfterLast('/')
                    navigateTo(ExplorerLocation.LocalFolder(parent, title))
                }
            }
            is ExplorerLocation.SafFolder -> {
                if (loc.breadcrumbs.size <= 1) {
                    navigateTo(ExplorerLocation.ThisPc)
                } else {
                    val parentTrail = loc.breadcrumbs.dropLast(1)
                    val parent = parentTrail.last()
                    navigateTo(
                        ExplorerLocation.SafFolder(
                            treeUriString = loc.treeUriString,
                            documentUriString = parent.documentUriString,
                            title = parent.title,
                            breadcrumbs = parentTrail
                        )
                    )
                }
            }
        }
    }

    fun openMountedSafFolder(mounted: MountedSafFolder) {
        val treeUri = Uri.parse(mounted.treeUriString)
        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId).toString()
        navigateTo(
            ExplorerLocation.SafFolder(
                treeUriString = mounted.treeUriString,
                documentUriString = docUri,
                title = mounted.displayName,
                breadcrumbs = listOf(SafBreadcrumb(docUri, mounted.displayName))
            )
        )
    }

    fun mountSafTreeUri(treeUri: Uri) {
        viewModelScope.launch {
            repo.addMountedSafFolder(treeUri)
            _toastEvent.value = "Device folder connected"
        }
    }

    fun unmountSafFolder(treeUriString: String) {
        viewModelScope.launch {
            repo.removeMountedSafFolder(treeUriString)
            val loc = _state.value.activeTab.location
            if (loc is ExplorerLocation.SafFolder && loc.treeUriString == treeUriString) {
                navigateTo(ExplorerLocation.ThisPc)
            }
        }
    }

    fun refreshCurrentTab() {
        val snapshot = _state.value
        val location = snapshot.activeTab.location
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, storageStatus = repo.getStorageStatus()) }
            val items = repo.listItems(
                location = location,
                sortBy = snapshot.sortBy,
                ascending = snapshot.sortAscending,
                searchQuery = snapshot.searchQuery,
                showHiddenFiles = snapshot.showHiddenFiles
            )
            val recent = repo.listRecentFiles(showHiddenFiles = snapshot.showHiddenFiles)
            _state.update {
                it.copy(
                    currentItems = items,
                    recentFiles = recent,
                    isLoading = false,
                    storageStatus = repo.getStorageStatus()
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
        refreshCurrentTab()
    }

    fun setViewMode(mode: ExplorerViewMode) {
        userMutatedDisplayPrefs = true
        _state.update { it.copy(viewMode = mode) }
        viewModelScope.launch { repo.saveViewMode(mode) }
    }

    fun setSortBy(sortBy: ExplorerSortBy) {
        userMutatedDisplayPrefs = true
        var nextAsc = true
        _state.update { current ->
            nextAsc = if (current.sortBy == sortBy) !current.sortAscending else true
            current.copy(sortBy = sortBy, sortAscending = nextAsc)
        }
        viewModelScope.launch { repo.saveSortPreferences(sortBy, nextAsc) }
        refreshCurrentTab()
    }

    fun setSortDirection(ascending: Boolean) {
        userMutatedDisplayPrefs = true
        val currentSort = _state.value.sortBy
        _state.update { it.copy(sortAscending = ascending) }
        viewModelScope.launch { repo.saveSortPreferences(currentSort, ascending) }
        refreshCurrentTab()
    }

    fun toggleDetailsPane() {
        userMutatedDisplayPrefs = true
        val next = !_state.value.showDetailsPane
        _state.update { it.copy(showDetailsPane = next) }
        viewModelScope.launch { repo.saveShowDetailsPane(next) }
    }

    fun toggleHiddenFiles() {
        userMutatedDisplayPrefs = true
        val next = !_state.value.showHiddenFiles
        _state.update { it.copy(showHiddenFiles = next) }
        viewModelScope.launch { repo.saveShowHiddenFiles(next) }
        refreshCurrentTab()
    }

    fun toggleCompactView() {
        userMutatedDisplayPrefs = true
        val next = !_state.value.compactView
        _state.update { it.copy(compactView = next) }
        viewModelScope.launch { repo.saveCompactView(next) }
    }

    fun toggleItemCheckBoxes() {
        userMutatedDisplayPrefs = true
        val next = !_state.value.showItemCheckBoxes
        _state.update { it.copy(showItemCheckBoxes = next) }
        viewModelScope.launch { repo.saveShowItemCheckBoxes(next) }
    }

    fun toggleItemSelection(itemId: String) {
        _state.update { current ->
            val next = current.selectedIds.toMutableSet()
            if (next.contains(itemId)) next.remove(itemId) else next.add(itemId)
            current.copy(selectedIds = next)
        }
    }

    fun selectSingleItem(itemId: String) {
        _state.update { it.copy(selectedIds = setOf(itemId)) }
    }

    fun selectAllItems() {
        _state.update { current ->
            current.copy(selectedIds = current.currentItems.map { it.id }.toSet())
        }
    }

    fun invertSelection() {
        _state.update { current ->
            val allIds = current.currentItems.map { it.id }.toSet()
            current.copy(selectedIds = allIds - current.selectedIds)
        }
    }

    fun clearSelection() {
        _state.update { it.copy(selectedIds = emptySet()) }
    }

    fun openItem(item: ExplorerItem) {
        if (item.isDirectory) {
            val loc = folderItemToLocation(item)
            if (loc != null) navigateTo(loc)
            return
        }

        when (item.kind) {
            FileItemKind.TEXT -> {
                viewModelScope.launch {
                    val content = repo.readTextContent(item)
                    if (content != null) {
                        _state.update {
                            it.copy(
                                previewState = ExplorerPreviewState(
                                    item = item,
                                    textContent = content,
                                    isEditableText = true
                                )
                            )
                        }
                    } else if (!repo.openExternally(item)) {
                        _toastEvent.value = "Cannot open ${item.name}"
                    }
                }
            }
            FileItemKind.IMAGE -> {
                val uri = item.safDocumentUri ?: repo.getShareOrViewUri(item)?.toString()
                if (uri != null) {
                    _state.update {
                        it.copy(
                            previewState = ExplorerPreviewState(
                                item = item,
                                imageUriString = uri
                            )
                        )
                    }
                } else {
                    repo.openExternally(item)
                }
            }
            else -> {
                if (!repo.openExternally(item)) {
                    _toastEvent.value = "No app installed to open ${item.name}"
                }
            }
        }
    }

    private fun folderItemToLocation(item: ExplorerItem): ExplorerLocation? {
        return when {
            item.localRelativePath != null -> {
                ExplorerLocation.LocalFolder(
                    relativePath = item.localRelativePath,
                    title = item.name
                )
            }
            item.safDocumentUri != null && item.safTreeUri != null -> {
                val cur = _state.value.activeTab.location
                val trail = if (cur is ExplorerLocation.SafFolder) {
                    cur.breadcrumbs + SafBreadcrumb(item.safDocumentUri, item.name)
                } else {
                    listOf(SafBreadcrumb(item.safDocumentUri, item.name))
                }
                ExplorerLocation.SafFolder(
                    treeUriString = item.safTreeUri,
                    documentUriString = item.safDocumentUri,
                    title = item.name,
                    breadcrumbs = trail
                )
            }
            else -> null
        }
    }

    fun dismissPreview() {
        _state.update { it.copy(previewState = null) }
    }

    fun savePreviewText(newContent: String) {
        val preview = _state.value.previewState ?: return
        viewModelScope.launch {
            if (repo.writeTextContent(preview.item, newContent)) {
                _toastEvent.value = "Saved ${preview.item.name}"
                _state.update { it.copy(previewState = null) }
                refreshCurrentTab()
            } else {
                _toastEvent.value = "Failed to save file"
            }
        }
    }

    fun openExternally(item: ExplorerItem) {
        if (!repo.openExternally(item)) {
            _toastEvent.value = "No external app available for ${item.name}"
        }
    }

    fun shareItem(item: ExplorerItem) {
        if (!repo.shareItem(item)) {
            _toastEvent.value = "Unable to share ${item.name}"
        }
    }

    fun createNewFolder(name: String) {
        val loc = ensureWritableLocation() ?: return
        viewModelScope.launch {
            if (repo.createFolder(loc, name)) {
                refreshCurrentTab()
            } else {
                _toastEvent.value = "Could not create folder"
            }
        }
    }

    fun createNewTextFile(name: String) {
        val loc = ensureWritableLocation() ?: return
        viewModelScope.launch {
            if (repo.createTextFile(loc, name, "")) {
                refreshCurrentTab()
            } else {
                _toastEvent.value = "Could not create file"
            }
        }
    }

    fun importFileUri(uri: Uri) {
        val loc = _state.value.activeTab.location
        val targetLoc = when (loc) {
            is ExplorerLocation.LocalFolder, is ExplorerLocation.SafFolder -> loc
            else -> ExplorerLocation.LocalFolder("Downloads", "Downloads")
        }
        viewModelScope.launch {
            if (repo.importUriToLocation(uri, targetLoc)) {
                if (loc !is ExplorerLocation.LocalFolder && loc !is ExplorerLocation.SafFolder) {
                    navigateTo(targetLoc)
                } else {
                    refreshCurrentTab()
                }
                _toastEvent.value = "File imported"
            } else {
                _toastEvent.value = "Import failed"
            }
        }
    }

    private fun ensureWritableLocation(): ExplorerLocation? {
        val loc = _state.value.activeTab.location
        return when (loc) {
            is ExplorerLocation.LocalFolder, is ExplorerLocation.SafFolder -> loc
            else -> {
                val fallback = ExplorerLocation.LocalFolder("Documents", "Documents")
                navigateTo(fallback)
                fallback
            }
        }
    }

    fun renameItem(item: ExplorerItem, newName: String) {
        viewModelScope.launch {
            if (repo.renameItem(item, newName)) {
                _state.update { it.copy(selectedIds = emptySet()) }
                refreshCurrentTab()
            } else {
                _toastEvent.value = "Rename failed"
            }
        }
    }

    fun renameSelectedItem(newName: String) {
        val selected = selectedItems().firstOrNull() ?: return
        renameItem(selected, newName)
    }

    fun copySelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        copyItems(items)
    }

    fun copyItems(items: List<ExplorerItem>) {
        if (items.isEmpty()) return
        _state.update {
            it.copy(clipboard = ExplorerClipboard(items = items, mode = ClipboardMode.COPY))
        }
        _toastEvent.value = "${items.size} item(s) copied"
    }

    fun cutSelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        cutItems(items)
    }

    fun cutItems(items: List<ExplorerItem>) {
        if (items.isEmpty()) return
        _state.update {
            it.copy(clipboard = ExplorerClipboard(items = items, mode = ClipboardMode.CUT))
        }
        _toastEvent.value = "${items.size} item(s) cut"
    }

    fun pasteClipboard() {
        val loc = _state.value.activeTab.location
        pasteClipboardInto(loc)
    }

    fun pasteIntoFolderItem(folder: ExplorerItem) {
        if (!folder.isDirectory) return
        val dest = folderItemToLocation(folder) ?: return
        pasteClipboardInto(dest)
    }

    private fun pasteClipboardInto(destination: ExplorerLocation) {
        val clip = _state.value.clipboard ?: return
        if (destination !is ExplorerLocation.LocalFolder && destination !is ExplorerLocation.SafFolder) {
            _toastEvent.value = "Open Local Disk or Device Storage folder to paste"
            return
        }
        viewModelScope.launch {
            if (repo.pasteItems(clip.items, clip.mode == ClipboardMode.CUT, destination)) {
                if (clip.mode == ClipboardMode.CUT) {
                    _state.update { it.copy(clipboard = null) }
                }
                refreshCurrentTab()
                _toastEvent.value = "Pasted ${clip.items.size} item(s)"
            } else {
                _toastEvent.value = "Paste failed"
            }
        }
    }

    fun deleteSelected() {
        val items = selectedItems()
        if (items.isEmpty()) return
        deleteItems(items)
    }

    fun deleteItems(items: List<ExplorerItem>) {
        if (items.isEmpty()) return
        val inTrash = _state.value.activeTab.location == ExplorerLocation.RecycleBin
        viewModelScope.launch {
            val ok = repo.deleteItems(items, fromRecycleBin = inTrash)
            _state.update { it.copy(selectedIds = emptySet()) }
            refreshCurrentTab()
            _toastEvent.value = when {
                !ok -> "Some items could not be deleted"
                inTrash -> "Deleted permanently"
                else -> "Moved to Recycle Bin"
            }
        }
    }

    fun restoreSelectedFromTrash() {
        val items = selectedItems()
        if (items.isEmpty()) return
        restoreItemsFromTrash(items)
    }

    fun restoreItemsFromTrash(items: List<ExplorerItem>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            repo.restoreFromRecycleBin(items)
            _state.update { it.copy(selectedIds = emptySet()) }
            refreshCurrentTab()
            _toastEvent.value = "Restored ${items.size} item(s)"
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            repo.emptyRecycleBin()
            _state.update { it.copy(selectedIds = emptySet()) }
            refreshCurrentTab()
            _toastEvent.value = "Recycle Bin emptied"
        }
    }

    fun copyPathToClipboard(item: ExplorerItem?) {
        val path = item?.absolutePath
            ?: item?.safDocumentUri
            ?: repo.resolveDisplayPath(_state.value.activeTab.location)
        val cm = getApplication<Application>().getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("Path", path))
        _toastEvent.value = "Path copied: $path"
    }

    fun inspectProperties(item: ExplorerItem?) {
        val loc = _state.value.activeTab.location
        viewModelScope.launch {
            val props = if (item != null) {
                repo.inspectItemProperties(item, loc)
            } else {
                repo.inspectLocationProperties(loc)
            }
            _state.update { it.copy(propertiesInfo = props) }
        }
    }

    fun dismissProperties() {
        _state.update { it.copy(propertiesInfo = null) }
    }

    fun selectedItems(): List<ExplorerItem> {
        val ids = _state.value.selectedIds
        return _state.value.currentItems.filter { ids.contains(it.id) }
    }

    fun getFileUriForWallpaper(item: ExplorerItem): String? =
        repo.getShareOrViewUri(item)?.toString()

    fun clearToast() {
        _toastEvent.value = null
    }
}
