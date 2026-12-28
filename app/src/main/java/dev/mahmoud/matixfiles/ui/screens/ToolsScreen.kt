package dev.mahmoud.matixfiles.ui.screens

import dev.mahmoud.matixfiles.ui.icons.LucideIcons

import dev.mahmoud.matixfiles.ui.components.VxSwitch

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import dev.mahmoud.matixfiles.VaultXApp
import dev.mahmoud.matixfiles.ui.components.*
import dev.mahmoud.matixfiles.ui.theme.MatixColors
import dev.mahmoud.matixfiles.ui.theme.heroForeground
import dev.mahmoud.matixfiles.ui.theme.VxOverline
import dev.mahmoud.matixfiles.ui.theme.VxSpace
import kotlinx.coroutines.launch

/** Tools tab: groups existing utilities (analyzer, vault, app lock, theme, media, recycle bin, console, help). */
@Composable
fun ToolsScreen(nav: NavController, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    val s = remember { (ctx.applicationContext as VaultXApp).sl.settings }
    val scope = rememberCoroutineScope()
    val lock by s.appLock.collectAsState(false)
    val theme by s.theme.collectAsState("system")
    val themeOpts = listOf("system" to "System", "light" to "Light", "dark" to "Dark", "amoled" to "AMOLED")
    val themeIdx = themeOpts.indexOfFirst { it.first == theme }.coerceAtLeast(0)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        VxTopAppBar(onSettings = onOpenSettings)

        Column(Modifier.padding(horizontal = VxSpace.screen), verticalArrangement = Arrangement.spacedBy(VxSpace.md)) {
            val heroFg = heroForeground()
            VxHeroCard {
                Text("STORAGE & UTILITIES", style = VxOverline, color = heroFg.copy(alpha = 0.78f))
                Spacer(Modifier.height(4.dp))
                Text("Keep it clean", style = MaterialTheme.typography.headlineMedium, color = heroFg)
                Text(
                    "Storage, vault and more",
                    style = MaterialTheme.typography.bodyMedium,
                    color = heroFg.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(VxSpace.lg))
                VxHeroSolidButton(
                    text = "Analyze",
                    icon = LucideIcons.DonutLarge,
                    onClick = { nav.navigate("analyzer") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            VxSectionLabel("All tools")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VxSpace.md)) {
                ToolTile(LucideIcons.Dns, MatixColors.Primary, "FTP server", "Network access", Modifier.weight(1f)) { nav.navigate("ftp") }
                ToolTile(LucideIcons.CloudQueue, MatixColors.Navy, "Google Drive", "Cloud sync", Modifier.weight(1f)) { nav.navigate("drive") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VxSpace.md)) {
                ToolTile(LucideIcons.DonutLarge, MatixColors.Primary, "Storage analyzer", "Large files", Modifier.weight(1f)) { nav.navigate("analyzer") }
                ToolTile(LucideIcons.DeleteOutline, MatixColors.Navy, "Recycle bin", "Deleted files", Modifier.weight(1f)) { nav.navigate("trash") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VxSpace.md)) {
                ToolTile(LucideIcons.CleaningServices, MatixColors.Navy, "Cache cleaner", "App cache", Modifier.weight(1f)) { nav.navigate("cache") }
                ToolTile(Icons.Rounded.Android, MatixColors.Primary, "APK manager", "Apps & APKs", Modifier.weight(1f)) { nav.navigate("apks") }
            }
            VxRedWarning("Warning: cache cleaning can sign apps out. APK actions use Shizuku / Root and may break apps.")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VxSpace.md)) {
                ToolTile(LucideIcons.PictureAsPdf, MatixColors.Primary, "PDF tools", "Merge & split", Modifier.weight(1f)) { nav.navigate("pdftools") }
                ToolTile(LucideIcons.Compress, MatixColors.Navy, "Media compressor", "Compress media", Modifier.weight(1f)) { nav.navigate("compress") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VxSpace.md)) {
                ToolTile(LucideIcons.PermMedia, MatixColors.Navy, "Media library", "Photos & music", Modifier.weight(1f)) { nav.navigate("media") }
                ToolTile(LucideIcons.Lock, MatixColors.Primary, "Encrypted vault", "Private files", Modifier.weight(1f)) { nav.navigate("vault") }
            }

            VxSectionLabel("SD card / USB storage")
            VxCard {
                val volumes = remember {
                    runCatching { dev.mahmoud.matixfiles.data.files.FileOps.volumes(ctx) }.getOrDefault(emptyList())
                }
                volumes.forEach { v ->
                    Text(
                        "${v.name}: ${dev.mahmoud.matixfiles.data.files.FileOps.formatSize(v.free)} free of " +
                            dev.mahmoud.matixfiles.data.files.FileOps.formatSize(v.total),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (volumes.size <= 1) {
                    Text(
                        "No SD card or USB drive mounted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(VxSpace.sm))
                VxRedWarning("Warning: formatting erases everything on the SD card / USB drive.")
                Spacer(Modifier.height(VxSpace.md))
                OutlinedButton({
                    if (!dev.mahmoud.matixfiles.data.files.PrivilegedAccess.openSystemStorageSettings(ctx)) {
                        Toast.makeText(ctx, "Could not open system storage settings", Toast.LENGTH_LONG).show()
                    }
                }) {
                    Icon(LucideIcons.SdCard, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Format / rename in system settings")
                }
            }

            VxSectionLabel("Security")
            VxCard(padding = VxSpace.xs) {
                VxListRow(
                    icon = LucideIcons.Fingerprint,
                    title = "App lock",
                    supporting = if (lock) "On · Biometric / PIN" else "Off",
                    tint = MatixColors.Primary,
                    onClick = { scope.launch { s.setAppLock(!lock) } },
                    trailing = { VxSwitch(lock, { v -> scope.launch { s.setAppLock(v) } }) }
                )
            }

            VxSectionLabel("Appearance")
            VxCard {
                Text("Theme", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(VxSpace.sm))
                VxSegmentedPill(
                    options = themeOpts.map { it.second },
                    selectedIndex = themeIdx,
                    onSelect = { i -> scope.launch { s.setTheme(themeOpts[i].first) } }
                )
            }

            VxSectionLabel("More")
            VxCard(padding = VxSpace.xs) {
                VxListRow(LucideIcons.Terminal, "Share console", "Live server logs", tint = MatixColors.Navy, onClick = { nav.navigate("console") })
                VxListRow(LucideIcons.HelpOutline, "Help & guides", "Setup guide", tint = MatixColors.MutedLight, onClick = { nav.navigate("help") })
                VxListRow(LucideIcons.Tune, "All settings", "App preferences", tint = MatixColors.Primary, onClick = onOpenSettings)
            }

            Spacer(Modifier.height(200.dp))
        }
    }
}

@Composable
private fun ToolTile(
    icon: ImageVector,
    color: Color,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    VxCard(modifier = modifier, onClick = onClick, padding = VxSpace.lg) {
        VxBadge(icon = icon, lightColor = color, baseColor = color, size = 46.dp)
        Spacer(Modifier.height(VxSpace.md))
        Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2)
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
    }
}
