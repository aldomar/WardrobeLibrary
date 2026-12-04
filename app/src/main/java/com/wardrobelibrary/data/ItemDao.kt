package com.wardrobelibrary.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Database access for items. Search and category filtering happen in Kotlin (`ItemSearch`), not in SQL. */
@Dao
interface ItemDao {
    /** All items, most recently changed first. Emits again whenever an item changes. */
    @Query("SELECT * FROM items ORDER BY updated_at DESC, id DESC")
    fun observeAll(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items WHERE id = :id")
    fun observeById(id: Long): Flow<ItemEntity?>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: Long): ItemEntity?

    /** Returns the new item's id. */
    @Insert
    suspend fun insert(item: ItemEntity): Long

    @Update
    suspend fun update(item: ItemEntity)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: Long)

    // For backup and restore (`backup/ClosetBackup`). Restore runs deleteAll + insertAll in one transaction.

    @Query("SELECT * FROM items ORDER BY id")
    suspend fun getAll(): List<ItemEntity>

    @Query("SELECT COUNT(*) FROM items")
    suspend fun count(): Int

    /** Inserts the items with their own ids (restore keeps ids, so later outfits still point to them). */
    @Insert
    suspend fun insertAll(items: List<ItemEntity>)

    @Query("DELETE FROM items")
    suspend fun deleteAll()
}
