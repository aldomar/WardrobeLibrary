package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryTest {

    /** Every category id ever released. May only GROW. If this fails, put the old id back. */
    private val releasedIds = listOf("tops", "bottoms", "dresses", "outerwear", "shoes", "jewelry", "bags", "hair", "other")

    @Test
    fun releasedIdsStillExist() {
        val ids = Category.entries.map { it.id }.toSet()
        releasedIds.forEach { assertTrue("Saved id '$it' was renamed or removed", it in ids) }
    }

    @Test
    fun idsAreUnique() {
        val ids = Category.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun fromIdFindsCategoryOrNull() {
        assertEquals(Category.SHOES, Category.fromId("shoes"))
        assertNull(Category.fromId("hats"))
    }
}
