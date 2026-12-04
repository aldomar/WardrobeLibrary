package com.wardrobelibrary.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.wardrobelibrary.model.MaterialPart

/**
 * The database row for one item. Column names are written out so renaming a Kotlin property never renames a
 * column. Any change to this class changes the schema: bump the version in [WardrobeDatabase] and add a tested
 * Migration (never a destructive fallback).
 *
 * Category and care symbols are stored by their stable codes (see `Category.id`, `CareSymbol.code`).
 * Lists are stored as JSON text through [Converters].
 */
@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey(autoGenerate = true) @ColumnInfo(name = "id") val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "category_id") val categoryId: String,
    @ColumnInfo(name = "colors") val colors: List<String>,
    @ColumnInfo(name = "brand") val brand: String,
    @ColumnInfo(name = "size") val size: String,
    @ColumnInfo(name = "materials") val materials: List<MaterialPart>,
    @ColumnInfo(name = "care_codes") val careCodes: List<String>,
    @ColumnInfo(name = "notes") val notes: String,
    @ColumnInfo(name = "photo_file") val photoFile: String?,
    @ColumnInfo(name = "tag_photo_file") val tagPhotoFile: String?,
    // Added in schema version 2 (MIGRATION_1_2): the other side of the tag.
    @ColumnInfo(name = "tag_photo_back_file") val tagPhotoBackFile: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)
