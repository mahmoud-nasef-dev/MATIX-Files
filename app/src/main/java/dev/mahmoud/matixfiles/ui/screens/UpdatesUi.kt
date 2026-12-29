package dev.mahmoud.matixfiles.ui.screens

import dev.mahmoud.matixfiles.ui.components.VxSwitch

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.mahmoud.matixfiles.ServiceLocator
import dev.mahmoud.matixfiles.VaultXApp
import dev.mahmoud.matixfiles.data.ReleaseInfo
import dev.mahmoud.matixfiles.data.UpdateChecker
import dev.mahmoud.matixfiles.data.files.FileOps
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal fun appVersionName(ctx: Context): String =
    runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull().orEmpty()

private fun openInBrowser(ctx: Context, url: String) {
    runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Opens the APK of [r] in the browser (the browser downloads it), or the release page when it has no APK. */
internal fun downloadRelease(ctx: Context, r: ReleaseInfo) = openInBrowser(ctx, r.apkUrl ?: r.pageUrl)

private fun sizeText(b: Long) = if (b <= 0) "" else dev.mahmoud.matixfiles.data.files.FileOps.ltr(" · %.1f MB".format(java.util.Locale.US, b / 1048576.0))

/** Settings → App updates: repository link, automatic check switch, manual check and the list of newer versions. */
@Composable
internal fun ColumnScope.UpdatesControls(sl: ServiceLocator) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = remember { appVersionName(ctx) }
    val auto by sl.settings.updateAuto.collectAsState(false)
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var newer by remember { mutableStateOf<List<ReleaseInfo>?>(null) }

    Text(FileOps.ltr("Installed version: $current"), style = MaterialTheme.typography.titleSmall)
    Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Check for updates automatically", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        VxSwitch(auto, { scope.launch { sl.settings.setUpdateAuto(it) } })
    }
    Button(
        {
            busy = true; error = null; newer = null
            scope.launch {
                UpdateChecker.fetch(sl.http)
                    .onSuccess { newer = UpdateChecker.newer(it, current); sl.settings.setUpdateLastCheck(System.currentTimeMillis()) }
                    .onFailure { error = it.message ?: "Could not reach GitHub" }
                busy = false
            }
        },
        Modifier.fillMaxWidth(), enabled = !busy
    ) {
        if (busy) { CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp); Spacer(Modifier.width(8.dp)) }
        Text(if (busy) "Checking…" else "Check for updates")
    }
    error?.let { Text(FileOps.ltr(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    newer?.let { list ->
        if (list.isEmpty()) Text(FileOps.ltr("You have the latest version ($current)."), style = MaterialTheme.typography.bodyMedium)
        else {
            Text(FileOps.ltr("${FileOps.count(list.size, "newer version")} on GitHub"), style = MaterialTheme.typography.titleSmall)
            Button({ downloadRelease(ctx, list.first()) }, Modifier.fillMaxWidth()) {
                Text(FileOps.ltr("Download latest (${list.first().tag})${sizeText(list.first().apkSize)}"))
            }
            list.forEach { r ->
                Column(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(FileOps.ltr("${r.tag}  ·  ${r.date}${sizeText(r.apkSize)}"), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        TextButton({ downloadRelease(ctx, r) }) { Text("Download") }
                    }
                    if (r.notes.isNotBlank()) Text(FileOps.ltr(r.notes.take(240)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
    OutlinedButton({ openInBrowser(ctx, UpdateChecker.REPO_URL) }, Modifier.fillMaxWidth()) { Text("Open GitHub repository") }
    Text(FileOps.ltr(UpdateChecker.REPO_URL.removePrefix("https://")), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
    OutlinedButton({ openInBrowser(ctx, UpdateChecker.RELEASES_URL) }, Modifier.fillMaxWidth()) { Text("All releases") }
}

/**
 * Asks once on first launch whether automatic update checks are allowed, then checks GitHub at most every
 * 12 hours when enabled. "Later" is remembered for that version.
 */
@Composable
internal fun AutoUpdateCheck() {
    val ctx = LocalContext.current
    val sl = remember { (ctx.applicationContext as VaultXApp).sl }
    var found by remember { mutableStateOf<List<ReleaseInfo>>(emptyList()) }
    var ask by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        val s = sl.settings
        if (!s.updateAutoAsked.first()) {
            // Automatic checks stay off until the user explicitly answers the first-launch prompt,
            // even if an older install left an unused enabled flag behind.
            if (s.updateAuto.first()) s.setUpdateAuto(false)
            ask = true
            return@LaunchedEffect
        }
        if (!s.updateAuto.first()) return@LaunchedEffect
        if (System.currentTimeMillis() - s.updateLastCheck.first() < 12 * 3600_000L) return@LaunchedEffect
        UpdateChecker.fetch(sl.http).onSuccess { all ->
            s.setUpdateLastCheck(System.currentTimeMillis())
            val newer = UpdateChecker.newer(all, appVersionName(ctx))
            if (newer.isNotEmpty() && newer.first().tag != s.updateDismissed.first()) found = newer
        }
    }
    if (ask) {
        AlertDialog(
            onDismissRequest = { },
            title = { Text("Check for updates automatically?") },
            text = { Text("MATIX Files can check GitHub for new releases when you open the app. This contacts github.com only for update information. You can change this later in Settings → App updates.") },
            confirmButton = {
                TextButton({
                    scope.launch {
                        sl.settings.setUpdateAuto(true)
                        sl.settings.setUpdateAutoAsked(true)
                        ask = false
                        UpdateChecker.fetch(sl.http).onSuccess { all ->
                            sl.settings.setUpdateLastCheck(System.currentTimeMillis())
                            val newer = UpdateChecker.newer(all, appVersionName(ctx))
                            if (newer.isNotEmpty() && newer.first().tag != sl.settings.updateDismissed.first()) found = newer
                        }
                    }
                }) { Text("Allow") }
            },
            dismissButton = {
                TextButton({
                    scope.launch {
                        sl.settings.setUpdateAuto(false)
                        sl.settings.setUpdateAutoAsked(true)
                        ask = false
                    }
                }) { Text("No thanks") }
            }
        )
    }
    if (found.isNotEmpty()) {
        val latest = found.first()
        AlertDialog(
            onDismissRequest = { found = emptyList() },
            title = { Text(FileOps.ltr("Update available: ${latest.tag}")) },
            text = {
                Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
                    Text(FileOps.ltr("You have ${appVersionName(ctx)}. ${FileOps.count(found.size, "newer version")} found on GitHub:"))
                    Spacer(Modifier.height(8.dp))
                    found.forEach { Text(FileOps.ltr("• ${it.tag}  (${it.date})"), style = MaterialTheme.typography.bodyMedium) }
                    if (latest.notes.isNotBlank()) { Spacer(Modifier.height(10.dp)); Text(FileOps.ltr(latest.notes.take(500)), style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = { TextButton({ downloadRelease(ctx, latest); found = emptyList() }) { Text("Download") } },
            dismissButton = { TextButton({ scope.launch { sl.settings.setUpdateDismissed(latest.tag) }; found = emptyList() }) { Text("Later") } }
        )
    }
}
