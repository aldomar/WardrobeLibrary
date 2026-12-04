package com.wardrobelibrary.data

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wardrobelibrary.model.MaterialPart
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Builds the database exactly as an older app version left it (from the schema files in `app/schemas/`),
 * runs the migrations, and checks the user's items survive. Runs on a phone or emulator.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val dbName = "migration-test.db"

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WardrobeDatabase::class.java)

    @Test
    fun version1To2KeepsItemsAndAddsAnEmptyBackTagPhoto() {
        helper.createDatabase(dbName, 1).use { db ->
            // A row as Phase 1 saved it: materials JSON without "part".
            db.execSQL(
                """
                INSERT INTO items (id, name, category_id, colors, brand, size, materials, care_codes, notes,
                    photo_file, tag_photo_file, created_at, updated_at)
                VALUES (1, 'Linen shirt', 'tops', '["Blue"]', 'Acme', 'M',
                    '[{"fiber":"linen","percent":100.0}]', '["wash_30"]', 'Gift',
                    'p.jpg', 't.jpg', 10, 20)
                """.trimIndent(),
            )
        }

        // Checks the migrated tables match version 2's schema exactly.
        helper.runMigrationsAndValidate(dbName, 2, true, MIGRATION_1_2).close()

        // Open it the way the app does and read the item back.
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.databaseBuilder(context, WardrobeDatabase::class.java, dbName)
            .addMigrations(*ALL_MIGRATIONS)
            .build()
        try {
            val item = runBlocking { db.itemDao().getById(1) }!!
            assertEquals("Linen shirt", item.name)
            assertEquals(listOf(MaterialPart("linen", 100.0)), item.materials)
            assertEquals(listOf("wash_30"), item.careCodes)
            assertEquals("t.jpg", item.tagPhotoFile)
            assertNull(item.tagPhotoBackFile)
            assertEquals(10L, item.createdAt)
        } finally {
            db.close()
            context.deleteDatabase(dbName)
        }
    }
}
