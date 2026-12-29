package dev.mahmoud.matixfiles.data.files

import java.io.File

/**
 * Keeps the current WhatsApp chat backup and the newest dated backup out of every
 * delete path. Older dated backups stay normal files.
 */
object WhatsAppBackupProtection {
    private val databaseSuffixes = listOf(
        "/Android/media/com.whatsapp/WhatsApp/Databases",
        "/WhatsApp/Databases",
        "/Android/media/com.whatsapp.w4b/WhatsApp Business/Databases",
        "/WhatsApp Business/Databases"
    )

    private fun normalize(path: String): String = path.replace('\\', '/').trimEnd('/')

    private fun isDatabaseDir(dir: File?): Boolean {
        val path = normalize(dir?.path ?: return false)
        return databaseSuffixes.any { suffix -> path == suffix || path.endsWith(suffix) }
    }

    private fun isCurrentName(name: String): Boolean =
        name.startsWith("msgstore.db.crypt") && !name.startsWith("msgstore-")

    private fun isDatedName(name: String): Boolean =
        name.startsWith("msgstore-") && name.contains(".db.crypt")

    private fun databaseDirs(root: File): List<File> = listOf(
        File(root, "Android/media/com.whatsapp/WhatsApp/Databases"),
        File(root, "WhatsApp/Databases"),
        File(root, "Android/media/com.whatsapp.w4b/WhatsApp Business/Databases"),
        File(root, "WhatsApp Business/Databases")
    )

    private fun newestDated(dir: File): File? {
        val dated = runCatching {
            dir.listFiles()?.filter { it.isFile && isDatedName(it.name) }.orEmpty()
        }.getOrDefault(emptyList())
        return dated.sortedWith(
            compareByDescending<File> { it.lastModified() }.thenByDescending { it.name }
        ).firstOrNull()
    }

    fun isProtected(f: File): Boolean {
        if (!f.isFile) return false
        val dir = f.parentFile ?: return false
        if (!isDatabaseDir(dir)) return false
        if (isCurrentName(f.name)) return true
        if (!isDatedName(f.name)) return false
        val newest = newestDated(dir) ?: return false
        return newest.absolutePath == f.absolutePath
    }

    /** Current and newest dated backups for one storage volume. */
    fun protectedBackups(root: File): List<File> {
        val out = mutableListOf<File>()
        for (dir in databaseDirs(root)) {
            val files = runCatching { dir.listFiles()?.filter { it.isFile }.orEmpty() }.getOrDefault(emptyList())
            out += files.filter { isCurrentName(it.name) }
            newestDated(dir)?.let { out += it }
        }
        return out.distinctBy { it.path }.filter { it.exists() }
    }

    /** Older dated backups for one storage volume; never includes a protected backup. */
    fun oldBackups(root: File): List<File> {
        val protectedPaths = protectedBackups(root).map { it.path }.toSet()
        val out = mutableListOf<File>()
        for (dir in databaseDirs(root)) {
            val files = runCatching { dir.listFiles()?.filter { it.isFile }.orEmpty() }.getOrDefault(emptyList())
            out += files.filter { isDatedName(it.name) && it.path !in protectedPaths }
        }
        return out.distinctBy { it.path }.filter { it.exists() }
    }
}
