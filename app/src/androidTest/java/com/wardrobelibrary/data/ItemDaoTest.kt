package com.wardrobelibrary.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobelibrary.model.MaterialPart
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Saves and reads items through a real (in-memory) Room database. Runs on a phone or emulator. */
@RunWith(AndroidJUnit4::class)
class ItemDaoTest {

    private lateinit var db: WardrobeDatabase
    private lateinit var dao: ItemDao

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, WardrobeDatabase::class.java).build()
        dao = db.itemDao()
    }

    @After
    fun tearDown() = db.close()

    private fun entity(name: String, updatedAt: Long) = ItemEntity(
        name = name,
        categoryId = "tops",
        colors = listOf("Blue", "White"),
        brand = "Acme",
        size = "M",
        materials = listOf(MaterialPart("cotton", 60.0, "Shell"), MaterialPart("polyester", 40.0, "Shell")),
        careCodes = listOf("wash_30", "bleach_no"),
        notes = "Notes",
        photoFile = "photo.jpg",
        tagPhotoFile = null,
        tagPhotoBackFile = "back.jpg",
        createdAt = 1L,
        updatedAt = updatedAt,
    )

    @Test
    fun savesAndReadsBackEveryField() = runBlocking {
        val original = entity("Shirt", updatedAt = 5L)
        val id = dao.insert(original)
        assertEquals(original.copy(id = id), dao.getById(id))
    }

    @Test
    fun listIsNewestFirst() = runBlocking {
        dao.insert(entity("Old", updatedAt = 1L))
        dao.insert(entity("New", updatedAt = 9L))
        assertEquals(listOf("New", "Old"), dao.observeAll().first().map { it.name })
    }

    @Test
    fun updateAndDelete() = runBlocking {
        val id = dao.insert(entity("Shirt", updatedAt = 1L))
        dao.update(dao.getById(id)!!.copy(name = "Blouse"))
        assertEquals("Blouse", dao.getById(id)!!.name)
        dao.deleteById(id)
        assertNull(dao.getById(id))
    }
}
