package com.wardrobelibrary.backup

import com.wardrobelibrary.data.ItemEntity
import com.wardrobelibrary.model.MaterialPart
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/*
 * The backup file (docs/plans/phase2b-backup.md): a normal .zip holding
 *   backup.json   what the file is ([BackupInfo])
 *   items.json    every item ([BackupItem]), ids included
 *   photos/       the item and tag photos, copied as they are
 *
 * NEVER BREAK OLD BACKUPS. A backup saved today must restore in every later version of the app.
 * - A new item field gets a default here, so files without it still read (as a Migration would leave it).
 * - Never rename or remove a JSON field name; never change what a field means.
 * - Raise [BackupFormat.FORMAT_VERSION] only if old files can't be read that way, and keep reading the old ones.
 * The committed sample in app/src/test/resources/backup/format1/ is read by `BackupFormatTest`: keep it passing,
 * never edit the sample to make it pass.
 */

/** `backup.json`: what this file is. [databaseVersion], [appVersion] and [appBuild] are for information only. */
@Serializable
data class BackupInfo(
    val app: String,
    val formatVersion: Int,
    val databaseVersion: Int = 0,
    val appVersion: String = "",
    val appBuild: Long = 0,
    val savedAt: Long = 0,
    val itemCount: Int = 0,
    val photoCount: Int = 0,
)

/**
 * One item in `items.json`, field by field. Category and care symbols are their saved codes (never renamed), kept
 * as they are even if this version doesn't know them. Photo fields are file names in the file's `photos/` folder.
 */
@Serializable
data class BackupItem(
    val id: Long,
    val name: String,
    val categoryId: String,
    val colors: List<String> = emptyList(),
    val brand: String = "",
    val size: String = "",
    val materials: List<MaterialPart> = emptyList(),
    val careCodes: List<String> = emptyList(),
    val notes: String = "",
    val photoFile: String? = null,
    val tagPhotoFile: String? = null,
    val tagPhotoBackFile: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    fun photoNames(): Set<String> = setOfNotNull(photoFile, tagPhotoFile, tagPhotoBackFile)

    /** This item with every photo for which [exists] is false left out (the phone shows no photo for it either). */
    fun keepPhotosThat(exists: (String) -> Boolean): BackupItem = copy(
        photoFile = photoFile?.takeIf(exists),
        tagPhotoFile = tagPhotoFile?.takeIf(exists),
        tagPhotoBackFile = tagPhotoBackFile?.takeIf(exists),
    )

    fun toEntity() = ItemEntity(
        id = id,
        name = name,
        categoryId = categoryId,
        colors = colors,
        brand = brand,
        size = size,
        materials = materials,
        careCodes = careCodes,
        notes = notes,
        photoFile = photoFile,
        tagPhotoFile = tagPhotoFile,
        tagPhotoBackFile = tagPhotoBackFile,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    companion object {
        fun from(row: ItemEntity) = BackupItem(
            id = row.id,
            name = row.name,
            categoryId = row.categoryId,
            colors = row.colors,
            brand = row.brand,
            size = row.size,
            materials = row.materials,
            careCodes = row.careCodes,
            notes = row.notes,
            photoFile = row.photoFile,
            tagPhotoFile = row.tagPhotoFile,
            tagPhotoBackFile = row.tagPhotoBackFile,
            createdAt = row.createdAt,
            updatedAt = row.updatedAt,
        )
    }
}

/** Why a file can't be restored. [message] is shown to the user as it is. */
class BackupException(val problem: Problem, detail: String? = null) :
    Exception(listOfNotNull(problem.text, detail).joinToString(" ")) {

    enum class Problem(val text: String) {
        NOT_A_BACKUP("This isn't a Wardrobe Library backup. Choose a file named like wardrobe-backup-2026-12-04.zip."),
        TOO_NEW("This backup was made by a newer version of the app. Update the app first, then restore."),
        DAMAGED("This backup file is damaged, so your closet was not changed."),
    }
}

/** What a backup file holds, after reading it. [photos] are the photo names found in its `photos/` folder. */
data class BackupContents(val info: BackupInfo, val items: List<BackupItem>, val photos: Set<String>)

object BackupFormat {
    const val APP = "Wardrobe Library"

    /** The newest format this version writes and reads. See the comment at the top before changing it. */
    const val FORMAT_VERSION = 1

    const val INFO_ENTRY = "backup.json"
    const val ITEMS_ENTRY = "items.json"
    const val PHOTOS_FOLDER = "photos/"

    // ignoreUnknownKeys: a newer app may add fields an older one doesn't know. encodeDefaults: write every field.
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }
    private val itemsSerializer = ListSerializer(BackupItem.serializer())

    // Photo names the app makes are "<random UUID>.jpg". Only plain names: never "../" or a folder, so a crafted
    // file can't write outside the photos folder.
    private val photoName = Regex("[A-Za-z0-9_-]{1,100}\\.jpg")

    fun isPhotoName(name: String): Boolean = photoName.matches(name)

    /** `wardrobe-backup-2026-12-04.zip`, the name suggested in Android's "Save to" screen. [date] is `yyyy-MM-dd`. */
    fun suggestedFileName(date: String): String = "wardrobe-backup-$date.zip"

    fun encodeInfo(info: BackupInfo): String = json.encodeToString(BackupInfo.serializer(), info)

    fun encodeItems(items: List<BackupItem>): String = json.encodeToString(itemsSerializer, items)

    /** Reads `backup.json`. Throws [BackupException] NOT_A_BACKUP if it isn't ours. */
    fun decodeInfo(text: String): BackupInfo {
        val info = try {
            json.decodeFromString(BackupInfo.serializer(), text)
        } catch (_: IllegalArgumentException) { // includes SerializationException
            throw BackupException(BackupException.Problem.NOT_A_BACKUP)
        }
        if (info.app != APP) throw BackupException(BackupException.Problem.NOT_A_BACKUP)
        return info
    }

    /** Reads `items.json` (after [checkVersion]). Throws [BackupException] DAMAGED if it can't. */
    fun decodeItems(text: String): List<BackupItem> = try {
        json.decodeFromString(itemsSerializer, text)
    } catch (_: IllegalArgumentException) { // includes SerializationException
        throw BackupException(BackupException.Problem.DAMAGED, "The list of items can't be read.")
    }

    /** Throws [BackupException] if this version can't read a file of [info]'s format. */
    fun checkVersion(info: BackupInfo) {
        if (info.formatVersion > FORMAT_VERSION) throw BackupException(BackupException.Problem.TOO_NEW)
        if (info.formatVersion < 1) throw BackupException(BackupException.Problem.DAMAGED)
    }

    /**
     * Checks a whole file before anything in the closet changes: the version, every photo an item names is in the
     * file with a safe name, ids are unique, and the counts match `backup.json`. Throws [BackupException].
     */
    fun check(contents: BackupContents) {
        val (info, items, photos) = contents
        checkVersion(info)
        val damaged = BackupException.Problem.DAMAGED
        if (items.size != info.itemCount) {
            throw BackupException(damaged, "It should hold ${count(info.itemCount, "item")} but has ${items.size}.")
        }
        if (items.any { it.id <= 0 } || items.map { it.id }.toSet().size != items.size) {
            throw BackupException(damaged, "Some items have the same number.")
        }
        val named = items.flatMap { it.photoNames() }.toSet()
        if (named.any { !isPhotoName(it) }) throw BackupException(damaged, "Some photo names aren't valid.")
        val missing = (named - photos).size
        if (missing > 0) {
            throw BackupException(damaged, "${count(missing, "photo")} ${if (missing == 1) "is" else "are"} missing.")
        }
    }

    /** "1 item", "32 items". */
    fun count(n: Int, word: String): String = if (n == 1) "1 $word" else "$n ${word}s"
}
