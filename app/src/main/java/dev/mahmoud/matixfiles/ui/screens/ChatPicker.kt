@file:OptIn(ExperimentalMaterial3Api::class)

package dev.mahmoud.matixfiles.ui.screens

import dev.mahmoud.matixfiles.ui.icons.LucideIcons
import dev.mahmoud.matixfiles.data.files.FileOps

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.mahmoud.matixfiles.ServiceLocator
import dev.mahmoud.matixfiles.data.chatKey
import dev.mahmoud.matixfiles.data.db.BackupFolder
import dev.mahmoud.matixfiles.data.db.BackupTargets
import dev.mahmoud.matixfiles.data.telegram.ChatInfo
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** One line of the picker: [key] is the chat key used in settings and in the database ("me" = Saved Messages). */
private data class PickRow(val key: String, val title: String, val sub: String, val icon: Int)

/**
 * Pick where files are uploaded. Tick one or more channels/groups (the ones you own or administer with TDLib, or
 * the ones your bot was added to with Bot API); each ticked channel gets its own backup folders in
 * Settings → Auto backup. A new channel/group can be created here too (TDLib).
 */
@Composable
fun ChatPickerDialog(sl: ServiceLocator, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val mode by sl.settings.tgMode.collectAsState("bot")
    var reload by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var chats by remember { mutableStateOf<List<ChatInfo>>(emptyList()) }
    var createChannel by remember { mutableStateOf<Boolean?>(null) }
    // chat key -> title of the ticked channels (insertion order = order of the first one is the browsing channel)
    var selected by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var ready by remember { mutableStateOf(false) }
    // After Save: channels still waiting for their "Select folders for this channel" step (one popup each).
    var folderQueue by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    LaunchedEffect(Unit) {
        BackupTargets.ensureSeeded(sl)
        val saved = sl.db.targetDao().list()
        selected = if (saved.isNotEmpty()) saved.associate { it.chatId to it.title } else {
            val cur = sl.settings.tgChat.first()
            if (cur.isNotBlank()) mapOf(chatKey(cur) to sl.settings.tgChatName.first().ifBlank { cur }) else emptyMap()
        }
        ready = true
    }
    LaunchedEffect(reload, mode) {
        loading = true; error = null
        sl.telegram.listChats().onSuccess { chats = it }.onFailure { error = it.message }
        loading = false
    }

    fun toggle(key: String, title: String) {
        selected = if (key in selected) selected - key else selected + (key to title)
    }

    val rows = remember(chats, selected, mode) {
        val list = ArrayList<PickRow>()
        if (mode == "tdlib") list += PickRow("me", "Saved Messages", "Your private cloud chat", 0)
        chats.forEach { c ->
            list += PickRow(c.id.toString(), c.title, "${c.kind}" + if (c.role != "bot") " • ${c.role}" else "", if (c.kind == "channel") 1 else 2)
        }
        // ticked channels that the list did not return (offline, bot not refreshed yet) stay visible
        selected.forEach { (k, t) -> if (list.none { it.key == k }) list += PickRow(k, t, "selected", 2) }
        list
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload channels") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Tick one or more channels or groups. After Save you choose the backup folders for each channel; they can also be changed later in Settings → Auto backup.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(query, { query = it }, singleLine = true, placeholder = { Text("Search channels and groups") }, modifier = Modifier.fillMaxWidth())
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let {
                    Text(FileOps.ltr(it), color = Color.Red, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.bodySmall)
                }
                if (mode != "tdlib") {
                    Text(
                        "Advanced warning: Bot API cannot read channel history. Add your bot to the channel/group as admin, send any message there, then tap Refresh.",
                        color = Color.Red, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic, style = MaterialTheme.typography.bodySmall
                    )
                }
                LazyColumn(Modifier.heightIn(max = 340.dp)) {
                    items(rows.filter { it.title.contains(query, ignoreCase = true) }, key = { it.key }) { r ->
                        ListItem(
                            modifier = Modifier.clickable { toggle(r.key, r.title) },
                            headlineContent = { Text(FileOps.ltr(r.title)) },
                            supportingContent = { Text(FileOps.ltr(r.sub)) },
                            leadingContent = { Icon(when (r.icon) { 0 -> LucideIcons.Bookmark; 1 -> LucideIcons.Campaign; else -> LucideIcons.Groups }, null) },
                            trailingContent = { Checkbox(r.key in selected, { toggle(r.key, r.title) }) }
                        )
                    }
                    if (!loading && rows.isEmpty()) item { Text("No channels or groups found yet.", Modifier.padding(8.dp)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (mode == "tdlib") {
                        FilledTonalButton({ createChannel = true }) { Text("New channel") }
                        FilledTonalButton({ createChannel = false }) { Text("New group") }
                    }
                    TextButton({ reload++ }) { Text("Refresh") }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = ready, onClick = {
                scope.launch {
                    val chosen = selected.map { it.key to it.value }
                    BackupTargets.saveSelection(sl, chosen)
                    runCatching { dev.mahmoud.matixfiles.work.BackupScheduler.apply(ctx, sl.settings) }
                    runCatching { dev.mahmoud.matixfiles.work.CloudRefreshScheduler.apply(ctx, sl.settings) }
                    if (chosen.isEmpty()) {
                        Toast.makeText(ctx, "No channel selected", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    } else {
                        // Immediately ask which folders go to each saved channel (one popup per channel).
                        folderQueue = chosen
                    }
                }
            }) { Text(FileOps.ltr("Save (${selected.size})")) }
        },
        dismissButton = { TextButton(onDismiss) { Text("Close") } }
    )

    folderQueue.firstOrNull()?.let { (chat, title) ->
        ChannelFoldersDialog(
            sl = sl, chat = chat, title = title,
            remaining = folderQueue.size - 1,
            onDone = {
                folderQueue = folderQueue.drop(1)
                if (folderQueue.isEmpty()) onDismiss()
            }
        )
    }

    createChannel?.let { ch ->
        InputDialog(if (ch) "New channel name" else "New group name", "MATIX Files Cloud", { createChannel = null }) { name ->
            createChannel = null
            scope.launch {
                sl.telegram.createChat(name, ch)
                    .onSuccess { c ->
                        chats = listOf(c) + chats.filter { it.id != c.id }
                        selected = selected + (c.id.toString() to c.title)
                    }
                    .onFailure { Toast.makeText(ctx, FileOps.ltr(it.message ?: "Could not create"), Toast.LENGTH_LONG).show() }
            }
        }
    }
}

/**
 * Asks which channels a manual upload goes to. Only shown when more than one channel is added in the Cloud tab;
 * with one (or none) the upload starts right away and [onPick] gets null (= the default destination).
 * All channels are ticked at first, so a plain "Upload" keeps the old behaviour.
 */
@Composable
fun UploadTargetDialog(sl: ServiceLocator, count: Int, onDismiss: () -> Unit, onPick: (List<String>?, Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    var targets by remember { mutableStateOf<List<dev.mahmoud.matixfiles.data.db.BackupTarget>?>(null) }
    var ticked by remember { mutableStateOf<Set<String>>(emptySet()) }
    var encReady by remember { mutableStateOf<Boolean?>(null) }
    var encOn by remember { mutableStateOf(false) }
    var hasKey by remember { mutableStateOf(false) }
    var explained by remember { mutableStateOf(false) }
    // Applies to this upload only; the global Encrypted upload setting is never changed here.
    var skipEncryption by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        BackupTargets.ensureSeeded(sl)
        val l = sl.db.targetDao().list()
        targets = l
        ticked = l.map { it.chatId }.toSet()
        encOn = sl.settings.encEnabled.first()
        hasKey = sl.settings.encRing.first().activeKey() != null
        explained = sl.settings.encExplained.first()
        encReady = true
    }
    val ready = encReady == true
    if (!ready) return

    if (encOn && !hasKey && !explained) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Encrypted upload is on") },
            text = {
                Text(
                    "New uploads are encrypted by default before they are sent to Telegram. " +
                        "To use this, create or import an encryption key in Settings → Encrypted upload (keep the keystore file and password safe). " +
                        "If you continue now without a key, only this upload will be sent without encryption; the setting stays unchanged."
                )
            },
            confirmButton = {
                TextButton({
                    scope.launch { sl.settings.setEncExplained(true); onDismiss() }
                }) { Text("Set up key") }
            },
            dismissButton = {
                TextButton({
                    skipEncryption = true
                    explained = true
                }) { Text("Upload without encryption") }
            }
        )
        return
    }

    val list = targets ?: return
    if (list.size <= 1) { onPick(null, skipEncryption); return }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(FileOps.ltr("Upload ${FileOps.count(count, "item")} to")) },
        text = {
            Column {
                LazyColumn(Modifier.heightIn(max = 320.dp)) {
                    items(list, key = { it.chatId }, contentType = { "row" }) { t ->
                        ListItem(
                            modifier = Modifier.clickable { ticked = if (t.chatId in ticked) ticked - t.chatId else ticked + t.chatId },
                            headlineContent = { Text(FileOps.ltr(t.title), maxLines = 1) },
                            leadingContent = { Icon(LucideIcons.Campaign, null) },
                            trailingContent = { Checkbox(t.chatId in ticked, { ticked = if (t.chatId in ticked) ticked - t.chatId else ticked + t.chatId }) }
                        )
                    }
                }
                Text("Each ticked channel gets its own copy.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { TextButton(enabled = ticked.isNotEmpty(), onClick = { onPick(list.map { it.chatId }.filter { it in ticked }, skipEncryption) }) { Text(FileOps.ltr("Upload (${ticked.size})")) } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } }
    )
}

/**
 * "Add more channel": every added channel with the phone folders that go to it. Adding a channel keeps the earlier
 * ones, so files and folders can go to the old channel and to the new ones together.
 */
@Composable
fun ChannelsDialog(sl: ServiceLocator, onDismiss: () -> Unit) {
    val ctx2 = LocalContext.current
    val scope = rememberCoroutineScope()
    val targets by sl.db.targetDao().all().collectAsState(emptyList())
    val folders by sl.db.targetDao().allFolders().collectAsState(emptyList())
    var picker by remember { mutableStateOf(false) }
    var folderFor by remember { mutableStateOf<String?>(null) }
    var foldersFor by remember { mutableStateOf<Pair<String, String>?>(null) }
    val root = remember { android.os.Environment.getExternalStorageDirectory() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Channels & folders") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Add as many channels as you like. A folder added to a channel is uploaded to that channel only; " +
                        "files you upload from Files go to the channels you tick there.",
                    style = MaterialTheme.typography.bodySmall
                )
                LazyColumn(Modifier.heightIn(max = 360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (targets.isEmpty()) item { Text("No channel added yet.", style = MaterialTheme.typography.bodySmall) }
                    items(targets, key = { it.chatId }, contentType = { "row" }) { t ->
                        val fs = folders.filter { it.chatId == t.chatId }
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Icon(LucideIcons.Campaign, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(FileOps.ltr(t.title), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    IconButton({
                                        scope.launch {
                                            BackupTargets.saveSelection(sl, targets.filter { it.chatId != t.chatId }.map { it.chatId to it.title })
                                        }
                                    }) { Icon(LucideIcons.Close, "Remove channel") }
                                }
                                fs.forEach { f ->
                                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                        Icon(LucideIcons.Folder, null, Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(FileOps.ltr(f.path), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                        IconButton({ scope.launch { sl.db.targetDao().removeFolder(t.chatId, f.path) } }) { Icon(LucideIcons.Close, "Remove folder", Modifier.size(18.dp)) }
                                    }
                                }
                                if (fs.isEmpty()) Text("No folders yet.", style = MaterialTheme.typography.bodySmall)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton({ folderFor = t.chatId }) { Icon(LucideIcons.CreateNewFolder, null); Spacer(Modifier.width(6.dp)); Text("Add folder") }
                                    OutlinedButton({ foldersFor = t.chatId to t.title }) { Text("Select folders") }
                                }
                            }
                        }
                    }
                }
                FilledTonalButton({ picker = true }, Modifier.fillMaxWidth()) { Icon(LucideIcons.Add, null); Spacer(Modifier.width(6.dp)); Text("Add channel (existing or new)") }
            }
        },
        confirmButton = { TextButton(onDismiss) { Text("Done") } }
    )

    if (picker) ChatPickerDialog(sl) { picker = false }
    foldersFor?.let { (cid, title) ->
        ChannelFoldersDialog(sl = sl, chat = cid, title = title, remaining = 0, onDone = { foldersFor = null })
    }
    folderFor?.let { cid ->
        FolderPickerDialog(root, root, { folderFor = null }) { picked ->
            folderFor = null
            scope.launch {
                sl.db.targetDao().addFolder(BackupFolder(cid, picked.absolutePath))
                val now = sl.db.targetDao().folderList().filter { it.chatId == cid }.map { it.path }.toSet()
                sl.settings.setBackupFoldersFor(cid, now)
                runCatching { dev.mahmoud.matixfiles.work.BackupScheduler.apply(ctx2, sl.settings) }
            }
        }
    }
}

/**
 * "Select folders for this channel": shown right after a channel/group is saved in the Cloud tab (and from
 * Channels & folders). Tick several folders and subfolders; Save binds exactly those folders to this channel
 * (database backup_folders, which Settings → Auto backup shows, plus the legacy per-channel settings map).
 * A ticked folder includes its subfolders when backing up. "Skip" keeps the folders the channel already had.
 */
@Composable
fun ChannelFoldersDialog(
    sl: ServiceLocator,
    chat: String,
    title: String,
    remaining: Int,
    onDone: () -> Unit
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val root = remember { android.os.Environment.getExternalStorageDirectory() }
    var cur by remember(chat) { mutableStateOf(root) }
    var ticked by remember(chat) { mutableStateOf<Set<String>>(emptySet()) }
    var loaded by remember(chat) { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }

    LaunchedEffect(chat) {
        val fromDb = sl.db.targetDao().folderList().filter { it.chatId == chat }.map { it.path }.toSet()
ticked = fromDb // DB is source of truth; legacy map would resurrect cleared folders
        loaded = true
    }

    val dirs = remember(cur) {
        cur.listFiles()?.filter { it.isDirectory && !it.name.startsWith(".") }
            ?.sortedBy { it.name.lowercase() } ?: emptyList()
    }

    fun toggle(path: String) {
        ticked = if (path in ticked) ticked - path else ticked + path
    }

    AlertDialog(
        onDismissRequest = onDone,
        title = { Text("Select folders for this channel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    FileOps.ltr("$title — tick the folders that back up to this channel. Subfolders of a ticked folder are included."),
                    style = MaterialTheme.typography.bodySmall
                )
                if (ticked.isNotEmpty()) {
                    Text(FileOps.ltr("Selected (${ticked.size}):"), style = MaterialTheme.typography.labelMedium)
                    LazyColumn(Modifier.heightIn(max = 110.dp)) {
                        items(ticked.sorted(), key = { it }) { path ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(LucideIcons.Folder, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(FileOps.ltr(path), Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                IconButton({ toggle(path) }, Modifier.size(32.dp)) {
                                    Icon(LucideIcons.Close, "Remove folder", Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else if (loaded) {
                    Text("No folders selected yet.", style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider()
                Text(FileOps.ltr(cur.path), style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(cur.path in ticked, { toggle(cur.path) })
                    Text("Select this folder", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                }
                LazyColumn(Modifier.heightIn(max = 300.dp)) {
                    if (cur != root) item {
                        ListItem(
                            modifier = Modifier.clickable { cur.parentFile?.let { cur = it } },
                            headlineContent = { Text("..  (up)") },
                            leadingContent = { Icon(LucideIcons.ArrowUpward, null) }
                        )
                    }
                    items(dirs, key = { it.path }, contentType = { "row" }) { d ->
                        ListItem(
                            headlineContent = {
                                Text(FileOps.ltr(d.name), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { cur = d })
                            },
                            supportingContent = {
                                val subs = remember(d.path) {
                                    d.listFiles()?.count { it.isDirectory && !it.name.startsWith(".") } ?: 0
                                }
                                if (subs > 0) Text(FileOps.ltr("${FileOps.count(subs, "subfolder")} — tap name to open"), style = MaterialTheme.typography.labelSmall)
                            },
                            leadingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(d.path in ticked, { toggle(d.path) })
                                    Icon(LucideIcons.Folder, null)
                                }
                            },
                            trailingContent = {
                                IconButton({ cur = d }) { Icon(LucideIcons.ChevronRight, "Open folder") }
                            }
                        )
                    }
                    if (dirs.isEmpty()) item {
                        Text("No sub-folders here.", Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = loaded && !saving, onClick = {
                saving = true
                scope.launch {
                    val dao = sl.db.targetDao()
                    dao.clearFolders(chat)
                    ticked.forEach { dao.addFolder(BackupFolder(chat, it)) }
                    // Keep the legacy per-channel settings map in sync with the database binding.
                    sl.settings.setBackupFoldersFor(chat, ticked)
                    runCatching { dev.mahmoud.matixfiles.work.BackupScheduler.apply(ctx, sl.settings) }
                    Toast.makeText(
                        ctx,
                        if (ticked.isEmpty()) "No folders bound to $title" else FileOps.ltr("${FileOps.count(ticked.size, "folder")} bound to $title"),
                        Toast.LENGTH_SHORT
                    ).show()
                    saving = false
                    onDone()
                }
            }) { Text(if (remaining > 0) FileOps.ltr("Save (${ticked.size}), next channel") else FileOps.ltr("Save (${ticked.size})")) }
        },
        dismissButton = {
            TextButton(enabled = !saving, onClick = onDone) {
                Text(if (remaining > 0) "Skip, next channel" else "Skip")
            }
        }
    )
}

/** Advanced / destructive warnings: always red, bold and italic so they cannot be missed. */
@Composable
internal fun AdvancedWarning(text: String, modifier: Modifier = Modifier) {
    Text(
        FileOps.ltr(text),
        modifier = modifier,
        color = Color.Red,
        fontWeight = FontWeight.Bold,
        fontStyle = FontStyle.Italic,
        style = MaterialTheme.typography.bodySmall
    )
}
