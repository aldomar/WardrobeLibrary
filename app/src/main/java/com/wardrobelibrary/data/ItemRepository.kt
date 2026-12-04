package com.wardrobelibrary.data

import com.wardrobelibrary.model.CareSymbol
import com.wardrobelibrary.model.Category
import com.wardrobelibrary.model.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

/**
 * The one place screens get and change items. Hides the database and keeps photo files in step with it.
 *
 * @param photosDir the app-private folder holding item and tag photos (`filesDir/photos`).
 */
class ItemRepository(
    private val dao: ItemDao,
    private val photosDir: File,
    private val now: () -> Long = System::currentTimeMillis,
) {
    fun observeItems(): Flow<List<Item>> = dao.observeAll().map { rows -> rows.map { it.toItem() } }

    fun observeItem(id: Long): Flow<Item?> = dao.observeById(id).map { it?.toItem() }

    suspend fun getItem(id: Long): Item? = dao.getById(id)?.toItem()

    /**
     * Adds a new item (id 0) or updates an existing one. Sets the timestamps. Returns the item's id.
     * When a photo is replaced, the old photo file is deleted.
     */
    suspend fun save(item: Item): Long {
        val time = now()
        return if (item.id == 0L) {
            dao.insert(item.copy(createdAt = time, updatedAt = time).toEntity())
        } else {
            val old = dao.getById(item.id)
            dao.update(item.copy(createdAt = old?.createdAt ?: time, updatedAt = time).toEntity())
            if (old != null) {
                deletePhotos(
                    listOf(old.photoFile, old.tagPhotoFile) - setOf(item.photoFile, item.tagPhotoFile),
                )
            }
            item.id
        }
    }

    /** Deletes the item and its photos. */
    suspend fun delete(id: Long) {
        val old = dao.getById(id) ?: return
        dao.deleteById(id)
        deletePhotos(listOf(old.photoFile, old.tagPhotoFile))
    }

    private suspend fun deletePhotos(names: List<String?>) = withContext(Dispatchers.IO) {
        names.filterNotNull()
            // Only plain file names inside photosDir, never a path that could point elsewhere.
            .filter { it.isNotEmpty() && File(it).name == it }
            .forEach { File(photosDir, it).delete() }
    }
}

internal fun Item.toEntity() = ItemEntity(
    id = id,
    name = name,
    categoryId = category.id,
    colors = colors,
    brand = brand,
    size = size,
    materials = materials,
    careCodes = CareSymbol.sorted(careSymbols.distinct()).map { it.code },
    notes = notes,
    photoFile = photoFile,
    tagPhotoFile = tagPhotoFile,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

/**
 * A category or care code this version doesn't know (only possible after installing an older app over a newer
 * one) shows as Other / is left out.
 */
internal fun ItemEntity.toItem() = Item(
    id = id,
    name = name,
    category = Category.fromId(categoryId) ?: Category.OTHER,
    colors = colors,
    brand = brand,
    size = size,
    materials = materials,
    careSymbols = careCodes.mapNotNull { CareSymbol.fromCode(it) },
    notes = notes,
    photoFile = photoFile,
    tagPhotoFile = tagPhotoFile,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
