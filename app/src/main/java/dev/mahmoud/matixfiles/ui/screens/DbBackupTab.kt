@file:OptIn(ExperimentalMaterial3Api::class)

package dev.mahmoud.matixfiles.ui.screens

import dev.mahmoud.matixfiles.ui.icons.LucideIcons

import dev.mahmoud.matixfiles.ui.components.VxSwitch

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.mahmoud.matixfiles.ServiceLocator
import dev.mahmoud.matixfiles.data.db.DbBackup
import dev.mahmoud.matixfiles.data.db.DbReset
import dev.mahmoud.matixfiles.data.files.FileOps
import dev.mahmoud.matixfiles.work.BackupScanner
import dev.mahmoud.matixfiles.work.BackupScheduler
import dev.mahmoud.matixfiles.work.DbBackupJob
import dev.mahmoud.matixfiles.work.DbBackupScheduler
import dev.mahmoud.matixfiles.work.TelegramReconcile
import dev.mahmoud.matixfiles.work.restoreDbFromTelegram
import dev.mahmoud.matixfiles.work.Intervals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/** daily / weekly / monthly or a custom time like 10m, 6h, 8d. [onApply] gets the text that [Intervals.parse] understands. */
@Composable
fun IntervalPicker(current: String, onApply: (String) -> Unit) {
    val presets = listOf("daily", "weekly", "monthly")
    var custom by remember(current) { mutableStateOf(if (current in presets) "" else current) }
    val bad = custom.isNotBlank() && Intervals.parse(custom) == null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { FilterChip(current == it, { onApply(it) }, label = { Text(FileOps.ltr(it)) }) }
        }
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                custom, { custom = it.trim() }, singleLine = true, isError = bad, modifier = Modifier.weight(1f),
                label = { Text("Custom time") },
                supportingText = { Text(if (bad) "Use a number + m, h, d or w. Minimum 5m." else "Examples: 10m, 6h, 8d") }
            )
            FilledTonalButton({ onApply(custom.lowercase()) }, enabled = custom.isNotBlank() && !bad, modifier = Modifier.padding(top = 8.dp)) { Text("Set") }
        }
        Text(FileOps.ltr("Now: ${Intervals.describe(current)}"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
    }
}

/** Pause between two uploads: off, 3s, 10s, 40s, 5m, 1h or a custom value like 40s, 5m, 1h (max 24h). */
@Composable
fun DelayPicker(current: String, onApply: (String) -> Unit) {
    val presets = listOf("off", "3s", "10s", "40s", "5m", "1h")
    var custom by remember(current) { mutableStateOf(if (current in presets) "" else current) }
    val bad = custom.isNotBlank() && Intervals.parseSeconds(custom) == null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { FilterChip(current == it, { onApply(it) }, label = { Text(FileOps.ltr(it)) }) }
        }
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                custom, { custom = it.trim() }, singleLine = true, isError = bad, modifier = Modifier.weight(1f),
                label = { Text("Custom delay") },
                supportingText = { Text(if (bad) "Use a number + s, m or h (max 24h)." else "Examples: 40s, 5m, 1h") }
            )
            FilledTonalButton({ onApply(custom.lowercase()) }, enabled = custom.isNotBlank() && !bad, modifier = Modifier.padding(top = 8.dp)) { Text("Set") }
        }
        Text(FileOps.ltr("Now: ${Intervals.describeSeconds(current)}"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
    }
}

/** Part size for big files: auto, 100mb, 500mb, 1gb or a custom value like 200mb. */
@Composable
fun SplitPicker(current: String, onApply: (String) -> Unit) {
    val presets = listOf("auto", "100mb", "500mb", "1gb")
    var custom by remember(current) { mutableStateOf(if (current in presets) "" else current) }
    val bad = custom.isNotBlank() && Intervals.parseSize(custom) == null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            presets.forEach { FilterChip(current == it, { onApply(it) }, label = { Text(FileOps.ltr(it)) }) }
        }
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                custom, { custom = it.trim() }, singleLine = true, isError = bad, modifier = Modifier.weight(1f),
                label = { Text("Custom part size") },
                supportingText = { Text(if (bad) "Use a number + mb or gb (at least 5mb)." else "Examples: 200mb, 1gb") }
            )
            FilledTonalButton({ onApply(custom.lowercase()) }, enabled = custom.isNotBlank() && !bad, modifier = Modifier.padding(top = 8.dp)) { Text("Set") }
        }
    }
}

/** "DB" tab of the Cloud screen: what was uploaded / not uploaded, plus export, import and Telegram backup of that list. */
@Composable
fun DbBackupTab(sl: ServiceLocator) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val chatId by sl.settings.tgChat.collectAsState("")
    // Only the files of the selected channel.
    val uploads by remember(chatId) { sl.db.tgDao().allFor(dev.mahmoud.matixfiles.data.chatKey(chatId)) }.collectAsState(emptyList())
    val queue by sl.db.queueDao().all().collectAsState(emptyList())
    val backupCount by sl.db.backupDao().count().collectAsState(0)
    val autoOn by sl.settings.dbAutoEnabled.collectAsState(false)
    var confirmReset by remember { mutableStateOf(false) }
    val autoInt by sl.settings.dbAutoInterval.collectAsState("daily")
    var view by rememberSaveable { mutableStateOf(0) }       // 0 uploaded, 1 not uploaded
    var busy by remember { mutableStateOf(false) }
    val tgMode by sl.settings.tgMode.collectAsState("bot")
    var refreshMsg by remember { mutableStateOf("") }
    var scanned by remember { mutableStateOf<List<BackupScanner.Candidate>?>(null) }

    val waiting = queue.filter { it.status != "DONE" }

    var pickExportDir by remember { mutableStateOf(false) }
    var pickImport by remember { mutableStateOf(false) }
    val storageRoot = remember { android.os.Environment.getExternalStorageDirectory() }

    if (pickExportDir) {
        FolderPickerDialog(
            java.io.File(storageRoot, "Download").takeIf { it.isDirectory } ?: storageRoot, storageRoot,
            { pickExportDir = false }
        ) { dir ->
            pickExportDir = false
            scope.launch {
                val r = runCatching {
                    withContext(Dispatchers.IO) {
                        val out = FileOps.unique(dir, DbBackup.fileName())
                        out.outputStream().use { DbBackup.export(sl, it) }
                        out
                    }
                }
                Toast.makeText(ctx, r.fold({ FileOps.ltr("Database exported: ${it.path}") }, { FileOps.ltr("Export failed: ${it.message}") }), Toast.LENGTH_LONG).show()
            }
        }
    }
    if (pickImport) {
        InAppFilePicker("Choose the database file", multi = false, onDismiss = { pickImport = false }) { picked ->
            pickImport = false
            scope.launch {
                val r = runCatching {
                    withContext(Dispatchers.IO) { picked.first().inputStream().use { DbBackup.import(sl, it) } }
                }
                r.onSuccess {
                    BackupScheduler.apply(ctx, sl.settings)
                    Toast.makeText(ctx, FileOps.ltr("Imported ${FileOps.count(it.uploads, "uploaded file")}, ${FileOps.count(it.history, "backup record")}, ${FileOps.count(it.channels, "channel")} and ${FileOps.count(it.folders, "folder")}"), Toast.LENGTH_LONG).show()
                }
                    .onFailure { Toast.makeText(ctx, FileOps.ltr("Import failed: ${it.message}"), Toast.LENGTH_LONG).show() }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset database?") },
            text = {
                AdvancedWarning(
                    "Advanced warning: this clears the upload list, the backup history and the waiting queue of this app, so backups start from zero " +
                        "and files may be uploaded again. The selected channels and their folders stay. Files in Telegram and on this phone are not deleted."
                )
            },
            confirmButton = {
                TextButton({
                    confirmReset = false
                    scope.launch {
                        DbReset.run(sl)
                        Toast.makeText(ctx, "Database reset", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Reset") }
            },
            dismissButton = { TextButton({ confirmReset = false }) { Text("Cancel") } }
        )
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 132.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            OutlinedButton({ confirmReset = true }, enabled = !busy) {
                Icon(LucideIcons.DeleteForever, null); Spacer(Modifier.width(6.dp)); Text("Reset database")
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Upload database (files, backup history, channels and their folders)", style = MaterialTheme.typography.titleMedium)
                    Text(FileOps.ltr("Uploaded to Telegram: ${FileOps.count(uploads.size, "file")} (${FileOps.formatSize(uploads.sumOf { it.fileSize })})"))
                    Text(FileOps.ltr("Backed up by schedule: ${FileOps.count(backupCount, "file")}"))
                    Text(FileOps.ltr("Not uploaded yet: ${waiting.size} in queue" + (scanned?.let { " + ${it.size} new in backup folders" } ?: "")))
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton({ pickExportDir = true }) { Icon(LucideIcons.FileUpload, null); Spacer(Modifier.width(4.dp)); Text("Export") }
                FilledTonalButton({ pickImport = true }) { Icon(LucideIcons.FileDownload, null); Spacer(Modifier.width(4.dp)); Text("Import") }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton({
                    scope.launch {
                        busy = true
                        // Telegram is the source of truth: add unknown files, drop entries deleted in Telegram.
                        TelegramReconcile.syncAll(sl)
                            .onSuccess { refreshMsg = it.describe() }
                            .onFailure { refreshMsg = it.message ?: "Could not refresh from Telegram" }
                        busy = false
                    }
                }, enabled = !busy && tgMode == "tdlib") {
                    Icon(LucideIcons.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Refresh from Telegram")
                }
                if (tgMode == "tdlib") {
                    Text(
                        "Shows only what is still in Telegram; stale entries are cleared. Also runs automatically in the background every 15 minutes.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline
                    )
                } else {
                    AdvancedWarning("Advanced warning: Bot API cannot read the channel, so files deleted in Telegram cannot be detected. Switch to TDLib in Settings for Refresh from Telegram and the 15-minute background refresh.")
                }
                if (refreshMsg.isNotBlank()) {
                    Text(FileOps.ltr(refreshMsg), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
        item {
            OutlinedButton({
                scope.launch {
                    busy = true
                    val r = restoreDbFromTelegram(ctx, sl)
                    busy = false
                    r.onSuccess {
                        BackupScheduler.apply(ctx, sl.settings)
                        Toast.makeText(ctx, FileOps.ltr("Restored ${FileOps.count(it.uploads, "uploaded file")}, ${FileOps.count(it.history, "backup record")}, ${FileOps.count(it.channels, "channel")} and ${FileOps.count(it.folders, "folder")} from the pinned backup"), Toast.LENGTH_LONG).show()
                    }
                        .onFailure { Toast.makeText(ctx, FileOps.ltr("Restore failed: ${it.message}"), Toast.LENGTH_LONG).show() }
                }
            }, enabled = !busy) {
                Icon(LucideIcons.Restore, null); Spacer(Modifier.width(6.dp)); Text("Restore from pinned Telegram backup")
            }
        }
        item {
            Button({
                scope.launch {
                    busy = true
                    val r = DbBackupJob.uploadNow(ctx, sl)
                    busy = false
                    Toast.makeText(ctx, FileOps.ltr(if (r.isSuccess) "Database uploaded to Telegram and pinned" else (r.exceptionOrNull()?.message ?: "Upload failed")), Toast.LENGTH_LONG).show()
                }
            }, enabled = !busy) {
                Icon(LucideIcons.PushPin, null); Spacer(Modifier.width(6.dp)); Text(if (busy) "Uploading…" else "Upload to Telegram (all channels, auto-pin)")
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Auto upload to Telegram", style = MaterialTheme.typography.titleSmall)
                            Text("Uploads and pins a fresh encrypted copy, the previous pin is replaced.", style = MaterialTheme.typography.bodySmall)
                        }
                        VxSwitch(autoOn, { v -> scope.launch { sl.settings.setDbAutoEnabled(v); DbBackupScheduler.apply(ctx, sl.settings) } })
                    }
                    AdvancedWarning("Advanced warning: auto upload pins a fresh encrypted database backup in every selected channel and replaces the previous pin. The backup is encrypted with this device's app key, so it can be restored on this install/device but not after uninstalling the app or clearing app data.")
                    if (autoOn) IntervalPicker(autoInt) { v -> scope.launch { sl.settings.setDbAutoInterval(v); DbBackupScheduler.apply(ctx, sl.settings) } }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(view == 0, { view = 0 }, label = { Text(FileOps.ltr("Uploaded (${uploads.size})")) })
                FilterChip(view == 1, { view = 1 }, label = { Text(FileOps.ltr("Not uploaded (${waiting.size + (scanned?.size ?: 0)})")) })
            }
        }
        if (view == 1) {
            item {
                OutlinedButton({
                    scope.launch {
                        busy = true
                        scanned = BackupScanner.pending(sl).filter { c -> sl.db.queueDao().queuedFp(c.fp, c.chat) == 0 }
                        busy = false
                    }
                }, enabled = !busy) { Icon(LucideIcons.Search, null); Spacer(Modifier.width(6.dp)); Text("Scan backup folders") }
            }
            items(waiting, key = { "q" + it.id }, contentType = { "row" }) { q ->
                ListItem(headlineContent = { Text(FileOps.ltr(File(q.path).name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(FileOps.ltr(q.status + (q.error?.let { " — $it" } ?: ""))) })
            }
            items((scanned ?: emptyList()).take(300), key = { "s" + it.chat + "|" + it.fp }) { c ->
                ListItem(headlineContent = { Text(FileOps.ltr(c.file.name), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(FileOps.ltr("Not backed up yet • ${FileOps.formatSize(c.file.length())}"), maxLines = 1) })
            }
            if (waiting.isEmpty() && (scanned?.isEmpty() != false)) item { Text("Nothing waiting. Tap “Scan backup folders” to look for new files.") }
        } else {
            items(uploads.take(500), key = { "u" + it.id }) { u ->
                ListItem(headlineContent = { Text(FileOps.ltr(u.fileName), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    supportingContent = { Text(FileOps.ltr("${FileOps.formatSize(u.fileSize)}${if (u.folderPath.isNotBlank()) " • ${u.folderPath}" else ""}"), maxLines = 1, overflow = TextOverflow.Ellipsis) })
            }
            if (uploads.size > 500) item { Text(FileOps.ltr("Showing 500 of ${uploads.size}. Export to get the full list.")) }
        }
    }
}
