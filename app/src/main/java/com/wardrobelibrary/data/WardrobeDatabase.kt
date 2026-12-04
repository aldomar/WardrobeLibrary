package com.wardrobelibrary.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * The app's database, stored only on the phone (cloud backup is off).
 *
 * Every schema version is exported to `app/schemas/` and committed. To change the schema: bump the version,
 * add a `Migration` to `Migrations.kt` (and [ALL_MIGRATIONS]) with a test in `MigrationTest`. Never use a
 * destructive fallback: it would delete the user's closet.
 *
 * Versions: 1 = Phase 1. 2 = back-of-tag photo.
 */
@Database(entities = [ItemEntity::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class)
abstract class WardrobeDatabase : RoomDatabase() {
    abstract fun itemDao(): ItemDao

    companion object {
        private const val FILE_NAME = "wardrobe.db"

        @Volatile
        private var instance: WardrobeDatabase? = null

        fun get(context: Context): WardrobeDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, WardrobeDatabase::class.java, FILE_NAME)
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { instance = it }
            }
    }
}
