package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryFilterTest {

    @Test
    fun pinnedAndMoreCoverEveryCategoryOnce() {
        val all = CategoryFilter.PINNED + CategoryFilter.MORE
        assertEquals(Category.entries.toSet(), all.toSet())
        assertEquals(Category.entries.size, all.size)
    }

    @Test
    fun countsIncludeEmptyCategories() {
        val items = listOf(
            Item(name = "a", category = Category.SHOES),
            Item(name = "b", category = Category.SHOES),
            Item(name = "c", category = Category.TOPS),
        )
        val counts = CategoryFilter.counts(items)
        assertEquals(2, counts[Category.SHOES])
        assertEquals(1, counts[Category.TOPS])
        assertEquals(0, counts[Category.BAGS])
        assertEquals(Category.entries.size, counts.size)
    }
}
