package com.wardrobelibrary.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/*
 * Database migrations, one per schema version step. NEVER EDIT a released migration: phones that already ran it
 * won't run it again. Each one has a test in `MigrationTest` (instrumented, run in Android Studio) that builds
 * the old database from `app/schemas/` and checks the user's items survive.
 */

/** Version 1 -> 2: a second tag photo (the back of the tag). Existing items keep everything; the new column is empty. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `items` ADD COLUMN `tag_photo_back_file` TEXT")
    }
}

/** Every migration, in order. Registered in [WardrobeDatabase.get] and used by the tests. */
val ALL_MIGRATIONS = arrayOf(MIGRATION_1_2)
