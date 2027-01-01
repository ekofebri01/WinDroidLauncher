package com.example.data

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ExplorerItem
import com.example.model.ExplorerLocation
import com.example.model.ExplorerPropertiesInfo
import com.example.model.ExplorerSortBy
import com.example.model.ExplorerStorageStatus
import com.example.model.ExplorerViewMode
import com.example.model.FileItemKind
import com.example.model.MountedSafFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

private val Context.explorerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "win11_explorer_prefs"
)

data class ExplorerPersistedPrefs(
    val mountedSafFolders: List<MountedSafFolder> = emptyList(),
    val sortBy: ExplorerSortBy = ExplorerSortBy.NAME,
    val sortAscending: Boolean = true,
    val viewMode: ExplorerViewMode = ExplorerViewMode.DETAILS,
    val showDetailsPane: Boolean = false,
    val showHiddenFiles: Boolean = false,
    val compactView: Boolean = false,
    val showItemCheckBoxes: Boolean = true
)

class FileExplorerRepository(private val context: Context) {

    private val sandboxRoot: File = File(context.filesDir, "win11_drive_c")
    private val recycleBinDir: File = File(sandboxRoot, ".RecycleBin")
    private val trashMetaFile: File = File(sandboxRoot, ".recycle_meta.txt")

    private object Keys {
        val MOUNTED_SAF_FOLDERS = stringPreferencesKey("mounted_saf_folders")
        val SORT_BY = stringPreferencesKey("explorer_sort_by")
        val SORT_ASCENDING = booleanPreferencesKey("explorer_sort_ascending")
        val VIEW_MODE = stringPreferencesKey("explorer_view_mode")
        val SHOW_DETAILS_PANE = booleanPreferencesKey("explorer_show_details_pane")
        val SHOW_HIDDEN_FILES = booleanPreferencesKey("explorer_show_hidden_files")
        val COMPACT_VIEW = booleanPreferencesKey("explorer_compact_view")
        val SHOW_ITEM_CHECKBOXES = booleanPreferencesKey("explorer_show_item_checkboxes")
    }

    init {
        ensureWorkspaceInitialized()
    }

    fun hasAllFilesAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { Environment.isExternalStorageManager() }.getOrDefault(false)
        } else {
            val readOk = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            val writeOk = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
            readOk && writeOk
        }
    }

    private fun activeDriveCRoot(): File {
        if (hasAllFilesAccess()) {
            val ext = runCatching { Environment.getExternalStorageDirectory() }.getOrNull()
            if (ext != null && ext.exists() && ext.isDirectory && ext.canRead()) {
                return ext
            }
        }
        return sandboxRoot
    }

    fun getStorageStatus(): ExplorerStorageStatus {
        val granted = hasAllFilesAccess()
        val active = activeDriveCRoot()
        return ExplorerStorageStatus(
            hasAllFilesAccess = granted,
            isRealInternalRootActive = granted && active.absolutePath != sandboxRoot.absolutePath,
            rootDisplayPath = active.absolutePath
        )
    }

    private fun ensureWorkspaceInitialized() {
        val defaultFolders = listOf(
            "Desktop",
            "Documents",
            "Downloads",
            "Pictures",
            "Music",
            ".RecycleBin"
        )
        defaultFolders.forEach { rel ->
            File(sandboxRoot, rel).mkdirs()
        }
        val welcomeFile = File(sandboxRoot, "Documents/Welcome to Win11.txt")
        if (!welcomeFile.exists()) {
            runCatching {
                welcomeFile.writeText(
                    "Windows 11 File Explorer for Android\n" +
                        "====================================\n\n" +
                        "Tips:\n" +
                        "- Grant All Files Access in Local Disk (C:) to browse real Android internal storage.\n" +
                        "- Use '+ New' to create folders, documents, or mount external/SD folders via SAF.\n" +
                        "- Long-press any file, folder, or empty area to open the Windows 11 context menu.\n"
                )
            }
        }
        val notesFile = File(sandboxRoot, "Documents/Quick Notes.md")
        if (!notesFile.exists()) {
            runCatching {
                notesFile.writeText(
                    "# Daily Notes\n\n- Customize desktop wallpaper in Personalize\n- Pin favorite apps to Taskbar\n"
                )
            }
        }
    }

    val persistedPrefsFlow: Flow<ExplorerPersistedPrefs> =
        context.explorerDataStore.data.map { prefs ->
            val rawMounted = prefs[Keys.MOUNTED_SAF_FOLDERS].orEmpty()
            val mounted = if (rawMounted.isBlank()) emptyList()
            else rawMounted.split("\n").mapNotNull { line ->
                val parts = line.split("|", limit = 2)
                if (parts.size == 2 && parts[0].isNotBlank()) {
                    MountedSafFolder(treeUriString = parts[0], displayName = parts[1])
                } else null
            }

            val sortBy = prefs[Keys.SORT_BY]
                ?.let { name -> ExplorerSortBy.entries.firstOrNull { it.name == name } }
                ?: ExplorerSortBy.NAME

            val viewMode = prefs[Keys.VIEW_MODE]
                ?.let { name -> ExplorerViewMode.entries.firstOrNull { it.name == name } }
                ?: ExplorerViewMode.DETAILS

            ExplorerPersistedPrefs(
                mountedSafFolders = mounted,
                sortBy = sortBy,
                sortAscending = prefs[Keys.SORT_ASCENDING] ?: true,
                viewMode = viewMode,
                showDetailsPane = prefs[Keys.SHOW_DETAILS_PANE] ?: false,
                showHiddenFiles = prefs[Keys.SHOW_HIDDEN_FILES] ?: false,
                compactView = prefs[Keys.COMPACT_VIEW] ?: false,
                showItemCheckBoxes = prefs[Keys.SHOW_ITEM_CHECKBOXES] ?: true
            )
        }

    val mountedFoldersFlow: Flow<List<MountedSafFolder>> =
        persistedPrefsFlow.map { it.mountedSafFolders }

    suspend fun loadInitialPrefs(): ExplorerPersistedPrefs = persistedPrefsFlow.first()

    suspend fun saveSortPreferences(sortBy: ExplorerSortBy, ascending: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.SORT_BY] = sortBy.name
            prefs[Keys.SORT_ASCENDING] = ascending
        }
    }

    suspend fun saveViewMode(viewMode: ExplorerViewMode) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.VIEW_MODE] = viewMode.name
        }
    }

    suspend fun saveShowDetailsPane(show: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.SHOW_DETAILS_PANE] = show
        }
    }

    suspend fun saveShowHiddenFiles(show: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.SHOW_HIDDEN_FILES] = show
        }
    }

    suspend fun saveCompactView(compact: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.COMPACT_VIEW] = compact
        }
    }

    suspend fun saveShowItemCheckBoxes(show: Boolean) {
        context.explorerDataStore.edit { prefs ->
            prefs[Keys.SHOW_ITEM_CHECKBOXES] = show
        }
    }

    suspend fun addMountedSafFolder(treeUri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
        }.onFailure {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }

        val docId = DocumentsContract.getTreeDocumentId(treeUri)
        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
        val name = queryDocumentName(docUri) ?: docId.substringAfterLast(':').ifBlank { "Device Folder" }

        context.explorerDataStore.edit { prefs ->
            val existing = prefs[Keys.MOUNTED_SAF_FOLDERS].orEmpty()
                .split("\n")
                .filter { it.isNotBlank() && !it.startsWith("${treeUri}|") }
            val updated = existing + "${treeUri}|${name.replace("|", " ")}"
            prefs[Keys.MOUNTED_SAF_FOLDERS] = updated.joinToString("\n")
        }
    }

    suspend fun removeMountedSafFolder(treeUriString: String) {
        context.explorerDataStore.edit { prefs ->
            val existing = prefs[Keys.MOUNTED_SAF_FOLDERS].orEmpty()
                .split("\n")
                .filter { it.isNotBlank() && !it.startsWith("$treeUriString|") }
            prefs[Keys.MOUNTED_SAF_FOLDERS] = existing.joinToString("\n")
        }
    }

    suspend fun listItems(
        location: ExplorerLocation,
        sortBy: ExplorerSortBy,
        ascending: Boolean,
        searchQuery: String,
        showHiddenFiles: Boolean = false
    ): List<ExplorerItem> = withContext(Dispatchers.IO) {
        val rawItems = when (location) {
            ExplorerLocation.Home -> emptyList()
            ExplorerLocation.ThisPc -> emptyList()
            ExplorerLocation.RecycleBin -> listRecycleBinItems()
            is ExplorerLocation.LocalFolder -> listLocalFolder(location.relativePath, showHiddenFiles)
            is ExplorerLocation.SafFolder -> listSafFolder(
                location.treeUriString,
                location.documentUriString,
                showHiddenFiles
            )
        }

        val filtered = if (searchQuery.isBlank()) {
            rawItems
        } else {
            rawItems.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }

        sortItems(filtered, sortBy, ascending)
    }

    suspend fun listRecentFiles(showHiddenFiles: Boolean = false): List<ExplorerItem> = withContext(Dispatchers.IO) {
        val collected = mutableListOf<ExplorerItem>()
        val activeRoot = activeDriveCRoot()
        if (activeRoot.absolutePath != sandboxRoot.absolutePath) {
            val scanDirs = listOf(
                "Download",
                "Downloads",
                "Documents",
                "Pictures",
                "DCIM",
                "Music",
                "Movies",
                "Desktop"
            )
            // Root-level files
            activeRoot.listFiles()
                ?.filter { it.isFile && (showHiddenFiles || !it.name.startsWith(".")) }
                ?.forEach { file ->
                    collected.add(fileToExplorerItem(file, file.name))
                }
            // Shallow bounded scan inside primary user folders
            scanDirs.forEach { folderName ->
                val dir = File(activeRoot, folderName)
                if (dir.exists() && dir.isDirectory && dir.canRead()) {
                    dir.walkTopDown()
                        .maxDepth(2)
                        .onEnter { sub ->
                            (showHiddenFiles || !sub.name.startsWith(".")) &&
                                sub.name != "Android"
                        }
                        .filter { it.isFile && (showHiddenFiles || !it.name.startsWith(".")) }
                        .take(16)
                        .forEach { file ->
                            val rel = runCatching { file.relativeTo(activeRoot).path }.getOrElse { file.name }
                            collected.add(fileToExplorerItem(file, rel))
                        }
                }
            }
        }

        if (collected.isEmpty()) {
            sandboxRoot.walkTopDown()
                .filter {
                    it.isFile &&
                        !it.absolutePath.contains(".RecycleBin") &&
                        (showHiddenFiles || !it.name.startsWith("."))
                }
                .forEach { file ->
                    val rel = file.relativeTo(sandboxRoot).path
                    collected.add(fileToExplorerItem(file, rel))
                }
        }

        collected
            .distinctBy { it.absolutePath ?: it.id }
            .sortedByDescending { it.lastModifiedMillis }
            .take(12)
    }

    private fun listLocalFolder(relativePath: String, showHiddenFiles: Boolean): List<ExplorerItem> {
        val targetDir = resolveLocalFile(relativePath) ?: return emptyList()
        if (!targetDir.exists() || !targetDir.isDirectory || !targetDir.canRead()) return emptyList()
        val effectiveRel = effectiveRelativePath(relativePath)
        return targetDir.listFiles()
            ?.filter { showHiddenFiles || !it.name.startsWith(".") }
            ?.map { file ->
                val rel = if (effectiveRel.isBlank()) file.name else "$effectiveRel/${file.name}"
                fileToExplorerItem(file, rel)
            }
            ?: emptyList()
    }

    private fun listRecycleBinItems(): List<ExplorerItem> {
        if (!recycleBinDir.exists()) return emptyList()
        val meta = loadTrashMeta()
        return recycleBinDir.listFiles()?.map { file ->
            val rel = ".RecycleBin/${file.name}"
            fileToExplorerItem(file, rel, originalPath = meta[file.name])
        } ?: emptyList()
    }

    private fun listSafFolder(
        treeUriString: String,
        documentUriString: String,
        showHiddenFiles: Boolean
    ): List<ExplorerItem> {
        val treeUri = Uri.parse(treeUriString)
        val docUri = Uri.parse(documentUriString)
        val docId = runCatching { DocumentsContract.getDocumentId(docUri) }
            .getOrElse { DocumentsContract.getTreeDocumentId(treeUri) }
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)

        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED
        )

        val result = mutableListOf<ExplorerItem>()
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext()) {
                    val childId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "Unnamed" else "Unnamed"
                    val isHidden = name.startsWith(".")
                    if (!showHiddenFiles && isHidden) continue
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "*/*" else "*/*"
                    val size = if (sizeIdx >= 0) cursor.getLong(sizeIdx) else 0L
                    val modified = if (modIdx >= 0) cursor.getLong(modIdx) else 0L
                    val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
                    val childDocUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, childId).toString()

                    result.add(
                        ExplorerItem(
                            id = childDocUri,
                            name = name,
                            isDirectory = isDir,
                            sizeBytes = size,
                            lastModifiedMillis = modified,
                            mimeType = mime,
                            kind = if (isDir) FileItemKind.FOLDER else detectKind(name, mime),
                            safDocumentUri = childDocUri,
                            safTreeUri = treeUriString,
                            isHidden = isHidden
                        )
                    )
                }
            }
        }
        return result
    }

    suspend fun createFolder(location: ExplorerLocation, folderName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = sanitizeName(folderName) ?: return@withContext false
        when (location) {
            is ExplorerLocation.LocalFolder -> {
                val parent = resolveLocalFile(location.relativePath) ?: return@withContext false
                if (!parent.exists()) parent.mkdirs()
                val target = uniqueFile(File(parent, clean))
                target.mkdirs()
            }
            is ExplorerLocation.SafFolder -> {
                runCatching {
                    DocumentsContract.createDocument(
                        context.contentResolver,
                        Uri.parse(location.documentUriString),
                        DocumentsContract.Document.MIME_TYPE_DIR,
                        clean
                    ) != null
                }.getOrDefault(false)
            }
            else -> false
        }
    }

    suspend fun createTextFile(location: ExplorerLocation, fileName: String, content: String = ""): Boolean =
        withContext(Dispatchers.IO) {
            val clean = sanitizeName(fileName)?.let {
                if (it.contains('.')) it else "$it.txt"
            } ?: return@withContext false
            when (location) {
                is ExplorerLocation.LocalFolder -> {
                    val parent = resolveLocalFile(location.relativePath) ?: return@withContext false
                    if (!parent.exists()) parent.mkdirs()
                    val target = uniqueFile(File(parent, clean))
                    runCatching {
                        target.writeText(content)
                        true
                    }.getOrDefault(false)
                }
                is ExplorerLocation.SafFolder -> {
                    runCatching {
                        val created = DocumentsContract.createDocument(
                            context.contentResolver,
                            Uri.parse(location.documentUriString),
                            guessMimeType(clean),
                            clean
                        ) ?: return@runCatching false
                        context.contentResolver.openOutputStream(created)?.use { out ->
                            out.write(content.toByteArray())
                        }
                        true
                    }.getOrDefault(false)
                }
                else -> false
            }
        }

    suspend fun importUriToLocation(uri: Uri, destination: ExplorerLocation): Boolean = withContext(Dispatchers.IO) {
        val rawName = queryDocumentName(uri) ?: "Imported_${System.currentTimeMillis()}"
        val cleanName = sanitizeName(rawName) ?: "ImportedFile"
        when (destination) {
            is ExplorerLocation.LocalFolder -> {
                val parent = resolveLocalFile(destination.relativePath) ?: return@withContext false
                if (!parent.exists()) parent.mkdirs()
                val dest = uniqueFile(File(parent, cleanName))
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        dest.outputStream().use { output -> input.copyTo(output) }
                    } ?: return@runCatching false
                    true
                }.getOrDefault(false)
            }
            is ExplorerLocation.SafFolder -> {
                runCatching {
                    val created = DocumentsContract.createDocument(
                        context.contentResolver,
                        Uri.parse(destination.documentUriString),
                        guessMimeType(cleanName),
                        cleanName
                    ) ?: return@runCatching false
                    context.contentResolver.openInputStream(uri)?.use { input ->
                        context.contentResolver.openOutputStream(created)?.use { output ->
                            input.copyTo(output)
                        }
                    } ?: return@runCatching false
                    true
                }.getOrDefault(false)
            }
            else -> false
        }
    }

    suspend fun readTextContent(item: ExplorerItem): String? = withContext(Dispatchers.IO) {
        runCatching {
            when {
                item.absolutePath != null -> {
                    val file = File(item.absolutePath)
                    if (!file.exists()) return@runCatching null
                    if (file.length() > 512_000L) {
                        file.bufferedReader().use { it.readText().take(20_000) + "\n\n... (Truncated)" }
                    } else {
                        file.readText()
                    }
                }
                item.localRelativePath != null -> {
                    val file = resolveLocalFile(item.localRelativePath) ?: return@runCatching null
                    if (file.length() > 512_000L) {
                        file.bufferedReader().use { it.readText().take(20_000) + "\n\n... (Truncated)" }
                    } else {
                        file.readText()
                    }
                }
                item.safDocumentUri != null -> {
                    context.contentResolver.openInputStream(Uri.parse(item.safDocumentUri))?.use { stream ->
                        stream.bufferedReader().readText().take(50_000)
                    }
                }
                else -> null
            }
        }.getOrNull()
    }

    suspend fun writeTextContent(item: ExplorerItem, content: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            when {
                item.absolutePath != null -> {
                    File(item.absolutePath).writeText(content)
                    true
                }
                item.localRelativePath != null -> {
                    val file = resolveLocalFile(item.localRelativePath) ?: return@runCatching false
                    file.writeText(content)
                    true
                }
                item.safDocumentUri != null -> {
                    context.contentResolver.openOutputStream(Uri.parse(item.safDocumentUri), "wt")?.use { out ->
                        out.write(content.toByteArray())
                    }
                    true
                }
                else -> false
            }
        }.getOrDefault(false)
    }

    suspend fun renameItem(item: ExplorerItem, newName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = sanitizeName(newName) ?: return@withContext false
        when {
            item.absolutePath != null || item.localRelativePath != null -> {
                val src = resolveItemFile(item) ?: return@withContext false
                val dst = File(src.parentFile, clean)
                if (dst.exists()) return@withContext false
                src.renameTo(dst)
            }
            item.safDocumentUri != null -> {
                runCatching {
                    DocumentsContract.renameDocument(
                        context.contentResolver,
                        Uri.parse(item.safDocumentUri),
                        clean
                    ) != null
                }.getOrDefault(false)
            }
            else -> false
        }
    }

    suspend fun pasteItems(
        items: List<ExplorerItem>,
        isMove: Boolean,
        destination: ExplorerLocation
    ): Boolean = withContext(Dispatchers.IO) {
        when (destination) {
            is ExplorerLocation.LocalFolder -> pasteIntoLocalFolder(items, isMove, destination)
            is ExplorerLocation.SafFolder -> pasteIntoSafFolder(items, isMove, destination)
            else -> false
        }
    }

    private fun pasteIntoLocalFolder(
        items: List<ExplorerItem>,
        isMove: Boolean,
        destination: ExplorerLocation.LocalFolder
    ): Boolean {
        val destDir = resolveLocalFile(destination.relativePath) ?: return false
        if (!destDir.exists()) destDir.mkdirs()
        val destCanonical = runCatching { destDir.canonicalPath }.getOrElse { return false }

        var allOk = true
        items.forEach { item ->
            val srcFile = resolveItemFile(item)
            if (srcFile != null && srcFile.exists()) {
                val srcCanonical = runCatching { srcFile.canonicalPath }.getOrNull()
                if (srcCanonical != null && srcFile.isDirectory &&
                    (destCanonical == srcCanonical || destCanonical.startsWith("$srcCanonical${File.separator}"))
                ) {
                    allOk = false
                    return@forEach
                }
                val target = uniqueFile(File(destDir, srcFile.name))
                val copied = runCatching {
                    if (srcFile.isDirectory) srcFile.copyRecursively(target, overwrite = false)
                    else srcFile.copyTo(target, overwrite = false).exists()
                }.getOrDefault(false)
                if (copied && isMove) {
                    srcFile.deleteRecursively()
                }
                if (!copied) allOk = false
            } else if (item.safDocumentUri != null && item.safTreeUri != null) {
                val copied = copySafItemToLocalDir(
                    treeUriString = item.safTreeUri,
                    docUriString = item.safDocumentUri,
                    name = item.name,
                    isDirectory = item.isDirectory,
                    destParentDir = destDir
                )
                if (copied && isMove) {
                    runCatching {
                        DocumentsContract.deleteDocument(
                            context.contentResolver,
                            Uri.parse(item.safDocumentUri)
                        )
                    }
                }
                if (!copied) allOk = false
            } else {
                allOk = false
            }
        }
        return allOk
    }

    private fun pasteIntoSafFolder(
        items: List<ExplorerItem>,
        isMove: Boolean,
        destination: ExplorerLocation.SafFolder
    ): Boolean {
        val destDocUri = Uri.parse(destination.documentUriString)
        var allOk = true
        items.forEach { item ->
            val srcFile = resolveItemFile(item)
            if (srcFile != null && srcFile.exists()) {
                val copied = copyLocalFileToSafDir(srcFile, destDocUri)
                if (copied && isMove) {
                    srcFile.deleteRecursively()
                }
                if (!copied) allOk = false
            } else if (item.safDocumentUri != null && item.safTreeUri != null) {
                if (item.isDirectory && item.safDocumentUri == destination.documentUriString) {
                    allOk = false
                    return@forEach
                }
                val copied = copySafItemToSafDir(
                    srcTreeUriString = item.safTreeUri,
                    srcDocUriString = item.safDocumentUri,
                    name = item.name,
                    mimeType = item.mimeType,
                    isDirectory = item.isDirectory,
                    destParentDocUri = destDocUri
                )
                if (copied && isMove) {
                    runCatching {
                        DocumentsContract.deleteDocument(
                            context.contentResolver,
                            Uri.parse(item.safDocumentUri)
                        )
                    }
                }
                if (!copied) allOk = false
            } else {
                allOk = false
            }
        }
        return allOk
    }

    private fun copySafItemToLocalDir(
        treeUriString: String,
        docUriString: String,
        name: String,
        isDirectory: Boolean,
        destParentDir: File
    ): Boolean {
        return if (isDirectory) {
            val targetDir = uniqueFile(File(destParentDir, name))
            if (!targetDir.mkdirs()) return false
            val children = listSafFolder(treeUriString, docUriString, showHiddenFiles = true)
            children.all { child ->
                val childDoc = child.safDocumentUri ?: return@all false
                copySafItemToLocalDir(treeUriString, childDoc, child.name, child.isDirectory, targetDir)
            }
        } else {
            val target = uniqueFile(File(destParentDir, name))
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(docUriString))?.use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                } ?: return@runCatching false
                true
            }.getOrDefault(false)
        }
    }

    private fun copyLocalFileToSafDir(src: File, destParentDocUri: Uri): Boolean {
        return if (src.isDirectory) {
            val createdDirUri = runCatching {
                DocumentsContract.createDocument(
                    context.contentResolver,
                    destParentDocUri,
                    DocumentsContract.Document.MIME_TYPE_DIR,
                    src.name
                )
            }.getOrNull() ?: return false
            src.listFiles()?.all { child ->
                copyLocalFileToSafDir(child, createdDirUri)
            } ?: true
        } else {
            runCatching {
                val createdFileUri = DocumentsContract.createDocument(
                    context.contentResolver,
                    destParentDocUri,
                    guessMimeType(src.name),
                    src.name
                ) ?: return@runCatching false
                src.inputStream().use { input ->
                    context.contentResolver.openOutputStream(createdFileUri)?.use { output ->
                        input.copyTo(output)
                    } ?: return@runCatching false
                }
                true
            }.getOrDefault(false)
        }
    }

    private fun copySafItemToSafDir(
        srcTreeUriString: String,
        srcDocUriString: String,
        name: String,
        mimeType: String,
        isDirectory: Boolean,
        destParentDocUri: Uri
    ): Boolean {
        return if (isDirectory) {
            val createdDirUri = runCatching {
                DocumentsContract.createDocument(
                    context.contentResolver,
                    destParentDocUri,
                    DocumentsContract.Document.MIME_TYPE_DIR,
                    name
                )
            }.getOrNull() ?: return false
            val children = listSafFolder(srcTreeUriString, srcDocUriString, showHiddenFiles = true)
            children.all { child ->
                val childDoc = child.safDocumentUri ?: return@all false
                copySafItemToSafDir(
                    srcTreeUriString,
                    childDoc,
                    child.name,
                    child.mimeType,
                    child.isDirectory,
                    createdDirUri
                )
            }
        } else {
            runCatching {
                val resolvedMime = mimeType.ifBlank { guessMimeType(name) }
                val createdFileUri = DocumentsContract.createDocument(
                    context.contentResolver,
                    destParentDocUri,
                    resolvedMime,
                    name
                ) ?: return@runCatching false
                context.contentResolver.openInputStream(Uri.parse(srcDocUriString))?.use { input ->
                    context.contentResolver.openOutputStream(createdFileUri)?.use { output ->
                        input.copyTo(output)
                    } ?: return@runCatching false
                } ?: return@runCatching false
                true
            }.getOrDefault(false)
        }
    }

    suspend fun deleteItems(items: List<ExplorerItem>, fromRecycleBin: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            var allOk = true
            val meta = loadTrashMeta().toMutableMap()
            items.forEach { item ->
                val file = resolveItemFile(item)
                when {
                    file != null -> {
                        if (file.exists()) {
                            if (fromRecycleBin) {
                                meta.remove(file.name)
                                if (!file.deleteRecursively()) allOk = false
                            } else {
                                recycleBinDir.mkdirs()
                                val trashed = uniqueFile(File(recycleBinDir, file.name))
                                val moved = file.renameTo(trashed) || run {
                                    val ok = file.copyRecursively(trashed, overwrite = false)
                                    if (ok) file.deleteRecursively()
                                    ok
                                }
                                if (moved) {
                                    meta[trashed.name] = item.absolutePath ?: item.localRelativePath.orEmpty()
                                } else {
                                    allOk = false
                                }
                            }
                        }
                    }
                    item.safDocumentUri != null -> {
                        val deleted = runCatching {
                            DocumentsContract.deleteDocument(
                                context.contentResolver,
                                Uri.parse(item.safDocumentUri)
                            )
                        }.getOrDefault(false)
                        if (!deleted) allOk = false
                    }
                }
            }
            saveTrashMeta(meta)
            allOk
        }

    suspend fun restoreFromRecycleBin(items: List<ExplorerItem>): Boolean = withContext(Dispatchers.IO) {
        val meta = loadTrashMeta().toMutableMap()
        var allOk = true
        items.forEach { item ->
            val file = resolveItemFile(item) ?: return@forEach
            val origSaved = meta[file.name]
            val origFile = when {
                origSaved != null && origSaved.startsWith("/") -> File(origSaved)
                origSaved != null && origSaved.isNotBlank() ->
                    resolveLocalFile(origSaved) ?: File(activeDriveCRoot(), "Documents/${file.name}")
                else -> File(activeDriveCRoot(), "Documents/${file.name}")
            }
            origFile.parentFile?.mkdirs()
            val target = uniqueFile(origFile)
            val moved = file.renameTo(target) || run {
                val ok = file.copyRecursively(target, overwrite = false)
                if (ok) file.deleteRecursively()
                ok
            }
            if (moved) meta.remove(file.name) else allOk = false
        }
        saveTrashMeta(meta)
        allOk
    }

    suspend fun emptyRecycleBin(): Boolean = withContext(Dispatchers.IO) {
        val ok = recycleBinDir.listFiles()?.all { it.deleteRecursively() } ?: true
        saveTrashMeta(emptyMap())
        ok
    }

    suspend fun inspectItemProperties(item: ExplorerItem, location: ExplorerLocation): ExplorerPropertiesInfo =
        withContext(Dispatchers.IO) {
            val file = resolveItemFile(item)
            if (file != null && file.exists()) {
                var folderCount = 0
                var fileCount = 0
                var totalBytes = if (file.isFile) file.length() else 0L
                if (file.isDirectory) {
                    var visited = 0
                    file.walkTopDown().drop(1).forEach { child ->
                        if (visited++ >= 5000) return@forEach
                        if (child.isDirectory) folderCount++
                        else {
                            fileCount++
                            totalBytes += child.length()
                        }
                    }
                }
                ExplorerPropertiesInfo(
                    name = item.name,
                    kindLabel = if (item.isDirectory) "File folder" else "${item.kind.name.lowercase().replaceFirstChar { it.uppercase() }} file",
                    locationLabel = location.title,
                    fullPath = file.absolutePath,
                    sizeBytes = totalBytes,
                    containsFiles = fileCount,
                    containsFolders = folderCount,
                    lastModifiedMillis = file.lastModified(),
                    mimeType = item.mimeType,
                    isDirectory = item.isDirectory,
                    isWritable = file.canWrite(),
                    isHidden = file.isHidden || item.name.startsWith(".")
                )
            } else {
                ExplorerPropertiesInfo(
                    name = item.name,
                    kindLabel = if (item.isDirectory) "Device folder (SAF)" else item.kind.name.lowercase().replaceFirstChar { it.uppercase() },
                    locationLabel = location.title,
                    fullPath = item.safDocumentUri ?: item.localRelativePath ?: item.name,
                    sizeBytes = item.sizeBytes,
                    lastModifiedMillis = item.lastModifiedMillis,
                    mimeType = item.mimeType,
                    isDirectory = item.isDirectory,
                    isWritable = true,
                    isHidden = item.isHidden
                )
            }
        }

    suspend fun inspectLocationProperties(location: ExplorerLocation): ExplorerPropertiesInfo =
        withContext(Dispatchers.IO) {
            when (location) {
                is ExplorerLocation.LocalFolder -> {
                    val dir = resolveLocalFile(location.relativePath)
                    if (dir != null && dir.exists()) {
                        var folderCount = 0
                        var fileCount = 0
                        var totalBytes = 0L
                        dir.listFiles()?.forEach { child ->
                            if (child.isDirectory) folderCount++ else {
                                fileCount++
                                totalBytes += child.length()
                            }
                        }
                        ExplorerPropertiesInfo(
                            name = location.title,
                            kindLabel = if (location.relativePath.isBlank()) "Local Disk" else "File folder",
                            locationLabel = if (location.relativePath.isBlank()) "This PC" else "Local Disk (C:)\\${location.relativePath}",
                            fullPath = dir.absolutePath,
                            sizeBytes = totalBytes,
                            containsFiles = fileCount,
                            containsFolders = folderCount,
                            lastModifiedMillis = dir.lastModified(),
                            mimeType = DocumentsContract.Document.MIME_TYPE_DIR,
                            isDirectory = true,
                            isWritable = dir.canWrite()
                        )
                    } else {
                        ExplorerPropertiesInfo(
                            name = location.title,
                            kindLabel = "Folder",
                            locationLabel = "This PC",
                            fullPath = location.relativePath,
                            sizeBytes = 0L,
                            isDirectory = true,
                            isWritable = false
                        )
                    }
                }
                is ExplorerLocation.SafFolder -> {
                    val children = listSafFolder(location.treeUriString, location.documentUriString, true)
                    ExplorerPropertiesInfo(
                        name = location.title,
                        kindLabel = "Mounted Device Folder (SAF)",
                        locationLabel = "Device Storage",
                        fullPath = location.documentUriString,
                        sizeBytes = children.filterNot { it.isDirectory }.sumOf { it.sizeBytes },
                        containsFiles = children.count { !it.isDirectory },
                        containsFolders = children.count { it.isDirectory },
                        isDirectory = true,
                        isWritable = true
                    )
                }
                ExplorerLocation.RecycleBin -> {
                    val items = listRecycleBinItems()
                    ExplorerPropertiesInfo(
                        name = "Recycle Bin",
                        kindLabel = "System Folder",
                        locationLabel = "Desktop",
                        fullPath = recycleBinDir.absolutePath,
                        sizeBytes = items.filterNot { it.isDirectory }.sumOf { it.sizeBytes },
                        containsFiles = items.count { !it.isDirectory },
                        containsFolders = items.count { it.isDirectory },
                        isDirectory = true,
                        isWritable = true
                    )
                }
                else -> ExplorerPropertiesInfo(
                    name = location.title,
                    kindLabel = "System Location",
                    locationLabel = "Windows 11",
                    fullPath = location.title,
                    sizeBytes = 0L,
                    isDirectory = true,
                    isWritable = false
                )
            }
        }

    fun resolveDisplayPath(location: ExplorerLocation): String {
        return when (location) {
            is ExplorerLocation.LocalFolder ->
                resolveLocalFile(location.relativePath)?.absolutePath ?: location.relativePath
            is ExplorerLocation.SafFolder -> location.documentUriString
            ExplorerLocation.RecycleBin -> recycleBinDir.absolutePath
            else -> location.title
        }
    }

    fun getShareOrViewUri(item: ExplorerItem): Uri? {
        return when {
            item.safDocumentUri != null -> Uri.parse(item.safDocumentUri)
            item.absolutePath != null || item.localRelativePath != null -> {
                val file = resolveItemFile(item) ?: return null
                runCatching {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                }.getOrNull()
            }
            else -> null
        }
    }

    fun openExternally(item: ExplorerItem): Boolean {
        val uri = getShareOrViewUri(item) ?: return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, item.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun shareItem(item: ExplorerItem): Boolean {
        val uri = getShareOrViewUri(item) ?: return false
        return runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = item.mimeType.ifBlank { "*/*" }
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share ${item.name}").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    private fun resolveItemFile(item: ExplorerItem): File? {
        if (item.absolutePath != null) {
            return File(item.absolutePath)
        }
        if (item.localRelativePath != null) {
            return resolveLocalFile(item.localRelativePath)
        }
        return null
    }

    private fun effectiveRelativePath(relativePath: String): String {
        val clean = relativePath.trimStart('/')
        val activeRoot = activeDriveCRoot()
        if (activeRoot.absolutePath != sandboxRoot.absolutePath) {
            if (clean == "Downloads" && !File(activeRoot, "Downloads").exists() && File(activeRoot, "Download").exists()) {
                return "Download"
            }
            if (clean.startsWith("Downloads/") && !File(activeRoot, "Downloads").exists() && File(activeRoot, "Download").exists()) {
                return "Download/" + clean.removePrefix("Downloads/")
            }
            if (clean == "Videos" && !File(activeRoot, "Videos").exists() && File(activeRoot, "Movies").exists()) {
                return "Movies"
            }
            if (clean.startsWith("Videos/") && !File(activeRoot, "Videos").exists() && File(activeRoot, "Movies").exists()) {
                return "Movies/" + clean.removePrefix("Videos/")
            }
        }
        return clean
    }

    private fun resolveLocalFile(relativePath: String): File? {
        val clean = effectiveRelativePath(relativePath)
        if (clean == ".RecycleBin" || clean.startsWith(".RecycleBin/")) {
            val target = File(sandboxRoot, clean)
            val rootCanon = sandboxRoot.canonicalPath
            val targetCanon = target.canonicalPath
            return if (targetCanon == rootCanon || targetCanon.startsWith("$rootCanon${File.separator}")) {
                target
            } else null
        }

        val root = activeDriveCRoot()
        val target = if (clean.isBlank()) root else File(root, clean)
        val rootCanonical = root.canonicalPath
        val targetCanonical = target.canonicalPath
        return if (targetCanonical == rootCanonical || targetCanonical.startsWith("$rootCanonical${File.separator}")) {
            target
        } else null
    }

    private fun fileToExplorerItem(
        file: File,
        relativePath: String,
        originalPath: String? = null
    ): ExplorerItem {
        val isDir = file.isDirectory
        val mime = if (isDir) {
            DocumentsContract.Document.MIME_TYPE_DIR
        } else {
            guessMimeType(file.name)
        }
        val childCount = if (isDir) {
            runCatching { file.listFiles()?.count { !it.name.startsWith(".") }?.toLong() }.getOrNull() ?: 0L
        } else {
            file.length()
        }
        return ExplorerItem(
            id = "local_${file.absolutePath}",
            name = file.name,
            isDirectory = isDir,
            sizeBytes = childCount,
            lastModifiedMillis = file.lastModified(),
            mimeType = mime,
            kind = if (isDir) FileItemKind.FOLDER else detectKind(file.name, mime),
            localRelativePath = relativePath,
            originalPathBeforeTrash = originalPath,
            absolutePath = file.absolutePath,
            isHidden = file.name.startsWith(".") || file.isHidden
        )
    }

    private fun sortItems(
        items: List<ExplorerItem>,
        sortBy: ExplorerSortBy,
        ascending: Boolean
    ): List<ExplorerItem> {
        val comparator = when (sortBy) {
            ExplorerSortBy.NAME -> compareBy<ExplorerItem> { !it.isDirectory }.thenBy { it.name.lowercase() }
            ExplorerSortBy.DATE_MODIFIED -> compareBy<ExplorerItem> { !it.isDirectory }.thenBy { it.lastModifiedMillis }
            ExplorerSortBy.SIZE -> compareBy<ExplorerItem> { !it.isDirectory }.thenBy { it.sizeBytes }
            ExplorerSortBy.TYPE -> compareBy<ExplorerItem> { !it.isDirectory }.thenBy { it.kind.name }.thenBy { it.name.lowercase() }
        }
        val sorted = items.sortedWith(comparator)
        return if (ascending) sorted else {
            val dirs = sorted.filter { it.isDirectory }
            val files = sorted.filterNot { it.isDirectory }
            dirs.reversed() + files.reversed()
        }
    }

    private fun queryDocumentName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) cursor.getString(idx) else null
                } else null
            }
        }.getOrNull()
    }

    private fun loadTrashMeta(): Map<String, String> {
        if (!trashMetaFile.exists()) return emptyMap()
        return runCatching {
            trashMetaFile.readLines()
                .mapNotNull { line ->
                    val parts = line.split("=", limit = 2)
                    if (parts.size == 2) parts[0] to parts[1] else null
                }
                .toMap()
        }.getOrDefault(emptyMap())
    }

    private fun saveTrashMeta(meta: Map<String, String>) {
        runCatching {
            trashMetaFile.writeText(meta.entries.joinToString("\n") { "${it.key}=${it.value}" })
        }
    }

    private fun uniqueFile(desired: File): File {
        if (!desired.exists()) return desired
        val base = desired.nameWithoutExtension
        val ext = desired.extension
        var idx = 1
        while (true) {
            val candidateName = if (ext.isBlank()) "$base ($idx)" else "$base ($idx).$ext"
            val candidate = File(desired.parentFile, candidateName)
            if (!candidate.exists()) return candidate
            idx++
        }
    }

    private fun sanitizeName(raw: String): String? {
        val cleaned = raw.trim().replace("/", "").replace("\\", "")
        return cleaned.takeIf { it.isNotBlank() && it != "." && it != ".." }
    }

    private fun guessMimeType(name: String): String {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "md", "txt", "log", "json", "xml", "kt", "java", "py", "csv" -> "text/plain"
            "pdf" -> "application/pdf"
            "zip", "rar", "7z", "tar", "gz" -> "application/zip"
            else -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: "application/octet-stream"
        }
    }

    private fun detectKind(name: String, mime: String): FileItemKind {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when {
            mime.startsWith("image/") || ext in setOf("png", "jpg", "jpeg", "webp", "gif", "bmp") -> FileItemKind.IMAGE
            mime.startsWith("video/") || ext in setOf("mp4", "mkv", "mov", "avi", "webm") -> FileItemKind.VIDEO
            mime.startsWith("audio/") || ext in setOf("mp3", "wav", "ogg", "flac", "m4a") -> FileItemKind.AUDIO
            mime == "application/pdf" || ext == "pdf" -> FileItemKind.PDF
            ext in setOf("zip", "rar", "7z", "tar", "gz", "apk") -> FileItemKind.ARCHIVE
            mime.startsWith("text/") || ext in setOf("txt", "md", "json", "xml", "kt", "java", "py", "csv", "log") -> FileItemKind.TEXT
            else -> FileItemKind.OTHER
        }
    }
}
