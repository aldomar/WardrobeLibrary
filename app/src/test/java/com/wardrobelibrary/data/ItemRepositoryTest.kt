package com.wardrobelibrary.data

import com.wardrobelibrary.model.CareSymbol
import com.wardrobelibrary.model.Category
import com.wardrobelibrary.model.Item
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class ItemRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val dao = FakeItemDao()
    private var clock = 1_000L
    private val repository by lazy { ItemRepository(dao, folder.root, now = { clock }) }

    private val shirt = Item(
        name = "Linen shirt",
        category = Category.TOPS,
        careSymbols = listOf(CareSymbol.DO_NOT_IRON, CareSymbol.WASH_30),
    )

    @Test
    fun saveNewItemSetsIdAndTimestamps() = runBlocking {
        val id = repository.save(shirt)
        val saved = repository.getItem(id)!!
        assertEquals("Linen shirt", saved.name)
        assertEquals(1_000L, saved.createdAt)
        assertEquals(1_000L, saved.updatedAt)
    }

    @Test
    fun careCodesAreSavedInCareLabelOrder() = runBlocking {
        val id = repository.save(shirt)
        assertEquals(listOf("wash_30", "iron_no"), dao.rows.value.first { it.id == id }.careCodes)
    }

    @Test
    fun updateKeepsCreatedAt() = runBlocking {
        val id = repository.save(shirt)
        clock = 2_000L
        repository.save(repository.getItem(id)!!.copy(name = "Blue linen shirt"))
        val saved = repository.getItem(id)!!
        assertEquals("Blue linen shirt", saved.name)
        assertEquals(1_000L, saved.createdAt)
        assertEquals(2_000L, saved.updatedAt)
    }

    @Test
    fun replacingAPhotoDeletesTheOldFile() = runBlocking {
        val oldPhoto = folder.newFile("old.jpg")
        val tagPhoto = folder.newFile("tag.jpg")
        val id = repository.save(shirt.copy(photoFile = "old.jpg", tagPhotoFile = "tag.jpg"))
        repository.save(repository.getItem(id)!!.copy(photoFile = "new.jpg"))
        assertFalse(oldPhoto.exists())
        assertTrue(tagPhoto.exists())
    }

    @Test
    fun removingTheBackTagPhotoDeletesItsFile() = runBlocking {
        val front = folder.newFile("front.jpg")
        val back = folder.newFile("back.jpg")
        val id = repository.save(shirt.copy(tagPhotoFile = "front.jpg", tagPhotoBackFile = "back.jpg"))
        assertEquals("back.jpg", repository.getItem(id)!!.tagPhotoBackFile)
        repository.save(repository.getItem(id)!!.copy(tagPhotoBackFile = null))
        assertTrue(front.exists())
        assertFalse(back.exists())
    }

    @Test
    fun deleteRemovesItemAndPhotos() = runBlocking {
        val photo = folder.newFile("p.jpg")
        val tag = folder.newFile("t.jpg")
        val back = folder.newFile("b.jpg")
        val id = repository.save(shirt.copy(photoFile = "p.jpg", tagPhotoFile = "t.jpg", tagPhotoBackFile = "b.jpg"))
        repository.delete(id)
        assertNull(repository.getItem(id))
        assertFalse(photo.exists())
        assertFalse(tag.exists())
        assertFalse(back.exists())
    }

    @Test
    fun deleteNeverTouchesFilesOutsideThePhotosFolder() = runBlocking {
        val photos = folder.newFolder("photos")
        val outside = folder.newFile("important.txt")
        val repo = ItemRepository(dao, photos, now = { clock })
        val id = repo.save(shirt.copy(photoFile = "../important.txt"))
        repo.delete(id)
        assertTrue(outside.exists())
    }

    @Test
    fun unknownCodesFromANewerVersionDontCrash() = runBlocking {
        dao.insert(
            ItemEntity(
                name = "Hat", categoryId = "hats", colors = emptyList(), brand = "", size = "",
                materials = emptyList(), careCodes = listOf("wash_30", "future_code"), notes = "",
                photoFile = null, tagPhotoFile = null, createdAt = 0, updatedAt = 0,
            ),
        )
        val item = repository.observeItems().first().single()
        assertEquals(Category.OTHER, item.category)
        assertEquals(listOf(CareSymbol.WASH_30), item.careSymbols)
    }
}

/** An in-memory stand-in for the Room DAO, so the repository can be tested on the JVM. */
private class FakeItemDao : ItemDao {
    val rows = MutableStateFlow<List<ItemEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<ItemEntity>> =
        rows.map { list -> list.sortedWith(compareByDescending<ItemEntity> { it.updatedAt }.thenByDescending { it.id }) }

    override fun observeById(id: Long): Flow<ItemEntity?> = rows.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun getById(id: Long): ItemEntity? = rows.value.firstOrNull { it.id == id }

    override suspend fun insert(item: ItemEntity): Long {
        val id = nextId++
        rows.value = rows.value + item.copy(id = id)
        return id
    }

    override suspend fun update(item: ItemEntity) {
        rows.value = rows.value.map { if (it.id == item.id) item else it }
    }

    override suspend fun deleteById(id: Long) {
        rows.value = rows.value.filterNot { it.id == id }
    }

    override suspend fun getAll(): List<ItemEntity> = rows.value.sortedBy { it.id }

    override suspend fun count(): Int = rows.value.size

    override suspend fun insertAll(items: List<ItemEntity>) {
        rows.value = rows.value + items
        nextId = maxOf(nextId, (rows.value.maxOfOrNull { it.id } ?: 0L) + 1)
    }

    override suspend fun deleteAll() {
        rows.value = emptyList()
    }
}
