package com.wardrobelibrary.model

import java.util.Locale

/**
 * One piece of clothing or accessory, as the app's screens see it.
 *
 * [photoFile], [tagPhotoFile] and [tagPhotoBackFile] (the other side of the tag) are file names inside the app's
 * private photos folder (not full paths), so the folder can move without changing saved items.
 */
data class Item(
    val id: Long = 0,
    val name: String,
    val category: Category,
    val colors: List<String> = emptyList(),
    val brand: String = "",
    val size: String = "",
    val materials: List<MaterialPart> = emptyList(),
    val careSymbols: List<CareSymbol> = emptyList(),
    val notes: String = "",
    val photoFile: String? = null,
    val tagPhotoFile: String? = null,
    val tagPhotoBackFile: String? = null,
    val createdAt: Long = 0,
    val updatedAt: Long = 0,
) {
    /** Every photo file this item uses. */
    fun photoFiles(): Set<String> = setOfNotNull(photoFile, tagPhotoFile, tagPhotoBackFile)
}

/** The closet screen's filter: a category chip (null = All) plus the search box. */
object ItemSearch {
    fun filter(items: List<Item>, category: Category?, query: String): List<Item> =
        items.filter { (category == null || it.category == category) && matches(it, query) }

    /**
     * True if every word of [query] appears (ignoring case) in the item's name, brand, colors, materials
     * (fibers and parts) or notes. A blank query matches everything.
     */
    fun matches(item: Item, query: String): Boolean {
        val words = query.lowercase(Locale.ROOT).split(Regex("""\s+""")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return true
        val haystack = buildList {
            add(item.name)
            add(item.brand)
            addAll(item.colors)
            addAll(item.materials.map { it.fiber })
            addAll(item.materials.mapNotNull { it.part })
            add(item.notes)
        }.joinToString("\n").lowercase(Locale.ROOT)
        return words.all { it in haystack }
    }
}
