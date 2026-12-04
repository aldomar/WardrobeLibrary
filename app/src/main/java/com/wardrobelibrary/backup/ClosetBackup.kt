package com.wardrobelibrary.backup

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.pm.PackageInfoCompat
import androidx.room.withTransaction
import com.wardrobelibrary.data.WardrobeDatabase
import com.wardrobelibrary.photo.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Saves the whole closet to a backup file the user picked, and restores one (docs/plans/phase2b-backup.md).
 * The file format and every check are in [BackupFormat] and [BackupArchive]; this class does the Android side:
 * the picked file, the database and the photos folder.
 *
 * Saving and restoring finish even if the user leaves the screen (NonCancellable), so a file is never left
 * half written and the closet never half replaced.
 */
class ClosetBackup(
    private val context: Context,
    private val database: WardrobeDatabase,
    private val photoStore: PhotoStore,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val dao get() = database.itemDao()
    private val prefs get() = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Where a backup being restored is unpacked and checked. Private to the app, cleared each time. */
    private val unpackDir: File get() = File(context.cacheDir, "restore")

    data class Saved(val savedAt: Long, val itemCount: Int, val photoCount: Int)

    /** A checked backup waiting for the user's "Replace". [currentCount] = items in the closet now. */
    data class Pending(val contents: BackupContents, val currentCount: Int)

    /** The app's version as shown in Settings and written in backups: "0.2" and build 2. */
    data class AppVersion(val name: String, val build: Long)

    fun appVersion(): AppVersion {
        @Suppress("DEPRECATION") // getPackageInfo(String, PackageInfoFlags) is API 33+; the app supports API 26.
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return AppVersion(info.versionName.orEmpty(), PackageInfoCompat.getLongVersionCode(info))
    }

    /** The last backup saved on this phone, or null if none yet. */
    fun lastSaved(): Saved? {
        val at = prefs.getLong(KEY_SAVED_AT, 0L)
        if (at == 0L) return null
        return Saved(at, prefs.getInt(KEY_ITEMS, 0), prefs.getInt(KEY_PHOTOS, 0))
    }

    /**
     * Writes a backup of the whole closet to [uri] (from Android's "Save to" screen), then reads it back to check it.
     * If anything fails the half-written file is deleted and the error is thrown.
     */
    suspend fun save(uri: Uri, onProgress: (String) -> Unit): Saved = withContext(NonCancellable + Dispatchers.IO) {
        onProgress("Getting your items ready")
        val items = dao.getAll().map { row ->
            // A photo file that's gone (it shouldn't be) is left out, so the backup still checks out.
            BackupItem.from(row).keepPhotosThat { BackupFormat.isPhotoName(it) && photoStore.file(it).isFile }
        }
        val photoCount = items.flatMap { it.photoNames() }.toSet().size
        val version = appVersion()
        val savedAt = now()
        val info = BackupInfo(
            app = BackupFormat.APP,
            formatVersion = BackupFormat.FORMAT_VERSION,
            databaseVersion = database.openHelper.readableDatabase.version,
            appVersion = version.name,
            appBuild = version.build,
            savedAt = savedAt,
            itemCount = items.size,
            photoCount = photoCount,
        )
        val resolver = context.contentResolver
        try {
            val out = resolver.openOutputStream(uri, "w") ?: throw IOException("Could not open the file")
            BackupArchive.write(out, info, items, photoStore::file) { done, total ->
                onProgress("Saving photo $done of $total")
            }
            onProgress("Checking the backup")
            val input = resolver.openInputStream(uri) ?: throw IOException("Could not read the file back")
            val check = BackupArchive.read(input, unpackTo = null)
            BackupFormat.check(check)
            if (check.items.size != items.size || check.photos.size != photoCount) {
                throw IOException("The saved file doesn't match the closet")
            }
        } catch (e: Exception) {
            try {
                DocumentsContract.deleteDocument(resolver, uri)
            } catch (_: Exception) {
                // Not every folder lets an app delete; the user can delete the file.
            }
            throw e
        }
        prefs.edit().putLong(KEY_SAVED_AT, savedAt).putInt(KEY_ITEMS, items.size).putInt(KEY_PHOTOS, photoCount).apply()
        Saved(savedAt, items.size, photoCount)
    }

    /**
     * Reads and checks the backup at [uri] (from Android's "Open" screen), unpacking it into a private folder.
     * Nothing in the closet changes. Throws [BackupException] (with a message for the user) or IOException.
     */
    suspend fun open(uri: Uri, onProgress: (String) -> Unit): Pending = withContext(Dispatchers.IO) {
        val dir = freshUnpackDir()
        try {
            onProgress("Reading the backup")
            val input = context.contentResolver.openInputStream(uri) ?: throw IOException("Could not open the file")
            val contents = BackupArchive.read(input, dir) { onProgress("Reading photo $it") }
            BackupFormat.check(contents)
            Pending(contents, dao.count())
        } catch (e: Exception) {
            dir.deleteRecursively()
            throw e
        }
    }

    /**
     * Replaces the whole closet with [pending]'s items and photos. All or nothing: the photos are moved in first,
     * then the items are swapped in one database transaction. If that fails, the photos added are removed and the
     * old closet is untouched. Afterwards, photos no item uses any more are deleted.
     */
    suspend fun restore(pending: Pending, onProgress: (String) -> Unit): Int =
        withContext(NonCancellable + Dispatchers.IO) {
            val items = pending.contents.items
            val names = items.flatMap { it.photoNames() }.toSet()
            val dir = unpackDir
            val photosDir = photoStore.dir.apply { mkdirs() }
            val added = mutableListOf<File>()
            try {
                names.forEachIndexed { index, name ->
                    onProgress("Restoring photo ${index + 1} of ${names.size}")
                    val target = File(photosDir, name)
                    // Same name = same photo (names are random and never reused), so one already here is kept.
                    if (!target.exists()) {
                        moveOrCopy(File(dir, name), target)
                        added += target
                    }
                }
                onProgress("Restoring your items")
                database.withTransaction {
                    dao.deleteAll()
                    dao.insertAll(items.map { it.toEntity() })
                }
            } catch (e: Exception) {
                added.forEach { it.delete() }
                throw e
            } finally {
                dir.deleteRecursively()
            }
            // Photos of the replaced closet that the backup doesn't use.
            photosDir.listFiles()?.filter { it.isFile && it.name !in names }?.forEach { it.delete() }
            items.size
        }

    /** Throws away a backup the user decided not to restore. */
    /**
     * Throws away a backup the user decided not to restore. On its own thread, so it finishes even if the screen
     * closes at once.
     */
    fun discardInBackground() {
        Thread { unpackDir.deleteRecursively() }.start()
    }

    private fun freshUnpackDir(): File {
        val dir = unpackDir
        dir.deleteRecursively()
        if (!dir.mkdirs()) throw IOException("Could not make a folder to check the backup")
        return dir
    }

    /** Both folders are in the app's own storage, so a move is quick; copy if the phone won't move it. */
    private fun moveOrCopy(from: File, to: File) {
        if (from.renameTo(to)) return
        val part = File(to.parentFile, "${to.name}.part")
        try {
            from.copyTo(part, overwrite = true)
            if (!part.renameTo(to)) throw IOException("Could not restore a photo")
        } finally {
            part.delete()
        }
    }

    private companion object {
        const val PREFS = "backup"
        const val KEY_SAVED_AT = "last_saved_at"
        const val KEY_ITEMS = "last_item_count"
        const val KEY_PHOTOS = "last_photo_count"
    }
}
