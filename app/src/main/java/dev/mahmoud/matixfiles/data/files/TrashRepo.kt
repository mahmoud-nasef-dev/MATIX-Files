package dev.mahmoud.matixfiles.data.files

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dev.mahmoud.matixfiles.R
import dev.mahmoud.matixfiles.data.Settings
import dev.mahmoud.matixfiles.data.db.TrashDao
import dev.mahmoud.matixfiles.data.db.TrashItem
import dev.mahmoud.matixfiles.ui.MainActivity
import dev.mahmoud.matixfiles.work.Notif
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

class TrashRepo(private val dao: TrashDao, private val settings: Settings, private val appContext: Context) {
    val items = dao.all()

    private fun dir() = File(Environment.getExternalStorageDirectory(), ".VaultXTrash").apply { mkdirs() }

    suspend fun trash(f: File, progress: FileOps.Progress? = null, knownSize: Long = -1L) = withContext(Dispatchers.IO) {
        require(!WhatsAppBackupProtection.isProtected(f)) { "Protected WhatsApp backup" }
        // Android/data & Android/obb (Root/Shizuku): the recycle bin cannot hold them, so they are deleted for good.
        if (dev.mahmoud.matixfiles.data.files.PrivilegedAccess.shouldUse(f)) {
            progress?.report(0, 0, f.name)
            dev.mahmoud.matixfiles.data.files.PrivilegedAccess.delete(f)
            progress?.report(1, 1, f.name)
            return@withContext
        }
        val t = FileOps.unique(dir(), f.name)
        val size = if (knownSize >= 0) knownSize else FileOps.size(f)
        try {
            FileOps.moveTo(f, t, progress, size)
        } catch (e: Exception) {
            // Cancelled/failed before the move completed: the source is still there, so remove
            // the partial copy instead of leaving an invisible orphan in the bin folder with
            // no database row to restore it from.
            if (f.exists()) runCatching { FileOps.deleteTree(t) }
            throw e
        }
        dao.insert(TrashItem(originalPath = f.path, trashPath = t.path, name = f.name, size = size, deletedAt = System.currentTimeMillis()))
    }

    /** Deletes for good: nothing goes to the recycle bin. */
    suspend fun deleteNow(f: File, progress: FileOps.Progress? = null) = withContext(Dispatchers.IO) {
        require(!WhatsAppBackupProtection.isProtected(f)) { "Protected WhatsApp backup" }
        // deleteTree reports items deleted and honours notification Cancel between items.
        FileOps.deleteTree(f, progress)
    }

    suspend fun restore(i: TrashItem, progress: FileOps.Progress? = null) = withContext(Dispatchers.IO) {
        val orig = File(i.originalPath)
        val parent = orig.parentFile ?: Environment.getExternalStorageDirectory()
        parent.mkdirs()
        val src = File(i.trashPath)
        val dst = FileOps.unique(parent, i.name)
        try {
            FileOps.moveTo(src, dst, progress, i.size)
        } catch (e: Exception) {
            // Same orphan guard as trash(): source still in the bin, so drop the partial copy
            // and keep the row pointing at the intact original.
            if (src.exists()) runCatching { FileOps.deleteTree(dst) }
            throw e
        }
        dao.delete(i)
    }

    suspend fun deleteForever(i: TrashItem, progress: FileOps.Progress? = null) = withContext(Dispatchers.IO) {
        val f = File(i.trashPath)
        var deletedAny = false
        val tracked = FileOps.Progress { done, total, name ->
            if (done > 0) deletedAny = true
            progress?.report(done, total, name)
        }
        try {
            FileOps.deleteTree(f, tracked, i.name)
            dao.delete(i)
        } catch (e: Exception) {
            // Cancelled (or failed) after some of the item was already deleted: never keep a
            // recycle-bin row pointing at a partially deleted file. Finish removing the leftover
            // best-effort and drop the row; if nothing was deleted yet, keep it so it can be retried.
            if (deletedAny || !f.exists()) {
                withContext(NonCancellable) {
                    runCatching { if (f.exists()) FileOps.deleteTree(f) }
                    dao.delete(i)
                }
            }
            throw e
        }
    }

    suspend fun empty(progress: FileOps.Progress? = null) {
        val list = dao.list()
        list.forEachIndexed { idx, item ->
            // Map each item onto its slice of the overall bar.
            deleteForever(item) { done, total, name ->
                val frac = if (total > 0) done.toFloat() / total else 0f
                progress?.report(((idx + frac) * 1000).toLong(), (list.size * 1000).toLong(), name)
            }
        }
    }

    private fun notifyBeforeAutoClean(expired: List<TrashItem>, days: Int): Boolean {
        val ctx = appContext
        val nm = NotificationManagerCompat.from(ctx)
        if (!nm.areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        val count = expired.size
        val itemsLabel = if (count == 1) "1 old item" else "$count old items"
        val ageLabel = if (days == 1) "1 day" else "$days days"
        val total = expired.sumOf { it.size }
        val text = "$itemsLabel older than $ageLabel (${FileOps.formatSize(total)}) will be deleted from the recycle bin now. " +
            "You can turn auto-clean off in Settings → Recycle bin auto-cleanup."
        val open = PendingIntent.getActivity(
            ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(ctx, Notif.CH_TRASH)
            .setSmallIcon(R.drawable.ic_stat_matix)
            .setContentTitle("Recycle bin auto-clean")
            .setContentText(FileOps.ltr(text))
            .setStyle(NotificationCompat.BigTextStyle().bigText(FileOps.ltr(text)))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        return runCatching {
            nm.notify(AUTO_CLEAN_NOTIF_ID, n)
            true
        }.getOrDefault(false)
    }

    suspend fun autoClean() {
        if (!settings.trashAutoClean.first()) return
        val days = settings.trashDays.first()
        if (days <= 0) return
        val limit = System.currentTimeMillis() - days * 86_400_000L
        val expired = dao.list().filter { it.deletedAt < limit }
        if (expired.isEmpty()) return
        // Never delete silently (and keep everything if notifications are blocked/not granted).
        if (!notifyBeforeAutoClean(expired, days)) return
        expired.forEach { runCatching { deleteForever(it) } }
    }

    private companion object {
        const val AUTO_CLEAN_NOTIF_ID = 2301
    }
}
