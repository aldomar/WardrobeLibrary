package com.wardrobelibrary.model

/**
 * The closet screen's category chips: All, the [PINNED] categories, then "More" for the rest
 * (so the row fits on one line instead of needing a sideways swipe).
 */
object CategoryFilter {
    val PINNED: List<Category> = listOf(Category.TOPS, Category.BOTTOMS)

    /** The categories listed under "More", in their usual order. */
    val MORE: List<Category> = Category.entries - PINNED.toSet()

    /** How many items are in each category; categories with none are 0. */
    fun counts(items: List<Item>): Map<Category, Int> {
        val found = items.groupingBy { it.category }.eachCount()
        return Category.entries.associateWith { found[it] ?: 0 }
    }
}
