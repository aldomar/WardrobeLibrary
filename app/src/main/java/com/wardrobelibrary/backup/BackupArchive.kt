package com.wardrobelibrary.backup

import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Writes and reads the backup .zip (layout in [BackupFormat]). Plain Java zip, no Android imports, so it unit-tests
 * on the JVM. Works on streams: the Android side opens the file the user picked.
 */
object BackupArchive {
    /** Larger than any photo the app saves (about 0.5 MB) or any closet's item list, with lots of room. */
    const val MAX_PHOTO_BYTES = 30L * 1024 * 1024
    const val MAX_LIST_BYTES = 20L * 1024 * 1024
    const val MAX_PHOTOS = 20_000

    /**
     * Writes a backup of [items] to [out] (closed when done). Every photo the items name must exist: [photoFile]
     * gives its file. Photos are stored without compression (JPEGs don't shrink), so this is quick.
     * [onPhoto] is told (done, total) after each photo.
     */
    fun write(
        out: OutputStream,
        info: BackupInfo,
        items: List<BackupItem>,
        photoFile: (String) -> File,
        onPhoto: (Int, Int) -> Unit = { _, _ -> },
    ) {
        val names = items.flatMap { it.photoNames() }.distinct().sorted()
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putText(BackupFormat.INFO_ENTRY, BackupFormat.encodeInfo(info))
            zip.putText(BackupFormat.ITEMS_ENTRY, BackupFormat.encodeItems(items))
            names.forEachIndexed { index, name ->
                val file = photoFile(name)
                // A stored entry needs its size and checksum first: read the photo once for them, once to copy.
                val crc = CRC32()
                file.inputStream().use { input ->
                    val buffer = ByteArray(BUFFER)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        crc.update(buffer, 0, read)
                    }
                }
                val entry = ZipEntry(BackupFormat.PHOTOS_FOLDER + name).apply {
                    method = ZipEntry.STORED
                    size = file.length()
                    compressedSize = file.length()
                    this.crc = crc.value
                }
                zip.putNextEntry(entry)
                file.inputStream().use { it.copyTo(zip, BUFFER) }
                zip.closeEntry()
                onPhoto(index + 1, names.size)
            }
        }
    }

    /**
     * Reads a backup from [input] (closed when done). Photos are written into [unpackTo] under their own names, or
     * only read through (to check the file) when [unpackTo] is null. Checks the version before reading the items,
     * but not the rest: call [BackupFormat.check] on the result. [onPhoto] is told how many photos so far.
     *
     * Throws [BackupException] for a file that isn't a backup, is too new or is damaged (including a cut-off zip,
     * which the zip reader notices by its checksums). Other read errors come out as IOException.
     */
    fun read(input: InputStream, unpackTo: File?, onPhoto: (Int) -> Unit = {}): BackupContents {
        var infoText: String? = null
        var itemsText: String? = null
        val photos = mutableSetOf<String>()
        var sawEntry = false
        try {
            ZipInputStream(input.buffered()).use { zip ->
                while (true) {
                    val entry = zip.nextEntry ?: break
                    sawEntry = true
                    val name = entry.name
                    when {
                        entry.isDirectory -> Unit
                        name == BackupFormat.INFO_ENTRY -> infoText = zip.readText(MAX_LIST_BYTES)
                        name == BackupFormat.ITEMS_ENTRY -> itemsText = zip.readText(MAX_LIST_BYTES)
                        name.startsWith(BackupFormat.PHOTOS_FOLDER) -> {
                            val photo = name.removePrefix(BackupFormat.PHOTOS_FOLDER)
                            // A bad name is never written anywhere; the check later reports it if an item uses it.
                            if (BackupFormat.isPhotoName(photo)) {
                                if (photos.size >= MAX_PHOTOS) {
                                    throw BackupException(BackupException.Problem.DAMAGED, "It has too many photos.")
                                }
                                val target = unpackTo?.let { File(it, photo) }
                                if (target != null) {
                                    target.outputStream().use { zip.copyLimited(it, MAX_PHOTO_BYTES) }
                                } else {
                                    zip.copyLimited(null, MAX_PHOTO_BYTES)
                                }
                                photos += photo
                                onPhoto(photos.size)
                            }
                        }
                        else -> Unit // Something a PC or a later version added: ignored.
                    }
                    zip.closeEntry()
                }
            }
        } catch (_: ZipException) {
            throw if (sawEntry) BackupException(BackupException.Problem.DAMAGED) else notABackup()
        } catch (_: EOFException) {
            throw if (sawEntry) BackupException(BackupException.Problem.DAMAGED) else notABackup()
        }
        val info = BackupFormat.decodeInfo(infoText ?: throw notABackup())
        BackupFormat.checkVersion(info)
        val items = BackupFormat.decodeItems(
            itemsText ?: throw BackupException(BackupException.Problem.DAMAGED, "The list of items is missing."),
        )
        return BackupContents(info, items, photos)
    }

    private fun notABackup() = BackupException(BackupException.Problem.NOT_A_BACKUP)

    private fun ZipOutputStream.putText(name: String, text: String) {
        putNextEntry(ZipEntry(name))
        write(text.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun InputStream.readText(limit: Long): String {
        val bytes = ByteArrayOutputStream()
        copyLimited(bytes, limit)
        return bytes.toString(Charsets.UTF_8.name())
    }

    /** Copies this entry to [out] (or just reads it when null), refusing one larger than [limit]. */
    private fun InputStream.copyLimited(out: OutputStream?, limit: Long) {
        val buffer = ByteArray(BUFFER)
        var total = 0L
        while (true) {
            val read = read(buffer)
            if (read < 0) break
            total += read
            if (total > limit) throw BackupException(BackupException.Problem.DAMAGED, "A part of it is far too large.")
            out?.write(buffer, 0, read)
        }
    }

    private const val BUFFER = 64 * 1024
}
