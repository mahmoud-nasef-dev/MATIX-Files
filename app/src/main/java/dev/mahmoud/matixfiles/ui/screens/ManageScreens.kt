@file:OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)

package dev.mahmoud.matixfiles.ui.screens

import dev.mahmoud.matixfiles.ui.icons.LucideIcons

import android.app.usage.StorageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Environment
import android.os.Process
import android.os.storage.StorageManager
import android.provider.OpenableColumns
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.navigation.NavController
import dev.mahmoud.matixfiles.VaultXApp
import dev.mahmoud.matixfiles.data.db.TrashItem
import dev.mahmoud.matixfiles.data.db.VaultItem
import dev.mahmoud.matixfiles.data.files.ApkManager
import dev.mahmoud.matixfiles.data.files.FileOps
import dev.mahmoud.matixfiles.data.files.PrivilegedAccess
import dev.mahmoud.matixfiles.data.files.WhatsAppBackupProtection
import dev.mahmoud.matixfiles.security.Crypto
import dev.mahmoud.matixfiles.ui.externalOpen
import dev.mahmoud.matixfiles.work.FileOpProgress
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.attribute.BasicFileAttributes
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicLongArray

@Composable
private fun Bar(title: String, nav: NavController, actions: @Composable RowScope.() -> Unit = {}) {
    TopAppBar(title = { Text(FileOps.ltr(title)) }, navigationIcon = { IconButton({ nav.popBackStack() }) { Icon(LucideIcons.ArrowBack, "Back") } }, actions = actions)
}

// ---------------- Recycle bin ----------------
@Composable
fun TrashScreen(nav: NavController) {
    val ctx = LocalContext.current
    val sl = remember { (ctx.applicationContext as VaultXApp).sl }
    val scope = rememberCoroutineScope()
    val items by sl.trash.items.collectAsState(emptyList())
    var confirmEmpty by remember { mutableStateOf(false) }
    var deleteForeverItem by remember { mutableStateOf<TrashItem?>(null) }

    fun emptyTrash() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                FileOpProgress.run(ctx, "Emptying recycle bin", "Recycle bin emptied") { reporter ->
                    kotlinx.coroutines.runBlocking { sl.trash.empty(reporter) }
                }
            }.onFailure { e ->
                withContext(Dispatchers.Main) { Toast.makeText(ctx, FileOps.ltr(e.message ?: "Failed"), Toast.LENGTH_LONG).show() }
            }
        }
    }

    fun deleteForever(item: TrashItem) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                FileOpProgress.run(ctx, "Deleting", "Deleted ${item.name}") { reporter ->
                    kotlinx.coroutines.runBlocking { sl.trash.deleteForever(item, reporter) }
                }
            }.onFailure { e ->
                withContext(Dispatchers.Main) { Toast.makeText(ctx, FileOps.ltr(e.message ?: "Failed"), Toast.LENGTH_LONG).show() }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Bar("Recycle bin", nav) {
            TextButton({ confirmEmpty = true }, enabled = items.isNotEmpty()) { Text("Empty") }
        }
        if (items.isEmpty()) Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Recycle bin is empty") }
        LazyColumn {
            items(items, key = { it.id }, contentType = { "row" }) { i ->
                ListItem(
                    headlineContent = { Text(FileOps.ltr(i.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(FileOps.ltr("${FileOps.formatSize(i.size)} • from ${i.originalPath.substringBeforeLast('/')}"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    trailingContent = {
                        Row {
                            IconButton({
                                scope.launch(Dispatchers.IO) {
                                    runCatching {
                                        FileOpProgress.run(ctx, "Restoring", FileOps.ltr("Restored ${i.name}")) { reporter ->
                                            kotlinx.coroutines.runBlocking { sl.trash.restore(i, reporter) }
                                        }
                                    }.onFailure { e ->
                                        withContext(Dispatchers.Main) { Toast.makeText(ctx, FileOps.ltr(e.message ?: "Failed"), Toast.LENGTH_LONG).show() }
                                    }
                                }
                            }) { Icon(LucideIcons.Restore, "Restore") }
                            IconButton({ deleteForeverItem = i }) { Icon(LucideIcons.DeleteForever, "Delete forever") }
                        }
                    })
            }
        }
    }

    if (confirmEmpty) {
        val count = items.size
        val countLabel = FileOps.count(count, "item")
        val totalSize = items.sumOf { it.size }
        AlertDialog(
            onDismissRequest = { confirmEmpty = false },
            title = { Text("Empty recycle bin?") },
            text = { Text(FileOps.ltr("Permanently delete $countLabel (${FileOps.formatSize(totalSize)})? This cannot be undone.")) },
            confirmButton = {
                TextButton({
                    confirmEmpty = false
                    emptyTrash()
                }) { Text("Delete permanently") }
            },
            dismissButton = { TextButton({ confirmEmpty = false }) { Text("Cancel") } }
        )
    }

    deleteForeverItem?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteForeverItem = null },
            title = { Text("Delete forever?") },
            text = { Text(FileOps.ltr("Permanently delete \"${item.name}\" (${FileOps.formatSize(item.size)})? This cannot be undone.")) },
            confirmButton = {
                TextButton({
                    deleteForeverItem = null
                    deleteForever(item)
                }) { Text("Delete forever") }
            },
            dismissButton = { TextButton({ deleteForeverItem = null }) { Text("Cancel") } }
        )
    }
}

// ---------------- Secret vault ----------------
private fun displayName(ctx: Context, u: Uri): String =
    ctx.contentResolver.query(u, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
        if (c.moveToFirst()) c.getString(0) else null
    } ?: "file_${System.currentTimeMillis()}"

@Composable
fun VaultScreen(nav: NavController) {
    val ctx = LocalContext.current
    val sl = remember { (ctx.applicationContext as VaultXApp).sl }
    val scope = rememberCoroutineScope()
    val items by sl.db.vaultDao().all().collectAsState(emptyList())
    val dir = remember { File(ctx.filesDir, "vault").apply { mkdirs() } }

    var showPicker by remember { mutableStateOf(false) }
    if (showPicker) InAppFilePicker("Import into vault", multi = true, onDismiss = { showPicker = false }) { files ->
        showPicker = false
        scope.launch(Dispatchers.IO) {
            files.forEach { f ->
                runCatching {
                    val stored = UUID.randomUUID().toString()
                    val dst = File(dir, stored)
                    f.inputStream().use { Crypto.encryptStream(it, dst) }
                    sl.db.vaultDao().insert(VaultItem(originalName = f.name, storedName = stored, size = dst.length(), addedAt = System.currentTimeMillis()))
                }
            }
        }
    }

    suspend fun decryptTo(i: VaultItem, outDir: File): File = withContext(Dispatchers.IO) {
        outDir.mkdirs(); val out = FileOps.unique(outDir, i.originalName)
        Crypto.decryptFile(File(dir, i.storedName), out); out
    }

    Column(Modifier.fillMaxSize()) {
        Bar("Secret vault", nav) { IconButton({ showPicker = true }) { Icon(LucideIcons.Add, "Import") } }
        Text("Imported files are encrypted (AES-256-GCM) inside the app's private storage. Delete the originals yourself after importing.",
            Modifier.padding(16.dp), style = MaterialTheme.typography.bodySmall)
        if (items.isEmpty()) Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Vault is empty") }
        LazyColumn {
            items(items, key = { it.id }, contentType = { "row" }) { i ->
                ListItem(
                    headlineContent = { Text(FileOps.ltr(i.originalName), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(FileOps.ltr(FileOps.formatSize(i.size))) },
                    trailingContent = {
                        Row {
                            IconButton({
                                scope.launch {
                                    runCatching { decryptTo(i, File(ctx.cacheDir, "vault_tmp")) }
                                        .onSuccess { externalOpen(ctx, it) }.onFailure { Toast.makeText(ctx, FileOps.ltr(it.message ?: "Failed"), Toast.LENGTH_LONG).show() }
                                }
                            }) { Icon(LucideIcons.OpenInNew, "Open") }
                            IconButton({
                                scope.launch {
                                    val out = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "MATIX_Export")
                                    runCatching { decryptTo(i, out) }.onSuccess { Toast.makeText(ctx, FileOps.ltr("Exported to ${it.path}"), Toast.LENGTH_LONG).show() }
                                        .onFailure { Toast.makeText(ctx, FileOps.ltr(it.message ?: "Failed"), Toast.LENGTH_LONG).show() }
                                }
                            }) { Icon(LucideIcons.Download, "Export") }
                            IconButton({ scope.launch(Dispatchers.IO) { File(dir, i.storedName).delete(); sl.db.vaultDao().delete(i) } }) { Icon(LucideIcons.Delete, "Delete") }
                        }
                    })
            }
        }
    }
}

// ---------------- Storage analyzer ----------------

/** Short advanced-feature warning: red, bold, italic. Shared by the screens in this package. */
@Composable
internal fun VxRedWarning(text: String, modifier: Modifier = Modifier) {
    Text(
        FileOps.ltr(text),
        modifier = modifier,
        color = Color(0xFFD50000),
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        style = MaterialTheme.typography.bodySmall
    )
}

private data class AnalyzerFile(val file: File, val size: Long, val modified: Long)

/** Folder totals are accumulated by several scan workers at once, hence the atomics. */
private class AnalyzerDir(val file: File, val modified: Long) {
    private val sizeAcc = AtomicLong(0L)
    private val itemsAcc = AtomicInteger(0)
    val size: Long get() = sizeAcc.get()
    val items: Int get() = itemsAcc.get()
    fun addSize(bytes: Long) { sizeAcc.addAndGet(bytes) }
    fun incItems() { itemsAcc.incrementAndGet() }
}
private data class AnalyzerApp(val pkg: String, val label: String, val size: Long, val system: Boolean)
private data class AnalyzerEntry(val file: File, val size: Long, val isDir: Boolean, val items: Int, val modified: Long)
private data class AnalyzerResult(
    val volume: FileOps.Volume,
    val categories: Map<String, Long>,
    val files: List<AnalyzerFile>,
    val dirs: Map<String, AnalyzerDir>,
    val scanned: Int,
    /** Immediate children per folder path, biggest first, built once at scan time so drill-down
     *  and the MORE folder list never re-scan every file/folder on each recomposition. */
    val children: Map<String, List<AnalyzerEntry>> = emptyMap()
)

private val analyzerCategories = listOf("Images", "Audio", "Videos", "Documents", "Archives", "Others")

private fun analyzerCategory(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
    "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "svg" -> "Images"
    "mp3", "m4a", "aac", "wav", "ogg", "flac", "opus", "amr", "mid", "midi" -> "Audio"
    "mp4", "mkv", "webm", "avi", "mov", "3gp", "m4v", "ts", "wmv", "flv" -> "Videos"
    "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv", "odt", "ods", "odp", "rtf", "epub" -> "Documents"
    "zip", "7z", "rar", "tar", "gz", "tgz", "xz", "bz2", "zst" -> "Archives"
    else -> "Others"
}

/**
 * Fast scan of [vol], CX-style: many folders are walked in parallel instead of one slow
 * file-by-file pass, and each entry costs a single NIO stat (type + size + modified time +
 * symlink flag together) instead of separate isDirectory/isFile/length/lastModified/symlink
 * checks. Folder sizes are rolled up bottom-up once at the end instead of walking every
 * file's ancestors. The result is exactly what the cards and drill-down already used:
 * category totals, every file (largest / large / duplicates / junk), and every folder with
 * its recursive size + immediate item count.
 *
 * Android/data and Android/obb are included when Root/Shizuku access is on; without it Android
 * hides them from normal apps, so those bytes are simply not in the scan (the volume
 * free/used bar stays exact). Symlinked folders are never descended into (no cycles), a
 * symlinked file counts at its target size, and .VaultXTrash is skipped, as before.
 * [sharedScanned] lets several volumes scan at once while reporting one combined count.
 */
private suspend fun scanAnalyzerVolume(
    vol: FileOps.Volume,
    sharedScanned: AtomicInteger = AtomicInteger(0),
    onProgress: (String, Int) -> Unit
): AnalyzerResult = withContext(Dispatchers.IO) {
    val root = vol.root
    val categoryIndex = analyzerCategories.withIndex().associate { (i, name) -> name to i }
    val categoryBytes = AtomicLongArray(analyzerCategories.size)
    val files = ConcurrentLinkedQueue<AnalyzerFile>()
    val dirs = ConcurrentHashMap<String, AnalyzerDir>()
    dirs[root.path] = AnalyzerDir(root, root.lastModified())
    val queued = ConcurrentHashMap.newKeySet<String>()
    queued += root.path
    val scanned = AtomicInteger(0)
    val lastReport = AtomicLong(0L)

    fun report(name: String) {
        val now = System.currentTimeMillis()
        val prev = lastReport.get()
        if (now - prev > 150L && lastReport.compareAndSet(prev, now)) {
            onProgress(name, sharedScanned.get())
        }
    }

    fun countFile(parent: AnalyzerDir?, file: File, size: Long, modified: Long) {
        files += AnalyzerFile(file, size, modified)
        categoryBytes.addAndGet(categoryIndex.getValue(analyzerCategory(file.name)), size)
        parent?.addSize(size) // direct files only; ancestors are rolled up after the walk
    }

    // Work queue of folders still to list. [pending] counts queued + in-progress folders;
    // it can only reach zero when nothing is left anywhere, which closes the queue.
    val queue = Channel<File>(Channel.UNLIMITED)
    val pending = AtomicInteger(1)
    // Root/Shizuku listings spawn a shell per restricted folder; bound them so a dozen scan
    // workers do not fire a dozen su/Shizuku processes at once.
    val shellGate = java.util.concurrent.Semaphore(2)
    queue.trySend(root)

    fun processDir(dir: File) {
        val parentEntry = dirs[dir.path]
        // One directory listing; entries are stat'ed once each below. A listing that comes back
        // empty for a restricted folder (Android/data, system paths) falls back to the
        // Root/Shizuku shell listing, whose entries already carry type/size/time.
        var shellEntries: List<File>? = null
        val names: List<File> = try {
            Files.newDirectoryStream(dir.toPath()).use { stream -> stream.map { it.toFile() } }
        } catch (_: Exception) {
            emptyList()
        }.ifEmpty {
            if (PrivilegedAccess.enabled && PrivilegedAccess.isRestricted(dir)) {
                shellGate.acquire()
                try {
                    shellEntries = runCatching { PrivilegedAccess.list(dir) }.getOrDefault(emptyList())
                } finally {
                    shellGate.release()
                }
                shellEntries.orEmpty()
            } else emptyList()
        }
        for (child in names) {
            if (child.name == ".VaultXTrash") continue
            scanned.incrementAndGet()
            sharedScanned.incrementAndGet()
            report(child.name)
            parentEntry?.incItems()
            if (shellEntries != null) {
                // PFile answers isDirectory/length/lastModified from the shell listing: no stat.
                if (child.isDirectory) {
                    if (queued.add(child.path)) {
                        dirs[child.path] = AnalyzerDir(child, child.lastModified())
                        pending.incrementAndGet()
                        queue.trySend(child)
                    }
                } else if (child.isFile) {
                    countFile(parentEntry, child, child.length().coerceAtLeast(0L), child.lastModified())
                }
                continue
            }
            val attrs = runCatching {
                Files.readAttributes(child.toPath(), BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
            }.getOrNull() ?: continue
            when {
                attrs.isDirectory -> {
                    if (queued.add(child.path)) {
                        dirs[child.path] = AnalyzerDir(child, attrs.lastModifiedTime().toMillis())
                        pending.incrementAndGet()
                        queue.trySend(child)
                    }
                }
                attrs.isRegularFile ->
                    countFile(parentEntry, child, attrs.size().coerceAtLeast(0L), attrs.lastModifiedTime().toMillis())
                attrs.isSymbolicLink -> {
                    // Never descend into a linked folder; a linked file counts at target size.
                    val target = runCatching {
                        Files.readAttributes(child.toPath(), BasicFileAttributes::class.java)
                    }.getOrNull()
                    if (target != null && target.isRegularFile) {
                        countFile(parentEntry, child, target.size().coerceAtLeast(0L), target.lastModifiedTime().toMillis())
                    }
                }
                // Sockets, fifos and devices carry no storage worth reporting.
                else -> Unit
            }
        }
    }

    coroutineScope {
        val workers = (Runtime.getRuntime().availableProcessors() * 2).coerceIn(4, 12)
        val jobs = (1..workers).map {
            async {
                for (dir in queue) {
                    currentCoroutineContext().ensureActive()
                    try {
                        processDir(dir)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        // One unreadable folder must not fail the whole analysis.
                    } finally {
                        if (pending.decrementAndGet() == 0) queue.close()
                    }
                }
            }
        }
        jobs.awaitAll()
    }

    // Roll folder sizes up bottom-up: deepest paths first, so by the time a folder is added
    // into its parent it already contains everything below it.
    val dirList = dirs.values.sortedByDescending { it.file.path.length }
    for (d in dirList) {
        if (d.file.path == root.path) continue
        val parentPath = d.file.parent ?: continue
        dirs[parentPath]?.addSize(d.size)
    }

    val sortedFiles = files.sortedByDescending { it.size }
    // Prebuild the drill-down index once: immediate children per folder, biggest first.
    val children = HashMap<String, MutableList<AnalyzerEntry>>()
    for (d in dirs.values) {
        if (d.file.path == root.path) continue
        val parentPath = d.file.parent ?: continue
        children.getOrPut(parentPath) { ArrayList() } +=
            AnalyzerEntry(d.file, d.size, true, d.items, d.modified)
    }
    for (f in sortedFiles) {
        val parentPath = f.file.parent ?: continue
        children.getOrPut(parentPath) { ArrayList() } +=
            AnalyzerEntry(f.file, f.size, false, 0, f.modified)
    }
    children.values.forEach { it.sortByDescending { e -> e.size } }

    onProgress("", sharedScanned.get())
    AnalyzerResult(
        vol,
        analyzerCategories.mapIndexed { i, name -> name to categoryBytes.get(i) }.toMap(),
        sortedFiles,
        dirs,
        scanned.get(),
        children
    )
}

/**
 * Installed apps by total size (app + data + cache) from StorageStatsManager.
 * That needs usage access; with Root/Shizuku on, MATIX Files grants itself usage access through the
 * shell (same trick as the cache cleaner). Without it, sizes fall back to APK size only and
 * [Pair.second] is false so the UI can say so instead of showing wrong totals as exact.
 */
@Suppress("DEPRECATION")
private suspend fun scanAnalyzerApps(ctx: Context): Pair<List<AnalyzerApp>, Boolean> = withContext(Dispatchers.IO) {
    val pm = ctx.packageManager
    val ssm = ctx.getSystemService(StorageStatsManager::class.java)
    val user = Process.myUserHandle()
    fun statsSize(pkg: String): Long? = try {
        val st = ssm.queryStatsForPackage(StorageManager.UUID_DEFAULT, pkg, user)
        st.appBytes + st.dataBytes + st.cacheBytes
    } catch (_: SecurityException) {
        null
    } catch (_: Exception) {
        0L
    }
    var exact = true
    if (statsSize(ctx.packageName) == null) {
        if (PrivilegedAccess.enabled) {
            runCatching { PrivilegedAccess.exec("appops set ${ctx.packageName} GET_USAGE_STATS allow") }
        }
        if (statsSize(ctx.packageName) == null) exact = false
    }
    // StorageStatsManager is an IPC per package; asking one by one was most of the old wait.
    // Measure apps in parallel (bounded, so the stats service is not flooded).
    val gate = Semaphore(8)
    val apps = coroutineScope {
        pm.getInstalledApplications(0).map { ai ->
            async {
                gate.withPermit {
                    currentCoroutineContext().ensureActive()
                    val size = if (exact) statsSize(ai.packageName) ?: 0L
                    else (listOfNotNull(ai.sourceDir) + (ai.splitSourceDirs?.toList().orEmpty()))
                        .sumOf { runCatching { File(it).length() }.getOrDefault(0L) }
                    if (size <= 0L) null else AnalyzerApp(
                        pkg = ai.packageName,
                        label = runCatching { pm.getApplicationLabel(ai).toString() }.getOrDefault(ai.packageName),
                        size = size,
                        system = (ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0 &&
                            (ai.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) == 0
                    )
                }
            }
        }.awaitAll().filterNotNull().sortedByDescending { it.size }
    }
    apps to exact
}

private fun scanWhatsAppBackups(root: File): List<File> =
    WhatsAppBackupProtection.oldBackups(root)

private val packageNameRe = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+$")

/** Junk suggestions are only shown when the owning app/source is identifiable from the path. */
private fun hasKnownSource(file: File): Boolean {
    val segs = file.path.replace('\\', '/').split('/')
    for (i in 0..segs.lastIndex - 2) {
        if (segs[i] == "Android" && segs[i + 1] in setOf("data", "media", "obb")) {
            if (packageNameRe.matches(segs[i + 2])) return true
        }
    }
    for (i in 1..segs.lastIndex) {
        if (segs[i] == ".thumbnails" && segs[i - 1] in setOf("DCIM", "Pictures")) return true
    }
    return false
}

private fun scanWhatsAppForgottenMedia(root: File, removed: Set<String>): List<AnalyzerFile> {
    val mediaRoots = listOf(
        File(root, "Android/media/com.whatsapp/WhatsApp/Media"),
        File(root, "WhatsApp/Media"),
        File(root, "Android/media/com.whatsapp.w4b/WhatsApp Business/Media"),
        File(root, "WhatsApp Business/Media")
    )
    val files = mutableListOf<AnalyzerFile>()
    for (m in mediaRoots) {
        if (!m.isDirectory) continue
        m.walkTopDown().forEach { f ->
            if (f.isFile && f.path !in removed && f.length() >= 5L * 1024 * 1024) {
                val name = f.name.lowercase()
                val isJunk = name.startsWith(".") || name.endsWith(".tmp") || name.endsWith(".nomedia")
                val isMedia = name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png") || name.endsWith(".mp4") || name.endsWith(".mov") || name.endsWith(".mkv") || name.endsWith(".webm") || name.endsWith(".gif") || name.endsWith(".mp3") || name.endsWith(".m4a") || name.endsWith(".ogg") || name.endsWith(".opus") || name.endsWith(".pdf") || name.endsWith(".aac")
                if (!isJunk && isMedia) files += AnalyzerFile(f, f.length(), f.lastModified())
            }
        }
    }
    // "Forgotten duplicates/large media" for review: show duplicates by size+name and very large old media.
    val dupNames = files.groupBy { it.file.name.lowercase() + "|" + it.size }.values.filter { it.size > 1 }.flatten()
    val oldLarge = files.filter { it.modified > 0 && System.currentTimeMillis() - it.modified > 120L * 24 * 60 * 60 * 1000 }
    return (dupNames + oldLarge).distinctBy { it.file.path }.sortedByDescending { it.size }
}

/** Immediate children of [parentPath] (subfolders with recursive size + files), biggest first. */
private fun analyzerChildren(result: AnalyzerResult, parentPath: String, removed: Set<String>): List<AnalyzerEntry> {
    val indexed = result.children[parentPath]
    if (indexed != null) {
        return if (removed.isEmpty()) indexed else indexed.filter { it.file.path !in removed }
    }
    // A scanned result with a built index: a folder missing from it simply has no children.
    // Falling through would re-scan every file/folder just to show an empty folder.
    if (result.children.isNotEmpty()) return emptyList()
    // Fallback for a result built without the index (should not happen after a scan).
    val out = ArrayList<AnalyzerEntry>()
    result.dirs.values.forEach { d ->
        if (d.file.path != parentPath && d.file.parent == parentPath && d.file.path !in removed) {
            out += AnalyzerEntry(d.file, d.size, true, d.items, d.modified)
        }
    }
    result.files.forEach { f ->
        if (f.file.parent == parentPath && f.file.path !in removed) {
            out += AnalyzerEntry(f.file, f.size, false, 0, f.modified)
        }
    }
    return out.sortedByDescending { it.size }
}

@Composable
private fun AnalyzerAppIcon(pkg: String) {
    val ctx = LocalContext.current
    val bmp by produceState<ImageBitmap?>(ThumbCache.get("appicon:$pkg")?.asImageBitmap(), pkg) {
        if (value == null) {
            val loaded = withContext(Dispatchers.IO) {
                runCatching { ctx.packageManager.getApplicationIcon(pkg).toBitmap(96, 96) }.getOrNull()
            }
            if (loaded != null) ThumbCache.put("appicon:$pkg", loaded)
            value = loaded?.asImageBitmap()
        }
    }
    Box(Modifier.size(40.dp), Alignment.Center) {
        bmp?.let { Image(it, null, Modifier.fillMaxSize()) } ?: Icon(Icons.Rounded.Android, null)
    }
}

@Composable
private fun AnalyzerEntryRow(
    entry: AnalyzerEntry,
    maxSize: Long,
    dateFmt: SimpleDateFormat,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    protected: Boolean = false
) {
    val frac = if (maxSize > 0L && entry.size > 0L) (entry.size.toFloat() / maxSize).coerceIn(0.02f, 1f) else 0f
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            when {
                entry.isDir -> LucideIcons.Folder
                analyzerCategory(entry.file.name) == "Images" -> LucideIcons.Image
                analyzerCategory(entry.file.name) == "Audio" -> LucideIcons.MusicNote
                analyzerCategory(entry.file.name) == "Videos" -> LucideIcons.PlayCircle
                analyzerCategory(entry.file.name) == "Archives" -> LucideIcons.Archive
                entry.file.extension.equals("apk", true) -> Icons.Rounded.Android
                else -> LucideIcons.InsertDriveFile
            },
            null,
            tint = if (entry.isDir) Color(0xFFF9A825) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(36.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            if (frac > 0f) {
                Box(
                    Modifier.fillMaxWidth(frac).height(46.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF8BC34A).copy(alpha = 0.55f))
                )
            }
            Column(Modifier.padding(start = 6.dp, top = 2.dp, bottom = 2.dp)) {
                Text(FileOps.ltr(entry.file.name), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    FileOps.ltr(
                        if (entry.isDir) "${FileOps.count(entry.items, "item")} (${FileOps.formatSize(entry.size)})"
                        else FileOps.formatSize(entry.size)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (entry.modified > 0L) {
            Text(FileOps.ltr(dateFmt.format(Date(entry.modified))), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (protected) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(LucideIcons.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(4.dp))
                Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
        } else {
            Checkbox(checked, onChecked)
            IconButton(onDelete) { Icon(LucideIcons.Delete, "Move to recycle bin") }
        }
    }
}

@Composable
fun AnalyzerScreen(nav: NavController) {
    val ctx = LocalContext.current
    val sl = remember { (ctx.applicationContext as VaultXApp).sl }
    val scope = rememberCoroutineScope()
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.US) }

    var volumes by remember {
        mutableStateOf(runCatching { FileOps.volumes(ctx) }.getOrDefault(emptyList()))
    }
    var selectedRoot by remember { mutableStateOf(volumes.firstOrNull()?.root?.path ?: "") }
    var tab by remember { mutableIntStateOf(0) } // 0 = Analyze, 1 = Clean
    var results by remember { mutableStateOf<Map<String, AnalyzerResult>>(emptyMap()) }
    var apps by remember { mutableStateOf<List<AnalyzerApp>>(emptyList()) }
    var appsExact by remember { mutableStateOf(true) }
    var scanning by remember { mutableStateOf(false) }
    var currentFile by remember { mutableStateOf("") }
    var scannedCount by remember { mutableIntStateOf(0) }
    var scanJob by remember { mutableStateOf<Job?>(null) }
    // deleted rows are hidden right away, so the whole storage is not scanned again after every delete
    var removed by remember { mutableStateOf<Set<String>>(emptySet()) }
    var moreStorage by remember { mutableStateOf(false) }
    var moreApps by remember { mutableStateOf(false) }
    var moreLarge by remember { mutableStateOf(false) }
    var folderPath by remember { mutableStateOf<String?>(null) }
    var checkedEntries by remember { mutableStateOf<Set<String>>(emptySet()) }
    var checkedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmUninstall by remember { mutableStateOf(false) }
    var cleanMode by remember { mutableIntStateOf(0) }
    var duplicates by remember { mutableStateOf<List<AnalyzerFile>?>(null) }
    var dupScanning by remember { mutableStateOf(false) }
    var dupCurrent by remember { mutableStateOf("") }
    var dupJob by remember { mutableStateOf<Job?>(null) }
    var selectedLarge by remember { mutableStateOf<Set<String>>(emptySet()) }
    var confirmLarge by remember { mutableStateOf<List<AnalyzerFile>?>(null) }
    var waBackups by remember { mutableStateOf<List<File>>(emptyList()) }
    var waProtected by remember { mutableStateOf<List<File>>(emptyList()) }
    var waMedia by remember { mutableStateOf<List<AnalyzerFile>>(emptyList()) }
    var confirmWa by remember { mutableStateOf<List<File>?>(null) }

    val result = results[selectedRoot]
    val volume = volumes.firstOrNull { it.root.path == selectedRoot } ?: result?.volume

    fun startScan() {
        if (scanning) return
        scanning = true; dupJob?.cancel(); dupScanning = false
        currentFile = ""
        scannedCount = 0
        duplicates = null
        folderPath = null
        scanJob = scope.launch {
            try {
                val vols = withContext(Dispatchers.IO) {
                    runCatching { FileOps.volumes(ctx) }.getOrDefault(emptyList())
                }
                if (vols.isNotEmpty()) {
                    volumes = vols
                    if (vols.none { it.root.path == selectedRoot }) selectedRoot = vols.first().root.path
                }
                // Volumes and app measuring run at the same time, each volume internally
                // parallel too; the old one-volume-then-apps order wasted most of the wait.
                val sharedScanned = AtomicInteger(0)
                val resultsLock = Any()
                coroutineScope {
                    val appsJob = async { scanAnalyzerApps(ctx) }
                    vols.map { vol ->
                        async {
                            val res = scanAnalyzerVolume(vol, sharedScanned) { name, count ->
                                if (name.isNotEmpty()) currentFile = name
                                scannedCount = count
                            }
                            synchronized(resultsLock) { results = results + (vol.root.path to res) }
                        }
                    }.awaitAll()
                    currentFile = "Measuring apps..."
                    val (found, exact) = appsJob.await()
                    apps = found
                    appsExact = exact
                }
                removed = emptySet()
            } catch (_: CancellationException) {
                Toast.makeText(ctx, "Scan cancelled", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(ctx, FileOps.ltr("Scan failed: ${e.message}"), Toast.LENGTH_LONG).show()
            } finally {
                scanning = false
                scanJob = null
            }
        }
    }

    /** One progress notification for the whole batch, however many rows were checked. */
    fun trashAll(fs: List<File>, report: Boolean = false) {
        val safeFs = fs.filterNot { WhatsAppBackupProtection.isProtected(it) }
        if (safeFs.isEmpty()) return
        scope.launch {
            val done = mutableListOf<String>()
            val r = withContext(Dispatchers.IO) {
                runCatching {
                    FileOpProgress.run(ctx, "Moving to recycle bin", FileOps.ltr("Moved ${FileOps.count(safeFs.size, "item")} to recycle bin")) { reporter ->
                        val weights = safeFs.map { FileOps.size(it).coerceAtLeast(1L) }
                        val total = weights.sum()
                        var base = 0L
                        safeFs.forEachIndexed { i, f ->
                            reporter.check(f.name)
                            val sub = reporter.sub(base, weights[i], total)
                            kotlinx.coroutines.runBlocking { sl.trash.trash(f, sub, weights[i]) }
                            done += f.path
                            base += weights[i]
                            reporter.report(base, total, f.name)
                        }
                    }
                }
            }
            // Rows that really moved to the bin disappear even if a later item failed/cancelled.
            if (done.isNotEmpty()) {
                removed = removed + done
                checkedEntries = checkedEntries - done.toSet()
                selectedLarge = selectedLarge - done.toSet()
            }
            val msg = FileOps.ltr(when {
                r.isSuccess -> "Moved ${FileOps.count(done.size, "item")} to recycle bin"
                done.isNotEmpty() -> "Moved ${done.size} of ${FileOps.count(safeFs.size, "item")} to recycle bin. Some failed: ${r.exceptionOrNull()?.message ?: "unknown error"}"
                else -> "Could not delete: ${r.exceptionOrNull()?.message ?: "unknown error"}"
            })
            if (report || r.isFailure) Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
        }
    }

    fun trash(f: File) = trashAll(listOf(f))

    fun findDuplicates() {
        val res = result ?: return
        if (dupScanning) return
        dupScanning = true
        dupJob = scope.launch {
            try {
                duplicates = withContext(Dispatchers.IO) {
                    // Only same-size candidates are hashed, and hashing runs in parallel
                    // (bounded: this is disk-bound, more readers than that just thrash).
                    val candidates = res.files.filter { it.size > 100_000L && it.file.path !in removed }
                        .groupBy { it.size }.values.filter { it.size > 1 }.flatten()
                    val gate = Semaphore(6)
                    val hashed = coroutineScope {
                        candidates.map { f ->
                            async {
                                gate.withPermit {
                                    currentCoroutineContext().ensureActive()
                                    dupCurrent = f.file.name
                                    f to runCatching { FileOps.sha1(f.file) }.getOrNull()
                                }
                            }
                        }.awaitAll()
                    }
                    hashed.filter { it.second != null }
                        .groupBy { it.second }.values.filter { it.size > 1 }
                        .flatten().map { it.first }
                        .sortedByDescending { it.size }
                }
            } catch (_: CancellationException) {
                Toast.makeText(ctx, "Duplicate scan cancelled", Toast.LENGTH_SHORT).show()
            } finally {
                dupScanning = false
                dupJob = null
            }
        }
    }

    // Hardware back walks up the folder drill-down before leaving the analyzer.
    BackHandler(enabled = folderPath != null) {
        val cur = folderPath
        val rootPath = volume?.root?.path
        folderPath = if (cur == null || rootPath == null || cur == rootPath) null
        else File(cur).parent?.takeIf { it == rootPath || it.startsWith(rootPath + "/") }
    }

    LaunchedEffect(Unit) { if (results.isEmpty()) startScan() }
    LaunchedEffect(selectedRoot) {
        folderPath = null; moreStorage = false; moreApps = false; moreLarge = false
        checkedEntries = emptySet(); duplicates = null; dupJob?.cancel(); dupScanning = false
        selectedLarge = emptySet(); confirmLarge = null; confirmWa = null
    }
    LaunchedEffect(result, removed, selectedRoot) {
        val root = volume?.root ?: return@LaunchedEffect
        val (protected, old, media) = withContext(Dispatchers.IO) {
            Triple(
                WhatsAppBackupProtection.protectedBackups(root).filter { it.path !in removed },
                scanWhatsAppBackups(root).filter { it.path !in removed },
                scanWhatsAppForgottenMedia(root, removed)
            )
        }
        waProtected = protected
        waBackups = old
        waMedia = media
        val oldPaths = old.map { it.path }.toSet()
        selectedLarge = selectedLarge.filter { p ->
            p !in oldPaths && !WhatsAppBackupProtection.isProtected(File(p)) &&
                result?.files?.any { it.file.path == p } == true
        }.toSet()
    }

    Column(Modifier.fillMaxSize()) {
        Bar("Storage analyzer", nav) {
            IconButton({ startScan() }, enabled = !scanning) { Icon(LucideIcons.Refresh, "Analyze again") }
        }
        if (volumes.size > 1) {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                volumes.forEach { v ->
                    FilterChip(
                        selectedRoot == v.root.path,
                        { selectedRoot = v.root.path },
                        label = { Text(FileOps.ltr(if (v.name == "Internal storage") "Main storage" else v.name)) }
                    )
                }
            }
        }
        TabRow(tab) {
            Tab(tab == 0, { tab = 0 }, text = { Text("ANALYZE") })
            Tab(tab == 1, { tab = 1 }, text = { Text("CLEAN") })
        }

        if (scanning) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator()
                Text("Analyzing...", style = MaterialTheme.typography.titleMedium)
                Text(
                    FileOps.ltr(currentFile.ifBlank { "Preparing..." }),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(FileOps.ltr("${FileOps.count(scannedCount, "item")} scanned"), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton({ scanJob?.cancel() }) { Text("Cancel scan") }
            }
        }

        val res = result
        val vol = volume
        if (res == null || vol == null) {
            if (!scanning) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("No analysis yet", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Button({ startScan() }) { Text("Analyze") }
                }
            }
            return@Column
        }

        if (tab == 1) {
            // ---- Clean: the old analyzer modes, derived from the same scan ----
            val cleanList: List<Pair<String, File>> = remember(res, cleanMode, removed, duplicates) {
                when (cleanMode) {
                0 -> res.files.filter { it.size > 1_000_000L && it.file.path !in removed }
                    .take(50).map { FileOps.formatSize(it.size) to it.file }
                1 -> res.dirs.values
                    .filter { d ->
                        val rel = d.file.path.removePrefix(vol.root.path).trim('/')
                        d.file.path != vol.root.path && rel.isNotEmpty() && rel.count { it == '/' } <= 1 &&
                            d.file.path !in removed
                    }
                    .sortedByDescending { it.size }.take(30)
                    .map { FileOps.formatSize(it.size) to it.file }
                2 -> duplicates.orEmpty().filter { it.file.path !in removed }
                    .map { FileOps.formatSize(it.size) to it.file }
                3 -> res.dirs.values.filter { it.items == 0 && it.file.path != vol.root.path && it.file.path !in removed }
                    .take(300).map { "empty" to it.file }
                else -> (res.files.filter {
                        (it.file.extension.lowercase() in setOf("tmp", "log", "bak", "temp") || it.file.name.endsWith("~")) &&
                            hasKnownSource(it.file) && !WhatsAppBackupProtection.isProtected(it.file)
                    }.map { FileOps.formatSize(it.size) to it.file } +
                    res.dirs.values.filter { it.file.name == ".thumbnails" && hasKnownSource(it.file) }
                        .map { "folder" to it.file })
                    .filter { it.second.path !in removed }.take(300)
                }
            }
            ScrollableTabRow(cleanMode, edgePadding = 8.dp) {
                listOf("Largest files", "Largest folders", "Duplicates", "Empty folders", "Junk")
                    .forEachIndexed { i, t -> Tab(cleanMode == i, { cleanMode = i }, text = { Text(t) }) }
            }
            VxRedWarning(
                "Warning: delete moves files to the recycle bin, except Android/data items which are deleted permanently. Empty the bin to free space for good.",
                Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            if (cleanMode == 2 && duplicates == null) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Duplicates are checked by content hash, so this reads every file over 100 KB that " +
                            "shares its size with another file. It can take a while on a full phone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (dupScanning) {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                        Text("Analyzing duplicate files...", style = MaterialTheme.typography.titleSmall)
                        Text(FileOps.ltr(dupCurrent), style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        OutlinedButton({ dupJob?.cancel() }) { Text("Cancel") }
                    } else {
                        Button({ findDuplicates() }) { Text("Find duplicates") }
                    }
                }
            } else if (cleanList.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Nothing found") }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                    items(cleanList, key = { it.second.path }, contentType = { "row" }) { (info, f) ->
                        val isProtected = WhatsAppBackupProtection.isProtected(f)
                        ListItem(
                            headlineContent = { Text(FileOps.ltr(f.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(FileOps.ltr("$info - ${if (isProtected) "Protected WhatsApp backup" else f.parent}"), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            trailingContent = {
                                if (isProtected) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(LucideIcons.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                } else {
                                    IconButton({ trash(f) }) { Icon(LucideIcons.Delete, "Move to recycle bin") }
                                }
                            }
                        )
                    }
                }
            }
            return@Column
        }

        // ---- Analyze ----
        val drill = folderPath
        if (drill != null) {
            val children = remember(res, drill, removed) { analyzerChildren(res, drill, removed) }
            val maxChild = children.maxOfOrNull { it.size } ?: 0L
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton({
                    folderPath = if (drill == vol.root.path) null
                    else File(drill).parent?.takeIf { it == vol.root.path || it.startsWith(vol.root.path + "/") }
                }) { Icon(LucideIcons.ArrowBack, "Up") }
                Column(Modifier.weight(1f)) {
                    Text(
                        FileOps.ltr(if (drill == vol.root.path) "Main storage" else File(drill).name),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(FileOps.ltr(drill), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                if (checkedEntries.isNotEmpty()) {
                    TextButton({
                        trashAll(checkedEntries.map { File(it) })
                    }) { Text(FileOps.ltr("Delete ${checkedEntries.size} to bin")) }
                }
            }
            HorizontalDivider()
            if (children.isEmpty()) {
                Box(Modifier.fillMaxSize(), Alignment.Center) { Text("This folder is empty") }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 32.dp)) {
                    items(children, key = { it.file.path }, contentType = { if (it.isDir) "dir" else "file" }) { e ->
                        AnalyzerEntryRow(
                            entry = e, maxSize = maxChild, dateFmt = dateFmt,
                            checked = e.file.path in checkedEntries,
                            onChecked = { on ->
                                checkedEntries = if (on) checkedEntries + e.file.path else checkedEntries - e.file.path
                            },
                            onClick = { if (e.isDir) folderPath = e.file.path },
                            onDelete = { trash(e.file) },
                            protected = !e.isDir && WhatsAppBackupProtection.isProtected(e.file)
                        )
                    }
                }
            }
            return@Column
        }

        val used = (vol.total - vol.free).coerceAtLeast(0L)
        val usedFrac = if (vol.total > 0L) used.toFloat() / vol.total else 0f
        val large = remember(res, removed) {
            res.files.filter { it.size > 10L * 1024 * 1024 && it.file.path !in removed }
        }
        val rootChildren = remember(res, removed) {
            analyzerChildren(res, vol.root.path, removed).filter { it.isDir }
        }
        val maxRootChild = rootChildren.maxOfOrNull { it.size } ?: 0L
        val isRemovable = vol.name.contains("SD", true) || vol.name.contains("USB", true) ||
            vol.name.contains("External", true)

        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "main-card") {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                FileOps.ltr(if (vol.name == "Internal storage") "Main storage" else vol.name),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                FileOps.ltr("${FileOps.formatSize(vol.free)} free"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            FileOps.ltr("${((1f - usedFrac) * 100).toInt()}% free"),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        LinearProgressIndicator(
                            progress = { usedFrac.coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp)
                        )
                        Text(
                            FileOps.ltr("${FileOps.formatSize(used)} used of ${FileOps.formatSize(vol.total)} - ${FileOps.count(res.scanned, "item")} scanned"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        analyzerCategories.chunked(2).forEach { pair ->
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Row(Modifier.fillMaxWidth()) {
                                    pair.forEach { cat ->
                                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                when (cat) {
                                                    "Images" -> LucideIcons.Image
                                                    "Audio" -> LucideIcons.MusicNote
                                                    "Videos" -> LucideIcons.PlayCircle
                                                    "Documents" -> LucideIcons.Description
                                                    "Archives" -> LucideIcons.Archive
                                                    else -> LucideIcons.MoreHoriz
                                                },
                                                null, Modifier.size(20.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(cat, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                FileOps.ltr(FileOps.formatSize(res.categories[cat] ?: 0L)),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                        HorizontalDivider()
                        TextButton(
                            { moreStorage = !moreStorage },
                            Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(if (moreStorage) "LESS" else "MORE") }
                    }
                }
            }
            if (moreStorage) {
                item(key = "folders-head") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Folders by size", style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f))
                        if (checkedEntries.isNotEmpty()) {
                            TextButton({ trashAll(checkedEntries.map { File(it) }) }) {
                                Text(FileOps.ltr("Delete ${checkedEntries.size} to bin"))
                            }
                        }
                    }
                }
                items(rootChildren, key = { "folder:" + it.file.path },
                    contentType = { if (it.isDir) "dir" else "file" }) { e ->
                    AnalyzerEntryRow(
                        entry = e, maxSize = maxRootChild, dateFmt = dateFmt,
                        checked = e.file.path in checkedEntries,
                        onChecked = { on ->
                            checkedEntries = if (on) checkedEntries + e.file.path else checkedEntries - e.file.path
                        },
                        onClick = { if (e.isDir) folderPath = e.file.path },
                        onDelete = { trash(e.file) },
                        protected = !e.isDir && WhatsAppBackupProtection.isProtected(e.file)
                    )
                }
            }
            item(key = "wa-cleaner") {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("WhatsApp cleaner", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Local-only suggestions. Nothing is uploaded or sent.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (waProtected.isNotEmpty()) {
                            Text("Protected backups", style = MaterialTheme.typography.titleSmall)
                            waProtected.take(4).forEach { f ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(LucideIcons.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(FileOps.ltr(f.name), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(FileOps.ltr(FileOps.formatSize(f.length())), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                            if (waProtected.size > 4) Text(FileOps.ltr("+${waProtected.size - 4} more protected"), style = MaterialTheme.typography.bodySmall)
                            Text("Protected: current and newest dated backups can't be deleted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider()
                        }
                        val oldCount = waBackups.size
                        val oldSize = waBackups.sumOf { it.length() }
                        Text("Old chat backups (msgstore-YYYY-MM-DD*.db.crypt*)", style = MaterialTheme.typography.titleSmall)
                        Text(
                            if (oldCount == 0) "No old backups to clean. Current backup and newest dated backup are kept."
                            else FileOps.ltr("${FileOps.count(oldCount, "old backup")} can be removed, keeping the current msgstore.db.crypt* and the newest dated backup."),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (oldCount > 0) {
                            Text(FileOps.ltr("Total: ${FileOps.formatSize(oldSize)}"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            waBackups.take(3).forEach { f ->
                                Text(FileOps.ltr("• ${f.name} (${FileOps.formatSize(f.length())})"), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (oldCount > 3) Text(FileOps.ltr("• +${oldCount - 3} more"), style = MaterialTheme.typography.bodySmall)
                            Button(
                                { confirmWa = waBackups.toList() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) { Text("Delete old backups") }
                        }
                        HorizontalDivider()
                        Text("Forgotten/duplicate WhatsApp media (review before delete)", style = MaterialTheme.typography.titleSmall)
                        if (waMedia.isEmpty()) {
                            Text("No obvious forgotten duplicate/large WhatsApp media found.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Text(FileOps.ltr("${FileOps.count(waMedia.size, "item")} found for review (${FileOps.formatSize(waMedia.sumOf { it.size })}). Nothing is deleted automatically."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            waMedia.take(5).forEach { f ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(FileOps.ltr(f.file.name), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(FileOps.ltr(FileOps.formatSize(f.size)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton({ confirmLarge = listOf(f) }) { Icon(LucideIcons.Delete, "Move to recycle bin") }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "apps-card") {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(FileOps.ltr("Apps (${apps.size})"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                FileOps.ltr(FileOps.formatSize(apps.sumOf { it.size })),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (!appsExact) {
                            Text(
                                "APK sizes only. Give MATIX Files usage access (or turn on Root / Shizuku) " +
                                    "and analyze again for app + data + cache sizes.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        apps.take(2).forEach { a ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AnalyzerAppIcon(a.pkg)
                                Spacer(Modifier.width(10.dp))
                                Text(FileOps.ltr(a.label), Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(FileOps.ltr(FileOps.formatSize(a.size)), color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        if (apps.isEmpty()) Text("No apps measured yet", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        TextButton(
                            { moreApps = !moreApps },
                            Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(if (moreApps) "LESS" else "MORE") }
                    }
                }
            }
            if (moreApps) {
                if (checkedApps.isNotEmpty()) {
                    item(key = "apps-uninstall") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            VxRedWarning("Warning: uninstalling removes the app and all its data.")
                            Button({ confirmUninstall = true }, Modifier.fillMaxWidth()) {
                                Text(FileOps.ltr("Uninstall selected (${checkedApps.size})"))
                            }
                        }
                    }
                }
                items(apps, key = { "app:" + it.pkg }, contentType = { "app" }) { a ->
                    ListItem(
                        modifier = Modifier.clickable {
                            checkedApps = if (a.pkg in checkedApps) checkedApps - a.pkg else checkedApps + a.pkg
                        },
                        leadingContent = { AnalyzerAppIcon(a.pkg) },
                        headlineContent = { Text(FileOps.ltr(a.label), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = {
                            Text(
                                FileOps.ltr("${FileOps.formatSize(a.size)}${if (a.system) " - system app" else ""}"),
                                style = MaterialTheme.typography.bodySmall
                            )
                        },
                        trailingContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton({ ApkManager.appInfo(ctx, a.pkg) }) {
                                    Icon(LucideIcons.Info, "App info")
                                }
                                Checkbox(a.pkg in checkedApps, { on ->
                                    checkedApps = if (on) checkedApps + a.pkg else checkedApps - a.pkg
                                })
                            }
                        }
                    )
                }
            }
            item(key = "large-card") {
                val selectedItems = large.filter { it.file.path in selectedLarge && !WhatsAppBackupProtection.isProtected(it.file) }
                val selectableLarge = large.filter { !WhatsAppBackupProtection.isProtected(it.file) }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Large files", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                FileOps.ltr(FileOps.formatSize(large.sumOf { it.size })),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text("Files larger than 10 MB", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (selectedLarge.isNotEmpty()) {
                            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(FileOps.ltr("${selectedItems.size} selected"), style = MaterialTheme.typography.titleSmall)
                                        Text(FileOps.ltr(FileOps.formatSize(selectedItems.sumOf { it.size })), style = MaterialTheme.typography.bodySmall)
                                    }
                                    TextButton({ selectedLarge = selectableLarge.map { it.file.path }.toSet() }) { Text("Select all") }
                                    TextButton({ selectedLarge = emptySet() }) { Text("Cancel") }
                                }
                            }
                            Button(
                                { confirmLarge = selectedItems },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) { Text(FileOps.ltr("Delete selected (${selectedItems.size})")) }
                        }
                        large.take(2).forEach { f ->
                            val checked = f.file.path in selectedLarge
                            val isProtected = WhatsAppBackupProtection.isProtected(f.file)
                            Row(
                                Modifier.fillMaxWidth().then(
                                    if (isProtected) Modifier else Modifier.combinedClickable(
                                        onClick = {
                                            if (selectedLarge.isNotEmpty()) selectedLarge = if (checked) selectedLarge - f.file.path else selectedLarge + f.file.path
                                            else confirmLarge = listOf(f)
                                        },
                                        onLongClick = { selectedLarge = selectedLarge + f.file.path }
                                    )
                                ).padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (selectedLarge.isNotEmpty() && !isProtected) Checkbox(checked, { on -> selectedLarge = if (on) selectedLarge + f.file.path else selectedLarge - f.file.path })
                                Column(Modifier.weight(1f)) {
                                    Text(FileOps.ltr(f.file.name), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(FileOps.ltr(f.file.parent.orEmpty()), style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(FileOps.ltr(FileOps.formatSize(f.size)), color = MaterialTheme.colorScheme.primary)
                                if (isProtected) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(LucideIcons.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(4.dp))
                                        Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    }
                                } else {
                                    IconButton({ confirmLarge = listOf(f) }) {
                                        Icon(LucideIcons.Delete, "Move to recycle bin")
                                    }
                                }
                            }
                        }
                        if (large.isEmpty()) Text("No file is larger than 10 MB", style = MaterialTheme.typography.bodySmall)
                        HorizontalDivider()
                        TextButton(
                            { moreLarge = !moreLarge },
                            Modifier.align(Alignment.CenterHorizontally)
                        ) { Text(if (moreLarge) "LESS" else "MORE") }
                    }
                }
            }
            if (moreLarge) {
                items(large, key = { "large:" + it.file.path }, contentType = { "file" }) { f ->
                    val checked = f.file.path in selectedLarge
                    val isProtected = WhatsAppBackupProtection.isProtected(f.file)
                    ListItem(
                        modifier = if (isProtected) Modifier else Modifier.combinedClickable(
                            onClick = {
                                if (selectedLarge.isNotEmpty()) selectedLarge = if (checked) selectedLarge - f.file.path else selectedLarge + f.file.path
                            },
                            onLongClick = { selectedLarge = selectedLarge + f.file.path }
                        ),
                        headlineContent = { Text(FileOps.ltr(f.file.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        supportingContent = {
                            Text(FileOps.ltr(if (isProtected) "Protected WhatsApp backup - ${FileOps.formatSize(f.size)}"
                                else "${FileOps.formatSize(f.size)} - ${f.file.parent}"),
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        },
                        leadingContent = { if (selectedLarge.isNotEmpty() && !isProtected) Checkbox(checked, { on -> selectedLarge = if (on) selectedLarge + f.file.path else selectedLarge - f.file.path }) },
                        trailingContent = {
                            if (isProtected) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(LucideIcons.Lock, null, Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Protected", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            } else {
                                IconButton({ confirmLarge = listOf(f) }) { Icon(LucideIcons.Delete, "Move to recycle bin") }
                            }
                        }
                    )
                }
            }

            if (isRemovable) {
                item(key = "sd-format") {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Format / rename this storage", style = MaterialTheme.typography.titleMedium)
                            VxRedWarning("Warning: formatting erases everything on the SD card / USB drive.")
                            Text(
                                "Android does not let a normal app format or rename a storage volume, " +
                                    "so this opens the system storage settings, where format and rename are done.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            OutlinedButton({
                                if (!PrivilegedAccess.openSystemStorageSettings(ctx)) {
                                    Toast.makeText(ctx, "Could not open system storage settings", Toast.LENGTH_LONG).show()
                                }
                            }) { Text("Open system storage settings") }
                        }
                    }
                }
            }
            item(key = "bottom") { Spacer(Modifier.height(32.dp)) }
        }
    }

    confirmLarge?.let { rawItems ->
        val items = rawItems.filterNot { WhatsAppBackupProtection.isProtected(it.file) }
        if (items.isNotEmpty()) {
            val total = items.sumOf { it.size }
            val single = items.singleOrNull()
            AlertDialog(
                onDismissRequest = { confirmLarge = null },
                title = { Text(if (single != null) "Move to recycle bin?" else FileOps.ltr("Move ${FileOps.count(items.size, "file")} to recycle bin?")) },
                text = {
                    Text(FileOps.ltr(
                        if (single != null)
                            "${single.file.name}\n${FileOps.formatSize(single.size)}\n\nThis file will be moved to the recycle bin. You can restore it later."
                        else
                            "${FileOps.count(items.size, "file")} (${FileOps.formatSize(total)}) will be moved to the recycle bin. You can restore them later."
                    ))
                },
                confirmButton = {
                    TextButton({
                        val toDelete = items.map { it.file }
                        confirmLarge = null
                        selectedLarge = selectedLarge - items.map { it.file.path }.toSet()
                        trashAll(toDelete, report = true)
                    }) { Text("Move to recycle bin") }
                },
                dismissButton = { TextButton({ confirmLarge = null }) { Text("Cancel") } }
            )
        }
    }

    confirmWa?.let { rawFiles ->
        val files = rawFiles.filterNot { WhatsAppBackupProtection.isProtected(it) }
        if (files.isNotEmpty()) {
            val total = files.sumOf { it.length() }
            AlertDialog(
                onDismissRequest = { confirmWa = null },
                title = { Text("Delete old WhatsApp backups?") },
                text = {
                    Text(FileOps.ltr("${FileOps.count(files.size, "old backup")} (${FileOps.formatSize(total)}) will be moved to the recycle bin. The current msgstore.db.crypt* and the newest dated backup will be kept."))
                },
                confirmButton = {
                    TextButton({
                        val toDelete = files.toList()
                        confirmWa = null
                        trashAll(toDelete, report = true)
                    }) { Text("Move to recycle bin") }
                },
                dismissButton = { TextButton({ confirmWa = null }) { Text("Cancel") } }
            )
        }
    }

    if (confirmUninstall) {
        val chosen = apps.filter { it.pkg in checkedApps }
        AlertDialog(
            onDismissRequest = { confirmUninstall = false },
            title = { Text(FileOps.ltr(if (chosen.size == 1) "Uninstall 1 app?" else "Uninstall ${chosen.size} apps?")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VxRedWarning("Warning: the apps and all their data will be removed. This cannot be undone.")
                    Text(
                        FileOps.ltr(chosen.joinToString("\n") { "- ${it.label} (${FileOps.formatSize(it.size)})" } +
                            if (PrivilegedAccess.enabled) "\n\nRuns through Shizuku (or Root)."
                            else "\n\nAndroid will ask you to confirm each app."),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton({
                    confirmUninstall = false
                    if (PrivilegedAccess.enabled) {
                        scope.launch {
                            val targets = chosen.map {
                                dev.mahmoud.matixfiles.data.files.InstalledApp(
                                    it.pkg, it.label, "", 0L, it.size, 0L, 0L, it.system, emptyList()
                                )
                            }
                            runCatching {
                                dev.mahmoud.matixfiles.data.files.ApkTools.uninstallMany(targets) { }
                            }.onSuccess {
                                Toast.makeText(ctx, FileOps.ltr(it), Toast.LENGTH_LONG).show()
                                checkedApps = emptySet()
                                startScan()
                            }.onFailure {
                                Toast.makeText(ctx, FileOps.ltr("Failed: ${it.message}"), Toast.LENGTH_LONG).show()
                            }
                        }
                    } else {
                        chosen.forEach { ApkManager.uninstall(ctx, it.pkg) }
                        checkedApps = emptySet()
                    }
                }) { Text("Uninstall") }
            },
            dismissButton = { TextButton({ confirmUninstall = false }) { Text("Cancel") } }
        )
    }
}
