package com.wardrobelibrary.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ItemSearchTest {

    private val shirt = Item(
        id = 1,
        name = "Linen shirt",
        category = Category.TOPS,
        colors = listOf("Blue"),
        brand = "Acme",
        materials = listOf(MaterialPart("linen", 100.0)),
        notes = "Wear to the beach",
    )
    private val boots = Item(
        id = 2,
        name = "Ankle boots",
        category = Category.SHOES,
        colors = listOf("Brown"),
        materials = listOf(MaterialPart("leather", null)),
    )

    @Test
    fun blankQueryMatchesEverything() {
        assertTrue(ItemSearch.matches(shirt, ""))
        assertTrue(ItemSearch.matches(shirt, "   "))
    }

    @Test
    fun matchesEachFieldIgnoringCase() {
        assertTrue(ItemSearch.matches(shirt, "SHIRT"))
        assertTrue(ItemSearch.matches(shirt, "acme"))
        assertTrue(ItemSearch.matches(shirt, "blue"))
        assertTrue(ItemSearch.matches(shirt, "linen"))
        assertTrue(ItemSearch.matches(shirt, "beach"))
    }

    @Test
    fun everyWordMustMatch() {
        assertTrue(ItemSearch.matches(shirt, "blue linen"))
        assertFalse(ItemSearch.matches(shirt, "blue leather"))
    }

    @Test
    fun filterByCategoryAndQuery() {
        val items = listOf(shirt, boots)
        assertEquals(items, ItemSearch.filter(items, null, ""))
        assertEquals(listOf(boots), ItemSearch.filter(items, Category.SHOES, ""))
        assertEquals(listOf(boots), ItemSearch.filter(items, null, "leather"))
        assertEquals(emptyList<Item>(), ItemSearch.filter(items, Category.TOPS, "leather"))
    }
}
